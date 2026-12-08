<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        $this->call([
            UserSeeder::class,
            CourseSeeder::class,
            LectureSeeder::class,
            AssignmentSeeder::class,
            AnnouncementSeeder::class,
            NotificationSeeder::class,
            LibrarySeeder::class,
            EventSeeder::class,
            LostFoundSeeder::class,
        ]);
    }
}
