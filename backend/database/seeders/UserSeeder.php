<?php

namespace Database\Seeders;

use App\Models\User;
use Illuminate\Database\Seeder;

class UserSeeder extends Seeder
{
    public function run(): void
    {
        User::create([
            'name' => 'مدير النظام',
            'email' => 'admin@university.edu.eg',
            'password' => 'password',
            'role' => 'admin',
        ]);

        User::create([
            'name' => 'محمد',
            'email' => 'student@university.edu.eg',
            'student_id' => '20230142',
            'password' => 'password',
            'role' => 'student',
            'department' => 'علوم الحاسب',
            'level' => 3,
        ]);

        // 12 طالب إضافي عشان أعداد المسجلين في الفعاليات تبان حقيقية
        foreach (range(1, 12) as $i) {
            User::create([
                'name' => "طالب $i",
                'email' => "student$i@university.edu.eg",
                'student_id' => (string) (20230200 + $i),
                'password' => 'password',
                'role' => 'student',
                'department' => 'علوم الحاسب',
                'level' => 3,
            ]);
        }
    }
}
