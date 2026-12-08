<?php

namespace App\Filament\Resources\Claims\Schemas;

use App\Filament\Support\ResourceFields;
use App\Models\Claim;
use Filament\Schemas\Schema;

class ClaimForm
{
    public static function configure(Schema $schema): Schema
    {
        return ResourceFields::form($schema, Claim::class);
    }
}
