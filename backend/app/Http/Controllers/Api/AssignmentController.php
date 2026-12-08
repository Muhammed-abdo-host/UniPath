<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Assignment;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class AssignmentController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $filters = $request->validate(['status' => ['nullable', 'in:all,upcoming,submitted,graded']]);
        $assignments = Assignment::query()
            ->with('course:id,code,name')
            ->with(['submissions' => fn ($query) => $query->where('user_id', $request->user()->id)])
            ->whereHas('course.enrollments', fn ($query) => $query->where('user_id', $request->user()->id))
            ->when(($filters['status'] ?? 'all') === 'upcoming', fn ($query) => $query
                ->where('due_at', '>=', now())
                ->whereDoesntHave('submissions', fn ($submission) => $submission->where('user_id', $request->user()->id)))
            ->when(($filters['status'] ?? 'all') === 'submitted', fn ($query) => $query
                ->whereHas('submissions', fn ($submission) => $submission->where('user_id', $request->user()->id)->whereNull('score')))
            ->when(($filters['status'] ?? 'all') === 'graded', fn ($query) => $query
                ->whereHas('submissions', fn ($submission) => $submission->where('user_id', $request->user()->id)->whereNotNull('score')))
            ->orderBy('due_at')->get();

        return response()->json(['data' => $assignments]);
    }

    public function show(Request $request, Assignment $assignment): JsonResponse
    {
        abort_unless($request->user()->courses()->whereKey($assignment->course_id)->exists(), 403);
        $assignment->load('course:id,code,name');
        $assignment->setRelation('submissions', $assignment->submissions()->where('user_id', $request->user()->id)->get());

        return response()->json(['data' => $assignment]);
    }

    public function submit(Request $request, Assignment $assignment): JsonResponse
    {
        abort_unless($request->user()->courses()->whereKey($assignment->course_id)->exists(), 403);
        $data = $request->validate(['file' => ['required', 'file', 'mimes:pdf,zip,doc,docx,txt,sql', 'max:20480']]);
        $path = $data['file']->store('submissions');
        $submission = $assignment->submissions()->updateOrCreate(
            ['user_id' => $request->user()->id],
            ['file_path' => $path, 'submitted_at' => now(), 'score' => null, 'feedback' => null],
        );

        return response()->json(['data' => $submission], 201);
    }
}
