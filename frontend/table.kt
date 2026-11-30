package com.example.myapplication3

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class ScheduleItem(
    val time: String,
    val title: String,
    val details: String,
    val cancelled: Boolean = false
)

private val weekDays = listOf(
    "أحد" to "20", "اثنين" to "21", "ثلاثاء" to "22", "أربعاء" to "23",
    "خميس" to "24", "جمعة" to "25", "سبت" to "26"
)

private val wednesdayLectures = listOf(
    ScheduleItem("8:00 ص", "هياكل البيانات", "د. أحمد سمير · قاعة B203"),
    ScheduleItem("10:00 ص", "تصميم واجهات المستخدم", "د. سارة علي · معمل 2"),
    ScheduleItem("12:00 م", "نظم قواعد البيانات", "قاعة A101 · السبب: اجتماع أعضاء هيئة التدريس", true),
    ScheduleItem("2:00 م", "شبكات الحاسب", "د. ياسر محمد · قاعة C305")
)

@Composable
fun ScheduleScreen(onLectureClick: () -> Unit = {}) {
    var selectedDay by remember { mutableIntStateOf(3) }
    val lectures = if (selectedDay == 3) wednesdayLectures else emptyList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = ScreenPadding)
    ) {
        ScreenTitle("الجدول")
        Text("الأسبوع 43 · 20 – 26 أكتوبر", color = HintColor, fontSize = 15.sp)
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            weekDays.forEachIndexed { index, (name, number) ->
                val selected = index == selectedDay
                val textColor = if (selected) WhiteColor else TextColor
                Surface(
                    onClick = { selectedDay = index },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) PrimaryBlue else WhiteColor,
                    border = BorderStroke(1.dp, if (selected) PrimaryBlue else BorderColor)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(name, fontSize = 11.sp, color = textColor, maxLines = 1)
                        Spacer(Modifier.height(8.dp))
                        Text(number, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor)
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))

        if (lectures.isEmpty()) {
            Text("لا توجد محاضرات مسجلة", color = HintColor)
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(lectures) { lecture -> ScheduleRow(lecture, onLectureClick) }
        }
    }
}

@Composable
private fun ScheduleRow(item: ScheduleItem, onClick: () -> Unit) {
    val red = Color(0xFFB3261E)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !item.cancelled, onClick = onClick)
    ) {
        Text(
            item.time,
            fontSize = 14.sp,
            color = HintColor,
            modifier = Modifier
                .width(70.dp)
                .padding(top = 18.dp)
        )
        Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(20.dp),
            color = if (item.cancelled) Color(0xFFFFF0EF) else WhiteColor,
            border = BorderStroke(1.dp, if (item.cancelled) Color(0xFFF2C4C0) else BorderColor)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        item.title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextColor,
                        modifier = Modifier.weight(1f)
                    )
                    if (item.cancelled) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = WhiteColor,
                            border = BorderStroke(1.dp, Color(0xFFF2C4C0))
                        ) {
                            Text(
                                "ملغاة",
                                color = red,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(item.details, fontSize = 14.sp, color = HintColor)
            }
        }
    }
}

@Preview
@Composable
fun ScheduleScreenPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = BackgroundColor) {
                ScheduleScreen()
            }
        }
    }
}

