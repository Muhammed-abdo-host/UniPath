<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Course;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Validation\ValidationException;

class GradeController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $filters = $request->validate(['term' => ['nullable', 'string', 'max:100']]);
        $enrollments = $request->user()->enrollments()
            ->when(isset($filters['term']), fn ($query) => $query->where('term', $filters['term']))
            ->with(['course', 'grades'])->get();
        $data = $enrollments->map(fn ($enrollment) => [
            'course' => $enrollment->course,
            'term' => $enrollment->term,
            'items' => $enrollment->grades,
            'score' => $enrollment->totalScore(),
            'max_score' => $enrollment->totalMax(),
            'percentage' => $enrollment->percentage(),
            'letter' => $enrollment->letter(),
        ]);

        return response()->json(['data' => $data]);
    }

    public function showCourse(Request $request, Course $course): JsonResponse
    {
        $filters = $request->validate(['term' => ['nullable', 'string', 'max:100']]);
        $enrollment = $request->user()->enrollments()
            ->where('course_id', $course->id)
            ->when(isset($filters['term']), fn ($query) => $query->where('term', $filters['term']))
            ->with(['course', 'grades'])->latest('id')->first();
        if (! $enrollment) {
            throw ValidationException::withMessages(['course' => ['المادة غير مسجلة لهذا الطالب.']]);
        }

        return response()->json(['data' => [
            'course' => $enrollment->course,
            'term' => $enrollment->term,
            'items' => $enrollment->grades,
            'score' => $enrollment->totalScore(),
            'max_score' => $enrollment->totalMax(),
            'percentage' => $enrollment->percentage(),
            'letter' => $enrollment->letter(),
        ]]);
    }
}
