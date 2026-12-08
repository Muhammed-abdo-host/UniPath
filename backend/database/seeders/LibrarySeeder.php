<?php

namespace Database\Seeders;

use App\Models\Book;
use App\Models\BookReservation;
use App\Models\User;
use Illuminate\Database\Seeder;

class LibrarySeeder extends Seeder
{
    public function run(): void
    {
        $student = User::where('email', 'student@university.edu.eg')->firstOrFail();

        $items = [
            ['Clean Code', 'Robert C. Martin', 'برمجة', 'حتى الكود السيئ قد يعمل، لكن الكود غير النظيف قد يعطّل فريق التطوير بالكامل. يعرض الكتاب مبادئ وممارسات عملية لكتابة كود واضح وسهل الصيانة.', 'books/clean-code.pdf', 3],
            ['Introduction to Algorithms', 'Thomas H. Cormen وآخرون', 'خوارزميات', 'المرجع الأشهر في تحليل الخوارزميات وتصميمها.', null, 3],
            ['Android Programming', 'Bill Phillips & Chris Stewart', 'برمجة', 'دليل عملي لبناء تطبيقات أندرويد خطوة بخطوة.', 'books/android-programming.pdf', 2],
            ['Artificial Intelligence', 'Stuart Russell & Peter Norvig', 'ذكاء اصطناعي', 'مقدمة شاملة في الذكاء الاصطناعي: البحث والتعلم والاستدلال.', null, 1],
        ];

        $books = [];
        foreach ($items as [$title, $author, $category, $description, $pdf, $copies]) {
            $books[] = Book::create([
                'title' => $title,
                'author' => $author,
                'category' => $category,
                'description' => $description,
                'pdf_path' => $pdf,
                'copies' => $copies,
            ]);
        }

        // الطالب حاجز كتابين
        foreach ([1, 3] as $i) {
            BookReservation::create([
                'user_id' => $student->id,
                'book_id' => $books[$i]->id,
                'status' => 'reserved',
            ]);
        }
    }
}
