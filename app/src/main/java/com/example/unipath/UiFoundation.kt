package com.example.unipath

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.security.MessageDigest

val PrimaryBlue = Color(0xFF0B2F8F)
val BackgroundColor = Color(0xFFF5F8FF)
val WhiteColor = Color(0xFFFFFFFF)
val TextColor = Color(0xFF151D36)
val HintColor = Color(0xFF78819A)
val BorderColor = Color(0xFFE4E8F1)
val ChipBg = Color(0xFFE7EAFB)
val TabsBg = Color(0xFFEDF1F8)
val WarningRed = Color(0xFFD97706)
val SuccessGreen = Color(0xFF16805D)
val ScreenPadding = 16.dp
val ItemSpacing = 12.dp

val UniPathFont = FontFamily(
    Font(R.font.noto_kufi_arabic_regular, FontWeight.Normal),
    Font(R.font.noto_kufi_arabic_medium, FontWeight.Medium),
    Font(R.font.noto_kufi_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.noto_kufi_arabic_bold, FontWeight.Bold)
)
val UniPathColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = WhiteColor,
    secondary = PrimaryBlue,
    onSecondary = WhiteColor,
    background = BackgroundColor,
    onBackground = TextColor,
    surface = WhiteColor,
    onSurface = TextColor,
    error = Color(0xFFB3261E),
    onError = WhiteColor
)

@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    style: TextStyle = LocalTextStyle.current
) {
    val context = LocalContext.current
    val resourceId = remember(text) {
        uiStringResourceId(context, text)
    }
    val displayText = if (resourceId == 0) text else stringResource(resourceId)

    MaterialText(
        text = displayText,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        textAlign = textAlign,
        lineHeight = lineHeight,
        maxLines = maxLines,
        style = style
    )
}

fun localizedUiText(context: Context, text: String): String {
    val resourceId = uiStringResourceId(context, text)
    return if (resourceId == 0) text else context.getString(resourceId)
}

private fun uiStringResourceId(context: Context, text: String): Int {
    val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray())
    val suffix = digest.take(8).joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
    return context.resources.getIdentifier("ui_text_$suffix", "string", context.packageName)
}

enum class BottomTab(val label: String, val icon: ImageVector) {
    Home("الرئيسية", Icons.Outlined.Home),
    Schedule("الجدول", Icons.Outlined.CalendarMonth),
    Library("المكتبة", Icons.Outlined.LibraryBooks),
    Events("الفعاليات", Icons.Outlined.Star),
    Profile("حسابي", Icons.Outlined.Person)
}

@Composable
fun ScreenTitle(title: String, subtitle: String? = null) {
    Column(Modifier.padding(top = 10.dp, bottom = 16.dp)) {
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextColor)
        if (subtitle != null) {
            Spacer(Modifier.height(4.dp))
            Text(subtitle, fontSize = 14.sp, color = HintColor)
        }
    }
}

@Composable
fun AppBottomBar(selected: BottomTab, onSelect: (BottomTab) -> Unit) {
    val context = LocalContext.current
    NavigationBar(containerColor = WhiteColor, tonalElevation = 0.dp) {
        BottomTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = selected == tab,
                onClick = { onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = localizedUiText(context, tab.label)) },
                label = { Text(tab.label, fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryBlue,
                    selectedTextColor = PrimaryBlue,
                    indicatorColor = WhiteColor,
                    unselectedIconColor = HintColor,
                    unselectedTextColor = HintColor
                )
            )
        }
    }
}

@Composable
fun UniPathCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = WhiteColor,
        border = BorderStroke(1.dp, BorderColor),
        content = { Column(content = content) }
    )
}
