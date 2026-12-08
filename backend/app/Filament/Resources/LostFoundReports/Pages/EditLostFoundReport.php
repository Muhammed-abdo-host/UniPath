<?php

namespace App\Filament\Resources\LostFoundReports\Pages;

use App\Filament\Resources\LostFoundReports\LostFoundReportResource;
use Filament\Actions\DeleteAction;
use Filament\Resources\Pages\EditRecord;

class EditLostFoundReport extends EditRecord
{
    protected static string $resource = LostFoundReportResource::class;

    protected function getHeaderActions(): array
    {
        return [
            DeleteAction::make(),
        ];
    }
}
