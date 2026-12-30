<div align="center">
  <img src="docs/architecture/unipath-hero.png" alt="UniPath Android dashboard and project identity" width="100%">
  <h1>UniPath</h1>
  <p><strong>كل جامعتك في مكان واحد</strong></p>
  <p>تطبيق أندرويد عربي يجمع الدراسة والخدمات الجامعية في تجربة واحدة.</p>
  <p>
    <a href="https://drive.google.com/file/d/1w1mOO5VTaldRFyy_DXrAikWsBgjcGlYB/view?usp=drive_link"><img src="https://img.shields.io/badge/Download-Android%20APK-2563EB?style=for-the-badge&logo=android&logoColor=white" alt="Download APK"></a>
    <a href="#quick-start"><img src="https://img.shields.io/badge/Setup-Quick%20Start-087C9B?style=for-the-badge&logo=readthedocs&logoColor=white" alt="Quick Start"></a>
    <a href="#architecture"><img src="https://img.shields.io/badge/Explore-Architecture-243F68?style=for-the-badge&logo=diagramsdotnet&logoColor=white" alt="Architecture"></a>
  </p>
  <p>
    <img src="https://img.shields.io/badge/Kotlin-Android-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin">
    <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
    <img src="https://img.shields.io/badge/Backend-Laravel-FF2D20?logo=laravel&logoColor=white" alt="Laravel">
    <img src="https://img.shields.io/badge/Database-MySQL-4479A1?logo=mysql&logoColor=white" alt="MySQL">
    <img src="https://img.shields.io/badge/Language-Arabic%20RTL-087C9B" alt="Arabic RTL">
  </p>
</div>

---

## نظرة عامة

يساعد UniPath الطالب على متابعة يومه الدراسي والوصول إلى الخدمات الجامعية من هاتفه. يتصل تطبيق Android بواجهة Laravel REST API، وتتيح لوحة Filament للمدير إدارة بيانات الجامعة ومحتواها.

| المجال | ما يقدمه التطبيق |
| --- | --- |
| الحساب | تسجيل الدخول، إنشاء الحساب، استعادة كلمة المرور وتعديل الملف الشخصي |
| الدراسة | ملخص اليوم، الجدول، المحاضرات، الدرجات والواجبات وتسليم الملفات |
| المعرفة | البحث في المكتبة، عرض الكتب ومتابعة الحجوزات |
| المجتمع | الإعلانات، الإشعارات، الفعاليات والتسجيل فيها |
| المفقودات | نشر البلاغات ومتابعة طلبات الاستلام |

## واجهات التطبيق

### لقطة من التشغيل الفعلي

<table>
  <tr>
    <td align="center"><a href="docs/screenshots/runtime-dashboard.png"><img src="docs/screenshots/runtime-dashboard.png" width="210" alt="لوحة الطالب أثناء تشغيل التطبيق"></a><br><strong>لوحة الطالب</strong><br>المحاضرة القادمة وآخر إعلان</td>
    <td align="left">
      <h3>تجربة يومية للطالب</h3>
      <p>تجمع الرئيسية اختصارات الخدمات وملخص الدراسة وبطاقة الإعلان. تظهر الصور في بطاقات الإعلانات والكتب والفعاليات.</p>
      <p>اضغط على الصورة لعرضها بالحجم الكامل.</p>
    </td>
  </tr>
</table>

### مرجع تصميم الواجهات

الصور التالية من مرجع تصميم الواجهات المحفوظة في مجلد التوثيق. تعرض التصميمات المستهدفة، وقد تختلف بعض التفاصيل عن النسخة المشغلة.

<table>
  <tr>
    <td align="center"><a href="docs/screenshots/05-onboarding.png"><img src="docs/screenshots/05-onboarding.png" width="155" alt="التعريف"></a><br>التعريف</td>
    <td align="center"><a href="docs/screenshots/13-login.png"><img src="docs/screenshots/13-login.png" width="155" alt="تسجيل الدخول"></a><br>تسجيل الدخول</td>
    <td align="center"><a href="docs/screenshots/08-dashboard.png"><img src="docs/screenshots/08-dashboard.png" width="155" alt="الرئيسية"></a><br>الرئيسية</td>
    <td align="center"><a href="docs/screenshots/06-schedule.png"><img src="docs/screenshots/06-schedule.png" width="155" alt="الجدول"></a><br>الجدول</td>
  </tr>
