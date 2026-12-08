<?php

namespace Database\Seeders;

use App\Models\Claim;
use App\Models\LostFoundReport;
use App\Models\User;
use Illuminate\Database\Seeder;

class LostFoundSeeder extends Seeder
{
    public function run(): void
    {
        $student = User::where('email', 'student@university.edu.eg')->firstOrFail();
        $others = User::where('role', 'student')->where('id', '!=', $student->id)->take(3)->get();

        // [الطالب، النوع، الاسم، التصنيف، الوصف، المكان، منذ كام يوم]
        $items = [
            [$others[0], 'found', 'محفظة جلد سوداء', 'محافظ ومستندات', 'محفظة جلد سوداء، محفوظة عند مكتب الأمن المركزي.', 'المكتبة · الدور الثاني', 2],
            [$others[1], 'found', 'حقيبة ظهر كحلية', 'حقائب', 'حقيبة ظهر كحلية بها دفتر ملاحظات.', 'المكتبة · منطقة المطعم', 3],
            [$others[2], 'found', 'مفاتيح بميدالية', 'مفاتيح', 'مفاتيح فضية بميدالية على شكل تنين.', 'اتحاد الطلاب · الدور الثاني', 1],
            [$student, 'lost', 'سماعات لاسلكية', 'إلكترونيات', 'سماعات سوداء داخل علبة بها حلقة معدنية.', 'مدرج B', 1],
        ];

        $reports = [];
        foreach ($items as [$user, $type, $title, $category, $description, $location, $daysAgo]) {
            $reports[] = LostFoundReport::create([
                'user_id' => $user->id,
                'type' => $type,
                'title' => $title,
                'category' => $category,
                'description' => $description,
                'location' => $location,
                'occurred_on' => now()->subDays($daysAgo)->toDateString(),
                'status' => 'open',
            ]);
        }

        // الطالب بيطلب استلام المحفظة (قيد المراجعة)
        Claim::create([
            'report_id' => $reports[0]->id,
            'user_id' => $student->id,
            'description' => 'بداخل المحفظة بطاقة جامعية وصورة شخصية، وبها خدش على الجانب الأيمن.',
            'status' => 'pending',
        ]);
    }
}
