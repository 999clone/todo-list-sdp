# سامانه مدیریت کارهای روزانه (To Do List) — میان‌ترم عملی فردی

پروژه میان‌ترم عملی فردی درس **اصول طراحی نرم‌افزار**  
دانشکده ریاضی و علوم کامپیوتر — **دانشگاه صنعتی امیرکبیر (پلی‌تکنیک تهران)**  
**استاد درس:** دکتر هانیه فلاح | **سرتدریسیار:** امیر محمد ذاکر

---

## 👤 مشخصات دانشجو
- **نام و نام خانوادگی:** شروین رجبی (`999clone`)
- **شماره دانشجویی:** `40312024`
- **مخزن GitHub:** `https://github.com/999clone/todo-list-sdp` *(لینک نهایی پس از ایجاد مخزن جایگزین شود)*

---

## 📖 معرفی پروژه
این پروژه پیاده‌سازی شیءگرا و لایه‌ای سامانه **مدیریت کارهای روزانه (To Do List)** به زبان **جاوا (Java 17)** با رابط خط فرمان (CLI) و ذخیره‌سازی درون‌حافظه‌ای است که تمامی **۱۲ داستان کاربری**، شرایط پذیرش و محدودیت مشترک دسترسی و اتمیک بودن تغییرات را پوشش می‌دهد.

تمامی مراحل آزمون فردی در این مخزن تکمیل شده‌اند:
1. **طراحی دامنه:** ۲۷ داستان دامنه (مسیرهای اصلی + جایگزین) خروجی‌گرفته‌شده **مستقیماً از `https://egon.io/app/` (نسخه `3.2.1`)** در فرمت‌های HTML (`reveal.js`)، PNG، SVG و فایل قابل ویرایش `.egn` + مدل دامنه کامل.
2. **پیاده‌سازی اولیه (v1):** نسخه پایه با جداسازی `model`، `service`، `cli` و `Main`.
3. **بازطراحی و معماری (v2):** معماری لایه‌ای (Layered Architecture) با رعایت اصول پنج‌گانه **SOLID**، قرارداد مستند واسط‌های مخزن، تمایز نتیجه خالی از `DataAccessException`، تزریق وابستگی از طریق سازنده و مقایسه رفتار پیش و پس از بازطراحی.
4. **نمودارهای UML:** نمودارهای Class، Object، Activity، Component، Deployment و ۲ نمودار Sequence امتیازی مطابق کد نهایی در فرمت‌های `.puml`، `.mmd`، `.svg` و `.png`.
5. **مدیریت نسخه Git:** شاخه `develop` از `main`، شاخه جداگانه برای هر مرحله، ادغام با Pull Request و پیام‌های استاندارد `<type>: <short summary>`.
6. **مستندات و گزارش PDF:** فایل `docs/Midterm-Report.pdf` و این `README.md`.

---

## 🏗️ ساختار نهایی پروژه

