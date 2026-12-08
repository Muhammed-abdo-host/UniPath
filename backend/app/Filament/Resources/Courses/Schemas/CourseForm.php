<?php

namespace App\Filament\Resources\Courses\Schemas;

use App\Filament\Support\ResourceFields;
use App\Models\Course;
use Filament\Schemas\Schema;

class CourseForm
{
    public static function configure(Schema $schema): Schema
    {
        return ResourceFields::form($schema, Course::class);
    }
}
