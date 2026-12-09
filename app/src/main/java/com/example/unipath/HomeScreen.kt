package com.example.unipath

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    onGrades: () -> Unit = {},
    onAssignments: () -> Unit = {},
    onAnnouncements: () -> Unit = {},
    onLecture: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(ScreenPadding)
    ) {
        // الترحيب والإشعارات
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("صباح الخير، محمد", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextColor)
                Text("الأربعاء، 23 أكتوبر", fontSize = 14.sp, color = HintColor)
            }
            BadgedBox(
                badge = { Badge(containerColor = Color(0xFFC62828), contentColor = WhiteColor) { Text("4") } }
            ) {
                HomeCard {
                    Icon(
                        Icons.Outlined.Notifications,
                        contentDescription = localizedUiText(androidx.compose.ui.platform.LocalContext.current, "الإشعارات"),
                        tint = TextColor,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))

        // الاختصارات
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Shortcut(Icons.Outlined.BarChart, "الدرجات", Modifier.weight(1f).tappable(onGrades))
            Shortcut(Icons.Outlined.Assignment, "الواجبات", Modifier.weight(1f).tappable(onAssignments))
            Shortcut(Icons.Outlined.Campaign, "الإعلانات", Modifier.weight(1f).tappable(onAnnouncements))
            Shortcut(Icons.Outlined.Search, "المفقودات", Modifier.weight(1f))
        }
        Spacer(Modifier.height(18.dp))

        // الأرقام
        HomeCard(Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(vertical = 20.dp)) {
                Stat("3", "محاضرات", Modifier.weight(1f))
                Stat("2", "مهام", Modifier.weight(1f))
                Stat("1", "واجب", Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(24.dp))

        SectionTitle("محاضرتك القادمة")
        HomeCard(Modifier.fillMaxWidth().tappable(onLecture)) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("CS231", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                    Surface(color = ChipBg, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            "تبدأ بعد 45 دقيقة",
                            color = PrimaryBlue,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("هياكل البيانات", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
                Spacer(Modifier.height(8.dp))
                Text("10:00 ص – 11:50 ص · قاعة B205", fontSize = 14.sp, color = HintColor)
                Text("د. سارة أحمد", fontSize = 14.sp, color = HintColor)
            }
        }
        Spacer(Modifier.height(24.dp))

        SectionTitle("آخر إعلان")
        HomeCard(Modifier.fillMaxWidth().tappable(onAnnouncements)) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("صدر جدول امتحانات منتصف الفصل", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextColor)
                Spacer(Modifier.height(8.dp))
                Text("تم اعتماد الجداول، راجع مواعيدك وقاعاتك.", fontSize = 14.sp, color = HintColor)
                Spacer(Modifier.height(6.dp))
                Text("منذ 10 دقائق", fontSize = 14.sp, color = HintColor)
            }
        }
    }
}

// يخلي الكارت يتضغط
private fun Modifier.tappable(onClick: () -> Unit): Modifier =
    this.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick)

@Composable
private fun HomeCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = WhiteColor,
        border = BorderStroke(1.dp, BorderColor),
        content = content
    )
}

@Composable
private fun Shortcut(icon: ImageVector, label: String, modifier: Modifier) {
    HomeCard(modifier) {
        Column(
            modifier = Modifier.padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = PrimaryBlue)
            Spacer(Modifier.height(12.dp))
            Text(label, fontSize = 12.sp, color = TextColor, maxLines = 1)
        }
    }
}

@Composable
private fun Stat(number: String, label: String, modifier: Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(number, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
        Text(label, fontSize = 14.sp, color = HintColor)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
    Spacer(Modifier.height(12.dp))
}

// ===================== Preview =====================
@Preview
@Composable
fun HomeScreenPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = BackgroundColor) {
                HomeScreen()
            }
        }
    }
}\n