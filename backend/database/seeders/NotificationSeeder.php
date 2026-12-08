<?php

namespace Database\Seeders;

use App\Models\User;
use App\Models\UserNotification;
use Illuminate\Database\Seeder;

class NotificationSeeder extends Seeder
{
    public function run(): void
    {
        $student = User::where('email', 'student@university.edu.eg')->firstOrFail();

        // [العنوان، النص، النوع، منذ كام ساعة، مقروء؟]
        $items = [
            ['جدول امتحانات منتصف الفصل', 'الجدول الكامل متاح الآن. راجع مواعيد امتحاناتك.', 'announcement', 2, false],
            ['موعد تسليم قريب', 'معمل الشبكات العصبية 3 يُسلّم غدًا الساعة 11:59 م.', 'assignment', 4, false],
            ['يوم التعريف بالجامعة', 'فعالية ترحيبية الاثنين القادم الساعة 9 صباحًا.', 'announcement', 5, false],
            ['تم استلام طلب الاستلام', 'طلبك قيد المراجعة من شؤون الطلاب.', 'claim', 20, false],
            ['تغيير مواعيد المكتبة', 'تغلق المكتبة مبكرًا يوم الجمعة لأعمال الصيانة.', 'announcement', 26, true],
        ];

        foreach ($items as [$title, $body, $type, $hoursAgo, $isRead]) {
            // forceCreate لأن created_at مش في $fillable
            UserNotification::forceCreate([
                'user_id' => $student->id,
                'title' => $title,
                'body' => $body,
                'type' => $type,
                'read_at' => $isRead ? now()->subHours($hoursAgo - 1) : null,
                'created_at' => now()->subHours($hoursAgo),
                'updated_at' => now()->subHours($hoursAgo),
            ]);
        }
    }
}
