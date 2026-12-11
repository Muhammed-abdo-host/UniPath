# UniPath

**UniPath** تطبيق Android عربي يجمع الخدمات الجامعية الأساسية للطالب في مكان واحد. يوفّر التطبيق متابعة اليوم الدراسي والمواد والدرجات والواجبات والإعلانات والفعاليات والمكتبة والمفقودات، ويتصل بخادم Laravel API لإدارة الحسابات والبيانات والطلبات.

> واجهات المشروع تدعم العربية واتجاه الكتابة من اليمين إلى اليسار. يتكوّن المشروع من تطبيق Android أصلي، وواجهة API، ولوحة إدارة للجامعة.

## المحتويات

- [نظرة عامة](#نظرة-عامة)
- [واجهات التطبيق](#واجهات-التطبيق)
- [المزايا](#المزايا)
- [الأركيتكتشر](#الأركيتكتشر)
- [التقنيات](#التقنيات)
- [واجهات API](#واجهات-api)
- [تشغيل المشروع محليًا](#تشغيل-المشروع-محليًا)
- [تشغيل تطبيق Android](#تشغيل-تطبيق-android)
- [حسابات التجربة](#حسابات-التجربة)
- [هيكل المستودع](#هيكل-المستودع)
- [ملاحظات المشروع](#ملاحظات-المشروع)

## نظرة عامة

يتنقّل الطالب بين خمسة أقسام رئيسية: الرئيسية، الجدول، المكتبة، الفعاليات، وحسابي. وتوفّر الرئيسية اختصارات للدرجات والواجبات والإعلانات والمفقودات، بالإضافة إلى ملخص اليوم والمحاضرة القادمة وآخر إعلان. تبدأ تجربة الاستخدام بشاشات تعريفية، ثم تسجيل الدخول أو إنشاء حساب، وتبقى الجلسة محفوظة بعد تسجيل الدخول.

يدعم الخادم أدوار الطالب ومدير النظام. يستطيع المدير إدارة المحتوى الجامعي من لوحة Filament، بينما تستخدم واجهة الطالب API محمية برمز Sanctum للوصول إلى الخدمات والبيانات الخاصة بالحساب.

## واجهات التطبيق

الصور التالية مقتطفات من **مرجع تصميم واجهات UniPath** الموجود في [`docs/unipath_page-01.pdf`](docs/unipath_page-01.pdf). تعرض التصميمات المستهدفة للواجهات، وليست لقطات تشغيل حديثة من المحاكي.

<table>
  <tr>
    <td align="center"><a href="docs/screenshots/05-onboarding.png"><img src="docs/screenshots/05-onboarding.png" width="170" alt="شاشة التعريف"></a><br>التعريف</td>
    <td align="center"><a href="docs/screenshots/13-login.png"><img src="docs/screenshots/13-login.png" width="170" alt="تسجيل الدخول"></a><br>تسجيل الدخول</td>
    <td align="center"><a href="docs/screenshots/02-register.png"><img src="docs/screenshots/02-register.png" width="170" alt="إنشاء حساب"></a><br>إنشاء حساب</td>
  </tr>
  <tr>
    <td align="center"><a href="docs/screenshots/08-dashboard.png"><img src="docs/screenshots/08-dashboard.png" width="170" alt="الرئيسية"></a><br>الرئيسية</td>
    <td align="center"><a href="docs/screenshots/06-schedule.png"><img src="docs/screenshots/06-schedule.png" width="170" alt="الجدول الدراسي"></a><br>الجدول</td>
    <td align="center"><a href="docs/screenshots/07-grades.png"><img src="docs/screenshots/07-grades.png" width="170" alt="الدرجات"></a><br>الدرجات</td>
  </tr>
</table>

<details>
<summary>عرض بقية الشاشات والتفاصيل</summary>

### الدراسة والخدمات الجامعية

<table>
  <tr>
    <td align="center"><a href="docs/screenshots/12-assignments.png"><img src="docs/screenshots/12-assignments.png" width="150" alt="الواجبات"></a><br>الواجبات</td>
    <td align="center"><a href="docs/screenshots/04-announcements.png"><img src="docs/screenshots/04-announcements.png" width="150" alt="الإعلانات"></a><br>الإعلانات</td>
    <td align="center"><a href="docs/screenshots/09-events.png"><img src="docs/screenshots/09-events.png" width="150" alt="الفعاليات"></a><br>الفعاليات</td>
    <td align="center"><a href="docs/screenshots/10-lost-found.png"><img src="docs/screenshots/10-lost-found.png" width="150" alt="المفقودات"></a><br>المفقودات</td>
  </tr>
  <tr>
    <td align="center"><a href="docs/screenshots/11-library.png"><img src="docs/screenshots/11-library.png" width="150" alt="المكتبة"></a><br>المكتبة</td>
    <td align="center"><a href="docs/screenshots/16-grade-detail.png"><img src="docs/screenshots/16-grade-detail.png" width="150" alt="تفاصيل الدرجات"></a><br>تفاصيل الدرجات</td>
    <td align="center"><a href="docs/screenshots/18-book-detail.png"><img src="docs/screenshots/18-book-detail.png" width="150" alt="تفاصيل الكتاب"></a><br>تفاصيل الكتاب</td>
    <td align="center"><a href="docs/screenshots/17-event-detail.png"><img src="docs/screenshots/17-event-detail.png" width="150" alt="تفاصيل الفعالية"></a><br>تفاصيل الفعالية</td>
  </tr>
  <tr>
    <td align="center"><a href="docs/screenshots/19-lecture-detail.png"><img src="docs/screenshots/19-lecture-detail.png" width="150" alt="تفاصيل المحاضرة"></a><br>تفاصيل المحاضرة</td>
    <td align="center"><a href="docs/screenshots/20-assignment-detail.png"><img src="docs/screenshots/20-assignment-detail.png" width="150" alt="تفاصيل الواجب"></a><br>تفاصيل الواجب</td>
    <td align="center"><a href="docs/screenshots/14-lost-found-report.png"><img src="docs/screenshots/14-lost-found-report.png" width="150" alt="إضافة بلاغ مفقودات"></a><br>إضافة بلاغ</td>
    <td align="center"><a href="docs/screenshots/23-lost-found-claim.png"><img src="docs/screenshots/23-lost-found-claim.png" width="150" alt="طلب استلام غرض"></a><br>طلب استلام غرض</td>
  </tr>
</table>

### الحساب والإشعارات وحالات الشاشة

<table>
  <tr>
    <td align="center"><a href="docs/screenshots/01-splash.png"><img src="docs/screenshots/01-splash.png" width="150" alt="شاشة البداية"></a><br>شاشة البداية</td>
    <td align="center"><a href="docs/screenshots/03-notifications.png"><img src="docs/screenshots/03-notifications.png" width="150" alt="الإشعارات"></a><br>الإشعارات</td>
    <td align="center"><a href="docs/screenshots/15-edit-profile.png"><img src="docs/screenshots/15-edit-profile.png" width="150" alt="تعديل الحساب"></a><br>تعديل الحساب</td>
    <td align="center"><a href="docs/screenshots/21-profile.png"><img src="docs/screenshots/21-profile.png" width="150" alt="حساب الطالب"></a><br>حساب الطالب</td>
  </tr>
  <tr>
    <td align="center"><a href="docs/screenshots/22-screen-states.png"><img src="docs/screenshots/22-screen-states.png" width="150" alt="حالات الشاشة"></a><br>حالات الشاشة</td>
    <td align="center"><a href="docs/screenshots/24-forgot-password.png"><img src="docs/screenshots/24-forgot-password.png" width="150" alt="استعادة كلمة المرور"></a><br>استعادة كلمة المرور</td>
    <td align="center">&nbsp;</td>
    <td align="center">&nbsp;</td>
  </tr>
</table>

</details>

## المزايا

### الحساب والأمان

- شاشات تعريفية عند أول تشغيل.
- تسجيل الدخول، إنشاء حساب طالب، واستعادة كلمة المرور برمز تحقق.
- تعديل الاسم والصورة وكلمة المرور، وتسجيل الخروج.
- حفظ رمز الجلسة في Android DataStore وإرساله مع الطلبات المحمية.

### الدراسة

- لوحة رئيسية تعرض إحصاءات اليوم، المحاضرة القادمة، وآخر إعلان.
- جدول المحاضرات وتفاصيل كل محاضرة.
- درجات الطالب وتفاصيل الدرجات لكل مادة.
- قائمة الواجبات، تفاصيلها، وإرسال أو تحديث ملف التسليم.

### خدمات الجامعة

- البحث في إعلانات الجامعة وتصنيفها وفتح تفاصيل الإعلان.
- عرض الإشعارات وتحديد إشعار كمقروء أو تحديدها كلها كمقروءة.
- البحث عن الكتب وتصفية المكتبة وحجز كتاب ومتابعة الحجوزات.
- عرض الفعاليات والتسجيل فيها أو إلغاء التسجيل.
- نشر بلاغات المفقودات والمعثورات ومتابعة البلاغات وطلبات الاستلام.

## الأركيتكتشر

### تدفق التطبيق والبيانات

```mermaid
flowchart LR
  Student[الطالب] --> UI

  subgraph Android[تطبيق Android]
    UI[Jetpack Compose UI و RTL]
    Navigation[Navigation Compose]
    VM[ViewModels و Kotlin Coroutines]
    Repository[ApiRepository و ApiClient]
    Retrofit[Retrofit و OkHttp و Gson]
    Session[(DataStore: رمز الجلسة)]
    Cache[(Room: تخزين مؤقت)]
    UI --> Navigation --> VM --> Repository --> Retrofit
    Session -. إضافة Bearer token .-> Retrofit
    Repository --> Cache
  end

  Retrofit -->|JSON REST API| Routes
  subgraph Laravel[خادم Laravel]
    Routes[مسارات api/v1]
    PublicAuth[تسجيل الدخول والتسجيل والاستعادة]
    Sanctum[Sanctum للمسارات المحمية]
    Controllers[Controllers وعمليات التحقق]
    Models[Eloquent Models]
    Routes -->|مسارات الحساب العامة| PublicAuth
    Routes -->|المسارات المحمية| Sanctum --> Controllers --> Models
  end
  Models --> DB[(MySQL)]
  Admin[لوحة Filament للمدير] --> Models
```

### شرح الطبقات

1. **Compose UI:** شاشات عربية ومكوّنات مشتركة مع دعم RTL وحالات التحميل والخطأ والفراغ.
2. **Navigation:** يتولى التنقل بين التبويبات الرئيسية، الشاشات الأكاديمية، الخدمات، والتفاصيل.
3. **ViewModels:** تحمل البيانات داخل `viewModelScope` وتعرض الحالة للواجهة باستخدام `StateFlow`.
4. **Repository وAPI Client:** يجمعان طلبات الشبكة ورفع الملفات، ويضيف `OkHttp` رمز الجلسة إلى الطلبات.
5. **التخزين المحلي:** يحفظ DataStore جلسة المستخدم، وتخزن Room استجابات GET لدعم عرض آخر بيانات محفوظة عند انقطاع الشبكة.
6. **Laravel:** يعرّف المسارات والمتحكمات والتحقق والصلاحيات، ويستخدم Eloquent للتعامل مع قاعدة البيانات.
7. **Filament:** لوحة إدارة للمديرين لإدارة المحتوى والبيانات الجامعية.

### مخطط قاعدة البيانات

يوضح الـERD علاقات حسابات الطلاب بالمقررات والتسجيلات والمحاضرات والدرجات والواجبات، إضافة إلى الإعلانات والإشعارات والكتب والحجوزات والفعاليات والبلاغات والمطالبات.

![مخطط قاعدة بيانات UniPath](docs/architecture/database-erd.png)

## التقنيات

| الجزء | التقنيات |
| --- | --- |
| تطبيق Android | Kotlin، Jetpack Compose، Material 3 |
| التنقل والحالة | Navigation Compose، ViewModel، StateFlow، Kotlin Coroutines |
| الاتصال والتخزين | Retrofit، OkHttp، Gson، Room، DataStore |
| الخادم | PHP 8.3+، Laravel 13، Laravel Sanctum، Filament 5 |
| قاعدة البيانات | MySQL |
| التصميم | واجهات عربية RTL، ألوان ومكوّنات موحّدة |

## واجهات API

جميع المسارات تبدأ بـ `/api/v1`. تتطلب مسارات بيانات الطالب رمز Sanctum بصيغة `Authorization: Bearer <token>`.

| المجال | المسارات الرئيسية |
| --- | --- |
| الحساب | `POST /register`, `POST /login`, `POST /forgot-password`, `POST /reset-password`, `GET/PUT /me`, `PATCH /me/password`, `POST /logout` |
| الرئيسية والمواد | `GET /home`, `GET /courses`, `GET /schedule`, `GET /lectures/{id}`, `GET /grades`, `GET /courses/{id}/grades` |
| الواجبات | `GET /assignments`, `GET /assignments/{id}`, `POST /assignments/{id}/submission` |
| الإعلانات والإشعارات | `GET /announcements`, `GET /announcements/{id}`, `GET /notifications`, `POST /notifications/read-all`, `POST /notifications/{id}/read` |
| المكتبة | `GET /books`, `GET /books/{id}`, `GET /me/reservations`, `POST /books/{id}/reserve` |
| الفعاليات | `GET /events`, `GET /events/{id}`, `POST/DELETE /events/{id}/register` |
| المفقودات والمعثورات | `GET/POST /lost-found`, `GET /me/reports`, `GET/POST /lost-found/{id}/claims` |

## تشغيل المشروع محليًا

### المتطلبات

- PHP 8.3 أو أحدث وComposer.
- MySQL.
- Android Studio، JDK 17، وAndroid SDK 37.

### إعداد خادم Laravel

```bash
cd backend
composer install
cp .env.example .env
```

عدّل بيانات MySQL في `backend/.env`، وأنشئ قاعدة بيانات باسم `unipath` أو استخدم الاسم الذي ضبطته. ثم شغّل:

```bash
php artisan key:generate
php artisan migrate --seed
php artisan storage:link
php artisan serve --host=0.0.0.0 --port=8012
```

يستخدم إعداد المشروع الحالي المنفذ `8012`. إذا شغّلت Laravel على منفذ آخر، غيّر عنوان API للتطبيق كما هو موضح أدناه.

### لوحة الإدارة

بعد تشغيل الخادم افتح [`http://localhost:8012/admin`](http://localhost:8012/admin). تسمح اللوحة لحسابات المديرين بإدارة الطلاب والمقررات والمحاضرات والدرجات والواجبات والإعلانات والكتب والفعاليات وبلاغات المفقودات وطلبات الاستلام.

## تشغيل تطبيق Android

1. افتح مجلد المشروع الرئيسي في Android Studio.
2. استخدم JDK 17 وانتظر اكتمال Gradle Sync.
3. شغّل خادم Laravel على المنفذ `8012`.
4. اختر محاكيًا يعمل بنظام Android، ثم اضغط **Run** لتثبيت التطبيق.

الإعداد الموجود في `gradle.properties` يوجه المحاكي إلى:

```properties
UNIPATH_API_BASE_URL=http://10.0.2.2:8012/api/v1/
```

`10.0.2.2` هو عنوان الكمبيوتر من داخل محاكي Android. إذا كان Laravel يعمل على المنفذ `8000`، استخدم `http://10.0.2.2:8000/api/v1/`.

### التشغيل على هاتف Android حقيقي

الهاتف لا يستخدم `10.0.2.2`. وصّله والكمبيوتر على شبكة Wi-Fi نفسها، ثم استخدم عنوان IP المحلي للكمبيوتر، مثل `192.168.1.10`:

```bash
./gradlew :app:assembleDebug -PUNIPATH_API_BASE_URL=http://192.168.1.10:8012/api/v1/
```

شغّل Laravel ليستقبل الاتصالات باستخدام `--host=0.0.0.0`، وتأكد أن جدار الحماية يسمح بالمنفذ. بعد البناء، ثبّت `app/build/outputs/apk/debug/app-debug.apk` على الهاتف. اتصال HTTP مفعّل في نسخة debug فقط؛ استخدم HTTPS للإصدارات المنشورة.

### بناء APK

```bash
./gradlew :app:assembleDebug
```

ينشئ Gradle نسخة debug في `app/build/outputs/apk/debug/app-debug.apk`. يستخدم المشروع `compileSdk 37` ويستهدف `targetSdk 36`.

## حسابات التجربة

بعد تنفيذ `php artisan migrate --seed`:

| الدور | البريد | كلمة المرور |
| --- | --- | --- |
| طالب | `student@university.edu.eg` | `password` |
| مدير النظام | `admin@university.edu.eg` | `password` |

هذه الحسابات محلية للتجربة فقط، وتأتي من ملفات الـseeders. غيّر كلمات المرور قبل نشر الخادم أو مشاركة نسخة متصلة ببيانات حقيقية.

## هيكل المستودع

```text
.
├── app/                         # تطبيق Android بـ Kotlin وCompose
│   └── src/main/java/.../       # الشاشات، التنقل، ViewModels، API والتخزين المحلي
├── backend/                     # Laravel API ولوحة Filament
│   ├── app/Http/Controllers/Api # منطق نقاط API
│   ├── app/Models/               # نماذج قاعدة البيانات
│   ├── database/migrations/      # مخطط الجداول
│   ├── database/seeders/         # بيانات التجربة
│   └── routes/api.php            # مسارات /api/v1
└── docs/
    ├── architecture/             # مخطط ERD
    ├── screenshots/              # صور مرجع تصميم الشاشات
    └── unipath_page-01.pdf       # مرجع تصميم الواجهات الكامل
```

## ملاحظات المشروع

- استعادة كلمة المرور تستخدم إعداد `MAIL_MAILER=log` المحلي؛ يظهر رمز التحقق في `backend/storage/logs/laravel.log` بدل إرسال بريد حقيقي.
- لا تحتوي بيانات الكتب التجريبية على ملفات PDF. ارفع ملفات من لوحة الإدارة لتجربة فتح الكتاب داخل قارئ PDF على الجهاز.
- API المحمي يتطلب تشغيل Laravel وقاعدة البيانات. يمكن للتطبيق عرض آخر استجابة GET محفوظة في Room عند فشل الاتصال الشبكي، لكن العمليات التي تغيّر البيانات تحتاج اتصالًا بالخادم.
- لإعداد عنوان API مختلف، عدّل `UNIPATH_API_BASE_URL` في `gradle.properties` أو مرّره إلى Gradle باستخدام `-PUNIPATH_API_BASE_URL=...`.
