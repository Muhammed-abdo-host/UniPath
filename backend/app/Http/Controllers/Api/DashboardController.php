<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Announcement;
use App\Models\Assignment;
use App\Models\Lecture;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class DashboardController extends Controller
{
    public function show(Request $request): JsonResponse
    {
        $student = $request->user();
        $courseIds = $student->courses()->pluck('courses.id');
        $nextLecture = Lecture::query()->with('course:id,code,name,instructor_name')
            ->whereIn('course_id', $courseIds)->where('date', '>=', today())
            ->orderBy('date')->orderBy('start_time')->first();
        $announcement = Announcement::query()->where('published_at', '<=', now())->latest('published_at')->first();
        $pendingAssignments = Assignment::query()->whereIn('course_id', $courseIds)
            ->where('due_at', '>=', now())->whereDoesntHave('submissions', fn ($query) => $query->where('user_id', $student->id))->count();
        $upcomingTasks = Assignment::query()->whereIn('course_id', $courseIds)->where('due_at', '>=', now())->count();
        $lecturesToday = Lecture::query()->whereIn('course_id', $courseIds)->whereDate('date', today())->count();

        return response()->json([
            'user' => $student->only(['id', 'name', 'student_id', 'department', 'level']),
            'stats' => [
                'courses' => $courseIds->count(),
                'lectures_today' => $lecturesToday,
                'upcoming_tasks' => $upcomingTasks,
                'pending_assignments' => $pendingAssignments,
                'unread_notifications' => $student->unreadUserNotifications()->count(),
            ],
            'next_lecture' => $nextLecture,
            'announcement' => $announcement,
        ]);
    }
}
