<?php

namespace App\Models;

use Filament\Models\Contracts\FilamentUser;
use Filament\Panel;
use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Relations\BelongsToMany;
use Illuminate\Database\Eloquent\Relations\HasMany;
use Illuminate\Foundation\Auth\User as Authenticatable;
use Illuminate\Notifications\Notifiable;
use Laravel\Sanctum\HasApiTokens;

class User extends Authenticatable implements FilamentUser
{
    use HasApiTokens, HasFactory, Notifiable;

    protected $fillable = [
        'name', 'email', 'student_id', 'password', 'role',
        'avatar', 'department', 'level',
    ];

    protected $hidden = ['password', 'remember_token'];

    protected function casts(): array
    {
        return ['password' => 'hashed'];
    }

    public function isAdmin(): bool
    {
        return $this->role === 'admin';
    }

    public function canAccessPanel(Panel $panel): bool
    {
        return $this->isAdmin();
    }

    public function enrollments(): HasMany
    {
        return $this->hasMany(Enrollment::class);
    }

    public function courses(): BelongsToMany
    {
        return $this->belongsToMany(Course::class, 'enrollments')->withPivot('term');
    }

    public function submissions(): HasMany
    {
        return $this->hasMany(Submission::class);
    }

    // اسمها userNotifications عشان Laravel عنده notifications() جاهزة في Notifiable
    public function userNotifications(): HasMany
    {
        return $this->hasMany(UserNotification::class);
    }

    public function unreadUserNotifications(): HasMany
    {
        return $this->hasMany(UserNotification::class)->whereNull('read_at');
    }

    public function bookReservations(): HasMany
    {
        return $this->hasMany(BookReservation::class);
    }

    public function eventRegistrations(): HasMany
    {
        return $this->hasMany(EventRegistration::class);
    }

    public function events(): BelongsToMany
    {
        return $this->belongsToMany(Event::class, 'event_registrations');
    }

    public function reports(): HasMany
    {
        return $this->hasMany(LostFoundReport::class);
    }

    public function claims(): HasMany
    {
        return $this->hasMany(Claim::class);
    }
}
