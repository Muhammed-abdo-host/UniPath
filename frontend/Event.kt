package com.example.myapplication3

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class EventUi(
    val day: String,
    val month: String,
    val tags: List<String>,
    val title: String,
    val details: String
)

private val sampleEvents = listOf(
    EventUi("20", "مايو", listOf("تقنية", "دخول مجاني"), "ندوة: الذكاء الاصطناعي في التعليم", "10:00 ص – 11:30 ص · المدرج الرئيسي"),
    EventUi("21", "مايو", listOf("وظائف", "+50 شركة"), "ملتقى التوظيف 2026", "1:00 م – 5:00 م · مركز الأنشطة الطلابية"),
    EventUi("22", "مايو", listOf("تقنية", "دخول مجاني"), "مسابقة البرمجة", "9:00 ص – 4:00 م · معمل تورينج، غرفة 302"),
    EventUi("23", "مايو", listOf("أبحاث", "دخول مجاني"), "ندوة الأبحاث العلمية", "11:00 ص – 3:00 م · قاعة أعضاء هيئة التدريس"),
)

@Composable
fun EventsScreen(
    events: List<EventUi> = sampleEvents,
    onEventClick: (EventUi) -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = ScreenPadding)
    ) {
        ScreenTitle("الفعاليات")

        SegmentedTabs(
            items = listOf("القادمة", "فعالياتي"),
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it }
        )
        Spacer(Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(ItemSpacing),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(events) { event ->
                EventCard(event, onClick = { onEventClick(event) })
            }
        }
    }
}

@Composable
private fun SegmentedTabs(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(TabsBg)
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Surface(
                onClick = { onSelect(index) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                color = if (selected) WhiteColor else Color.Transparent,
                shadowElevation = if (selected) 2.dp else 0.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        fontSize = 16.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) PrimaryBlue else HintColor
                    )
                }
            }
        }
    }
}

@Composable
private fun EventCard(event: EventUi, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = WhiteColor,
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DateBadge(day = event.day, month = event.month)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    event.tags.forEach { Tag(it) }
                }
                Spacer(Modifier.height(8.dp))
                Text(event.title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextColor)
                Spacer(Modifier.height(6.dp))
                Text(event.details, fontSize = 14.sp, color = HintColor)
            }
        }
    }
}

@Composable
private fun DateBadge(day: String, month: String) {
    Column(
        modifier = Modifier
            .size(width = 72.dp, height = 76.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(PrimaryBlue),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(day, color = WhiteColor, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(month, color = WhiteColor, fontSize = 14.sp)
    }
}

@Composable
private fun Tag(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ChipBg)
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(text, color = PrimaryBlue, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ===================== Preview =====================
@Preview
@Composable
fun EventsScreenPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = BackgroundColor) {
                EventsScreen()
            }
        }
    }
}
