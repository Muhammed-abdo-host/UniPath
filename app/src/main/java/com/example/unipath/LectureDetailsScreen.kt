package com.example.unipath

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LectureDetailsScreen(onBack: () -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(ScreenPadding)
    ) {
        // العنوان وزرار الرجوع
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                onClick = onBack,
                shape = RoundedCornerShape(14.dp),
                color = WhiteColor,
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = localizedUiText(androidx.compose.ui.platform.LocalContext.current, "رجوع"),
                    tint = TextColor,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Text("تفاصيل المحاضرة", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextColor)
        }
        Spacer(Modifier.height(20.dp))

        // الكارت الأزرق
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = PrimaryBlue
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("CS231", color = WhiteColor, fontSize = 14.sp)
                Spacer(Modifier.height(10.dp))
                Text("هياكل البيانات", color = WhiteColor, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))
                Text("د. محمد وجدي", color = WhiteColor, fontSize = 16.sp)
            }
        }
        Spacer(Modifier.height(16.dp))

        // كارت التفاصيل
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = WhiteColor,
            border = BorderStroke(1.dp, BorderColor)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                InfoRow(Icons.Outlined.Schedule, "الوقت", "10:00 ص – 11:30 ص")
                HorizontalDivider(color = BorderColor)
                InfoRow(Icons.Outlined.DateRange, "اليوم", "الأربعاء، 23 أكتوبر")
                HorizontalDivider(color = BorderColor)
                InfoRow(Icons.Outlined.LocationOn, "المكان", "قاعة B203 · مبنى B · الدور الثاني")
                HorizontalDivider(color = BorderColor)
                InfoRow(Icons.Outlined.Person, "الحالة", "قائمة في موعدها")
            }
        }
        Spacer(Modifier.height(24.dp))

        Text("عن المادة", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
        Spacer(Modifier.height(8.dp))
        Text(
            "تُعد هياكل البيانات والخوارزميات أساس علوم الحاسب وتطوير البرمجيات. تتناول المحاضرة بناء حلول قابلة للتوسع وسهلة الصيانة وفعّالة في استهلاك الموارد.",
            fontSize = 15.sp,
            lineHeight = 26.sp,
            color = HintColor
        )
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = PrimaryBlue)
        Spacer(Modifier.width(14.dp))
        Column {
            Text(label, fontSize = 13.sp, color = HintColor)
            Spacer(Modifier.height(4.dp))
            Text(value, fontSize = 16.sp, color = TextColor)
        }
    }
}

// ===================== Preview =====================
@Preview
@Composable
fun LectureDetailsScreenPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = BackgroundColor) {
                LectureDetailsScreen()
            }
        }
    }
}
