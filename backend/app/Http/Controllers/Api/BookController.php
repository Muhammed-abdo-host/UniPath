<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Book;
use App\Models\BookReservation;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class BookController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $books = Book::query()->when($request->string('q')->isNotEmpty(), function ($query) use ($request): void {
            $term = $request->string('q')->toString();
            $query->where(fn ($q) => $q->where('title', 'like', "%{$term}%")->orWhere('author', 'like', "%{$term}%"));
        })->when($request->filled('category'), fn ($query) => $query->where('category', $request->string('category')->toString()))
            ->orderBy('title')->paginate(20);

        return response()->json($books);
    }

    public function show(Book $book): JsonResponse
    {
        return response()->json(['data' => $book]);
    }

    public function reservations(Request $request): JsonResponse
    {
        return response()->json(['data' => $request->user()->bookReservations()->with('book')->latest()->get()]);
    }

    public function reserve(Request $request, Book $book): JsonResponse
    {
        $reservation = BookReservation::firstOrCreate(
            ['user_id' => $request->user()->id, 'book_id' => $book->id],
            ['status' => 'reserved'],
        );

        return response()->json(['data' => $reservation->load('book')], $reservation->wasRecentlyCreated ? 201 : 200);
    }
}
