# مرحله ۳: بازطراحی و معماری لایه‌ای

## ۱. ساختار لایه‌ها

پروژه با جهت وابستگی `cli -> service -> repository (+ security, domain)` بازطراحی شد:

- `ir.aut.todo.cli`: خواندن ورودی و چاپ خروجی (`ConsoleIo`، `ConsoleUi`، `AuthCliHandler`، `TaskListCliHandler`، `TaskCliHandler`). تنها از طریق واسط‌های سرویس با داده‌ها کار می‌کند.
- `ir.aut.todo.service`: منطق اصلی برنامه، بررسی نشست و مالکیت (`AuthService`/`DefaultAuthService`، `TaskListService`/`DefaultTaskListService`، `TaskService`/`DefaultTaskService`، `SessionManager`/`InMemorySessionManager`). وابستگی‌ها از طریق سازنده تزریق می‌شوند.
- `ir.aut.todo.repository`: واسط‌های `UserRepository`، `TaskListRepository` و `TaskRepository` با Javadoc مشخص که نبود نتیجه را از `DataAccessException` جدا می‌کند.
- `ir.aut.todo.repository.memory`: پیاده‌سازی درون‌حافظه‌ای مخازن با کپی تدافعی.
- `ir.aut.todo.security`: واسط `PasswordEncoder` و پیاده‌سازی `Pbkdf2PasswordEncoder`.
- `ir.aut.todo.domain`: مدل‌ها، اشیای مقداری و استثناها.
- `ir.aut.todo.bootstrap`: سیم‌کشی وابستگی‌ها در `ApplicationBootstrap` و شروع برنامه در `Main`.

## ۲. مسئولیت لایه‌ها برای ۱۲ داستان کاربری

| داستان | CLI | Service | Repository |
| --- | --- | --- | --- |
| ۱ — ثبت‌نام | دریافت نام کاربری و رمز، چاپ شناسه یا خطا | `trim` نام، بررسی خالی نبودن و طول رمز، کنترل یکتایی، هش رمز | `UserRepository.existsByUsername`، `save` |
| ۲ — ورود | دریافت نام کاربری و رمز، چاپ نتیجه | تطبیق اعتبار و شروع نشست (در خطا نشست خالی می‌ماند) | `UserRepository.findByUsername` |
| ۳ — خروج | اجرای خروج و چاپ پیام | پاک کردن نشست فعال | ندارد |
| ۴ — ایجاد فهرست | دریافت نام فهرست | احراز نشست، اعتبارسنجی طول ۱..۴۰، یکتایی برای کاربر | `TaskListRepository.findByOwnerIdAndName`، `save` |
| ۵ — مشاهده فهرست‌ها | چاپ خلاصه یا پیام خالی بودن | احراز نشست و شمارش کارهای انجام‌نشده | `TaskListRepository.findByOwnerId`، `TaskRepository.countByListIdAndStatus` |
| ۶ — حذف فهرست | دریافت شناسه و چاپ نتیجه یا دلیل رد | احراز نشست، بررسی مالکیت و صفر بودن کل کارها (حتی انجام‌شده) | `TaskListRepository.findById`، `TaskRepository.countByListId`، `TaskRepository.countByListIdAndStatus`، `TaskListRepository.deleteById` |
| ۷ — افزودن کار | دریافت شناسه فهرست، عنوان، اولویت و مهلت | احراز نشست، مالکیت، اعتبارسنجی عنوان ۱..۸۰، اولویت و مهلت میلادی >= امروز (رد `-`) | `TaskListRepository.findById`، `TaskRepository.save` |
| ۸ — مشاهده کارهای فهرست | دریافت شناسه و نمایش «بدون مهلت» برای مهلت خالی | احراز نشست، مالکیت و بازیابی کارها | `TaskListRepository.findById`، `TaskRepository.findByListId` |
| ۹ — ویرایش کار | دریافت شناسه و مقادیر جدید (`-` یا خالی برای حذف مهلت) | احراز نشست، مالکیت، کنترل وضعیت `PENDING` و اعتبارسنجی کامل پیش از تغییر | `TaskRepository.findById`، `TaskListRepository.findById`، `TaskRepository.save` |
| ۱۰ — تغییر وضعیت | دریافت شناسه و وضعیت جدید | احراز نشست، مالکیت، رد ثبت وضعیت فعلی | `TaskRepository.findById`، `TaskListRepository.findById`، `TaskRepository.save` |
| ۱۱ — حذف کار | دریافت شناسه و پرسش تأیید پس از احراز مالکیت | احراز نشست و بررسی مالکیت در `getOwnedTask` و `deleteTask` | `TaskRepository.findById`، `TaskListRepository.findById`، `TaskRepository.deleteById` |
| ۱۲ — کارهای عقب‌افتاده | چاپ فهرست همراه با نام فهرست یا پیام خالی بودن | فیلتر `PENDING` با مهلت قبل از `LocalDate.now(clock)` و مرتب‌سازی مهلت سپس شناسه | `TaskListRepository.findByOwnerId`، `TaskRepository.findByListIds` |

## ۳. اصول SOLID در کد

1. **SRP:** جدا شدن وظایف CLI به `ConsoleIo` و سه هندلر، جدا شدن هش رمز به `Pbkdf2PasswordEncoder`، مدیریت نشست به `InMemorySessionManager` و ذخیره‌سازی به سه مخزن مجزا.
2. **OCP:** تغییر نوع ذخیره‌سازی یا الگوریتم هش با افزودن پیاده‌سازی جدید برای واسط‌های مخزن یا `PasswordEncoder` بدون تغییر در سرویس‌ها انجام می‌شود.
3. **LSP:** پیاده‌سازی‌های جایگزین در تست واحد سرویس بدون تغییر رفتار قرارداد با پیاده‌سازی‌های اصلی جابه‌جا می‌شوند.
4. **ISP:** واسط‌های کوچک و جداگانه برای سرویس‌ها، مخازن، `SessionManager` و `PasswordEncoder`.
5. **DIP:** سرویس‌ها تنها به واسط‌های مخزن، امنیت و نشست، و هندلرهای CLI تنها به واسط‌های سرویس وابسته‌اند و پیاده‌سازی‌های عینی صرفاً در `ApplicationBootstrap` از طریق سازنده تزریق می‌شوند.

## ۴. قرارداد مخازن

در هر سه واسط `UserRepository`، `TaskListRepository` و `TaskRepository`، نبود رکورد با `Optional.empty()`، `List` خالی، `0` یا `false` برگردانده می‌شود و تنها خطای دسترسی یا ورودی نامعتبر مخزن باعث پرتاب `DataAccessException` می‌شود.
