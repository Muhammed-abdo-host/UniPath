<?php

namespace App\Filament\Resources\Events\Schemas;

use App\Filament\Support\ResourceFields;
use App\Models\Event;
use Filament\Schemas\Schema;

class EventForm
{
    public static function configure(Schema $schema): Schema
    {
        return ResourceFields::form($schema, Event::class);
    }
}
