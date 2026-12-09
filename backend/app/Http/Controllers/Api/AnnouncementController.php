<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Announcement;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class AnnouncementController extends Controller
{
    public function show(Announcement $announcement): JsonResponse
    {
        abort_unless($announcement->published_at <= now(), 404);

        return response()->json(['data' => $announcement]);
    }

    public function index(Request $request): JsonResponse
    {
        $announcements = Announcement::query()
            ->where('published_at', '<=', now())
            ->when($request->filled('category'), fn ($query) => $query->where('category', $request->string('category')->toString()))
            ->when($request->filled('q'), function ($query) use ($request): void {
                $term = $request->string('q')->toString();
                $query->where(fn ($search) => $search->where('title', 'like', "%{$term}%")->orWhere('body', 'like', "%{$term}%"));
            })
            ->latest('published_at')->paginate(20);

        return response()->json($announcements);
    }
}
