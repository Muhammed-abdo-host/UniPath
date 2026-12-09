package com.example.unipath

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AssignmentDetailsScreen(
    onBack: () -> Unit = {},
    onPickFile: () -> Unit = {},
    onSubmit: () -> Unit = {}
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
                Text("تفاصيل الواجب", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextColor)
            }
            Spacer(Modifier.height(22.dp))

            Text("AI201 · تعلم الآلة", fontSize = 14.sp, color = PrimaryBlue)
            Spacer(Modifier.height(8.dp))
            Text("معمل الشبكات العصبية 3", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextColor)
            Spacer(Modifier.height(18.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoBox("موعد التسليم", "غدًا 11:59 م", Modifier.weight(1f))
                InfoBox("الدرجة", "50 (15%)", Modifier.weight(1f))
            }
            Spacer(Modifier.height(24.dp))

            Text("الوصف", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
            Spacer(Modifier.height(8.dp))
            Text(
                "ابنِ شبكة عصبية بسيطة لتصنيف الأرقام المكتوبة بخط اليد، ثم اكتب تقريرًا قصيرًا يشرح النتائج ودقة النموذج.",
                fontSize = 15.sp,
                lineHeight = 26.sp,
                color = HintColor
            )
            Spacer(Modifier.height(24.dp))

            Text("المرفقات (3)", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
            Spacer(Modifier.height(12.dp))
            listOf("تعليمات_المعمل.pdf", "بيانات_التدريب.zip", "نموذج_التقرير.docx").forEach { name ->
                AttachmentRow(name)
                Spacer(Modifier.height(10.dp))
            }

            UploadBox(onClick = onPickFile)
        }
        Spacer(Modifier.height(14.dp))

        Button(
            onClick = onSubmit,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("تسليم الواجب", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun InfoBox(label: String, value: String, modifier: Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = WhiteColor,
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, fontSize = 14.sp, color = HintColor)
            Spacer(Modifier.height(8.dp))
            Text(value, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextColor)
        }
    }
}

@Composable
private fun AttachmentRow(name: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = WhiteColor,
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Description, contentDescription = null, tint = PrimaryBlue)
            Spacer(Modifier.width(12.dp))
            Text(name, fontSize = 15.sp, color = TextColor)
        }
    }
}

@Composable
private fun UploadBox(onClick: () -> Unit) {
    val dashColor = HintColor

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(WhiteColor)
            .drawBehind {
                // الإطار المتقطع
                drawRoundRect(
                    color = dashColor,
                    cornerRadius = CornerRadius(18.dp.toPx()),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f))
                    )
                )
            }
            .clickable(onClick = onClick)
            .padding(vertical = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Outlined.FileUpload, contentDescription = null, tint = PrimaryBlue)
        Spacer(Modifier.height(10.dp))
        Text("اضغط لاختيار ملف التسليم", fontSize = 15.sp, color = PrimaryBlue)
    }
}

// ===================== Preview =====================
@Preview
@Composable
fun AssignmentDetailsScreenPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = BackgroundColor) {
                AssignmentDetailsScreen()
            }
        }
    }
}
