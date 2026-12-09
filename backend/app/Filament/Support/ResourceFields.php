<?php

namespace App\Filament\Support;

use App\Models\Announcement;
use App\Models\Assignment;
use App\Models\Book;
use App\Models\Claim;
use App\Models\Course;
use App\Models\Enrollment;
use App\Models\Event;
use App\Models\Grade;
use App\Models\Lecture;
use App\Models\LostFoundReport;
use App\Models\Submission;
use App\Models\User;
use Filament\Forms\Components\DatePicker;
use Filament\Forms\Components\DateTimePicker;
use Filament\Forms\Components\FileUpload;
use Filament\Forms\Components\Select;
use Filament\Forms\Components\Textarea;
use Filament\Forms\Components\TextInput;
use Filament\Forms\Components\TimePicker;
use Filament\Schemas\Schema;
use Filament\Tables\Columns\TextColumn;

final class ResourceFields
{
    private const FIELDS = [
        Course::class => ['code', 'name', 'credit_hours:number', 'instructor_name'],
        Lecture::class => ['course_id:course', 'date:date', 'start_time:time', 'end_time:time', 'room', 'status:lecture_status', 'cancel_reason:optional_textarea', 'description:optional_textarea'],
        Grade::class => ['enrollment_id:enrollment', 'item_name', 'score:number', 'max_score:number'],
        Assignment::class => ['course_id:course', 'title', 'description:textarea', 'due_at:datetime', 'max_score:number', 'weight_percent:number'],
        Announcement::class => ['title', 'category', 'body:textarea', 'published_at:datetime'],
        Book::class => ['title', 'author', 'category', 'description:textarea', 'pdf_path:pdf', 'copies:number'],
        Event::class => ['title', 'category', 'description:textarea', 'starts_at:datetime', 'ends_at:datetime', 'location', 'capacity:number'],
        LostFoundReport::class => ['user_id:user', 'type:report_type', 'title', 'category', 'description:textarea', 'location', 'occurred_on:date', 'status:report_status'],
        Claim::class => ['report_id:report', 'user_id:user', 'description:textarea', 'status:claim_status', 'admin_note:textarea'],
        Submission::class => ['assignment_id:assignment', 'user_id:user', 'file_path:readonly', 'submitted_at:datetime', 'score:optional_number', 'feedback:optional_textarea'],
    ];

    private const LABELS = [
        'code' => 'كود المقرر', 'name' => 'الاسم', 'credit_hours' => 'الساعات المعتمدة', 'instructor_name' => 'اسم المحاضر',
        'course_id' => 'المقرر', 'date' => 'التاريخ', 'start_time' => 'وقت البداية', 'end_time' => 'وقت النهاية', 'room' => 'القاعة',
        'status' => 'الحالة', 'cancel_reason' => 'سبب الإلغاء', 'description' => 'الوصف', 'enrollment_id' => 'تسجيل الطالب', 'item_name' => 'عنصر التقييم',
        'score' => 'الدرجة', 'max_score' => 'الدرجة النهائية', 'title' => 'العنوان', 'due_at' => 'موعد التسليم', 'weight_percent' => 'نسبة الدرجة',
        'category' => 'التصنيف', 'body' => 'المحتوى', 'published_at' => 'موعد النشر', 'author' => 'المؤلف', 'pdf_path' => 'ملف PDF',
        'copies' => 'عدد النسخ', 'starts_at' => 'موعد البداية', 'ends_at' => 'موعد النهاية', 'location' => 'المكان', 'capacity' => 'السعة',
        'user_id' => 'الطالب', 'type' => 'النوع', 'occurred_on' => 'تاريخ الواقعة', 'report_id' => 'البلاغ', 'admin_note' => 'ملاحظة الإدارة',
        'assignment_id' => 'الواجب', 'file_path' => 'مسار ملف التسليم', 'submitted_at' => 'وقت التسليم', 'feedback' => 'ملاحظات المدرس',
    ];

