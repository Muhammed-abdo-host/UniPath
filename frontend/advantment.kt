package com.example.myapplication3

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class AnnouncementUi(
    val category: String,
    val title: String,
    val body: String,
    val footer: String = ""
)

private val sampleAnnouncements = listOf(
    AnnouncementUi(
        "أكاديمي",
        "صدر جدول امتحانات منتصف الفصل",
        "تم اعتماد جداول امتحانات منتصف الفصل الدراسي. يمكنك مراجعة مواعيد امتحاناتك وأرقام القاعات من صفحة الجدول، وفي حال وجود تعارض يرجى التواصل مع شؤون الطلاب.",
        "12 مايو 2026 · الإدارة"
    ),
    AnnouncementUi("الجامعة", "إجازة رسمية", "تغلق الجامعة يوم 18 مايو بمناسبة الإجازة الرسمية."),
    AnnouncementUi("المكتبة", "مواعيد جديدة للمكتبة", "تبدأ مواعيد التشغيل الجديدة للمكتبة هذا الأسبوع."),
    AnnouncementUi("مركز الوظائف", "فرص تدريب جديدة", "تفاصيل فرص التدريب متاحة في مركز الوظائف.")
)

@Composable
fun AnnouncementsScreen() {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("الكل") }
    var expandedTitle by remember { mutableStateOf<String?>(sampleAnnouncements.first().title) }

    val shown = sampleAnnouncements.filter {
        (filter == "الكل" || it.category == filter) &&
                (it.title.contains(query) || it.body.contains(query))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = ScreenPadding)
    ) {
        ScreenTitle("الإعلانات")
        Text("أحدث أخبار جامعتك", color = HintColor, fontSize = 15.sp)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("ابحث في الإعلانات", color = HintColor) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = WhiteColor,
                unfocusedContainerColor = WhiteColor,
                focusedBorderColor = PrimaryBlue,
                unfocusedBorderColor = BorderColor
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("الكل", "أكاديمي", "الجامعة", "المكتبة").forEach { label ->
                val selected = label == filter
                Surface(
                    onClick = { filter = label },
                    shape = RoundedCornerShape(50),
                    color = if (selected) PrimaryBlue else WhiteColor,
                    border = BorderStroke(1.dp, if (selected) PrimaryBlue else BorderColor)
                ) {
                    Text(
                        label,
                        color = if (selected) WhiteColor else TextColor,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(shown) { item ->
                val expanded = item.title == expandedTitle
                AnnouncementCard(item, expanded) {
                    expandedTitle = if (expanded) null else item.title
                }
            }
        }
    }
}

@Composable
private fun AnnouncementCard(item: AnnouncementUi, expanded: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = WhiteColor,
        border = BorderStroke(1.dp, if (expanded) PrimaryBlue else BorderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = ChipBg, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        item.category,
                        color = PrimaryBlue,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Icon(
                    if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = HintColor
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(item.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
            Spacer(Modifier.height(6.dp))
            Text(
                item.body,
                fontSize = 15.sp,
                lineHeight = 24.sp,
                color = if (expanded) TextColor else HintColor,
                maxLines = if (expanded) Int.MAX_VALUE else 1
            )
            if (expanded && item.footer.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(item.footer, fontSize = 13.sp, color = HintColor)
            }
        }
    }
}

// ===================== Previews =====================
@Composable
private fun PreviewFrame(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = BackgroundColor) {
                content()
            }
        }
    }
}

@Preview
@Composable
fun AnnouncementsScreenPreview() {
    PreviewFrame { AnnouncementsScreen() }
}

