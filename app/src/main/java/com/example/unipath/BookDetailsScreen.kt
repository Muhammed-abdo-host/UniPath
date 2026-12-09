package com.example.unipath

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BookDetailsScreen(
    onBack: () -> Unit = {},
    onRead: () -> Unit = {},
    onReserve: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(ScreenPadding)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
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
                Text("تفاصيل الكتاب", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextColor)
            }
            Spacer(Modifier.height(20.dp))

            // الغلاف وبيانات الكتاب
            Row {
                Box(
                    modifier = Modifier
                        .size(width = 120.dp, height = 165.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(PrimaryBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.MenuBook,
                        contentDescription = null,
                        tint = WhiteColor,
                        modifier = Modifier.size(48.dp)
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Clean Code", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextColor)
                    Spacer(Modifier.height(8.dp))
                    Text("دليل لحرفية البرمجيات الرشيقة", fontSize = 13.sp, color = HintColor)
                    Spacer(Modifier.height(8.dp))
                    Text("Robert C. Martin", fontSize = 17.sp, color = TextColor)
                    Spacer(Modifier.height(8.dp))
                    Text("التقييم 4.8 من 5 (428 تقييم)", fontSize = 13.sp, color = HintColor)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BookTag("برمجة")
                        BookTag("هندسة برمجيات")
                    }
                }
            }
            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("عن الكتاب", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
                BookTag("مقرر CS-304")
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "حتى الكود السيئ قد يعمل، لكن الكود غير النظيف قد يعطّل فريق التطوير بالكامل. يعرض الكتاب مبادئ وممارسات عملية لكتابة كود واضح وسهل الصيانة.",
                fontSize = 15.sp,
                lineHeight = 26.sp,
                color = HintColor
            )
            Spacer(Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BookInfo("الناشر", "Prentice Hall", Modifier.weight(1f))
                BookInfo("سنة النشر", "2008", Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BookInfo("عدد الصفحات", "464 صفحة", Modifier.weight(1f))
                BookInfo("اللغة", "الإنجليزية", Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(14.dp))

        // الأزرار اللي تحت
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onRead,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            ) {
                Text("قراءة PDF", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onReserve,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ChipBg, contentColor = PrimaryBlue),
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            ) {
                Text("حجز نسخة ورقية", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BookTag(text: String) {
    Surface(color = ChipBg, shape = RoundedCornerShape(10.dp)) {
        Text(
            text,
            color = PrimaryBlue,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun BookInfo(label: String, value: String, modifier: Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = WhiteColor,
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, fontSize = 14.sp, color = HintColor)
            Spacer(Modifier.height(8.dp))
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextColor)
        }
    }
}

// ===================== Preview =====================
@Preview
@Composable
fun BookDetailsScreenPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = BackgroundColor) {
                BookDetailsScreen()
            }
        }
    }
}
