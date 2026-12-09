package com.example.unipath

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

@Composable
fun ApiDetailScreen(
    type: String,
    id: Long,
    onBack: () -> Unit,
    onPickFile: () -> Unit = {},
    onSubmitFile: () -> Unit = {},
    onReadPdf: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var refresh by remember { mutableIntStateOf(0) }
    val endpoint = when (type) {
        "lecture" -> "lectures/$id"
        "announcement" -> "announcements/$id"
        "book" -> "books/$id"
        "event" -> "events/$id"
        "assignment" -> "assignments/$id"
        else -> "courses/$id/grades"
    }
    val viewModel: ApiResourceViewModel = viewModel(key = "detail:$endpoint", factory = ApiResourceViewModel.factory(context))
    val loadState by viewModel.state.collectAsStateWithLifecycle()
    val item = loadState.payload?.optJSONObject("data")
    val error = loadState.error
    val loading = loadState.loading
    var actionMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(endpoint, refresh) {
        viewModel.load(endpoint)
    }

    val course = item?.optJSONObject("course")
    val title = when (type) {
        "lecture" -> "تفاصيل المحاضرة"
        "grade" -> "تفاصيل المادة"
        "book" -> "الكتاب"
        "event" -> "تفاصيل الفعالية"
        "assignment" -> "تفاصيل الواجب"
        "announcement" -> "الإعلان"
        else -> "التفاصيل"
    }
    val isRegistered = item?.optBoolean("is_registered") == true
    val isReserved = item?.optBoolean("is_reserved") == true
    val seatsLeft = item?.optInt("seats_left")
    val hasSubmission = (item?.optJSONArray("submissions")?.length() ?: 0) > 0

    Column(Modifier.fillMaxSize().padding(horizontal = ScreenPadding)) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = localizedUiText(context, "رجوع")) }
            Text(title, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = TextColor)
        }
        when {
            loading -> Box(Modifier.fillMaxWidth().padding(42.dp), contentAlignment = androidx.compose.ui.Alignment.Center) { CircularProgressIndicator(color = PrimaryBlue) }
            error != null -> Column {
                Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
                TextButton(onClick = { refresh++ }) { Text("إعادة المحاولة") }
            }
            item != null -> ReferenceDetailBody(type, item, course, hasSubmission, onPickFile, Modifier.weight(1f).fillMaxWidth())
        }
        actionMessage?.let { Text(it, color = PrimaryBlue, modifier = Modifier.padding(vertical = 6.dp)) }
        val pdfPath = item?.optString("pdf_path")?.takeUnless { it.isBlank() || it == "null" }
        if (type == "book" && pdfPath != null) {
            OutlinedButton(onClick = { onReadPdf(pdfPath) }, modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) { Text("قراءة PDF") }
        }
        if (!loading && error == null) when (type) {
            "book" -> Button(
                enabled = !isReserved && (item?.optInt("available_copies", 1) ?: 1) > 0,
                onClick = {
                    scope.launch {
                        runCatching { withContext(Dispatchers.IO) { ApiClient.post("books/$id/reserve", JSONObject(), context) } }
                            .onSuccess { actionMessage = "تم حجز الكتاب."; refresh++ }
                            .onFailure { actionMessage = it.message ?: "تعذر حجز الكتاب." }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
            ) { Text(when { isReserved -> "تم حجز هذا الكتاب"; (item?.optInt("available_copies", 1) ?: 1) == 0 -> "لا توجد نسخ متاحة"; else -> "حجز نسخة ورقية" }) }
            "event" -> Button(
                enabled = isRegistered || (seatsLeft ?: 1) > 0,
                onClick = {
                    scope.launch {
                        runCatching { withContext(Dispatchers.IO) {
                            if (isRegistered) ApiClient.delete("events/$id/register", context)
                            else ApiClient.post("events/$id/register", JSONObject(), context)
                        } }.onSuccess { actionMessage = if (isRegistered) "تم إلغاء التسجيل." else "تم التسجيل."; refresh++ }
                            .onFailure { actionMessage = it.message ?: "تعذر تحديث التسجيل." }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
            ) { Text(when { isRegistered -> "إلغاء التسجيل"; seatsLeft == 0 -> "اكتملت المقاعد"; else -> "التسجيل في الفعالية" }) }
            "assignment" -> Button(onClick = onSubmitFile, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)) { Text(if (hasSubmission) "تحديث التسليم" else "تسليم الواجب") }
        }
    }
}

@Composable
private fun DetailCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), color = WhiteColor, shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = TextColor, fontSize = 16.sp)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun DetailValue(label: String, value: String) {
    if (value.isNotBlank() && value != "null") {
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = HintColor)
            Text(value, color = TextColor, fontWeight = FontWeight.Medium)
        }
    }
}

internal fun formatUiDate(value: String): String {
    val rawDate = value.substringBefore('T').takeIf { it.isNotBlank() && it != "null" } ?: return ""
    val date = runCatching {
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply { isLenient = false }.parse(rawDate)
    }.getOrNull() ?: return rawDate
    return java.text.SimpleDateFormat("EEEE، d MMMM yyyy", java.util.Locale("ar", "EG")).format(date)
}

internal fun formatUiTime(value: String): String {
    val rawTime = value.substringAfter('T', value).substringBefore('Z').take(8).takeIf { it.isNotBlank() && it != "null" } ?: return ""
    val pattern = if (rawTime.length == 5) "HH:mm" else "HH:mm:ss"
    val time = runCatching { java.text.SimpleDateFormat(pattern, java.util.Locale.US).apply { isLenient = false }.parse(rawTime) }.getOrNull() ?: return rawTime
    return java.text.SimpleDateFormat("h:mm a", java.util.Locale("ar", "EG")).format(time)
}

internal fun formatUiDateTime(value: String): String {
    if (value.isBlank() || value == "null") return ""
    val date = formatUiDate(value)
    val time = formatUiTime(value)
    return listOf(date, time).filter { it.isNotBlank() }.joinToString(" · ")
}

internal fun readableDetailStatus(status: String): String = when (status.lowercase()) {
    "cancelled", "canceled" -> "ملغاة"
    "scheduled", "open" -> "قائمة"
    "pending", "under_review" -> "قيد المراجعة"
    "approved", "accepted" -> "مقبول"
    "rejected", "declined" -> "مرفوض"
    "submitted" -> "تم التسليم"
    "graded", "completed" -> "تم التقييم"
    else -> status
}\n