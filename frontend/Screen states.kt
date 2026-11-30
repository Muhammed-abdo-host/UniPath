package com.example.myapplication3

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ScreenStatesScreen(onRetry: () -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(ScreenPadding)
    ) {
        Text("حالات الشاشات", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextColor)
        Text("تتكرر في كل شاشة تجلب بيانات", fontSize = 15.sp, color = HintColor)
        Spacer(Modifier.height(20.dp))

        StateCard("1. جاري التحميل") { LoadingState() }

        StateCard("2. لا توجد بيانات") {
            MessageState(
                icon = Icons.Outlined.Notifications,
                title = "لا توجد إشعارات",
                message = "ستظهر هنا إشعاراتك الجديدة."
            )
        }

        StateCard("3. حدث خطأ") {
            MessageState(
                icon = Icons.Outlined.ErrorOutline,
                title = "حدث خطأ ما",
                message = "تعذّر تحميل البيانات، حاول مرة أخرى.",
                iconColor = Color(0xFFB3261E),
                circleColor = Color(0xFFFFF0EF),
                onRetry = onRetry
            )
        }

        StateCard("4. لا يوجد اتصال") {
            MessageState(
                icon = Icons.Outlined.WifiOff,
                title = "لا يوجد اتصال بالإنترنت",
                message = "تأكد من الشبكة ثم حاول مجددًا.",
                onRetry = onRetry
            )
        }
    }
}

@Composable
private fun StateCard(title: String, content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        shape = RoundedCornerShape(20.dp),
        color = WhiteColor,
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
fun LoadingState() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(0.6f, 1f, 0.8f).forEach { width ->
            Box(
                modifier = Modifier
                    .fillMaxWidth(width)
                    .height(18.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(ChipBg)
            )
        }
    }
}

@Composable
fun MessageState(
    icon: ImageVector,
    title: String,
    message: String,
    iconColor: Color = PrimaryBlue,
    circleColor: Color = ChipBg,
    onRetry: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(circleColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
        Spacer(Modifier.height(8.dp))
        Text(message, fontSize = 15.sp, color = HintColor, textAlign = TextAlign.Center)

        if (onRetry != null) {
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("إعادة المحاولة", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ===================== Preview =====================
@Preview
@Composable
fun ScreenStatesScreenPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = BackgroundColor) {
                ScreenStatesScreen()
            }
        }
    }
}
