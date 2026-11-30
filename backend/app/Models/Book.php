<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Book extends Model
{
    protected $fillable = [
        'title', 'author', 'category', 'description', 'pdf_path', 'copies',
    ];

    public function reservations(): HasMany
    {
        return $this->hasMany(BookReservation::class);
    }
}
