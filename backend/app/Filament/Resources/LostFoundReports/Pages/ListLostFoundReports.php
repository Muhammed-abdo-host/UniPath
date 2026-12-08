<?php

namespace App\Filament\Resources\LostFoundReports\Pages;

use App\Filament\Resources\LostFoundReports\LostFoundReportResource;
use Filament\Actions\CreateAction;
use Filament\Resources\Pages\ListRecords;

class ListLostFoundReports extends ListRecords
{
    protected static string $resource = LostFoundReportResource::class;

    protected function getHeaderActions(): array
    {
        return [
            CreateAction::make(),
        ];
    }
}
