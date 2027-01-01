package ir.aut.todo;

import ir.aut.todo.bootstrap.ApplicationBootstrap;
import ir.aut.todo.domain.exception.BusinessRuleException;
import ir.aut.todo.domain.exception.NotFoundException;
import ir.aut.todo.domain.exception.UnauthorizedException;
import ir.aut.todo.domain.exception.ValidationException;
import ir.aut.todo.domain.model.DueDate;
import ir.aut.todo.domain.model.OverdueTaskView;
import ir.aut.todo.domain.model.Priority;
import ir.aut.todo.domain.model.Task;
import ir.aut.todo.domain.model.TaskList;
import ir.aut.todo.domain.model.TaskListSummary;
import ir.aut.todo.domain.model.TaskStatus;
import ir.aut.todo.domain.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BehaviorAcceptanceTest {
    private static final ZoneId ZONE = ZoneId.of("UTC");

    private static final class MutableClock extends Clock {
        private Instant current;
        private final ZoneId zone;

        private MutableClock(LocalDate date, ZoneId zone) {
            this.zone = zone;
            this.current = date.atStartOfDay(zone).toInstant();
        }

        private void advanceDays(long days) {
            this.current = this.current.plusSeconds(days * 86_400L);
        }

        @Override
        public ZoneId getZone() {
            return zone;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return current;
        }
    }

    private ApplicationBootstrap newApp(MutableClock clock) {
        ByteArrayInputStream in = new ByteArrayInputStream(new byte[0]);
        PrintStream out = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        return new ApplicationBootstrap(in, out, clock);
    }

    private String runCliScript(String script, MutableClock clock) {
        ByteArrayInputStream in = new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        ApplicationBootstrap app = new ApplicationBootstrap(in, out, clock);
        app.run();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("US1: Register trims username, enforces uniqueness, requires 8+ char password, and stores hash")
    void us1_registerRulesAndHashing() {
        MutableClock clock = new MutableClock(LocalDate.of(2027, 1, 10), ZONE);
        ApplicationBootstrap app = newApp(clock);

        assertThrows(ValidationException.class, () -> app.authService().register("   ", "StrongPass1"));
        assertThrows(ValidationException.class, () -> app.authService().register("ali", "1234567"));
        assertThrows(ValidationException.class, () -> app.authService().register("ali", "        "));

        User user = app.authService().register("  sajjad  ", "StrongPass1");
        assertEquals("sajjad", user.getUsername());
        assertNotEquals("StrongPass1", user.getPasswordHash());
        assertTrue(user.getPasswordHash().contains(":"));

        User spacedPwdUser = app.authService().register("reza", "my pass 12");
        assertEquals("reza", spacedPwdUser.getUsername());
        assertEquals("reza", app.authService().login("reza", "my pass 12").getUsername());
        app.authService().logout();

        assertThrows(BusinessRuleException.class, () -> app.authService().register("sajjad", "AnotherPass1"));
        assertThrows(BusinessRuleException.class, () -> app.authService().register("  sajjad ", "AnotherPass1"));
    }

    @Test
    @DisplayName("US2: Login succeeds only with matching credentials and stays guest on error")
    void us2_loginRules() {
        MutableClock clock = new MutableClock(LocalDate.of(2027, 1, 10), ZONE);
        ApplicationBootstrap app = newApp(clock);
        app.authService().register("sajjad", "Secret123");

        assertThrows(ValidationException.class, () -> app.authService().login("", "Secret123"));
        assertTrue(app.authService().getCurrentUser().isEmpty());
        assertThrows(ValidationException.class, () -> app.authService().login("sajjad", ""));
        assertTrue(app.authService().getCurrentUser().isEmpty());

        assertThrows(BusinessRuleException.class, () -> app.authService().login("sajjad", "WrongPass"));
        assertTrue(app.authService().getCurrentUser().isEmpty());

        assertThrows(BusinessRuleException.class, () -> app.authService().login("unknown", "Secret123"));
        assertTrue(app.authService().getCurrentUser().isEmpty());

        User loggedIn = app.authService().login("  sajjad ", "Secret123");
        assertEquals("sajjad", loggedIn.getUsername());
        assertTrue(app.authService().getCurrentUser().isPresent());
    }

    @Test
    @DisplayName("US3: Logout blocks operations for US4 through US12 until re-login")
    void us3_logoutBlocksProtectedOperations() {
        MutableClock clock = new MutableClock(LocalDate.of(2027, 1, 10), ZONE);
        ApplicationBootstrap app = newApp(clock);
        app.authService().register("sajjad", "Secret123");
        app.authService().login("sajjad", "Secret123");
        TaskList list = app.taskListService().createList("کار");
        Task task = app.taskService().addTask(list.getId(), "تمرین", "کم", "");

        app.authService().logout();

        assertThrows(UnauthorizedException.class, () -> app.taskListService().createList("جدید"));
        assertThrows(UnauthorizedException.class, () -> app.taskListService().getMyLists());
        assertThrows(UnauthorizedException.class, () -> app.taskListService().deleteList(list.getId()));
        assertThrows(UnauthorizedException.class, () -> app.taskService().addTask(list.getId(), "کار", "کم", ""));
        assertThrows(UnauthorizedException.class, () -> app.taskService().getTasksOfList(list.getId()));
        assertThrows(UnauthorizedException.class, () -> app.taskService().editTask(task.getId(), "تغییر", "زیاد", ""));
        assertThrows(UnauthorizedException.class, () -> app.taskService().changeStatus(task.getId(), "انجام‌شده"));
        assertThrows(UnauthorizedException.class, () -> app.taskService().getOwnedTask(task.getId()));
        assertThrows(UnauthorizedException.class, () -> app.taskService().deleteTask(task.getId()));
        assertThrows(UnauthorizedException.class, () -> app.taskService().getOverdueTasks());
    }

    @Test
    @DisplayName("Shared US4-12: Missing or another user's ID returns exact not-found message without mutating data")
    void shared_isolationAndExactNotFoundMessage() {
        MutableClock clock = new MutableClock(LocalDate.of(2027, 1, 10), ZONE);
        ApplicationBootstrap app = newApp(clock);
        app.authService().register("alice", "Password123");
        app.authService().register("bob", "Password123");

        app.authService().login("alice", "Password123");
        TaskList aliceList = app.taskListService().createList("شخصی");
        Task aliceTask = app.taskService().addTask(aliceList.getId(), "راز آلیس", "زیاد", "2027-01-20");
        app.authService().logout();

        app.authService().login("bob", "Password123");

        NotFoundException e1 = assertThrows(NotFoundException.class, () -> app.taskListService().deleteList(999L));
        NotFoundException e2 = assertThrows(NotFoundException.class, () -> app.taskListService().deleteList(aliceList.getId()));
        NotFoundException e3 = assertThrows(NotFoundException.class, () -> app.taskService().getTasksOfList(aliceList.getId()));
        NotFoundException e4 = assertThrows(NotFoundException.class, () -> app.taskService().addTask(aliceList.getId(), "نفوذ", "کم", ""));
        NotFoundException e5 = assertThrows(NotFoundException.class, () -> app.taskService().editTask(aliceTask.getId(), "هک", "کم", ""));
        NotFoundException e6 = assertThrows(NotFoundException.class, () -> app.taskService().changeStatus(aliceTask.getId(), "انجام‌شده"));
        NotFoundException e7 = assertThrows(NotFoundException.class, () -> app.taskService().deleteTask(aliceTask.getId()));

        for (NotFoundException ex : List.of(e1, e2, e3, e4, e5, e6, e7)) {
            assertEquals("مورد یافت نشد", ex.getMessage());
        }

        // Verify Alice's data stayed completely intact.
        app.authService().logout();
        app.authService().login("alice", "Password123");
        List<Task> tasks = app.taskService().getTasksOfList(aliceList.getId());
        assertEquals(1, tasks.size());
        assertEquals("راز آلیس", tasks.get(0).getTitle());
        assertEquals(Priority.HIGH, tasks.get(0).getPriority());
        assertEquals(TaskStatus.PENDING, tasks.get(0).getStatus());
    }

    @Test
    @DisplayName("US4 & US5: List name length bounds, per-user uniqueness, and empty list counts")
    void us4_us5_listCreationAndSummary() {
        MutableClock clock = new MutableClock(LocalDate.of(2027, 1, 10), ZONE);
        ApplicationBootstrap app = newApp(clock);
        app.authService().register("alice", "Password123");
        app.authService().register("bob", "Password123");

        app.authService().login("alice", "Password123");
        assertTrue(app.taskListService().getMyLists().isEmpty());

        assertThrows(ValidationException.class, () -> app.taskListService().createList("   "));
        assertThrows(ValidationException.class, () -> app.taskListService().createList("a".repeat(41)));

        TaskList oneChar = app.taskListService().createList(" a ");
        assertEquals("a", oneChar.getName());
        TaskList fortyChars = app.taskListService().createList("b".repeat(40));
        assertEquals(40, fortyChars.getName().length());
        assertThrows(BusinessRuleException.class, () -> app.taskListService().createList("a"));

        List<TaskListSummary> summaries = app.taskListService().getMyLists();
        assertEquals(2, summaries.size());
        assertEquals(0, summaries.get(0).pendingTaskCount());
        assertEquals(0, summaries.get(1).pendingTaskCount());

        // Another user may reuse the same list name.
        app.authService().logout();
        app.authService().login("bob", "Password123");
        TaskList bobList = app.taskListService().createList("a");
        assertEquals("a", bobList.getName());
    }

    @Test
    @DisplayName("US6: Only empty lists can be deleted; even a single DONE task blocks deletion")
    void us6_deleteListRejectsNonEmptyIncludingOnlyDoneTask() {
        MutableClock clock = new MutableClock(LocalDate.of(2027, 1, 10), ZONE);
        ApplicationBootstrap app = newApp(clock);
        app.authService().register("sajjad", "Password123");
        app.authService().login("sajjad", "Password123");

        TaskList emptyList = app.taskListService().createList("خالی");
        TaskList listWithDone = app.taskListService().createList("دارای انجام‌شده");
        Task task = app.taskService().addTask(listWithDone.getId(), "کار تمام‌شده", "متوسط", "");
        app.taskService().changeStatus(task.getId(), "انجام‌شده");

        TaskListSummary summary = app.taskListService().getMyLists().stream()
                .filter(s -> s.id() == listWithDone.getId())
                .findFirst().orElseThrow();
        assertEquals(0, summary.pendingTaskCount());

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> app.taskListService().deleteList(listWithDone.getId()));
        assertTrue(ex.getMessage().contains("انجام‌شده"));

        app.taskListService().deleteList(emptyList.getId());
        assertEquals(1, app.taskListService().getMyLists().size());
    }

    @Test
    @DisplayName("US7 & US8: Task validation, duplicate titles allowed, optional due date, and strict Gregorian check")
    void us7_us8_addAndViewTasks() {
        MutableClock clock = new MutableClock(LocalDate.of(2027, 1, 10), ZONE);
        ApplicationBootstrap app = newApp(clock);
        app.authService().register("sajjad", "Password123");
        app.authService().login("sajjad", "Password123");
        TaskList list = app.taskListService().createList("دانشگاه");

        assertTrue(app.taskService().getTasksOfList(list.getId()).isEmpty());
        assertThrows(ValidationException.class, () -> app.taskService().addTask(list.getId(), "   ", "کم", ""));
        assertThrows(ValidationException.class, () -> app.taskService().addTask(list.getId(), "x".repeat(81), "کم", ""));
        assertThrows(ValidationException.class, () -> app.taskService().addTask(list.getId(), "کار", "فوری", ""));
        assertThrows(ValidationException.class, () -> app.taskService().addTask(list.getId(), "کار", "کم", "2027-01-09"));
        assertThrows(ValidationException.class, () -> app.taskService().addTask(list.getId(), "کار", "کم", "2027-02-30"));
        assertThrows(ValidationException.class, () -> app.taskService().addTask(list.getId(), "کار", "کم", "2027-02-29"));
        assertThrows(ValidationException.class, () -> app.taskService().addTask(list.getId(), "کار", "کم", "-"));

        Task leapTask = app.taskService().addTask(list.getId(), "کبیسه", "کم", "2028-02-29");
        assertEquals(new DueDate(LocalDate.of(2028, 2, 29)), leapTask.getDueDate());

        Task t1 = app.taskService().addTask(list.getId(), "  مطالعه  ", "زیاد", "");
        Task t2 = app.taskService().addTask(list.getId(), "مطالعه", "متوسط", "2027-01-10");
        assertNotEquals(t1.getId(), t2.getId());
        assertEquals("مطالعه", t1.getTitle());
        assertNull(t1.getDueDate());
        assertEquals(TaskStatus.PENDING, t1.getStatus());
        assertEquals(new DueDate(LocalDate.of(2027, 1, 10)), t2.getDueDate());
        assertEquals(3, app.taskService().getTasksOfList(list.getId()).size());
    }

    @Test
    @DisplayName("US9: Edit only PENDING tasks, allow removing due date, and stay atomic on any invalid field")
    void us9_editAtomicityAndDoneRejection() {
        MutableClock clock = new MutableClock(LocalDate.of(2027, 1, 10), ZONE);
        ApplicationBootstrap app = newApp(clock);
        app.authService().register("sajjad", "Password123");
        app.authService().login("sajjad", "Password123");
        TaskList list = app.taskListService().createList("پروژه");
        Task task = app.taskService().addTask(list.getId(), "عنوان اصلی", "کم", "2027-01-15");

        assertThrows(ValidationException.class,
                () -> app.taskService().editTask(task.getId(), "عنوان جدید", "زیاد", "2027-01-05"));

        Task afterFailedEdit = app.taskService().getOwnedTask(task.getId());
        assertEquals("عنوان اصلی", afterFailedEdit.getTitle());
        assertEquals(Priority.LOW, afterFailedEdit.getPriority());
        assertEquals(new DueDate(LocalDate.of(2027, 1, 15)), afterFailedEdit.getDueDate());

        Task edited = app.taskService().editTask(task.getId(), "  نسخه دوم ", "زیاد", "-");
        assertEquals("نسخه دوم", edited.getTitle());
        assertEquals(Priority.HIGH, edited.getPriority());
        assertNull(edited.getDueDate());

        app.taskService().changeStatus(task.getId(), "انجام‌شده");
        assertThrows(BusinessRuleException.class,
                () -> app.taskService().editTask(task.getId(), "غیرمجاز", "کم", ""));
    }

    @Test
    @DisplayName("US10: Reject setting same status and update pending counts accurately")
    void us10_changeStatusAndPendingCount() {
        MutableClock clock = new MutableClock(LocalDate.of(2027, 1, 10), ZONE);
        ApplicationBootstrap app = newApp(clock);
        app.authService().register("sajjad", "Password123");
        app.authService().login("sajjad", "Password123");
        TaskList list = app.taskListService().createList("روزانه");
        Task task = app.taskService().addTask(list.getId(), "ورزش", "متوسط", "");

        assertThrows(BusinessRuleException.class, () -> app.taskService().changeStatus(task.getId(), "انجام‌نشده"));
        assertEquals(1, app.taskListService().getMyLists().get(0).pendingTaskCount());

        Task done = app.taskService().changeStatus(task.getId(), "انجام‌شده");
        assertEquals(TaskStatus.DONE, done.getStatus());
        assertEquals(0, app.taskListService().getMyLists().get(0).pendingTaskCount());
        assertThrows(BusinessRuleException.class, () -> app.taskService().changeStatus(task.getId(), "انجام‌شده"));

        Task reopened = app.taskService().changeStatus(task.getId(), "انجام‌نشده");
        assertEquals(TaskStatus.PENDING, reopened.getStatus());
        assertEquals(1, app.taskListService().getMyLists().get(0).pendingTaskCount());
    }

    @Test
    @DisplayName("US11 & CLI: Delete works in both statuses with confirmation; cancel keeps task; missing skips prompt")
    void us11_cliConfirmationAndExactLabels() {
        MutableClock clock = new MutableClock(LocalDate.of(2027, 1, 10), ZONE);
        String script = String.join("\n",
                "1", "sajjad", "Password123",
                "2", "sajjad", "Password123",
                "1", "فهرست اول",
                "2",
                "4", "۱", "کار بدون مهلت", "زیاد", "",
                "5", "۱",
                "8", "999",
                "8", "۱", "خیر",
                "5", "1",
                "7", "۱", "انجام‌شده",
                "8", "۱", "بله",
                "5", "1",
                "10",
                "0"
        ) + "\n";

        String output = runCliScript(script, clock);
        assertTrue(output.contains("بدون مهلت"));
        assertTrue(output.contains("مورد یافت نشد"));
        assertTrue(output.contains("حذف کار لغو شد."));
        assertTrue(output.contains("کار با موفقیت حذف شد."));
        assertTrue(output.contains("این فهرست هیچ کاری ندارد."));
    }

    @Test
    @DisplayName("US12: Overdue tasks include only pending tasks due before today, sorted by dueDate then id")
    void us12_overdueTasksAcrossListsSorted() {
        MutableClock clock = new MutableClock(LocalDate.of(2027, 1, 10), ZONE);
        ApplicationBootstrap app = newApp(clock);
        app.authService().register("sajjad", "Password123");
        app.authService().login("sajjad", "Password123");

        TaskList listA = app.taskListService().createList("الف");
        TaskList listB = app.taskListService().createList("ب");

        Task t1 = app.taskService().addTask(listA.getId(), "دوم در تاریخ ۱۲", "متوسط", "2027-01-12");
        Task t2 = app.taskService().addTask(listB.getId(), "اول در تاریخ ۱۱", "زیاد", "2027-01-11");
        Task t3 = app.taskService().addTask(listA.getId(), "دوم در تاریخ ۱۱", "کم", "2027-01-11");
        Task tDone = app.taskService().addTask(listA.getId(), "تمام‌شده", "کم", "2027-01-11");
        app.taskService().addTask(listA.getId(), "سررسید امروز", "کم", "2027-01-15");
        app.taskService().addTask(listB.getId(), "سررسید آینده", "کم", "2027-01-20");
        app.taskService().addTask(listB.getId(), "بی‌مهلت", "کم", "");

        app.taskService().changeStatus(tDone.getId(), "انجام‌شده");

        clock.advanceDays(5);

        List<OverdueTaskView> overdue = app.taskService().getOverdueTasks();
        assertEquals(3, overdue.size());
        assertEquals(t2.getId(), overdue.get(0).taskId());
        assertEquals("ب", overdue.get(0).listName());
        assertEquals(t3.getId(), overdue.get(1).taskId());
        assertEquals("الف", overdue.get(1).listName());
        assertEquals(t1.getId(), overdue.get(2).taskId());
        assertEquals("الف", overdue.get(2).listName());
    }

    @Test
    @DisplayName("Domain invariants enforce list name and task title bounds directly in models")
    void domainModels_enforceLengthInvariantsDirectly() {
        assertThrows(ValidationException.class, () -> new TaskList(1L, 1L, "   "));
        assertThrows(ValidationException.class, () -> new TaskList(1L, 1L, "a".repeat(41)));
        assertThrows(ValidationException.class, () -> new Task(1L, 1L, "   ", Priority.LOW, null, TaskStatus.PENDING));

        Task task = new Task(1L, 1L, "عنوان معتبر", Priority.MEDIUM, null, TaskStatus.PENDING);
        assertThrows(ValidationException.class, () -> task.edit("x".repeat(81), Priority.HIGH, null));
        assertEquals("عنوان معتبر", task.getTitle());
        assertEquals(Priority.MEDIUM, task.getPriority());
    }
}
