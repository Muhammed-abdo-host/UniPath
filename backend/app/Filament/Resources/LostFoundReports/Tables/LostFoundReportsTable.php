<?php

namespace App\Filament\Resources\LostFoundReports\Tables;

use App\Filament\Support\ResourceFields;
use App\Models\LostFoundReport;
use Filament\Actions\BulkActionGroup;
use Filament\Actions\DeleteBulkAction;
use Filament\Actions\EditAction;
use Filament\Tables\Table;

class LostFoundReportsTable
{
    public static function configure(Table $table): Table
    {
        return $table
            ->columns(ResourceFields::tableColumns(LostFoundReport::class))
            ->filters([])
            ->recordActions([
                EditAction::make(),
            ])
            ->toolbarActions([
                BulkActionGroup::make([
                    DeleteBulkAction::make(),
                ]),
            ]);
    }
}
