<?php

namespace App\Filament\Resources\Grades\Schemas;

use App\Filament\Support\ResourceFields;
use App\Models\Grade;
use Filament\Schemas\Schema;

class GradeForm
{
    public static function configure(Schema $schema): Schema
    {
        return ResourceFields::form($schema, Grade::class);
    }
}
