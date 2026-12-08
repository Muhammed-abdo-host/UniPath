<?php

namespace App\Filament\Resources\Books\Schemas;

use App\Filament\Support\ResourceFields;
use App\Models\Book;
use Filament\Schemas\Schema;

class BookForm
{
    public static function configure(Schema $schema): Schema
    {
        return ResourceFields::form($schema, Book::class);
    }
}
