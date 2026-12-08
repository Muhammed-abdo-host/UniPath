<?php

namespace App\Filament\Resources\LostFoundReports;

use App\Filament\Resources\LostFoundReports\Pages\CreateLostFoundReport;
use App\Filament\Resources\LostFoundReports\Pages\EditLostFoundReport;
use App\Filament\Resources\LostFoundReports\Pages\ListLostFoundReports;
use App\Filament\Resources\LostFoundReports\Schemas\LostFoundReportForm;
use App\Filament\Resources\LostFoundReports\Tables\LostFoundReportsTable;
use App\Models\LostFoundReport;
use BackedEnum;
use Filament\Resources\Resource;
use Filament\Schemas\Schema;
use Filament\Support\Icons\Heroicon;
use Filament\Tables\Table;

class LostFoundReportResource extends Resource
{
    protected static ?string $model = LostFoundReport::class;

    protected static ?string $navigationLabel = 'بلاغات المفقودات';

    protected static string|\UnitEnum|null $navigationGroup = 'إدارة الجامعة';

    protected static string|BackedEnum|null $navigationIcon = Heroicon::OutlinedRectangleStack;

    public static function form(Schema $schema): Schema
    {
        return LostFoundReportForm::configure($schema);
    }

    public static function table(Table $table): Table
    {
        return LostFoundReportsTable::configure($table);
    }

    public static function getRelations(): array
    {
        return [
            //
        ];
    }

    public static function getPages(): array
    {
        return [
            'index' => ListLostFoundReports::route('/'),
            'create' => CreateLostFoundReport::route('/create'),
            'edit' => EditLostFoundReport::route('/{record}/edit'),
        ];
    }
}
