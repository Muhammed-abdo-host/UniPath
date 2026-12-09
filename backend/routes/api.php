<?php

use App\Http\Controllers\Api\AnnouncementController;
use App\Http\Controllers\Api\AssignmentController;
use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\BookController;
use App\Http\Controllers\Api\CourseController;
use App\Http\Controllers\Api\DashboardController;
use App\Http\Controllers\Api\EventController;
use App\Http\Controllers\Api\GradeController;
use App\Http\Controllers\Api\LostFoundReportController;
use App\Http\Controllers\Api\UserNotificationController;
use Illuminate\Support\Facades\Route;

Route::prefix('v1')->group(function (): void {
    Route::middleware('throttle:6,1')->group(function (): void {
        Route::post('/register', [AuthController::class, 'register']);
        Route::post('/login', [AuthController::class, 'login']);
        Route::post('/forgot-password', [AuthController::class, 'forgotPassword']);
        Route::post('/reset-password', [AuthController::class, 'resetPassword']);
    });

    Route::middleware('auth:sanctum')->group(function (): void {
        Route::get('/me', [AuthController::class, 'me']);
        Route::put('/me', [AuthController::class, 'updateProfile']);
        Route::patch('/me/password', [AuthController::class, 'updatePassword']);
        Route::post('/logout', [AuthController::class, 'logout']);

        Route::get('/home', [DashboardController::class, 'show']);
        Route::get('/courses', [CourseController::class, 'index']);
        Route::get('/schedule', [CourseController::class, 'schedule']);
        Route::get('/lectures/{lecture}', [CourseController::class, 'lecture']);
        Route::get('/grades', [GradeController::class, 'index']);
        Route::get('/courses/{course}/grades', [GradeController::class, 'showCourse']);

        Route::get('/assignments', [AssignmentController::class, 'index']);
        Route::get('/assignments/{assignment}', [AssignmentController::class, 'show']);
        Route::post('/assignments/{assignment}/submission', [AssignmentController::class, 'submit']);

        Route::get('/announcements', [AnnouncementController::class, 'index']);
        Route::get('/announcements/{announcement}', [AnnouncementController::class, 'show']);
        Route::get('/notifications', [UserNotificationController::class, 'index']);
        Route::get('/notifications/unread-count', [UserNotificationController::class, 'unreadCount']);
        Route::post('/notifications/read-all', [UserNotificationController::class, 'readAll']);
        Route::post('/notifications/{notification}/read', [UserNotificationController::class, 'read']);

        Route::get('/books', [BookController::class, 'index']);
        Route::get('/books/{book}', [BookController::class, 'show']);
        Route::get('/me/reservations', [BookController::class, 'reservations']);
        Route::post('/books/{book}/reserve', [BookController::class, 'reserve']);

        Route::get('/events', [EventController::class, 'index']);
        Route::get('/events/{event}', [EventController::class, 'show']);
        Route::post('/events/{event}/register', [EventController::class, 'register']);
        Route::delete('/events/{event}/register', [EventController::class, 'unregister']);

        Route::get('/lost-found', [LostFoundReportController::class, 'index']);
        Route::post('/lost-found', [LostFoundReportController::class, 'store']);
        Route::get('/me/reports', [LostFoundReportController::class, 'myReports']);
        Route::get('/lost-found/{report}/claims', [LostFoundReportController::class, 'claims']);
        Route::post('/lost-found/{report}/claims', [LostFoundReportController::class, 'claim']);
    });
});
