package com.example.unipath

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val ONBOARDING_PAGE_COUNT = 3

@Composable
fun UniPathSplashScreen() {
    Column(
        modifier = Modifier.fillMaxSize().background(BackgroundColor).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(shape = RoundedCornerShape(28.dp), color = ChipBg) {
            Icon(Icons.Outlined.School, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.padding(22.dp).size(44.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("UniPath", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = TextColor)
        Text(stringResource(R.string.app_tagline), color = HintColor)
        Spacer(Modifier.height(24.dp))
        CircularProgressIndicator(color = PrimaryBlue, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
    }
}

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    BackHandler(enabled = page > 0) { page-- }

    Column(
        modifier = Modifier.fillMaxSize().background(BackgroundColor).padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onFinish, modifier = Modifier.heightIn(min = 44.dp)) {
                Text(stringResource(R.string.onboarding_skip), color = HintColor)
            }
        }

        OnboardingIllustration(page, Modifier.fillMaxWidth().weight(1f).heightIn(min = 230.dp, max = 340.dp))

        Text(
            text = stringResource(when (page) {
                0 -> R.string.onboarding_title_one
                1 -> R.string.onboarding_title_two
                else -> R.string.onboarding_title_three
            }),
            modifier = Modifier.fillMaxWidth(),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextColor,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(when (page) {
                0 -> R.string.onboarding_body_one
                1 -> R.string.onboarding_body_two
                else -> R.string.onboarding_body_three
            }),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            fontSize = 15.sp,
            lineHeight = 25.sp,
            color = HintColor,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(ONBOARDING_PAGE_COUNT) { index ->
                Surface(
                    modifier = Modifier.size(width = if (page == index) 24.dp else 8.dp, height = 8.dp),
                    shape = CircleShape,
                    color = if (page == index) PrimaryBlue else BorderColor
                ) {}
            }
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { if (page < ONBOARDING_PAGE_COUNT - 1) page++ else onFinish() },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
        ) {
            Text(
                stringResource(if (page < ONBOARDING_PAGE_COUNT - 1) R.string.onboarding_next else R.string.onboarding_start),
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun OnboardingIllustration(page: Int, modifier: Modifier = Modifier) {
    val featureIcons = when (page) {
        0 -> listOf(Icons.Outlined.CalendarMonth, Icons.Outlined.BarChart, Icons.Outlined.Assignment, Icons.Outlined.LibraryBooks)
        1 -> listOf(Icons.Outlined.Notifications, Icons.Outlined.Campaign, Icons.Outlined.CalendarMonth, Icons.Outlined.Assignment)
        else -> listOf(Icons.Outlined.LibraryBooks, Icons.Outlined.Star, Icons.Outlined.Search, Icons.Outlined.School)
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        Surface(
            modifier = Modifier.size(238.dp),
            shape = RoundedCornerShape(42.dp),
            color = ChipBg
        ) {
            Box(contentAlignment = Alignment.Center) {
                Surface(shape = CircleShape, color = WhiteColor, modifier = Modifier.size(112.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.School, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(54.dp))
                    }
                }
            }
        }
        FeatureBubble(featureIcons[0], Modifier.align(Alignment.TopStart).padding(start = 22.dp, top = 32.dp))
        FeatureBubble(featureIcons[1], Modifier.align(Alignment.TopEnd).padding(end = 22.dp, top = 48.dp))
        FeatureBubble(featureIcons[2], Modifier.align(Alignment.BottomStart).padding(start = 24.dp, bottom = 42.dp))
        FeatureBubble(featureIcons[3], Modifier.align(Alignment.BottomEnd).padding(end = 22.dp, bottom = 30.dp))
    }
}

@Composable
private fun FeatureBubble(icon: ImageVector, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.size(58.dp),
        shape = RoundedCornerShape(19.dp),
        color = WhiteColor,
        shadowElevation = 4.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(27.dp))
        }
    }
}