</table>

<details>
<summary>المكتبة والفعاليات والواجبات والخدمات الأخرى</summary>

<table>
  <tr>
    <td align="center"><a href="docs/screenshots/11-library.png"><img src="docs/screenshots/11-library.png" width="150" alt="المكتبة"></a><br>المكتبة</td>
    <td align="center"><a href="docs/screenshots/09-events.png"><img src="docs/screenshots/09-events.png" width="150" alt="الفعاليات"></a><br>الفعاليات</td>
    <td align="center"><a href="docs/screenshots/12-assignments.png"><img src="docs/screenshots/12-assignments.png" width="150" alt="الواجبات"></a><br>الواجبات</td>
    <td align="center"><a href="docs/screenshots/07-grades.png"><img src="docs/screenshots/07-grades.png" width="150" alt="الدرجات"></a><br>الدرجات</td>
  </tr>
  <tr>
    <td align="center"><a href="docs/screenshots/04-announcements.png"><img src="docs/screenshots/04-announcements.png" width="150" alt="الإعلانات"></a><br>الإعلانات</td>
    <td align="center"><a href="docs/screenshots/03-notifications.png"><img src="docs/screenshots/03-notifications.png" width="150" alt="الإشعارات"></a><br>الإشعارات</td>
    <td align="center"><a href="docs/screenshots/10-lost-found.png"><img src="docs/screenshots/10-lost-found.png" width="150" alt="المفقودات"></a><br>المفقودات</td>
    <td align="center"><a href="docs/screenshots/21-profile.png"><img src="docs/screenshots/21-profile.png" width="150" alt="الحساب"></a><br>الحساب</td>
  </tr>
</table>

[عرض جميع صور الواجهات](docs/screenshots/)
</details>

## Architecture

<div align="center">
  <img src="docs/architecture/system-architecture.png" alt="Android, Laravel and MySQL architecture" width="100%">
</div>

يفصل التطبيق بين واجهات Compose وحالة الشاشة وطلبات الشبكة. يستقبل Laravel الطلبات ويستخدم Eloquent للوصول إلى البيانات، وتوفر Filament واجهة الإدارة. يستخدم التطبيق Room للتخزين المؤقت وDataStore لحفظ الجلسة.

### تدفق البيانات

```mermaid
flowchart LR
    A[Student] --> B[Compose screen]
    B --> C[ViewModel]
    C --> D[Repository / API client]
    D --> E[Laravel REST API]
    E --> F[Eloquent]
    F --> G[(MySQL)]
    D <--> H[(Room cache)]
    D <--> I[(DataStore session)]
    J[Filament admin] --> F
    classDef android fill:#e4edff,stroke:#3769d9,color:#182b50;
    classDef server fill:#e0f4f5,stroke:#15969d,color:#182b50;
    classDef data fill:#e8edfa,stroke:#5974a9,color:#182b50;
    class B,C,D android;
    class E,F,J server;
    class G,H,I data;
```

### رحلة الطالب

```mermaid
flowchart TD
    A([فتح التطبيق]) --> B{جلسة محفوظة؟}
    B -->|لا| C[التعريف وتسجيل الدخول أو إنشاء حساب]
    C --> D[الرئيسية]
    B -->|نعم| D
    D --> E[الجدول والمحاضرات]
    D --> F[الدرجات والواجبات]
    D --> G[المكتبة والفعاليات]
    D --> H[الإعلانات والمفقودات]
    E --> I[عرض التفاصيل]
    F --> I
    G --> J[حجز أو تسجيل]
    H --> I
    classDef primary fill:#e4edff,stroke:#3769d9,color:#182b50;
    class A,D primary;
```

### قاعدة البيانات

يوضح المخطط علاقات الطلاب بالمقررات والتسجيلات والدرجات والواجبات، إلى جانب الكتب والحجوزات والفعاليات والبلاغات.

