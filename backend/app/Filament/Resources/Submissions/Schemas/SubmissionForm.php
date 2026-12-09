<?php

namespace App\Filament\Resources\Submissions\Schemas;

use App\Filament\Support\ResourceFields;
use App\Models\Submission;
use Filament\Schemas\Schema;

class SubmissionForm
{
    public static function configure(Schema $schema): Schema
    {
        return ResourceFields::form($schema, Submission::class);
    }
}
