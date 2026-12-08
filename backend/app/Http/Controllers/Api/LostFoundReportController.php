<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Claim;
use App\Models\LostFoundReport;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class LostFoundReportController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $reports = LostFoundReport::query()->with('user:id,name')->where('status', 'open')
            ->when($request->filled('type'), fn ($query) => $query->where('type', $request->string('type')->toString()))
            ->latest()->paginate(20);

        return response()->json($reports);
    }

    public function myReports(Request $request): JsonResponse
    {
        return response()->json(['data' => $request->user()->reports()->with('claims')->latest()->paginate(20)]);
    }

    public function claims(Request $request, LostFoundReport $report): JsonResponse
    {
        abort_unless($report->user_id === $request->user()->id, 403);

        return response()->json(['data' => $report->claims()->with('user:id,name,student_id')->latest()->paginate(20)]);
    }

    public function store(Request $request): JsonResponse
    {
        $data = $request->validate([
            'type' => ['required', 'in:lost,found'],
            'title' => ['required', 'string', 'max:255'],
            'category' => ['required', 'string', 'max:255'],
            'description' => ['required', 'string', 'max:3000'],
            'location' => ['required', 'string', 'max:255'],
            'occurred_on' => ['required', 'date', 'before_or_equal:today'],
            'image' => ['nullable', 'image', 'mimes:jpg,jpeg,png,webp', 'max:5120'],
        ]);
        if (isset($data['image'])) {
            $data['image_path'] = $data['image']->store('lost-found', 'public');
            unset($data['image']);
        }
        $report = $request->user()->reports()->create($data);

        return response()->json(['data' => $report->load('user:id,name')], 201);
    }

    public function claim(Request $request, LostFoundReport $report): JsonResponse
    {
        abort_unless($report->type === 'found' && $report->status === 'open', 422);
        abort_if($report->user_id === $request->user()->id, 403);
        $data = $request->validate(['description' => ['required', 'string', 'max:2000']]);
        $claim = Claim::firstOrCreate(
            ['report_id' => $report->id, 'user_id' => $request->user()->id],
            ['description' => $data['description'], 'status' => 'pending'],
        );

        return response()->json(['data' => $claim], $claim->wasRecentlyCreated ? 201 : 200);
    }
}
