<?php

namespace App\Filament\Resources\Assignments\Schemas;

use App\Filament\Support\ResourceFields;
use App\Models\Assignment;
use Filament\Schemas\Schema;

class AssignmentForm
{
    public static function configure(Schema $schema): Schema
    {
        return ResourceFields::form($schema, Assignment::class);
    }
}
