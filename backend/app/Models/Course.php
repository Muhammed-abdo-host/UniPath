<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Course extends Model
{
    //
    protected $fillable = ['code', 'name', 'credit_hours', 'instructor_name'];
    public function lectures(): Hasmany
    {
        return $this->hasMany(Lecture::class);
    }
     public function assignments(): Hasmany
    {
        return $this->hasMany(Assignment::class);
    }
     public function enrollments(): Hasmany
    {
        return $this->hasMany(Enrollment::class);
    }
    public function students(): BelongsToMany
    {
        return $this->belongsToMany(User::class, 'enrollments')->withPivot('term');
    }

}
