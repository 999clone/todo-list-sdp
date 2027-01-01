# مدل دامنه (Domain Model) — سامانه مدیریت کارهای روزانه (To Do List)

پروژه میان‌ترم عملی فردی درس **اصول طراحی نرم‌افزار**  
دانشکده ریاضی و علوم کامپیوتر — **دانشگاه صنعتی امیرکبیر (پلی‌تکنیک تهران)**  
استاد درس: دکتر هانیه فلاح | سرتدریسیار: امیر محمد ذاکر

---

## ۱. مقدمه و استخراج مفاهیم از داستان‌های دامنه

بر اساس ۲۷ داستان دامنه (Domain Stories) مستخرج از داستان‌های کاربری ۱ تا ۱۲، مفاهیم اصلی دامنه با روش استخراج اسم‌ها (Nouns) و رفتارها (Activities) از جزوه `Domain Model.pptx` شناسایی و به **موجودیت‌ها (Entities)**، **اشیای مقداری (Value Objects)**، **شمارنده‌ها (Enums)** و **استثناهای دامنه (Domain Exceptions)** تفکیک شده‌اند.

- گالری تعاملی داستان‌های دامنه (خروجی رسمی `egon.io` نسخه `3.2.1`): `docs/domain-stories/index.html`
- فایل‌های خروجی مستقیم از `https://egon.io/app/`: زیرپوشه‌های `htmls/` (اسلایدهای `reveal.js`)، `pngs/`، `svgs/` و فایل‌های قابل ویرایش `egns/*.egn`

---

## ۲. موجودیت‌ها (Entities)

اشیایی که دارای **هویت یکتا (Identity)** و **چرخه حیات مستقل** هستند؛ برابری آن‌ها بر اساس شناسه (`id`) سنجیده می‌شود:

| موجودیت | شناسه | فیلدها | امضای متدهای اصلی | قوانین و ناوردای دامنه |
|---|---|---|---|---|
| **User** | `id: long` | `id: long`<br>`username: Username`<br>`passwordHash: String`<br>`createdAt: LocalDateTime` | `getId(): long`<br>`getUsername(): Username`<br>`getPasswordHash(): String`<br>`getCreatedAt(): LocalDateTime`<br>`equals(Object): boolean`<br>`hashCode(): int` | نام کاربری یکتا (پس از `trim()`)؛ رمز عبور فقط به صورت هش نمک‌دار (`salt:hash`) نگهداری می‌شود و در `toString()` افشا نمی‌گردد. |
| **TodoList** | `id: long` | `id: long`<br>`ownerId: long`<br>`name: String`<br>`createdAt: LocalDateTime` | `getId(): long`<br>`getOwnerId(): long`<br>`getName(): String`<br>`getCreatedAt(): LocalDateTime`<br>`isOwnedBy(long userId): boolean`<br>`rename(String rawName): void`<br>`normalizeAndValidateName(String rawName): String` *(static)* | نام فهرست پس از `trim()` باید بین ۱ تا ۴۰ نویسه باشد. هر کاربر حداکثر یک فهرست با نام یکسان دارد. |
| **Task** | `id: long` | `id: long`<br>`listId: long`<br>`ownerId: long`<br>`title: String`<br>`priority: Priority`<br>`dueDate: LocalDate` *(nullable)*<br>`status: TaskStatus`<br>`createdAt: LocalDateTime` | `getId(): long`<br>`getListId(): long`<br>`getOwnerId(): long`<br>`getTitle(): String`<br>`getPriority(): Priority`<br>`getDueDate(): LocalDate`<br>`getStatus(): TaskStatus`<br>`getCreatedAt(): LocalDateTime`<br>`isOwnedBy(long userId): boolean`<br>`isEditable(): boolean`<br>`isOverdue(LocalDate today): boolean`<br>`updateDetails(String newRawTitle, Priority newPriority, DueDateUpdate dueDateUpdate, LocalDate today): void`<br>`changeStatus(TaskStatus targetStatus): void`<br>`restore(long id, long listId, long ownerId, String rawTitle, Priority priority, LocalDate dueDate, TaskStatus status, LocalDateTime createdAt): Task` *(static)*<br>`normalizeAndValidateTitle(String rawTitle): String` *(static)*<br>`validateDueDate(LocalDate dueDate, LocalDate today): void` *(static)*<br>`copy(): Task` | عنوان پس از `trim()` بین ۱ تا ۸۰ نویسه **Unicode** (`codePointCount`؛ تکرار مجاز). وضعیت اولیه `NOT_DONE`. ویرایش فقط در وضعیت `NOT_DONE` و به صورت اتمیک. تغییر وضعیت به همان وضعیت فعلی ممنوع. عقب‌افتادگی: `NOT_DONE && dueDate != null && dueDate.isBefore(today)`. |

