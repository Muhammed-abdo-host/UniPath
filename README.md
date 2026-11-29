# UniPath

منصة جامعية: تطبيق أندرويد (Kotlin) + باك إند Laravel + واجهات الويب.

## الهيكل
- `backend/`: Laravel API
- `frontend/`: واجهات الفرونت إند
- `docs/`: الوثيقة والتصميم

## تشغيل الباك إند
```bash
cd backend
composer install
cp .env.example .env
php artisan key:generate
# أنشئ قاعدة بيانات اسمها unipath وعدّل بيانات الدخول في .env
php artisan migrate
php artisan serve
```
