<?php

namespace App\Filament\Resources\Announcements\Schemas;

use App\Filament\Support\ResourceFields;
use App\Models\Announcement;
use Filament\Schemas\Schema;

class AnnouncementForm
{
    public static function configure(Schema $schema): Schema
    {
        return ResourceFields::form($schema, Announcement::class);
    }
}
