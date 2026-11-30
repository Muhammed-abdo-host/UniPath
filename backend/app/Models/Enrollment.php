<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Enrollment extends Model
{
    protected $fillable = ['user_id', 'course_id', 'term'];

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class);
    }

    public function course(): BelongsTo
    {
        return $this->belongsTo(Course::class);
    }

    public function grades(): HasMany
    {
        return $this->hasMany(Grade::class);
    }

    public function totalScore(): float
    {
        return (float) $this->grades->sum('score');
    }

    public function totalMax(): float
    {
        return (float) $this->grades->sum('max_score');
    }

    public function percentage(): float
    {
        $max = $this->totalMax();

        return $max > 0 ? round($this->totalScore() / $max * 100, 1) : 0.0;
    }

    // التقدير الحرفي بيتحسب من المجموع ومش بيتخزن
    public function letter(): string
    {
        $p = $this->percentage();

        return match (true) {
            $p >= 93 => 'A',
            $p >= 90 => 'A-',
            $p >= 85 => 'B+',
            $p >= 76 => 'B',
            $p >= 70 => 'C',
            $p >= 60 => 'D',
            default => 'F',
        };
    }
}