---

## ۳. اشیای مقداری (Value Objects)

اشیای **تغییرناپذیر (Immutable)** بدون هویت مستقل که برابری آن‌ها بر مبنای **مقدار فیلدها** تعریف می‌شود:

| شیء مقداری | فیلدها | امضای متدها | دلیل انتخاب به عنوان Value Object |
|---|---|---|---|
| **Username** | `value: String` | `getValue(): String`<br>`matches(String raw): boolean`<br>`equals(Object): boolean`<br>`hashCode(): int`<br>`toString(): String` | متمرکزسازی قانون `trim()` و غیرخالی بودن نام کاربری در یک نوع تغییرناپذیر؛ جلوگیری از تکرار منطق اعتبارسنجی. |
| **DueDateUpdate** | `kind: Kind` (`KEEP`, `CLEAR`, `SET`)<br>`date: LocalDate` *(nullable)* | `keep(): DueDateUpdate` *(static)*<br>`clear(): DueDateUpdate` *(static)*<br>`set(LocalDate date): DueDateUpdate` *(static)*<br>`getKind(): Kind`<br>`getDate(): LocalDate` | رفع کامل ابهام در داستان کاربری ۹ بین سه حالت «تغییر ندادن مهلت»، «حذف مهلت» و «ثبت مهلت جدید». |
| **TodoListSummary** | `listId: long`<br>`name: String`<br>`pendingTaskCount: int` | `getListId(): long`<br>`getName(): String`<br>`getPendingTaskCount(): int` | نمایش خروجی داستان کاربری ۵ (شامل فهرست خالی با شمارنده `0`) بدون افزودن فیلد محاسباتی مستعد ناهماهنگی به `TodoList`. |
| **OverdueTaskItem** | `taskId: long`<br>`listId: long`<br>`listName: String`<br>`title: String`<br>`priority: Priority`<br>`dueDate: LocalDate`<br>`status: TaskStatus` | گترهای تغییرناپذیر تمام فیلدها + `equals/hashCode` | نمایش تصویر یکجا و تغییرناپذیر از کار عقب‌افتاده همراه با نام فهرست مربوطه در داستان کاربری ۱۲. |

---

## ۴. مقادیر شمارشی (Enums)

- **`Priority`**: `LOW("کم")`, `MEDIUM("متوسط")`, `HIGH("زیاد")` — دارای متد `getLabel(): String`
- **`TaskStatus`**: `NOT_DONE("انجام‌نشده")`, `DONE("انجام‌شده")` — دارای متد `getLabel(): String`

---

## ۵. استثناهای دامنه (Domain Exceptions)

- `DomainException` *(پایه)*
  - `ValidationException`: ورودی نامعتبر (طول نام/عنوان، رمز کوتاه‌تر از ۸ نویسه، تاریخ نامعتبر یا گذشته، اولویت نامعتبر)
  - `BusinessRuleException`: نقض قاعده کسب‌وکار (نام کاربری تکراری، نام فهرست تکراری برای یک کاربر، حذف فهرست غیرخالی، ویرایش کار انجام‌شده، ثبت وضعیت فعلی)
  - `ResourceNotFoundException`: پیام پیش‌فرض و دقیق **`«مورد یافت نشد»`** (برای شناسه ناموجود یا متعلق به کاربر دیگر)
  - `AuthenticationException`: خطای ورود یا تلاش مهمان برای دسترسی به عملیات داستان‌های ۴ تا ۱۲

