# مدیریت کارهای روزانه (To Do List)

پروژه میان‌ترم عملی فردی درس **اصول طراحی نرم‌افزار** — دانشکده ریاضی و علوم کامپیوتر، دانشگاه صنعتی امیرکبیر (پلی‌تکنیک تهران).

- **دانشجو:** سجاد ساروخانی (`40312026`)
- **استاد درس:** دکتر هانیه فلاح
- **سرتدریسیار:** امیر محمد ذاکر
- **مخزن GitHub:** https://github.com/sajjadsaroo/todo-list

---

## ویژگی‌ها و داستان‌های کاربری (US1 تا US12)

- **حساب کاربری (US1–US3):** ثبت‌نام با نام کاربری یکتا پس از حذف فاصله ابتدا/انتها و رمز حداقل ۸ نویسه (ذخیره به‌صورت هش `PBKDF2WithHmacSHA256` نمک‌دار)، ورود امن (ماندن در نقش مهمان در صورت خطا)، و خروج با مسدودسازی کامل عملیات US4 تا US12.
- **محدودیت مشترک (US4–US12):** هر کاربر فقط به فهرست‌ها و کارهای خودش دسترسی دارد؛ شناسه ناموجود یا متعلق به کاربر دیگر دقیقاً پیام **«مورد یافت نشد»** برمی‌گرداند و در صورت رد هر عملیات، داده‌ها بدون تغییر می‌مانند.
- **مدیریت فهرست‌ها (US4–US6):** ایجاد فهرست (۱ تا ۴۰ نویسه، یکتا به ازای کاربر)، مشاهده فهرست‌ها همراه با تعداد کارهای انجام‌نشده (فهرست خالی با `0`)، و حذف صرفاً فهرست کاملاً خالی (حتی وجود یک کار انجام‌شده مانع حذف می‌شود).
- **مدیریت کارها (US7–US12):** افزودن کار (عنوان ۱ تا ۸۰ نویسه، تکراری مجاز، اولویت کم/متوسط/زیاد، مهلت اختیاری میلادی معتبر از امروز به بعد، وضعیت اولیه انجام‌نشده)، مشاهده کارها با عبارت **«بدون مهلت»**، ویرایش اتمیک کارهای انجام‌نشده (مجاز بودن حذف مهلت)، تغییر وضعیت با رد وضعیت فعلی، حذف کار در هر دو وضعیت با تایید کاربر (و بررسی وجود/مالکیت پیش از پرسش)، و مشاهده کارهای عقب‌افتاده انجام‌نشده همراه با نام فهرست به ترتیب قدیمی‌ترین مهلت سپس شناسه صعودی.

---

## پیش‌نیازها

- **Java JDK 21+** (تست و بیلد‌شده با JDK 23.0.2 با هدف `release 21`)
- **Apache Maven 3.9+**

---

## راهنمای ساخت، تست و اجرا

```bash
# اجرای تمام تست‌های JUnit 5 (پذیرش رفتاری، قرارداد مخزن و واحد سرویس)
mvn clean test

# ساخت بسته اجرایی JAR
mvn clean package

# اجرای برنامه خط فرمان با پشتیبانی کامل از UTF-8 فارسی
java -Dfile.encoding=UTF-8 -jar target/todo-list-1.0.0.jar
```

> **نکته ویندوز (PowerShell):** در صورت نمایش نادرست حروف فارسی در ترمینال، پیش از اجرا دستور `chcp 65001` را اجرا کنید.

---

## ارائه تعاملی داستان‌های دامنه (سبک `egon.io`)

۲۴ نمودار مستقل داستان دامنه (۱۲ مسیر اصلی + ۱۲ مسیر جایگزین مجزا) در پوشه اختصاصی `diagrams/domain-stories/` قرار دارند:

- فایل [diagrams/domain-stories/index.html](diagrams/domain-stories/index.html) را در مرورگر باز کنید تا از فهرست دسته‌بندی‌شده به تمام ۲۴ داستان دسترسی داشته باشید.
- هر فایل داخل `diagrams/domain-stories/htmls/` کاملاً مستقل و آفلاین است و با کلیدهای `Space` / `←` / `→` (یا دکمه‌های پایین صفحه) گام‌های `۱` تا `N` را به‌صورت برجسته و قدم‌به‌قدم نمایش می‌دهد.
- تصاویر متناظر با وضوح بالا در پوشه `diagrams/domain-stories/pngs/` نگهداری می‌شوند.

---

## معماری لایه‌ای و ساختار پروژه

جهت وابستگی لایه‌ها یک‌طرفه است: `cli → service → repository (+ security, domain)`.

