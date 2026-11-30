package com.example.myapplication3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// =====================================================================
//                              Library
// =====================================================================
data class BookUi(
    val title: String,
    val author: String,
    val status: String,
    val statusIsWarning: Boolean = false,
    val canRead: Boolean            // true = زرار "قراءة" ، false = زرار "حجز"
)

private val sampleBooks = listOf(
    BookUi("Clean Code", "Robert C. Martin", "متاح · PDF", canRead = true),
    BookUi("Introduction to Algorithms", "Cormen et al.", "3 نسخ على الرف", canRead = false),
    BookUi("Android Programming", "Bill Phillips & Chris Stewart", "متاح إلكترونيًا · ePub", canRead = true),
    BookUi("Artificial Intelligence", "Russell & Norvig", "نسخة واحدة فقط", statusIsWarning = true, canRead = false),
)

private val libraryFilters = listOf("الكل", "كتب", "كتب إلكترونية", "كتبي (3)")

@Composable
fun LibraryScreen(
    books: List<BookUi> = sampleBooks,
    onBookClick: (BookUi) -> Unit = {},
    onActionClick: (BookUi) -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = ScreenPadding)
    ) {
        ScreenTitle("المكتبة")

        SearchField(value = query, onValueChange = { query = it })
        Spacer(Modifier.height(ItemSpacing))

        FilterRow(
            filters = libraryFilters,
            selectedIndex = selectedFilter,
            onSelect = { selectedFilter = it }
        )
        Spacer(Modifier.height(ItemSpacing))

        OpeningHoursBanner(hours = "مفتوحة حتى 11:00 م", seats = "84 مقعدًا متاحًا")
        Spacer(Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(ItemSpacing),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(books) { book ->
                BookCard(
                    book = book,
                    onClick = { onBookClick(book) },
                    onActionClick = { onActionClick(book) }
                )
            }
        }
    }
}

@Composable
private fun SearchField(value: String, onValueChange: (String) -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(fontSize = 15.sp, color = TextColor),
        cursorBrush = SolidColor(PrimaryBlue),
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp),
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(WhiteColor)
                    .border(1.dp, BorderColor, shape)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text("ابحث عن كتاب أو مؤلف", fontSize = 15.sp, color = HintColor)
                }
                innerTextField()
            }
        }
    )
}

@Composable
private fun FilterRow(
    filters: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        filters.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Surface(
                onClick = { onSelect(index) },
                shape = RoundedCornerShape(50),
                color = if (selected) PrimaryBlue else WhiteColor,
                border = if (selected) null else BorderStroke(1.dp, BorderColor)
            ) {
                Text(
                    text = label,
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) WhiteColor else PrimaryBlue,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun OpeningHoursBanner(hours: String, seats: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(TabsBg)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(hours, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextColor)
        Text(seats, fontSize = 13.sp, color = HintColor)
    }
}

@Composable
private fun BookCard(
    book: BookUi,
    onClick: () -> Unit,
    onActionClick: () -> Unit
) {
    val rtlText = TextStyle(textDirection = TextDirection.Rtl)

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = WhiteColor,
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookCover(available = book.canRead)
            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextColor,
                    style = rtlText
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = book.author,
                    fontSize = 14.sp,
                    color = HintColor,
                    style = rtlText
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = book.status,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (book.statusIsWarning) WarningRed else SuccessGreen,
                    style = rtlText
                )
            }

            Spacer(Modifier.width(8.dp))
            BookActionButton(
                text = if (book.canRead) "قراءة" else "حجز",
                filled = book.canRead,
                onClick = onActionClick
            )
        }
    }
}

@Composable
private fun BookCover(available: Boolean) {
    Box(
        modifier = Modifier
            .size(width = 50.dp, height = 70.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (available) PrimaryBlue else PrimaryBlue.copy(alpha = 0.78f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.MenuBook,
            contentDescription = null,
            tint = WhiteColor,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun BookActionButton(text: String, filled: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (filled) PrimaryBlue else ChipBg
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = if (filled) WhiteColor else PrimaryBlue,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
        )
    }
}
@androidx.compose.ui.tooling.preview.Preview
@Composable
fun LibraryScreenPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        LibraryScreen()
    }
}
