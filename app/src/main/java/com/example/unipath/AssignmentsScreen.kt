package com.example.unipath

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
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

private data class AssignmentUi(
    val course: String,
    val title: String,
    val info: String,
    val status: String,
    val action: String
)

private val assignments = listOf(
    AssignmentUi("AI201 · تعلم الآلة", "معمل الشبكات العصبية 3", "غدًا 11:59 م · 50 درجة", "قريب الموعد", "تسليم"),
    AssignmentUi("MATH241 · التفاضل المتعدد", "مجموعة مسائل 5", "26 أكتوبر · 30 درجة", "قيد التنفيذ", "التفاصيل"),
    AssignmentUi("IS220 · نظم قواعد البيانات", "تصميم قاعدة بيانات SQL", "سُلّم في 20 أكتوبر · 45 درجة", "تم التسليم", "عرض التسليم"),
    AssignmentUi("AI230 · الرؤية الحاسوبية", "تمرين الرؤية الحاسوبية 2", "الدرجة: 94 من 100", "تم التقييم", "الملاحظات")
)

// اسم الفلتر مع الحالة اللي بيعرضها
private val assignmentFilters = listOf(
    "الكل (8)" to null,
    "قريبة الموعد (3)" to "قريب الموعد",
    "تم التسليم (4)" to "تم التسليم",
    "تم التقييم" to "تم التقييم"
)

@Composable
fun AssignmentsScreen(onActionClick: (String) -> Unit = {}) {
    var selected by remember { mutableIntStateOf(0) }
    val status = assignmentFilters[selected].second
    val shown = assignments.filter { status == null || it.status == status }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = ScreenPadding)
    ) {
        Spacer(Modifier.height(16.dp))

        // العنوان والإشعارات
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "الواجبات",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextColor,
                modifier = Modifier.weight(1f)
            )
            BadgedBox(
                badge = { Badge(containerColor = Color(0xFFC62828), contentColor = WhiteColor) { Text("4") } }
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = WhiteColor,
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Icon(
                        Icons.Outlined.Notifications,
                        contentDescription = localizedUiText(androidx.compose.ui.platform.LocalContext.current, "الإشعارات"),
                        tint = TextColor,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        // الفلاتر
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            assignmentFilters.forEachIndexed { index, (label, _) ->
                val isSelected = index == selected
                Surface(
                    onClick = { selected = index },
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) PrimaryBlue else WhiteColor,
                    border = BorderStroke(1.dp, if (isSelected) PrimaryBlue else BorderColor)
                ) {
                    Text(
                        label,
                        color = if (isSelected) WhiteColor else TextColor,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(shown) { item ->
                AssignmentCard(item, onClick = { onActionClick(item.title) })
            }
        }
    }
}

@Composable
private fun AssignmentCard(item: AssignmentUi, onClick: () -> Unit) {
    // لون علامة الحالة: الخلفية والكلام
    val (tagBg, tagText) = when (item.status) {
        "قريب الموعد" -> Color(0xFFFFF4D6) to Color(0xFF8A6100)
        "تم التسليم" -> Color(0xFFE5F4EA) to Color(0xFF1B6E37)
        else -> ChipBg to PrimaryBlue
    }
    val urgent = item.status == "قريب الموعد"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = WhiteColor,
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.course, fontSize = 14.sp, color = PrimaryBlue, modifier = Modifier.weight(1f))
                Surface(color = tagBg, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        item.status,
                        color = tagText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(item.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.info, fontSize = 14.sp, color = HintColor, modifier = Modifier.weight(1f))
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (urgent) PrimaryBlue else ChipBg,
                        contentColor = if (urgent) WhiteColor else PrimaryBlue
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(item.action, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ===================== Preview =====================
@Preview
@Composable
fun AssignmentsScreenPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = BackgroundColor) {
                AssignmentsScreen()
            }
        }
    }
}
