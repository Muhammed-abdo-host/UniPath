package com.example.unipath

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class GradeItem(val title: String, val score: Int, val total: Int)

private val grades = listOf(
    GradeItem("الميدتيرم الأول (E1)", 17, 30),
    GradeItem("الميدتيرم الثاني (E2)", 19, 30),
    GradeItem("المعمل", 28, 30),
    GradeItem("الامتحان النهائي", 55, 60)
)

@Composable
fun GradeDetailsScreen(onBack: () -> Unit = {}) {
    val score = grades.sumOf { it.score }
    val total = grades.sumOf { it.total }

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
            Column {
                Text("الرؤية الحاسوبية", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextColor)
                Text(
                    "AI230 · 3 ساعات معتمدة",
                    fontSize = 14.sp,
                    color = HintColor,
                    style = TextStyle(textDirection = TextDirection.Rtl)
                )
            }
        }
        Spacer(Modifier.height(28.dp))

        GradeCircle(
            letter = "B",
            progress = score.toFloat() / total,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(24.dp))

        // المجموع
        Surface(
            color = ChipBg,
            shape = RoundedCornerShape(50),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                stringResource(R.string.grade_total, score.toString(), total.toString()),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextColor,
                modifier = Modifier.padding(horizontal = 26.dp, vertical = 12.dp)
            )
        }
        Spacer(Modifier.height(24.dp))

        grades.forEach { item ->
            GradeCard(item)
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun GradeCircle(letter: String, progress: Float, modifier: Modifier = Modifier) {
    val trackColor = ChipBg
    val progressColor = PrimaryBlue

    Box(modifier = modifier.size(180.dp), contentAlignment = Alignment.Center) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            val width = 16.dp.toPx()
            drawArc(trackColor, 0f, 360f, useCenter = false, style = Stroke(width))
            drawArc(
                progressColor,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = Stroke(width, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(letter, fontSize = 48.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
            Text("${(progress * 100).toInt()}%", fontSize = 15.sp, color = HintColor)
        }
    }
}

@Composable
private fun GradeCard(item: GradeItem) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = WhiteColor,
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(item.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextColor)
                Text("${item.score} / ${item.total}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextColor)
            }
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(ChipBg)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(item.score.toFloat() / item.total)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(5.dp))
                        .background(PrimaryBlue)
                )
            }
        }
    }
}

// ===================== Preview =====================
@Preview
@Composable
fun GradeDetailsScreenPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = BackgroundColor) {
                GradeDetailsScreen()
            }
        }
    }
}
