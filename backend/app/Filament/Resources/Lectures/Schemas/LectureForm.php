<?php

namespace App\Filament\Resources\Lectures\Schemas;

use App\Filament\Support\ResourceFields;
use App\Models\Lecture;
use Filament\Schemas\Schema;

class LectureForm
{
    public static function configure(Schema $schema): Schema
    {
        return ResourceFields::form($schema, Lecture::class);
    }
}
