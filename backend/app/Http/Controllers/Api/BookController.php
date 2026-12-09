<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Book;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class BookController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $books = Book::query()->withCount(['reservations as reserved_count' => fn ($query) => $query->where('status', 'reserved')])
            ->when($request->string('q')->isNotEmpty(), function ($query) use ($request): void {
                $term = $request->string('q')->toString();
                $query->where(fn ($q) => $q->where('title', 'like', "%{$term}%")->orWhere('author', 'like', "%{$term}%"));
            })->when($request->filled('category'), fn ($query) => $query->where('category', $request->string('category')->toString()))
            ->orderBy('title')->paginate(20);
        $reservedIds = $request->user()->bookReservations()->where('status', 'reserved')->pluck('book_id')->all();
        $books->getCollection()->each(function (Book $book) use ($reservedIds): void {
            $book->setAttribute('is_reserved', in_array($book->id, $reservedIds));
            $book->setAttribute('available_copies', max(0, $book->copies - $book->reserved_count));
        });

        return response()->json($books);
    }

    public function show(Request $request, Book $book): JsonResponse
    {
        $book->loadCount(['reservations as reserved_count' => fn ($query) => $query->where('status', 'reserved')]);
        $book->setAttribute('is_reserved', $request->user()->bookReservations()->where('book_id', $book->id)->where('status', 'reserved')->exists());
        $book->setAttribute('available_copies', max(0, $book->copies - $book->reserved_count));

        return response()->json(['data' => $book]);
    }

    public function reservations(Request $request): JsonResponse
    {
        return response()->json(['data' => $request->user()->bookReservations()->with('book')->latest()->get()]);
    }

    public function reserve(Request $request, Book $book): JsonResponse
    {
        $result = DB::transaction(function () use ($request, $book): array {
            $lockedBook = Book::query()->whereKey($book->id)->lockForUpdate()->firstOrFail();
            $existing = $lockedBook->reservations()->where('user_id', $request->user()->id)->first();
            if ($existing?->status === 'reserved') {
                return [$existing, false, false];
            }

            $reservedCount = $lockedBook->reservations()->where('status', 'reserved')->count();
            if ($reservedCount >= $lockedBook->copies) {
                return [null, false, true];
            }

            if ($existing) {
                $existing->update(['status' => 'reserved']);

                return [$existing->fresh(), true, false];
            }

            return [$lockedBook->reservations()->create(['user_id' => $request->user()->id, 'status' => 'reserved']), true, false];
        });
        if ($result[2]) {
            return response()->json(['message' => 'لا توجد نسخ متاحة للحجز.'], 409);
        }
        [$reservation, $created] = $result;

        return response()->json(['data' => $reservation->load('book')], $created ? 201 : 200);
    }
}