<details>
<summary>عرض مخطط العلاقات ERD</summary>

![مخطط قاعدة بيانات UniPath](docs/architecture/database-erd.png)
</details>

## التقنيات

| الطبقة | التقنيات |
| --- | --- |
| Android | Kotlin، Jetpack Compose، Material 3، Navigation Compose |
| الحالة والبيانات | ViewModel، StateFlow، Coroutines، Room، DataStore |
| الشبكة | Retrofit، OkHttp، Gson، REST API |
| الخادم | Laravel، Eloquent، Sanctum، Filament |
| قاعدة البيانات | MySQL |

## Quick Start

### 1. تشغيل الخادم

المتطلبات PHP 8.3 أو أحدث وComposer وMySQL.

```bash
cd backend
composer install
cp .env.example .env
```

اضبط اتصال MySQL في `backend/.env` واختر قاعدة بيانات للمشروع، ثم نفّذ:

```bash
php artisan key:generate
php artisan migrate --seed
php artisan storage:link
php artisan serve --host=0.0.0.0 --port=8012
```

لوحة الإدارة على [http://localhost:8012/admin](http://localhost:8012/admin). اترك الخادم يعمل أثناء استخدام التطبيق.

### 2. تشغيل Android

افتح جذر المستودع في Android Studio وثبّت Android SDK 37. انتظر Gradle Sync، ثم اختر المحاكي واضغط **Run**.

للمحاكي اضبط عنوان API في `gradle.properties` على:

```properties
UNIPATH_API_BASE_URL=http://10.0.2.2:8012/api/v1/
```

للهاتف الحقيقي، وصّل الهاتف والكمبيوتر بالشبكة نفسها واستخدم عنوان الكمبيوتر المحلي. يمكن تمريره عند البناء:

```bash
./gradlew :app:assembleDebug -PUNIPATH_API_BASE_URL=http://192.168.1.10:8012/api/v1/
```

نفّذ أمر Gradle من جذر المشروع، واستبدل `192.168.1.10` بعنوان الكمبيوتر الفعلي. تجد ملف APK الناتج في `app/build/outputs/apk/debug/app-debug.apk`.

### 3. حسابات التجربة المحلية

بعد تنفيذ `migrate --seed`:

| الدور | البريد | كلمة المرور |
| --- | --- | --- |
| طالب | `student@university.edu.eg` | `password` |
| مدير | `admin@university.edu.eg` | `password` |

## واجهات API

تبدأ المسارات بـ `/api/v1`.

| المجال | أمثلة للمسارات |
| --- | --- |
| الحساب | `POST /login`، `POST /register`، `GET /me` |
| الدراسة | `GET /home`، `GET /schedule`، `GET /grades`، `GET /assignments` |
| الواجبات | `POST /assignments/{id}/submission` |
| الخدمات | `GET /announcements`، `GET /notifications`، `GET /books`، `GET /events` |
| المفقودات | `GET /lost-found`، `POST /lost-found` |

توجد قائمة المسارات الكاملة في [backend/routes/api.php](backend/routes/api.php).

## هيكل المستودع

```text
UniPath/
├── app/                     تطبيق Android وشاشات Compose
│   └── src/main/            Kotlin وموارد التطبيق
├── backend/                 Laravel API ولوحة Filament
│   ├── app/                 Controllers وModels
│   ├── database/            Migrations وSeeders
│   └── routes/              مسارات API والويب
├── docs/
│   ├── architecture/        رسومات البنية ومخطط البيانات
│   └── screenshots/         لقطات التشغيل ومراجع التصميم
└── README.md                دليل المشروع
```

## روابط التسليم

- [تحميل UniPath APK من Google Drive](https://drive.google.com/file/d/1w1mOO5VTaldRFyy_DXrAikWsBgjcGlYB/view?usp=drive_link)
- [توثيق مصادر الصور](docs/IMAGE_CREDITS.md)

يتصل APK التجريبي بخادم Laravel المضبوط وقت البناء. لتشغيل البيانات على شبكة أخرى، اضبط عنوان API وأعد بناء التطبيق.

<div align="center">
  <sub>UniPath · Mobile Application Development</sub>
</div>
