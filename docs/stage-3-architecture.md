# مرحله ۳ — بازطراحی، معماری لایه‌ای و اصول SOLID

## ۱. معماری لایه‌ای (Layered Architecture)

پس از ثبت نسخه اولیه در مرحله ۲، ساختار پروژه به لایه‌های مستقل با جهت وابستگی یک‌طرفه بازطراحی شد:

`cli -> service -> repository (+ security, domain)`

- **`ir.aut.todo.cli`:** تعامل با کاربر، دریافت و تبدیل ورودی‌های متنی، نمایش پیام‌ها و مسیریابی منو (`ConsoleUi`, `ConsoleIo`, `AuthCliHandler`, `TaskListCliHandler`, `TaskCliHandler`). هیچ دسترسی مستقیمی به مخازن یا ساختارهای ذخیره‌سازی ندارد.
- **`ir.aut.todo.service`:** اجرای منطق کسب‌وکار، اعتبارسنجی قواعد، بررسی نشست فعال و مالکیت داده‌ها (`AuthService`/`DefaultAuthService`, `TaskListService`/`DefaultTaskListService`, `TaskService`/`DefaultTaskService`, `SessionManager`/`InMemorySessionManager`). تمام وابستگی‌های مخزن از طریق **سازنده (Constructor Injection)** و با استفاده از واسط‌ها تزریق می‌شوند.
- **`ir.aut.todo.repository`:** واسط‌های قراردادی دسترسی به داده‌ها (`UserRepository`, `TaskListRepository`, `TaskRepository`) همراه با مستندات کامل Javadoc که نتیجه جست‌وجوی خالی (`Optional.empty()` / لیست خالی / `0`) را صریحاً از خطای دسترسی به داده‌ها (`DataAccessException`) متمایز می‌کنند.
- **`ir.aut.todo.repository.memory`:** پیاده‌سازی درون‌حافظه‌ای هر سه واسط (`InMemoryUserRepository`, `InMemoryTaskListRepository`, `InMemoryTaskRepository`) با کپی تدافعی (Defensive Copy) برای حفظ یکپارچگی داده‌ها.
- **`ir.aut.todo.security`:** انتزاع و پیاده‌سازی هش رمز عبور (`PasswordEncoder`, `Pbkdf2PasswordEncoder`).
- **`ir.aut.todo.domain.model` و `ir.aut.todo.domain.exception`:** مدل‌ها، اشیای مقداری و استثناهای دامنه (`DomainException`, `ValidationException`, `NotFoundException`, `UnauthorizedException`, `BusinessRuleException`, `DataAccessException`).
- **`ir.aut.todo.bootstrap`:** نقطه ترکیب وابستگی‌ها (Composition Root) در `ApplicationBootstrap` و نقطه شروع در `Main`.

## ۲. ماتریس مسئولیت‌های CLI، Service و Repository برای ۱۲ داستان کاربری

| داستان | مسئولیت `CLI` | مسئولیت `Service` | مسئولیت `Repository` |
| --- | --- | --- | --- |
| US1 — ثبت‌نام | دریافت نام کاربری و رمز عبور، نمایش شناسه یا پیام خطا | حذف فاصله ابتدا/انتها، کنترل الزامی بودن و طول رمز (>=8)، کنترل یکتایی، هش رمز با `PasswordEncoder` | `UserRepository.existsByUsername`, `UserRepository.save` |
| US2 — ورود | دریافت نام کاربری و رمز، نمایش خوش‌آمد یا خطا | اعتبارسنجی غیرخالی بودن، یافتن کاربر، تطبیق هش، شروع نشست در `SessionManager` (در خطا نشست خالی می‌ماند) | `UserRepository.findByUsername` |
| US3 — خروج | فراخوانی خروج و نمایش پیام تایید | پاک‌سازی نشست کاربر در `SessionManager` (باعث رد عملیات US4–US12 می‌شود) | ندارد |
| US4 — ایجاد فهرست | دریافت نام فهرست و نمایش شناسه/نام | احراز نشست، کنترل طول 1..40 پس از `trim`، کنترل یکتایی برای کاربر | `TaskListRepository.findByOwnerIdAndName`, `TaskListRepository.save` |
| US5 — مشاهده فهرست‌ها | نمایش جدول/فهرست خلاصه یا پیام «هیچ فهرستی ثبت نشده است» | احراز نشست، دریافت فهرست‌های کاربر و محاسبه تعداد کارهای انجام‌نشده | `TaskListRepository.findByOwnerId`, `TaskRepository.countByListIdAndStatus` |
| US6 — حذف فهرست | دریافت شناسه فهرست و نمایش نتیجه یا دلیل رد | احراز نشست، کنترل وجود/مالکیت («مورد یافت نشد»)، بررسی صفر بودن **کل** کارها (حتی انجام‌شده‌ها) | `TaskListRepository.findById`, `TaskRepository.countByListId`, `TaskRepository.countByListIdAndStatus`, `TaskListRepository.deleteById` |
| US7 — افزودن کار | دریافت شناسه فهرست، عنوان، اولویت و مهلت اختیاری | احراز نشست، کنترل مالکیت فهرست، اعتبارسنجی عنوان 1..80، اولویت و مهلت میلادی معتبر >= امروز | `TaskListRepository.findById`, `TaskRepository.save` |
| US8 — مشاهده کارهای فهرست | دریافت شناسه، نمایش «بدون مهلت» برای مهلت خالی یا پیام فهرست خالی | احراز نشست، کنترل مالکیت فهرست، بازگرداندن کارهای فهرست به‌ترتیب شناسه | `TaskListRepository.findById`, `TaskRepository.findByListId` |
| US9 — ویرایش کار | دریافت شناسه کار و مقادیر جدید (خالی یا `-` برای حذف مهلت) | احراز نشست، کنترل مالکیت، کنترل وضعیت `PENDING`، اعتبارسنجی کامل پیش از تغییر (اتمیک) | `TaskRepository.findById`, `TaskListRepository.findById`, `TaskRepository.save` |
| US10 — تغییر وضعیت کار | دریافت شناسه کار و وضعیت جدید، نمایش وضعیت به‌روز | احراز نشست، کنترل مالکیت، رد ثبت وضعیت فعلی، ذخیره تغییر | `TaskRepository.findById`, `TaskListRepository.findById`, `TaskRepository.save` |
| US11 — حذف کار | دریافت شناسه، **پرسش تایید پس از اطمینان از وجود/مالکیت**، انصراف یا حذف | احراز نشست، کنترل وجود/مالکیت در `getOwnedTask` و `deleteTask` | `TaskRepository.findById`, `TaskListRepository.findById`, `TaskRepository.deleteById` |
| US12 — مشاهده کارهای عقب‌افتاده | نمایش کارهای عقب‌افتاده همراه با نام فهرست یا پیام خالی | احراز نشست، فیلتر `PENDING` و مهلت قبل از `LocalDate.now(clock)`، مرتب‌سازی مهلت سپس شناسه صعودی | `TaskListRepository.findByOwnerId`, `TaskRepository.findByListIds` |

