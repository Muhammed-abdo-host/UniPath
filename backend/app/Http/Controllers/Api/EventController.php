<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Event;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class EventController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $filters = $request->validate(['tab' => ['nullable', 'in:upcoming,mine']]);
        $events = Event::query()->withCount('registrations')->where('ends_at', '>=', now())
            ->when(($filters['tab'] ?? 'upcoming') === 'mine', fn ($query) => $query->whereHas('registrations', fn ($registration) => $registration->where('user_id', $request->user()->id)))
            ->orderBy('starts_at')->paginate(20);
        $registeredIds = $request->user()->events()->pluck('events.id')->all();
        $events->getCollection()->each(function (Event $event) use ($registeredIds): void {
            $event->setAttribute('is_registered', in_array($event->id, $registeredIds));
            $event->setAttribute('seats_left', max(0, $event->capacity - $event->registrations_count));
        });

        return response()->json($events);
    }

    public function show(Request $request, Event $event): JsonResponse
    {
        $event->loadCount('registrations');
        $event->setAttribute('is_registered', $event->attendees()->whereKey($request->user()->id)->exists());
        $event->setAttribute('seats_left', max(0, $event->capacity - $event->registrations_count));

        return response()->json(['data' => $event]);
    }

    public function register(Request $request, Event $event): JsonResponse
    {
        $result = DB::transaction(function () use ($request, $event): array {
            $lockedEvent = Event::whereKey($event->id)->lockForUpdate()->firstOrFail();
            if ($lockedEvent->attendees()->whereKey($request->user()->id)->exists()) {
                return [$lockedEvent, false];
            }
            if ($lockedEvent->registrations()->count() >= $lockedEvent->capacity) {
                return [$lockedEvent, null];
            }
            $lockedEvent->attendees()->attach($request->user()->id);

            return [$lockedEvent, true];
        });

        if ($result[1] === null) {
            return response()->json(['message' => 'اكتمل عدد المقاعد.'], 409);
        }

        return response()->json(['data' => $result[0], 'registered' => true], $result[1] ? 201 : 200);
    }

    public function unregister(Request $request, Event $event): JsonResponse
    {
        $event->attendees()->detach($request->user()->id);

        return response()->json(['message' => 'تم إلغاء التسجيل في الفعالية.']);
    }
}