    public static function form(Schema $schema, string $model): Schema
    {
        return $schema->components(array_map(fn (string $field) => self::component($field), self::FIELDS[$model] ?? []));
    }

    private static function component(string $definition): mixed
    {
        [$name, $kind] = array_pad(explode(':', $definition, 2), 2, 'text');
        $label = self::LABELS[$name] ?? $name;
        $component = match ($kind) {
            'number' => TextInput::make($name)->numeric(),
            'optional_number' => TextInput::make($name)->numeric(),
            'readonly' => TextInput::make($name)->readOnly(),
            'textarea', 'optional_textarea' => Textarea::make($name)->rows(4)->columnSpanFull(),
            'pdf' => FileUpload::make($name)->disk('public')->directory('books')->visibility('public')
                ->acceptedFileTypes(['application/pdf'])->maxSize(20480)->openable()->downloadable()->preventFilePathTampering(),
            'date' => DatePicker::make($name),
            'datetime' => DateTimePicker::make($name),
            'time' => TimePicker::make($name)->seconds(false),
            'course' => Select::make($name)->options(fn () => Course::query()->orderBy('name')->pluck('name', 'id'))->searchable(),
            'enrollment' => Select::make($name)->options(fn () => Enrollment::query()->with('course', 'user')->get()->mapWithKeys(fn ($row) => [$row->id => $row->user->name.' — '.$row->course->code])->all())->searchable(),
            'user' => Select::make($name)->options(fn () => User::query()->orderBy('name')->pluck('name', 'id'))->searchable(),
            'report' => Select::make($name)->options(fn () => LostFoundReport::query()->orderByDesc('id')->pluck('title', 'id'))->searchable(),
            'assignment' => Select::make($name)->options(fn () => Assignment::query()->with('course')->orderByDesc('due_at')->get()->mapWithKeys(fn ($row) => [$row->id => $row->course->code.' — '.$row->title])->all())->searchable(),
            'lecture_status' => Select::make($name)->options(['scheduled' => 'مجدولة', 'cancelled' => 'ملغاة']),
            'report_type' => Select::make($name)->options(['lost' => 'مفقود', 'found' => 'معثور عليه']),
            'report_status' => Select::make($name)->options(['open' => 'مفتوح', 'resolved' => 'تم الحل', 'closed' => 'مغلق']),
            'claim_status' => Select::make($name)->options(['pending' => 'قيد المراجعة', 'approved' => 'مقبول', 'rejected' => 'مرفوض']),
            default => TextInput::make($name),
        };

        $optional = in_array($kind, ['optional_textarea', 'optional_number'], true) || in_array($name, ['admin_note', 'pdf_path'], true);

        return $component->label($label)->required(! $optional);
    }

    public static function tableColumns(string $model): array
    {
        $columns = match ($model) {
            Course::class => ['code', 'name', 'instructor_name', 'credit_hours'],
            Lecture::class => ['course_id', 'date', 'start_time', 'room', 'status'],
            Grade::class => ['enrollment_id', 'item_name', 'score', 'max_score'],
            Assignment::class => ['course_id', 'title', 'due_at', 'max_score'],
            Announcement::class => ['title', 'category', 'published_at'],
            Book::class => ['title', 'author', 'category', 'copies'],
            Event::class => ['title', 'category', 'starts_at', 'location', 'capacity'],
            LostFoundReport::class => ['title', 'type', 'category', 'status', 'occurred_on'],
            Claim::class => ['report_id', 'user_id', 'status', 'created_at'],
            Submission::class => ['assignment_id', 'user_id', 'file_path', 'submitted_at', 'score'],
            default => ['id'],
        };

        return array_map(fn (string $name) => TextColumn::make($name)
            ->label(self::LABELS[$name] ?? $name)->searchable()->sortable(), $columns);
    }
}
