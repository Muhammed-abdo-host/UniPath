<?php

namespace Database\Seeders;

use App\Models\Event;
use App\Models\EventRegistration;
use App\Models\User;
use Illuminate\Database\Seeder;

class EventSeeder extends Seeder
{
    public function run(): void
    {
        $student = User::where('email', 'student@university.edu.eg')->firstOrFail();
        $others = User::where('role', 'student')->where('id', '!=', $student->id)->get();

        // [العنوان، التصنيف، الوصف، بعد كام يوم، من ساعة، إلى ساعة، المكان، السعة]
        $items = [
            ['ندوة: الذكاء الاصطناعي في التعليم', 'ندوة', 'حوار معمّق مع باحثين وخبراء حول خوارزميات التعلم التكيفي والمساعدات الذكية داخل الجامعات، يليه نقاش مفتوح وضيافة.', 3, 10, 12, 'المدرج الرئيسي · مبنى B', 15],
            ['ملتقى التوظيف', 'وظائف', 'أكثر من 50 شركة تعرض فرص التدريب والتوظيف. أحضر سيرتك الذاتية.', 4, 13, 17, 'مركز الأنشطة الطلابية', 200],
            ['مسابقة البرمجة', 'مسابقة', 'مسابقة برمجة فردية لطلاب الكلية، والجوائز لأول ثلاثة مراكز.', 5, 9, 16, 'معمل تورينج · غرفة 302', 40],
            ['ندوة الأبحاث العلمية', 'أبحاث', 'عرض أبحاث الطلاب وأعضاء هيئة التدريس مع مناقشات.', 6, 11, 15, 'قاعة أعضاء هيئة التدريس', 60],
        ];

        $events = [];
        foreach ($items as [$title, $category, $description, $days, $from, $to, $location, $capacity]) {
            $events[] = Event::create([
                'title' => $title,
                'category' => $category,
                'description' => $description,
                'starts_at' => now()->addDays($days)->setTime($from, 0),
                'ends_at' => now()->addDays($days)->setTime($to, 0),
                'location' => $location,
                'capacity' => $capacity,
            ]);
        }

        // الندوة الأولى: 12 مسجل من 15، يعني فاضل 3 مقاعد
        foreach ($others as $user) {
            EventRegistration::create(['user_id' => $user->id, 'event_id' => $events[0]->id]);
        }

        // مسابقة البرمجة: 5 مسجلين
        foreach ($others->take(5) as $user) {
            EventRegistration::create(['user_id' => $user->id, 'event_id' => $events[2]->id]);
        }

        // الطالب مسجل في ملتقى التوظيف (يظهر في "فعالياتي")
        EventRegistration::create(['user_id' => $student->id, 'event_id' => $events[1]->id]);
    }
}