```text
.
├── pom.xml                                        # پیکربندی Maven، جاوا 21، JUnit 5 و Jar plugin
├── .gitignore
├── README.md
├── src/
│   ├── main/java/ir/aut/todo/
│   │   ├── bootstrap/                             # Main و ApplicationBootstrap (Composition Root)
│   │   ├── cli/                                   # ConsoleUi، ConsoleIo و هندلرهای تفکیک‌شده CLI
│   │   ├── service/                               # واسط‌ها و پیاده‌سازی سرویس‌ها + SessionManager
│   │   ├── security/                              # PasswordEncoder و Pbkdf2PasswordEncoder
│   │   ├── repository/                            # واسط‌های مستند User/TaskList/TaskRepository
│   │   │   └── memory/                            # پیاده‌سازی درون‌حافظه‌ای با کپی تدافعی
│   │   └── domain/
│   │       ├── model/                             # User، TaskList، Task، DueDate، Priority، TaskStatus و recordها
│   │       └── exception/                         # استثناهای دامنه و DataAccessException
│   └── test/java/ir/aut/todo/
│       ├── BehaviorAcceptanceTest.java            # ۱۲ تست رفتاری (پوشش US1 تا US12، کبیسه، ارقام فارسی و invariants)
│       ├── RepositoryContractTest.java            # ۳ تست قرارداد مخزن (تمایز خالی از خطا + کپی تدافعی)
│       └── ServiceUnitTest.java                   # ۳ تست واحد سرویس (LSP / DIP و انتشار خطای مخزن در هر ۳ سرویس)
├── diagrams/
│   ├── domain-stories/                            # ۲۴ داستان دامنه مستقل به سبک egon.io
│   │   ├── index.html                             # صفحه فهرست تعاملی برای جلسه ارائه
│   │   ├── htmls/                                 # ۲۴ ارائه HTML گام‌به‌گام آفلاین
│   │   └── pngs/                                  # ۲۴ تصویر PNG با وضوح بالا
│   ├── domain/                                    # مدل دامنه متعادل (.puml، .svg، .png)
│   └── uml/                                       # کلاس، شیء، فعالیت، کامپوننت، استقرار، توالی امتیازی
├── docs/
│   ├── stage-1-domain-design.md
│   ├── baseline-behavior-results.md
│   ├── stage-3-architecture.md
│   └── behavior-comparison.md
└── report/
    ├── src/report.html                            # منبع HTML/CSS گزارش فارسی (فونت IRANSansXFaNum)
    └── midterm-report.pdf                         # گزارش PDF نهایی تحویلی
```

---

## مستندات و نمودارها

- **گزارش PDF نهایی:** [report/midterm-report.pdf](report/midterm-report.pdf)
- **طراحی دامنه (مرحله ۱):**
  - [فهرست تعاملی داستان‌های دامنه (`index.html`)](diagrams/domain-stories/index.html) — ۲۴ نمودار مستقل در `htmls/` و `pngs/`
  - [domain-model.puml](diagrams/domain/domain-model.puml) ([PNG](diagrams/domain/domain-model.png) | [SVG](diagrams/domain/domain-model.svg))
- **نمودارهای UML کد نهایی (مرحله ۴):**
  - [class-diagram.puml](diagrams/uml/class-diagram.puml) ([PNG](diagrams/uml/class-diagram.png) | [SVG](diagrams/uml/class-diagram.svg))
  - [object-diagram.puml](diagrams/uml/object-diagram.puml) ([PNG](diagrams/uml/object-diagram.png) | [SVG](diagrams/uml/object-diagram.svg))
  - [activity-diagram.puml](diagrams/uml/activity-diagram.puml) ([PNG](diagrams/uml/activity-diagram.png) | [SVG](diagrams/uml/activity-diagram.svg))
  - [component-diagram.puml](diagrams/uml/component-diagram.puml) ([PNG](diagrams/uml/component-diagram.png) | [SVG](diagrams/uml/component-diagram.svg))
  - [deployment-diagram.puml](diagrams/uml/deployment-diagram.puml) ([PNG](diagrams/uml/deployment-diagram.png) | [SVG](diagrams/uml/deployment-diagram.svg))
  - [sequence-diagram.puml](diagrams/uml/sequence-diagram.puml) — امتیازی ([PNG](diagrams/uml/sequence-diagram.png) | [SVG](diagrams/uml/sequence-diagram.svg))

---

## روند مدیریت نسخه با Git

- شاخه `develop` از `main` منشعب شده و هر مرحله/بهبود در یک شاخه مستقل توسعه داده شده است:
  1. `stage-1-domain-design` ← ادغام در `develop`
  2. `stage-2-initial-impl` ← ادغام در `develop`
  3. `stage-3-architecture-refactor` ← ادغام در `develop`
  4. `stage-4-uml-diagrams` ← ادغام در `develop`
  5. `stage-6-docs-and-report` ← ادغام در `develop`
  6. `docs-domain-stories-redesign` ← بازطراحی ۲۴ داستان دامنه به سبک `egon.io` (ادغام با PR #7 در `develop`)
  7. `fix-review-edge-cases` ← رفع موارد مرزی، `.gitattributes`، invariants و تکمیل ۱۸ تست (ادغام با PR #8 در `develop`)
  8. نسخه نهایی از `develop` با PR #9 در `main` ادغام می‌شود.
- تمام پیام‌های کامیت انگلیسی، با فعل امری، حداکثر ۷۲ نویسه و مطابق قالب `<type>: <short summary>` ثبت شده‌اند (`init | feat | fix | style | refactor | docs | test | chore`).