```text
todo-list-project/
├── .gitignore
├── pom.xml
├── README.md
├── docs/
│   ├── DOMAIN_MODEL.md                    # مستند کامل مدل دامنه و نگاشت داستان‌ها
│   ├── Midterm-Report.html                # سورس HTML گزارش نهایی
│   ├── Midterm-Report.pdf                 # گزارش نهایی PDF آماده تحویل
│   ├── domain-stories/
│   │   ├── index.html                     # گالری و نمایش ۲۷ داستان دامنه (خروجی رسمی egon.io)
│   │   ├── htmls/                         # ۲۷ فایل HTML اسلایدی (reveal.js) از egon.io
│   │   ├── pngs/                          # ۲۷ فایل PNG رسمی از egon.io
│   │   ├── svgs/                          # ۲۷ فایل SVG رسمی از egon.io
│   │   └── egns/                          # ۲۷ فایل .egn بومی قابل بازکردن و ویرایش در egon.io
│   └── diagrams/
│       ├── diagrams-viewer.html           # نمایشگر تعاملی نمودارهای UML با Zoom/Download
│       ├── domain-model.{puml,mmd,svg,png}
│       ├── class-diagram.{puml,mmd,svg,png}
│       ├── object-diagram.{puml,mmd,svg,png}
│       ├── activity-diagram.{puml,mmd,svg,png}
│       ├── component-diagram.{puml,mmd,svg,png}
│       ├── deployment-diagram.{puml,mmd,svg,png}
│       ├── sequence-edit-task.{puml,mmd,svg,png}
│       └── sequence-toggle-status.{puml,mmd,svg,png}
└── src/
    ├── main/java/org/example/
    │   ├── Main.java                      # Composition Root (تزریق وابستگی - DIP)
    │   ├── cli/                           # لایه ارائه (Presentation Layer)
    │   │   ├── ConsoleApp.java            # هماهنگ‌کننده منوها + تفکیک DataAccessException
    │   │   ├── MenuHandler.java           # رابط منوها (OCP, LSP, ISP)
    │   │   ├── GuestMenuHandler.java      # US 1, US 2 (SRP)
    │   │   ├── AuthenticatedMenuHandler.java # US 3–12 مسیریابی (SRP)
    │   │   ├── ListMenuHandler.java       # US 4, US 5, US 6 (SRP)
    │   │   ├── TaskMenuHandler.java       # US 7–12 (SRP)
    │   │   ├── SessionContext.java        # نگهداری نشست و گارد احراز هویت (US 3)
    │   │   ├── ConsoleView.java           # قالب‌بندی خروجی فارسی (شامل «بدون مهلت»)
    │   │   └── InputHelper.java           # خواندن و تجزیه نحوی ورودی (تاریخ میلادی دقیق)
    │   ├── service/                       # لایه کاربردی (Application Layer)
    │   │   ├── AuthService.java           # US 1, US 2
    │   │   ├── TodoListService.java       # US 4, US 5, US 6
    │   │   ├── TaskService.java           # US 7–12
    │   │   ├── security/
    │   │   │   ├── PasswordHasher.java    # واسط هش رمز عبور (SRP, OCP, DIP)
    │   │   │   └── SaltedSha256PasswordHasher.java
    │   │   └── sorting/
    │   │       ├── TaskSortStrategy.java  # واسط مرتب‌سازی عقب‌افتاده‌ها (OCP, LSP)
    │   │       └── OverdueDueDateThenIdSortStrategy.java
    │   ├── repository/                    # قراردادهای دسترسی به داده (DIP, ISP)
    │   │   ├── DataAccessException.java   # تمایز خطای مخزن از نتیجه خالی
    │   │   ├── UserRepository.java        # Javadoc contract
    │   │   ├── TodoListRepository.java    # Javadoc contract
    │   │   ├── TaskRepository.java        # Javadoc contract
    │   │   └── inmemory/
    │   │       ├── InMemoryUserRepository.java
    │   │       ├── InMemoryTodoListRepository.java
    │   │       └── InMemoryTaskRepository.java
    │   └── model/                         # لایه دامنه خالص (مستقل از سایر لایه‌ها)
    │       ├── entity/                    # User, TodoList, Task
    │       ├── value/                     # Username, DueDateUpdate, TodoListSummary, OverdueTaskItem
    │       ├── enums/                     # Priority, TaskStatus
    │       └── exception/                 # DomainException و زیرکلاس‌ها
    └── test/java/org/example/
        ├── AuthServiceTest.java
        ├── TodoListServiceTest.java
        ├── TaskServiceTest.java
        ├── RepositoryContractTest.java    # تست قراردادی انتزاعی (LSP)
        ├── InMemoryRepositoryContractTest.java
        ├── SolidArchitectureTest.java     # بررسی DIP, OCP, DataAccessException و مرز لایه‌ها
        └── CliEndToEndFlowTest.java       # تست سرتاسری تعاملی از مسیر ConsoleApp
```

---

## 🧩 مسئولیت لایه‌ها به ازای هر داستان کاربری

