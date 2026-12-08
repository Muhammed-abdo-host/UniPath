<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::table('announcements', function (Blueprint $table): void {
            $table->renameColumn('published_id', 'published_at');
        });
        Schema::table('book_reservations', function (Blueprint $table): void {
            $table->unique(['user_id', 'book_id']);
        });
    }

    public function down(): void
    {
        Schema::table('book_reservations', function (Blueprint $table): void {
            $table->dropUnique(['user_id', 'book_id']);
        });
        Schema::table('announcements', function (Blueprint $table): void {
            $table->renameColumn('published_at', 'published_id');
        });
    }
};
