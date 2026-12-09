package com.example.unipath

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private fun JSONObject?.apiArray(): List<JSONObject> {
    val payload = this ?: return emptyList()
    val array = payload.optJSONArray("data") ?: payload.optJSONObject("data")?.optJSONArray("data") ?: JSONArray()
    return (0 until array.length()).mapNotNull(array::optJSONObject)
}

@Composable
fun ReferenceGradesScreen(onNotifications: () -> Unit, onCourseClick: (Long) -> Unit) {
    val context = LocalContext.current
    val viewModel: ApiResourceViewModel = viewModel(key = "reference-grades", factory = ApiResourceViewModel.factory(context))
    val state by viewModel.state.collectAsStateWithLifecycle()
    var refresh by remember { mutableIntStateOf(0) }
    var menuExpanded by remember { mutableStateOf(false) }
    var selectedTerm by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(refresh) { viewModel.load("grades") }

    val allRows = state.payload.apiArray()
    val terms = allRows.map { it.optString("term") }.filter { it.isNotBlank() }.distinct()
    LaunchedEffect(terms) { if (selectedTerm == null) selectedTerm = terms.firstOrNull() }
    val rows = allRows.filter { selectedTerm == null || it.optString("term") == selectedTerm }
    val totalCredits = rows.sumOf { it.optJSONObject("course")?.optInt("credit_hours") ?: 0 }

    Column(Modifier.fillMaxSize().padding(horizontal = ScreenPadding)) {
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("الدرجات", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextColor)
            BadgedBox(badge = { Badge(containerColor = Color(0xFFC62828), contentColor = WhiteColor) { Text("4", fontSize = 9.sp) } }) {
                Surface(onClick = onNotifications, shape = RoundedCornerShape(13.dp), color = WhiteColor, border = BorderStroke(1.dp, BorderColor)) {
                    Icon(Icons.Outlined.Notifications, contentDescription = "الإشعارات", tint = TextColor, modifier = Modifier.padding(9.dp).size(19.dp))
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Box {
            Surface(
                onClick = { menuExpanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(15.dp),
                color = WhiteColor,
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("الفصل الدراسي: ${selectedTerm ?: "—"}", color = TextColor, fontSize = 13.sp)
                    Text("⌄", color = HintColor, fontSize = 18.sp)
                }
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                terms.forEach { term -> DropdownMenuItem(text = { Text(term) }, onClick = { selectedTerm = term; menuExpanded = false }) }
            }
        }
        Spacer(Modifier.height(10.dp))
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = WhiteColor, border = BorderStroke(1.dp, BorderColor)) {
            Row(Modifier.padding(horizontal = 15.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    Text("${rows.size} مواد مسجلة", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextColor)
                    Text("$totalCredits ساعة معتمدة", fontSize = 12.sp, color = HintColor)
                }
                Surface(color = Color(0xFFE7F5EB), shape = RoundedCornerShape(9.dp)) {
                    Text("فصل حالي", color = Color(0xFF26794A), fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        when {
            state.loading && state.payload == null -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = PrimaryBlue) }
            state.error != null && state.payload == null -> Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(state.error ?: "تعذر تحميل الدرجات.", color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                TextButton(onClick = { refresh++ }) { Text("إعادة المحاولة") }
            }
            rows.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { Text("لا توجد درجات لهذا الفصل", color = HintColor) }
            else -> LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
                items(rows, key = { it.optJSONObject("course")?.optLong("id") ?: it.hashCode().toLong() }) { row ->
                    val course = row.optJSONObject("course") ?: JSONObject()
                    val letter = row.optString("letter", "—")
                    val percentage = row.optDouble("percentage", 0.0).toInt()
                    Surface(
                        onClick = { onCourseClick(course.optLong("id")) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = WhiteColor,
                        border = BorderStroke(1.dp, BorderColor)
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            GradeLetterBadge(letter, gradeColor(letter))
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Text(course.optString("name", "مقرر"), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextColor, maxLines = 1)
                                Text("${course.optString("code")} · $percentage%", fontSize = 11.sp, color = HintColor)
                            }
                            Text("‹", color = HintColor, fontSize = 22.sp, modifier = Modifier.padding(horizontal = 4.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GradeLetterBadge(letter: String, color: Color) {
    Surface(shape = CircleShape, color = WhiteColor, border = BorderStroke(2.dp, color), modifier = Modifier.size(39.dp)) {
        Box(contentAlignment = Alignment.Center) { Text(letter, color = TextColor, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
    }
}

private fun gradeColor(letter: String): Color = when (letter.uppercase(Locale.ROOT)) {
    "A", "A+", "A-" -> Color(0xFF1A9B56)
    "B", "B+", "B-" -> Color(0xFF224B9B)
    "C", "C+", "C-" -> Color(0xFFE5A900)
    "D", "D+", "D-" -> Color(0xFFEF7818)
    else -> Color(0xFFC62828)
}

@Composable
fun ReferenceScheduleScreen(onLectureClick: (Long) -> Unit) {
    val context = LocalContext.current
    val calendar = remember {
        Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.SUNDAY
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            val offset = (get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY + 7) % 7
            add(Calendar.DAY_OF_MONTH, -offset)
        }
    }
    val viewModel: ApiResourceViewModel = viewModel(key = "reference-schedule", factory = ApiResourceViewModel.factory(context))
    val state by viewModel.state.collectAsStateWithLifecycle()
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val labelFormat = remember { SimpleDateFormat("d", Locale.US) }
    val selectedCalendar = remember { mutableStateOf(Calendar.getInstance()) }
    var selectedDate by remember { mutableStateOf(dateFormat.format(selectedCalendar.value.time)) }
    LaunchedEffect(selectedDate) { viewModel.load("schedule?date=$selectedDate") }
    val days = remember(calendar.timeInMillis) {
        (0..6).map { offset -> (calendar.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, offset) } }
    }
    val weekEnd = (calendar.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 6) }
    val weekNumber = calendar.get(Calendar.WEEK_OF_YEAR)
    val weekText = "الأسبوع $weekNumber · ${labelFormat.format(calendar.time)} – ${labelFormat.format(weekEnd.time)} ${SimpleDateFormat("MMMM", Locale("ar")).format(calendar.time)}"
    val lectures = state.payload.apiArray()

    Column(Modifier.fillMaxSize().padding(horizontal = ScreenPadding)) {
        ScreenTitle("الجدول")
        Text(weekText, color = HintColor, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            val dayLabels = listOf("أحد", "اثنين", "ثلاثاء", "أربعاء", "خميس", "جمعة", "سبت")
            days.forEachIndexed { index, day ->
                val date = dateFormat.format(day.time)
                val selected = date == selectedDate
                Surface(
                    onClick = { selectedDate = date; selectedCalendar.value = day },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(13.dp),
                    color = if (selected) PrimaryBlue else WhiteColor,
                    border = BorderStroke(1.dp, if (selected) PrimaryBlue else BorderColor)
                ) {
                    Column(Modifier.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(dayLabels[index], fontSize = 8.sp, color = if (selected) WhiteColor else HintColor, maxLines = 1)
                        Spacer(Modifier.height(4.dp))
                        Text(labelFormat.format(day.time), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = if (selected) WhiteColor else TextColor)
                    }
                }
            }
        }
        Spacer(Modifier.height(13.dp))
        when {
            state.loading && state.payload == null -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = PrimaryBlue) }
            state.error != null && state.payload == null -> Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(state.error ?: "تعذر تحميل الجدول.", color = MaterialTheme.colorScheme.error)
                TextButton(onClick = { viewModel.load("schedule?date=$selectedDate") }) { Text("إعادة المحاولة") }
            }
            lectures.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { Text("لا توجد محاضرات مسجلة في هذا اليوم", color = HintColor) }
            else -> LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 14.dp)) {
                items(lectures, key = { it.optLong("id") }) { lecture ->
                    val course = lecture.optJSONObject("course") ?: JSONObject()
                    val canceled = lecture.optString("status") in setOf("cancelled", "canceled", "ملغاة")
                    val startTime = displayLectureTime(lecture.optString("start_time"))
                    val endTime = displayLectureTime(lecture.optString("end_time"))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        Text(startTime, modifier = Modifier.width(62.dp).padding(top = 15.dp), color = HintColor, fontSize = 11.sp)
                        Surface(
                            onClick = { if (!canceled) onLectureClick(lecture.optLong("id")) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(15.dp),
                            color = if (canceled) Color(0xFFFFF4F2) else WhiteColor,
                            border = BorderStroke(1.dp, if (canceled) Color(0xFFF1D0CD) else BorderColor)
                        ) {
                            Column(Modifier.padding(horizontal = 12.dp, vertical = 11.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(course.optString("name", "محاضرة"), modifier = Modifier.weight(1f), color = TextColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    if (canceled) Surface(color = WhiteColor, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, Color(0xFFF1D0CD))) {
                                        Text("ملغاة", color = Color(0xFFB3261E), fontSize = 10.sp, modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                                    }
                                }
                                Spacer(Modifier.height(5.dp))
                                val details = listOfNotNull(
                                    course.optString("instructor_name").takeIf(String::isNotBlank)?.let { "د. $it" },
                                    lecture.optString("room").takeIf(String::isNotBlank)?.let { "قاعة $it" },
                                    if (canceled) lecture.optString("cancel_reason").takeIf(String::isNotBlank) else null
                                ).joinToString(" · ")
                                Text(details.ifBlank { "$startTime – $endTime" }, color = HintColor, fontSize = 10.sp, maxLines = 2)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun displayLectureTime(value: String): String = runCatching {
    val pieces = value.take(5).split(":")
    val hour = pieces[0].toInt()
    val minute = pieces[1]
    val period = if (hour < 12) "ص" else "م"
    val hour12 = when (val result = hour % 12) { 0 -> 12; else -> result }
    "$hour12:$minute $period"
}.getOrDefault(value)