## ۳. تحلیل تحقق پنج اصل SOLID

1. **SRP (تک‌مسئولیتی):** کلاس `ConsoleUi` یکپارچه مرحله ۲ به `ConsoleIo`، `AuthCliHandler`، `TaskListCliHandler`، `TaskCliHandler` و مسیریاب `ConsoleUi` شکسته شد. هش رمز به `Pbkdf2PasswordEncoder`، مدیریت نشست به `InMemorySessionManager` و ذخیره‌سازی به سه مخزن مجزا منتقل شد.
2. **OCP (باز برای توسعه، بسته برای تغییر):** جایگزینی ذخیره‌سازی درون‌حافظه‌ای با پایگاه‌داده SQL یا تغییر الگوریتم هش رمز (مثلاً به Argon2 یا BCrypt) صرفاً با افزودن پیاده‌سازی جدید برای واسط‌های `Repository` یا `PasswordEncoder` انجام می‌شود و نیازی به ویرایش کلاس‌های سرویس نیست.
3. **LSP (جایگزینی لیسکوف):** تمام پیاده‌سازی‌های `UserRepository`، `TaskListRepository`، `TaskRepository` و `PasswordEncoder` از همان قرارداد رفتاری پیروی می‌کنند (مثلاً در `ServiceUnitTest` پیاده‌سازی جایگزین `UserRepository` و `PasswordEncoder` بدون تغییر در `DefaultAuthService` جایگزین شده است).
4. **ISP (تفکیک واسط‌ها):** به‌جای یک واسط بزرگ عمومی، واسط‌های کوچک و تخصصی `AuthService`، `TaskListService`، `TaskService`، `SessionManager`، `PasswordEncoder`، `UserRepository`، `TaskListRepository` و `TaskRepository` تعریف شده‌اند تا هر کلاس تنها به متدهای موردنیاز خود وابسته باشد.
5. **DIP (وارونگی وابستگی):** ماژول‌های سطح بالا (`DefaultAuthService`, `DefaultTaskListService`, `DefaultTaskService` و هندلرهای CLI) تنها به انتزاعات وابسته‌اند و تمام پیاده‌سازی‌های عینی فقط در `ApplicationBootstrap` به آن‌ها تزریق می‌شوند.

## ۴. قرارداد واسط‌های مخزن و تمایز نتیجه خالی از خطا

- **`UserRepository`:** متدهای `findById` و `findByUsername` در صورت نبود کاربر `Optional.empty()` و `existsByUsername` مقدار `false` برمی‌گردانند؛ تنها در صورت ورودی نامعتبر ذخیره‌سازی/جست‌وجو یا خطای مخزن `DataAccessException` پرتاب می‌شود.
- **`TaskListRepository`:** متدهای `findById` و `findByOwnerIdAndName` در صورت نبود رکورد `Optional.empty()`، متد `findByOwnerId` لیست خالی، و `deleteById` مقدار `false` برمی‌گردانند؛ خطای دسترسی یا ورودی `null`/خالی `DataAccessException` تولید می‌کند.
- **`TaskRepository`:** متد `findById` مقدار `Optional.empty()`، متدهای `findByListId` و `findByListIds` لیست خالی، متدهای شمارش مقدار `0`، و `deleteById` مقدار `false` برمی‌گردانند؛ خطای دسترسی یا آرگومان نامعتبر (از جمله عنصر `null` در مجموعه شناسه‌ها) با `DataAccessException` گزارش می‌شود.
