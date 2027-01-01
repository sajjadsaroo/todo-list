# مدیریت کارهای روزانه (To Do List)

سجاد ساروخانی — `40312026`

برنامه خط فرمان جاوا برای مدیریت کارهای روزانه با ذخیره‌سازی درون‌حافظه‌ای و معماری لایه‌ای.

## امکانات برنامه

- **حساب کاربری:** ثبت‌نام (نام کاربری یکتا پس از حذف فاصله ابتدا و انتها، رمز عبور حداقل ۸ نویسه و ذخیره به‌صورت هش نمک‌دار)، ورود (در صورت خطا کاربر مهمان می‌ماند) و خروج (پس از خروج، انجام عملیات فهرست و کار نیاز به ورود مجدد دارد).
- **محدودیت دسترسی:** هر کاربر فقط به فهرست‌ها و کارهای خودش دسترسی دارد؛ برای شناسه ناموجود یا متعلق به کاربر دیگر پیام دقیق **«مورد یافت نشد»** نمایش داده می‌شود و در صورت رد هر عملیات داده‌ها تغییر نمی‌کنند.
- **مدیریت فهرست‌ها:** ایجاد فهرست (۱ تا ۴۰ نویسه، یکتا برای هر کاربر)، مشاهده فهرست‌ها با تعداد کارهای انجام‌نشده (فهرست خالی با مقدار صفر) و حذف صرفاً فهرست کاملاً خالی (وجود حتی یک کار انجام‌شده مانع حذف می‌شود).
- **مدیریت کارها:** افزودن کار (عنوان ۱ تا ۸۰ نویسه، عنوان تکراری مجاز، اولویت کم/متوسط/زیاد، مهلت اختیاری میلادی از امروز به بعد)، مشاهده کارهای یک فهرست (نمایش **«بدون مهلت»** برای کار بی‌مهلت)، ویرایش اتمیک کارهای انجام‌نشده (با امکان حذف مهلت)، تغییر وضعیت (رد ثبت وضعیت فعلی)، حذف کار در هر دو وضعیت با گرفتن تأیید کاربر، و مشاهده کارهای عقب‌افتاده انجام‌نشده همراه با نام فهرست به ترتیب قدیمی‌ترین مهلت سپس شناسه صعودی.

## پیش‌نیازها

- Java JDK 21 به بالا
- Apache Maven 3.9 به بالا

## ساخت، تست و اجرا

```bash
# اجرای تست‌ها
mvn clean test

# ساخت فایل JAR
mvn clean package

# اجرا با پشتیبانی کامل از UTF-8 فارسی
java -Dfile.encoding=UTF-8 -jar target/todo-list-1.0.0.jar
```

در ویندوز (PowerShell)، اگر حروف فارسی به‌درستی نمایش داده نشد پیش از اجرا دستور `chcp 65001` را بزنید.

## ساختار پروژه

```text
.
├── pom.xml
├── .gitattributes
├── .gitignore
├── README.md
├── src/
│   ├── main/java/ir/aut/todo/
│   │   ├── bootstrap/        # Main و ApplicationBootstrap
│   │   ├── cli/              # ConsoleUi، ConsoleIo و هندلرهای منو
│   │   ├── service/          # واسط‌ها، پیاده‌سازی سرویس‌ها و مدیریت نشست
│   │   ├── security/         # PasswordEncoder و Pbkdf2PasswordEncoder
│   │   ├── repository/       # واسط‌های UserRepository، TaskListRepository و TaskRepository
│   │   │   └── memory/       # پیاده‌سازی‌های درون‌حافظه‌ای
│   │   └── domain/
│   │       ├── model/        # User، TaskList، Task، DueDate، Priority، TaskStatus و recordها
│   │       └── exception/    # استثناهای دامنه و DataAccessException
│   └── test/java/ir/aut/todo/
│       ├── BehaviorAcceptanceTest.java
│       ├── RepositoryContractTest.java
│       └── ServiceUnitTest.java
├── diagrams/
│   ├── domain-stories/       # داستان‌های دامنه (index.html، htmls/ و pngs/)
│   ├── domain/               # مدل دامنه (puml، svg، png)
│   └── uml/                  # نمودارهای کلاس، شیء، فعالیت، کامپوننت، استقرار و توالی
├── docs/                     # مستندات طراحی، معماری و مقایسه رفتار
└── report/
    ├── src/report.html
    └── midterm-report.pdf
```

## نمودارها و گزارش

- گزارش PDF: [report/midterm-report.pdf](report/midterm-report.pdf)
- داستان‌های دامنه (نسخه گام‌به‌گام مرورگر): [diagrams/domain-stories/index.html](diagrams/domain-stories/index.html) (فایل‌های HTML در `diagrams/domain-stories/htmls/` و تصاویر در `diagrams/domain-stories/pngs/`)
- مدل دامنه: [domain-model.puml](diagrams/domain/domain-model.puml) ([PNG](diagrams/domain/domain-model.png) | [SVG](diagrams/domain/domain-model.svg))
- نمودارهای UML:
  - [class-diagram.puml](diagrams/uml/class-diagram.puml) ([PNG](diagrams/uml/class-diagram.png) | [SVG](diagrams/uml/class-diagram.svg))
  - [object-diagram.puml](diagrams/uml/object-diagram.puml) ([PNG](diagrams/uml/object-diagram.png) | [SVG](diagrams/uml/object-diagram.svg))
  - [activity-diagram.puml](diagrams/uml/activity-diagram.puml) ([PNG](diagrams/uml/activity-diagram.png) | [SVG](diagrams/uml/activity-diagram.svg))
  - [component-diagram.puml](diagrams/uml/component-diagram.puml) ([PNG](diagrams/uml/component-diagram.png) | [SVG](diagrams/uml/component-diagram.svg))
  - [deployment-diagram.puml](diagrams/uml/deployment-diagram.puml) ([PNG](diagrams/uml/deployment-diagram.png) | [SVG](diagrams/uml/deployment-diagram.svg))
  - [sequence-diagram.puml](diagrams/uml/sequence-diagram.puml) ([PNG](diagrams/uml/sequence-diagram.png) | [SVG](diagrams/uml/sequence-diagram.svg))
