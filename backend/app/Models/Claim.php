<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class Claim extends Model
{
    protected $fillable = [
        'report_id', 'user_id', 'description',
        'image_path', 'status', 'admin_note',
    ];

    public function report(): BelongsTo
    {
        return $this->belongsTo(LostFoundReport::class, 'report_id');
    }

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class);
    }
}
