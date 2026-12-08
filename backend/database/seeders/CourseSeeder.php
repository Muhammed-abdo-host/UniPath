<?php

namespace Database\Seeders;

use App\Models\Course;
use App\Models\Enrollment;
use App\Models\User;
use Illuminate\Database\Seeder;

class CourseSeeder extends Seeder
{
    public function run(): void
    {
        $student = User::where('email', 'student@university.edu.eg')->firstOrFail();

        // [الكود، الاسم، الدكتور، [E1, E2, LAB, FIN]]
        // الدرجات متظبطة عشان التقديرات تطلع زي التصميم: A- و C و D و C و C و B
        $courses = [
            ['AI201', 'تعلم الآلة', 'د. سارة علي', [27, 26, 28, 56]],
            ['MATH241', 'التفاضل والتكامل المتعدد', 'د. ياسر محمد', [20, 21, 22, 48]],
            ['IS220', 'نظم قواعد البيانات', 'د. مصطفى أحمد', [15, 16, 20, 42]],
            ['CS251', 'الخوارزميات', 'د. أحمد سمير', [21, 20, 24, 45]],
            ['CS231', 'هياكل البيانات', 'د. محمد وجدي', [22, 21, 23, 47]],
            ['AI230', 'الرؤية الحاسوبية', 'د. نادية حسن', [17, 19, 28, 55]],
        ];

        $items = [['E1', 30], ['E2', 30], ['LAB', 30], ['FIN', 60]];

        foreach ($courses as [$code, $name, $instructor, $scores]) {
            $course = Course::create([
                'code' => $code,
                'name' => $name,
                'credit_hours' => 3,
                'instructor_name' => $instructor,
            ]);

            $enrollment = Enrollment::create([
                'user_id' => $student->id,
                'course_id' => $course->id,
                'term' => 'ربيع 2026',
            ]);

            foreach ($items as $i => [$item, $max]) {
                $enrollment->grades()->create([
                    'item_name' => $item,
                    'score' => $scores[$i],
                    'max_score' => $max,
                ]);
            }
        }
    }
}