| داستان کاربری | لایه CLI (`cli`) | لایه Service (`service`) | لایه Repository (`repository`) |
|---|---|---|---|
| **US 1 — ثبت‌نام** | `GuestMenuHandler` ورودی می‌گیرد و خطاها را نمایش می‌دهد. | `AuthService.register`: اعتبارسنجی رمز ≥ ۸، یکتایی نام کاربری پس از `trim()`، هش‌کردن با `PasswordHasher`. | `UserRepository`: `existsByUsername`, `nextId`, `save`. |
| **US 2 — ورود** | `GuestMenuHandler` ورودی می‌گیرد و فقط در موفقیت `SessionContext.login` می‌کند. | `AuthService.login`: جست‌وجو و تطبیق هش رمز با پیام یکپارچه در خطا. | `UserRepository`: `findByUsername` (`Optional.empty` در نبود کاربر). |
| **US 3 — خروج** | `AuthenticatedMenuHandler` فراخوانی `SessionContext.logout`؛ `requireAuthenticatedUserId` جلوی US 4–12 را می‌گیرد. | `AuthService` بی‌حالت (Stateless) می‌ماند. | نیازی ندارد. |
| **US 4 — ایجاد فهرست** | `ListMenuHandler.createList` نام را می‌خواند. | `TodoListService.createList`: اعتبارسنجی طول ۱–۴۰ و یکتایی نام برای همان کاربر. | `TodoListRepository`: `existsByOwnerIdAndCanonicalName`, `nextId`, `save`. |
| **US 5 — مشاهده فهرست‌ها** | `ListMenuHandler` + `ConsoleView.showListSummaries` (نمایش پیام خالی یا صفر). | `TodoListService.getUserLists`: ترکیب فهرست‌ها و شمارش پویای `NOT_DONE`. | `TodoListRepository.findAllByOwnerId` و `TaskRepository.countByListIdAndStatus`. |
| **US 6 — حذف فهرست** | `ListMenuHandler.deleteList` شناسه عددی را می‌خواند. | `TodoListService.deleteList`: بررسی مالکیت (`«مورد یافت نشد»`) و خالی بودن کامل (حتی کار `DONE`). | `TodoListRepository`: `findById`, `deleteById` و `TaskRepository.countByListId`. |
| **US 7 — افزودن کار** | `TaskMenuHandler.addTask` و `InputHelper` (تاریخ میلادی دقیق `YYYY-MM-DD` و اولویت). | `TaskService.addTask`: بررسی مالکیت فهرست، ساخت `Task` با `Clock` تزریق‌شده و وضعیت اولیه `NOT_DONE`. | `TodoListRepository.findById` و `TaskRepository`: `nextId`, `save`. |
| **US 8 — مشاهده کارهای فهرست** | `TaskMenuHandler` + `ConsoleView.showTasks` (نمایش «بدون مهلت» و پیام خالی). | `TaskService.getTasksInList`: بررسی مالکیت فهرست و بازیابی کارها. | `TodoListRepository.findById` و `TaskRepository.findByListIdAndOwnerId`. |
| **US 9 — ویرایش کار** | `TaskMenuHandler.editTask` نمایش خلاصه فعلی و ساخت `DueDateUpdate` (`KEEP`/`CLEAR`/`SET`). | `TaskService.editTask` + `Task.updateDetails`: کنترل مالکیت، فقط `NOT_DONE` و اعتبارسنجی اتمیک. | `TaskRepository`: `findById`, `save`. |
| **US 10 — تغییر وضعیت کار** | `TaskMenuHandler.changeStatus` تجزیه وضعیت جدید. | `TaskService.changeTaskStatus` + `Task.changeStatus`: رد ثبت وضعیت فعلی. | `TaskRepository`: `findById`, `save`. |
| **US 11 — حذف کار** | `TaskMenuHandler.deleteTask`: ابتدا کنترل مالکیت، سپس دریافت تأیید کاربر (بله/خیر). | `TaskService.deleteTask`: حذف فقط اگر `confirmed == true`. | `TaskRepository`: `findById`, `deleteById`. |
| **US 12 — کارهای عقب‌افتاده** | `TaskMenuHandler` + `ConsoleView.showOverdueTasks` (نمایش نام فهرست یا پیام خالی). | `TaskService.getOverdueTasks`: فیلتر `NOT_DONE && dueDate < today` با `Clock` و مرتب‌سازی با `TaskSortStrategy`. | `TodoListRepository.findAllByOwnerId` و `TaskRepository.findAllByOwnerId`. |

---

## 🚀 راهنمای اجرا و تست

### پیش‌نیازها
- **Java JDK 17+** (آزمایش‌شده روی JDK 23)
- **Apache Maven 3.8+**

### ۱. اجرای تست‌های واحد، قراردادی، معماری و E2E
```bash
mvn test
```
*(۱۷ تست جامع شامل پوشش کامل داستان‌های ۱ تا ۱۲، قرارداد مخزن‌ها و LSP، تمایز `DataAccessException` و مرزهای معماری لایه‌ای)*

### ۲. ساخت و اجرای برنامه خط فرمان (CLI)
```bash
mvn package
java -Dfile.encoding=UTF-8 -jar target/todo-list-sdp-1.0.0.jar
```
یا با پلاگین exec:
```bash
mvn compile exec:java
```

### ۳. مشاهده داستان‌های دامنه، نمودارهای UML و گزارش
- گالری داستان‌های دامنه (خروجی رسمی `egon.io`): `docs/domain-stories/index.html`
- ویرایش فایل‌های `.egn`: هر فایل داخل `docs/domain-stories/egns/` را می‌توانید مستقیماً در `https://egon.io/app/` وارد (Import) و ویرایش کنید.
- نمایشگر تعاملی نمودارهای UML: `docs/diagrams/diagrams-viewer.html`
- گزارش نهایی PDF: `docs/Midterm-Report.pdf`

---

## 🌿 استراتژی Git و شاخه‌ها
- `main`: نسخه نهایی و پایدار (ادغام‌شده از `develop` با Pull Request)
- `develop`: شاخه یکپارچه‌سازی مراحل پروژه (ساخته‌شده از `main`)
- شاخه‌های هر مرحله (ادغام‌شده با Pull Request در `develop`):
  - `docs/domain-design`
  - `feat/initial-implementation`
  - `refactor/layered-solid-architecture`
  - `docs/uml-diagrams`
  - `docs/final-report-and-readme`
- قالب پیام کامیت: `<type>: <short summary>` (انگلیسی، فعل امری، حداکثر ۷۲ نویسه) با انواع `init | feat | fix | style | refactor | docs | test | chore`.