---

## ۶. روابط و تعدد (Relationships & Multiplicity)

| کلاس مبدأ | کلاس مقصد | نوع رابطه | تعدد (Multiplicity) | توضیح |
|---|---|---|---|---|
| `User` | `Username` | Composition | `1` به `1` | هر کاربر دقیقاً یک نام کاربری معتبر دارد. |
| `User` | `TodoList` | Association / Ownership | `1` به `0..*` | هر کاربر صفر یا چند فهرست دارد؛ هر فهرست متعلق به دقیقاً یک کاربر است (`ownerId`). |
| `TodoList` | `Task` | Aggregation / Ownership | `1` به `0..*` | هر فهرست صفر یا چند کار دارد؛ هر کار به دقیقاً یک فهرست تعلق دارد (`listId`). *(حذف فهرست فقط در حالت خالی بودن مجاز است.)* |
| `Task` | `Priority` | Association | `*` به `1` | هر کار دقیقاً یک اولویت (`LOW` / `MEDIUM` / `HIGH`) دارد. |
| `Task` | `TaskStatus` | Association | `*` به `1` | هر کار دقیقاً یک وضعیت (`NOT_DONE` / `DONE`) دارد. |
| `Task` | `LocalDate` (`dueDate`) | Association (Optional) | `*` به `0..1` | مهلت کار اختیاری است. |
| `TodoListSummary` | `TodoList` | Dependency (Projection) | `1` از `1` | خلاصه نمایشی برای داستان کاربری ۵. |
| `OverdueTaskItem` | `Task`, `TodoList` | Dependency (Projection) | `1` از `1` و `1` | خلاصه نمایشی برای داستان کاربری ۱۲. |

---

## ۷. نگاشت داستان‌های کاربری ۱ تا ۱۲ به داستان‌های دامنه

| داستان کاربری | مسیر اصلی | مسیرهای جایگزین |
|---|---|---|
| **US 1 — ثبت‌نام** | `DS-01a` | `DS-01b` (ورودی خالی / نام تکراری پس از trim / رمز < ۸) |
| **US 2 — ورود** | `DS-02a` | `DS-02b` (اطلاعات نادرست، مهمان ماندن) |
| **US 3 — خروج** | `DS-03` | `DS-04c` (عدم دسترسی پس از خروج) |
| **US 4 — ایجاد فهرست** | `DS-04a` | `DS-04b` (طول خارج از ۱–۴۰ یا نام تکراری)، `DS-04c` (مهمان) |
| **US 5 — مشاهده فهرست‌ها** | `DS-05a` | `DS-05b` (نبود فهرست)، `DS-04c` |
| **US 6 — حذف فهرست** | `DS-06a` | `DS-06b` (غیرخالی حتی با کار انجام‌شده)، `DS-06c` / `DS-ERR` (مورد یافت نشد)، `DS-04c` |
| **US 7 — افزودن کار** | `DS-07a` | `DS-07b` (عنوان/اولویت/مهلت نامعتبر)، `DS-ERR` (فهرست ناموجود/دیگری)، `DS-04c` |
| **US 8 — مشاهده کارهای فهرست** | `DS-08a` | `DS-08b` (فهرست خالی)، `DS-ERR`، `DS-04c` |
| **US 9 — ویرایش کار** | `DS-09a` | `DS-09b` (کار انجام‌شده)، `DS-09c` (نامعتبر و اتمیک)، `DS-ERR`، `DS-04c` |
| **US 10 — تغییر وضعیت کار** | `DS-10a` | `DS-10b` (ثبت وضعیت فعلی)، `DS-ERR`، `DS-04c` |
| **US 11 — حذف کار** | `DS-11a` | `DS-11b` (انصراف کاربر)، `DS-ERR`، `DS-04c` |
| **US 12 — کارهای عقب‌افتاده** | `DS-12a` | `DS-12b` (نبود کار عقب‌افتاده)، `DS-04c` |
