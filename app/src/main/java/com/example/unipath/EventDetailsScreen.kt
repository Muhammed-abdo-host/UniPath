package com.example.unipath

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EventDetailsScreen(onBack: () -> Unit = {}, onRegister: () -> Unit = {}) {
    Column(modifier = Modifier.fillMaxSize()) {
        // المحتوى اللي بيتحرك
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(ScreenPadding)
        ) {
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
                Text("تفاصيل الفعالية", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextColor)
            }
            Spacer(Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(PrimaryBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.StarBorder,
                    contentDescription = null,
                    tint = WhiteColor,
                    modifier = Modifier.size(64.dp)
                )
            }
            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DetailTag("ندوة أكاديمية")
                DetailTag("دخول مجاني")
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "ندوة: الذكاء الاصطناعي في التعليم",
                fontSize = 24.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                color = TextColor
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "كيف تعيد النماذج التوليدية وأنظمة التدريس الذكية تشكيل التعليم العالي.",
                fontSize = 15.sp,
                lineHeight = 26.sp,
                color = HintColor
            )
            Spacer(Modifier.height(16.dp))

            DetailCard {
                DetailRow(Icons.Outlined.DateRange, "الأربعاء 20 مايو 2026", "10:00 ص – 11:30 ص")
                Spacer(Modifier.height(18.dp))
                DetailRow(Icons.Outlined.LocationOn, "المدرج الرئيسي", "مبنى B · ساحة العلوم")
            }
            Spacer(Modifier.height(14.dp))

            DetailCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("240 من 300 مسجّل", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextColor)
                    Text("متبقي 60 مقعدًا", fontSize = 14.sp, color = TextColor)
                }
                Spacer(Modifier.height(14.dp))
                // شريط المقاعد (240 من 300)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(ChipBg)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(240f / 300f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(5.dp))
                            .background(PrimaryBlue)
                    )
                }
            }
            Spacer(Modifier.height(24.dp))

            Text("عن الفعالية", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
            Spacer(Modifier.height(8.dp))
            Text(
                "حوار معمّق مع باحثين وخبراء من مختبرات الذكاء الاصطناعي حول خوارزميات التعلم التكيفي والمساعدات الذكية داخل الجامعات، يليه نقاش مفتوح وضيافة.",
                fontSize = 15.sp,
                lineHeight = 26.sp,
                color = HintColor
            )
        }

        // الشريط الثابت تحت
        Surface(color = WhiteColor, shadowElevation = 8.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(ScreenPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("الدخول", fontSize = 13.sp, color = HintColor)
                    Text("مجاني للطلاب", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextColor)
                }
                Button(
                    onClick = onRegister,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    modifier = Modifier.height(54.dp)
                ) {
                    Text("سجّل الآن", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DetailTag(text: String) {
    Surface(color = ChipBg, shape = RoundedCornerShape(12.dp)) {
        Text(
            text,
            color = PrimaryBlue,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun DetailCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = WhiteColor,
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(modifier = Modifier.padding(18.dp), content = content)
    }
}

@Composable
private fun DetailRow(icon: ImageVector, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = PrimaryBlue)
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextColor)
            Text(subtitle, fontSize = 14.sp, color = HintColor)
        }
    }
}

// ===================== Preview =====================
@Preview
@Composable
fun EventDetailsScreenPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = BackgroundColor) {
                EventDetailsScreen()
            }
        }
    }
}
