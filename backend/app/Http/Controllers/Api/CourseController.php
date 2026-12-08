<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Lecture;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class CourseController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $enrollments = $request->user()->enrollments()->with(['course.lectures', 'grades'])->get();
        $courses = $enrollments->map(fn ($enrollment) => [
            'course' => $enrollment->course,
            'term' => $enrollment->term,
            'grades' => $enrollment->grades,
        ]);

        return response()->json(['data' => $courses]);
    }

    public function schedule(Request $request): JsonResponse
    {
        $filters = $request->validate(['date' => ['nullable', 'date']]);
        $lectures = Lecture::query()
            ->with('course:id,code,name,instructor_name')
            ->whereHas('course.enrollments', fn ($query) => $query->where('user_id', $request->user()->id))
            ->when(isset($filters['date']), fn ($query) => $query->whereDate('date', $filters['date']))
            ->when(! isset($filters['date']), fn ($query) => $query
                ->whereDate('date', '>=', now()->startOfWeek()->toDateString())
                ->whereDate('date', '<=', now()->endOfWeek()->toDateString()))
            ->orderBy('date')->orderBy('start_time')->get();

        return response()->json(['data' => $lectures]);
    }

    public function lecture(Request $request, Lecture $lecture): JsonResponse
    {
        abort_unless($request->user()->courses()->whereKey($lecture->course_id)->exists(), 403);

        return response()->json(['data' => $lecture->load('course:id,code,name,instructor_name')]);
    }
}
