<?php

namespace Database\Seeders;

use App\Models\Announcement;
use Illuminate\Database\Seeder;

class AnnouncementSeeder extends Seeder
{
    public function run(): void
    {
        $items = [
            ['صدر جدول امتحانات منتصف الفصل', 'تم اعتماد جداول امتحانات منتصف الفصل الدراسي. يمكنك مراجعة مواعيد امتحاناتك وأرقام القاعات من صفحة الجدول، وفي حال وجود تعارض يرجى التواصل مع شؤون الطلاب.', 'أكاديمي', now()->subMinutes(10)],
            ['إجازة رسمية', 'تغلق الجامعة يوم الخميس القادم بمناسبة الإجازة الرسمية.', 'الجامعة', now()->subHours(5)],
            ['مواعيد جديدة للمكتبة', 'تبدأ مواعيد التشغيل الجديدة للمكتبة هذا الأسبوع، وتغلق أبوابها الساعة 11 مساءً.', 'المكتبة', now()->subDay()],
            ['ورشة كتابة السيرة الذاتية', 'انضم للورشة وتعلّم كتابة سيرة ذاتية احترافية. التسجيل مفتوح لطلاب الفرقتين الثالثة والرابعة.', 'مركز الوظائف', now()->subDays(2)],
        ];

        foreach ($items as [$title, $body, $category, $publishedAt]) {
            Announcement::create([
                'title' => $title,
                'body' => $body,
                'category' => $category,
                'published_at' => $publishedAt,
            ]);
        }
    }
}
