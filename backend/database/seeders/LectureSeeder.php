<?php

namespace Database\Seeders;

use App\Models\Course;
use App\Models\Lecture;
use Illuminate\Support\Carbon;
use Illuminate\Database\Seeder;

class LectureSeeder extends Seeder
{
    public function run(): void
    {
        $ids = Course::pluck('id', 'code');

        $descriptions = [
            'CS231' => 'تتناول المحاضرة بناء حلول قابلة للتوسع وسهلة الصيانة وفعّالة في استهلاك الموارد.',
            'AI201' => 'مقدمة في خوارزميات التعلم الآلي والشبكات العصبية وتطبيقاتها العملية.',
            'IS220' => 'تصميم قواعد البيانات العلائقية وكتابة استعلامات SQL.',
            'CS251' => 'تحليل الخوارزميات وتصميمها: الأشجار والرسوم البيانية والبرمجة الديناميكية.',
            'MATH241' => 'التفاضل والتكامل لدوال متعددة المتغيرات.',
            'AI230' => 'أساسيات الرؤية الحاسوبية ومعالجة الصور.',
        ];

        // اليوم: 0=الأحد ... 4=الخميس. كل عنصر: [المادة، من، إلى، القاعة]
        $week = [
            0 => [['CS231', '08:00', '09:30', 'قاعة 8203'], ['AI201', '10:00', '11:30', 'معمل 2']],
            1 => [['MATH241', '08:00', '09:30', 'قاعة B105'], ['AI230', '10:00', '11:30', 'قاعة B203']],
            2 => [['IS220', '12:00', '13:30', 'قاعة A101'], ['CS251', '14:00', '15:30', 'قاعة C305']],
            3 => [
                ['CS231', '08:00', '09:30', 'قاعة 8203'],
                ['AI201', '10:00', '11:30', 'معمل 2'],
                ['IS220', '12:00', '13:30', 'قاعة A101'],
                ['CS251', '14:00', '15:30', 'قاعة C305'],
            ],
            4 => [['MATH241', '10:00', '11:30', 'قاعة B105'], ['AI230', '12:00', '13:30', 'قاعة B203']],
        ];

        // من الأسبوع اللي فات لمدة 10 أسابيع
        $firstDay = Carbon::now()->startOfWeek(Carbon::SUNDAY)->subWeek()->startOfDay();

        foreach (range(0, 9) as $w) {
            foreach ($week as $dayIndex => $slots) {
                $date = $firstDay->copy()->addWeeks($w)->addDays($dayIndex);

                foreach ($slots as [$code, $start, $end, $room]) {
                    Lecture::create([
                        'course_id' => $ids[$code],
                        'date' => $date->toDateString(),
                        'start_time' => $start,
                        'end_time' => $end,
                        'room' => $room,
                        'status' => 'scheduled',
                        'description' => $descriptions[$code],
                    ]);
                }
            }
        }

        // محاضرتين ملغيتين: واحدة الأربعاء ده، وواحدة الثلاثاء الجاي
        $thisWednesday = Carbon::now()->startOfWeek(Carbon::SUNDAY)->addDays(3)->toDateString();
        $nextTuesday = Carbon::now()->startOfWeek(Carbon::SUNDAY)->addWeek()->addDays(2)->toDateString();

        Lecture::where('course_id', $ids['IS220'])
            ->whereDate('date', $thisWednesday)
            ->update(['status' => 'cancelled', 'cancel_reason' => 'اجتماع أعضاء هيئة التدريس']);

        Lecture::where('course_id', $ids['CS251'])
            ->whereDate('date', $nextTuesday)
            ->update(['status' => 'cancelled', 'cancel_reason' => 'صيانة القاعة']);
    }
}
