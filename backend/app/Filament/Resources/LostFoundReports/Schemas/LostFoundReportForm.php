<?php

namespace App\Filament\Resources\LostFoundReports\Schemas;

use App\Filament\Support\ResourceFields;
use App\Models\LostFoundReport;
use Filament\Schemas\Schema;

class LostFoundReportForm
{
    public static function configure(Schema $schema): Schema
    {
        return ResourceFields::form($schema, LostFoundReport::class);
    }
}
