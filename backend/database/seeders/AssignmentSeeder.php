<?php

namespace Database\Seeders;

use App\Models\Assignment;
use App\Models\Course;
use App\Models\Submission;
use App\Models\User;
use Illuminate\Database\Seeder;

class AssignmentSeeder extends Seeder
{
    public function run(): void
    {
        $student = User::where('email', 'student@university.edu.eg')->firstOrFail();
        $ids = Course::pluck('id', 'code');

        // قريب الموعد
        Assignment::create([
            'course_id' => $ids['AI201'],
            'title' => 'معمل الشبكات العصبية 3',
            'description' => 'ابنِ شبكة عصبية بسيطة لتصنيف الأرقام المكتوبة بخط اليد، ثم اكتب تقريرًا قصيرًا يشرح النتائج ودقة النموذج.',
            'attachments' => ['تعليمات_المعمل.pdf', 'بيانات_التدريب.zip', 'نموذج_التقرير.docx'],
            'due_at' => now()->addDay()->setTime(23, 59),
            'max_score' => 50,
            'weight_percent' => 15,
        ]);

        // قيد التنفيذ
        Assignment::create([
            'course_id' => $ids['MATH241'],
            'title' => 'مجموعة مسائل 5',
            'description' => 'حل المسائل الست الخاصة بالتكامل المتعدد.',
            'attachments' => ['مسائل_5.pdf'],
            'due_at' => now()->addDays(3)->setTime(23, 59),
            'max_score' => 30,
            'weight_percent' => 10,
        ]);

        Assignment::create([
            'course_id' => $ids['CS251'],
            'title' => 'مشروع الأشجار والرسوم البيانية',
            'description' => 'نفّذ الأشجار الثنائية والرسوم البيانية مع خوارزميات البحث والمسار الأقصر.',
            'attachments' => ['متطلبات_المشروع.pdf'],
            'due_at' => now()->addDays(6)->setTime(23, 59),
            'max_score' => 100,
            'weight_percent' => 20,
        ]);

        // تم التسليم
        $sql = Assignment::create([
            'course_id' => $ids['IS220'],
            'title' => 'تصميم قاعدة بيانات SQL',
            'description' => 'صمّم مخطط قاعدة بيانات لنظام مكتبة واكتب ملف SQL.',
            'attachments' => null,
            'due_at' => now()->subDays(2)->setTime(23, 59),
            'max_score' => 45,
            'weight_percent' => 15,
        ]);

        Submission::create([
            'assignment_id' => $sql->id,
            'user_id' => $student->id,
            'file_path' => 'submissions/schema_v2.sql',
            'submitted_at' => now()->subDays(4),
        ]);

        // تم التقييم
        $vision = Assignment::create([
            'course_id' => $ids['AI230'],
            'title' => 'تمرين الرؤية الحاسوبية 2',
            'description' => 'طبّق عوامل التصفية على الصور واكتب شرح النتائج.',
            'attachments' => null,
            'due_at' => now()->subDays(10)->setTime(23, 59),
            'max_score' => 100,
            'weight_percent' => 10,
        ]);

        Submission::create([
            'assignment_id' => $vision->id,
            'user_id' => $student->id,
            'file_path' => 'submissions/vision_ex2.zip',
            'submitted_at' => now()->subDays(11),
            'score' => 94,
            'feedback' => 'عمل ممتاز، ركّز على شرح النتائج أكثر في التقرير القادم.',
        ]);
    }
}
