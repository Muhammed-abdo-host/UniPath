package com.example.unipath

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun JSONObject?.serviceItems(): List<JSONObject> {
    val payload = this ?: return emptyList()
    val data = payload.optJSONArray("data") ?: payload.optJSONObject("data")?.optJSONArray("data") ?: JSONArray()
    return (0 until data.length()).mapNotNull(data::optJSONObject)
}

@Composable
fun ReferenceAssignmentsScreen(onAssignmentClick: (Long) -> Unit, onNotifications: () -> Unit) {
    val context = LocalContext.current
    val viewModel: ApiResourceViewModel = viewModel(key = "reference-assignments", factory = ApiResourceViewModel.factory(context))
    val state by viewModel.state.collectAsStateWithLifecycle()
    var selected by remember { mutableStateOf("الكل") }
    var refresh by remember { mutableIntStateOf(0) }
    LaunchedEffect(refresh) { viewModel.load("assignments") }
    val all = state.payload.serviceItems()
    val rows = all.filter { assignment ->
        val submission = assignment.optJSONArray("submissions")?.optJSONObject(0)
        val graded = submission != null && !submission.isNull("score") && submission.optString("score") != "null"
        val submitted = submission != null
        when (selected) {
            "قريبة الموعد" -> !submitted && !assignment.isPastDue()
            "تم التسليم" -> submitted && !graded
            "تم التقييم" -> graded
            else -> true
        }
    }
    val filters = listOf("الكل", "قريبة الموعد", "تم التسليم", "تم التقييم")

    Column(Modifier.fillMaxSize().padding(horizontal = ScreenPadding)) {
        Spacer(Modifier.height(5.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("الواجبات", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextColor)
            BadgedBox(badge = { Badge(containerColor = Color(0xFFC62828)) { Text("4", fontSize = 9.sp) } }) {
                Surface(onClick = onNotifications, shape = RoundedCornerShape(12.dp), color = WhiteColor, border = BorderStroke(1.dp, BorderColor)) {
                    Icon(Icons.Outlined.Notifications, contentDescription = "الإشعارات", tint = TextColor, modifier = Modifier.padding(9.dp).size(18.dp))
                }
            }
        }
        Spacer(Modifier.height(13.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            filters.forEach { filter ->
                val active = selected == filter
                Surface(onClick = { selected = filter }, shape = RoundedCornerShape(50), color = if (active) PrimaryBlue else WhiteColor, border = if (active) null else BorderStroke(1.dp, BorderColor)) {
                    val count = when (filter) {
                        "الكل" -> all.size
                        "قريبة الموعد" -> all.count { it.optJSONArray("submissions")?.length() == 0 && !it.isPastDue() }
                        "تم التسليم" -> all.count { it.optJSONArray("submissions")?.length() ?: 0 > 0 }
                        else -> all.count { it.optJSONArray("submissions")?.optJSONObject(0)?.let { sub -> !sub.isNull("score") && sub.optString("score") != "null" } == true }
                    }
                    Text(if (filter == "الكل") "$filter ($count)" else filter, color = if (active) WhiteColor else TextColor, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        when {
            state.loading && state.payload == null -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = PrimaryBlue) }
            state.error != null && state.payload == null -> Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(state.error ?: "تعذر تحميل الواجبات.", color = MaterialTheme.colorScheme.error)
                TextButton(onClick = { refresh++ }) { Text("إعادة المحاولة") }
            }
            rows.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { Text("لا توجد واجبات في هذا التصنيف", color = HintColor) }
            else -> LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
                items(rows, key = { it.optLong("id") }) { assignment ->
                    val course = assignment.optJSONObject("course") ?: JSONObject()
                    val submission = assignment.optJSONArray("submissions")?.optJSONObject(0)
                    val graded = submission != null && !submission.isNull("score") && submission.optString("score") != "null"
                    val submitted = submission != null
                    val status = when { graded -> "تم التقييم"; submitted -> "تم التسليم"; assignment.isPastDue() -> "انتهى الموعد"; else -> "قريب الموعد" }
                    val tagColor = when (status) {
                        "قريب الموعد" -> Color(0xFFFFF0D4)
                        "تم التسليم" -> Color(0xFFE6F4EB)
                        "انتهى الموعد" -> Color(0xFFFFE8E6)
                        else -> ChipBg
                    }
                    val tagText = when (status) { "قريب الموعد" -> Color(0xFF946600); "تم التسليم" -> Color(0xFF277648); "انتهى الموعد" -> Color(0xFFB3261E); else -> PrimaryBlue }
                    Surface(onClick = { onAssignmentClick(assignment.optLong("id")) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = WhiteColor, border = BorderStroke(1.dp, BorderColor)) {
                        Column(Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${course.optString("code")} · ${course.optString("name")}", modifier = Modifier.weight(1f), color = PrimaryBlue, fontSize = 11.sp, maxLines = 1)
                                Surface(color = tagColor, shape = RoundedCornerShape(8.dp)) { Text(status, color = tagText, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(assignment.optString("title"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextColor)
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(assignmentInfo(assignment, submission), modifier = Modifier.weight(1f), color = HintColor, fontSize = 10.sp)
                                Surface(color = if (status == "قريب الموعد") PrimaryBlue else ChipBg, shape = RoundedCornerShape(9.dp)) {
                                    Text(when { graded -> "الملاحظات"; submitted -> "عرض التسليم"; else -> "تسليم" }, color = if (status == "قريب الموعد") WhiteColor else PrimaryBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReferenceLibraryScreen(onBookClick: (Long) -> Unit, initialMine: Boolean = false) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val viewModel: ApiResourceViewModel = viewModel(key = "reference-library", factory = ApiResourceViewModel.factory(context))
    val state by viewModel.state.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(if (initialMine) "كتبي" else "الكل") }
    var refresh by remember { mutableIntStateOf(0) }
    val categories = remember(state.payload) { state.payload.serviceItems().mapNotNull { it.optString("category").takeIf(String::isNotBlank) }.distinct() }
    val isMine = selected == "كتبي"
    LaunchedEffect(selected, refresh) {
        val endpoint = if (isMine) "me/reservations" else "books"
        viewModel.load(endpoint)
    }
    val raw = state.payload.serviceItems()
    val books = raw.mapNotNull { row ->
        if (isMine) row.optJSONObject("book")?.let { Pair(row, it) } else Pair(row, row)
    }.filter { (reservation, book) ->
        val categoryMatch = selected == "الكل" || selected == "كتبي" || book.optString("category") == selected
        categoryMatch && (query.isBlank() || book.optString("title").contains(query, true) || book.optString("author").contains(query, true))
    }

    Column(Modifier.fillMaxSize().padding(horizontal = ScreenPadding)) {
        ScreenTitle("المكتبة")
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
            placeholder = { Text("ابحث عن كتاب أو مؤلف", color = HintColor, fontSize = 12.sp) },
            singleLine = true,
            shape = RoundedCornerShape(13.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = WhiteColor, unfocusedContainerColor = WhiteColor, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = BorderColor)
        )
        Spacer(Modifier.height(9.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            (listOf("الكل") + categories + "كتبي").distinct().forEach { filter ->
                val active = selected == filter
                Surface(onClick = { selected = filter }, shape = RoundedCornerShape(50), color = if (active) PrimaryBlue else WhiteColor, border = if (active) null else BorderStroke(1.dp, BorderColor)) {
                    Text(filter, color = if (active) WhiteColor else TextColor, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                }
            }
        }
        Spacer(Modifier.height(9.dp))
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = TabsBg) {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 9.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("مفتوحة حتى 11:00 م", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextColor)
                Text("${books.size} كتاب متاح", fontSize = 10.sp, color = HintColor)
            }
        }
        Spacer(Modifier.height(9.dp))
        when {
            state.loading && state.payload == null -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = PrimaryBlue) }
            state.error != null && state.payload == null -> Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(state.error ?: "تعذر تحميل الكتب.", color = MaterialTheme.colorScheme.error)
                TextButton(onClick = { refresh++ }) { Text("إعادة المحاولة") }
            }
            books.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { Text("لا توجد كتب في هذا التصنيف", color = HintColor) }
            else -> LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
                items(books, key = { it.second.optLong("id") }) { (reservation, book) ->
                    val id = book.optLong("id")
                    val reserved = book.optBoolean("is_reserved") || isMine
                    val hasPdf = !book.optString("pdf_path").isNullOrBlank() && book.optString("pdf_path") != "null"
                    Surface(onClick = { onBookClick(id) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = WhiteColor, border = BorderStroke(1.dp, BorderColor)) {
                        Row(Modifier.padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(onClick = { onBookClick(id) }, modifier = Modifier.size(width = 40.dp, height = 55.dp), shape = RoundedCornerShape(8.dp), color = if (hasPdf) PrimaryBlue else Color(0xFF475EAF)) {
                                Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.MenuBook, contentDescription = null, tint = WhiteColor, modifier = Modifier.size(20.dp)) }
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Text(book.optString("title"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextColor, maxLines = 1, style = TextStyle(textDirection = TextDirection.ContentOrRtl))
                                Text(book.optString("author"), fontSize = 10.sp, color = HintColor, maxLines = 1)
                                Text(book.optString("category"), fontSize = 9.sp, color = Color(0xFF248452))
                            }
                            Spacer(Modifier.width(7.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(if (hasPdf) "PDF" else "${book.optInt("available_copies")} نسخ", fontSize = 8.sp, color = if (book.optInt("available_copies") > 0 || hasPdf) Color(0xFF248452) else Color(0xFFB3261E))
                                Spacer(Modifier.height(5.dp))
                                Button(
                                    onClick = {
                                        if (hasPdf || reserved) onBookClick(id)
                                        else scope.launch {
                                            runCatching { withContext(Dispatchers.IO) { ApiClient.post("books/$id/reserve", JSONObject(), context) } }
                                                .onSuccess { refresh++ }
                                        }
                                    },
                                    enabled = reserved || hasPdf || book.optInt("available_copies") > 0,
                                    modifier = Modifier.height(30.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = if (hasPdf || reserved) ChipBg else PrimaryBlue, contentColor = if (hasPdf || reserved) PrimaryBlue else WhiteColor)
                                ) { Text(if (hasPdf) "قراءة" else if (reserved) "محجوز" else "حجز", fontSize = 9.sp) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReferenceEventsScreen(onEventClick: (Long) -> Unit, initialMine: Boolean = false) {
    val context = LocalContext.current
    val viewModel: ApiResourceViewModel = viewModel(key = "reference-events", factory = ApiResourceViewModel.factory(context))
    val state by viewModel.state.collectAsStateWithLifecycle()
    var selected by remember { mutableStateOf(if (initialMine) "فعالياتي" else "القادمة") }
    var refresh by remember { mutableIntStateOf(0) }
    LaunchedEffect(selected, refresh) { viewModel.load("events?tab=${if (selected == "فعالياتي") "mine" else "upcoming"}") }
    val events = state.payload.serviceItems()

    Column(Modifier.fillMaxSize().padding(horizontal = ScreenPadding)) {
        ScreenTitle("الفعاليات")
        Spacer(Modifier.height(13.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("القادمة", "فعالياتي").forEach { tab ->
                val active = selected == tab
                Surface(onClick = { selected = tab }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(13.dp), color = if (active) WhiteColor else TabsBg, border = if (active) BorderStroke(1.dp, BorderColor) else null) {
                    Text(tab, modifier = Modifier.padding(vertical = 9.dp), textAlign = TextAlign.Center, color = if (active) TextColor else HintColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        when {
            state.loading && state.payload == null -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = PrimaryBlue) }
            state.error != null && state.payload == null -> Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(state.error ?: "تعذر تحميل الفعاليات.", color = MaterialTheme.colorScheme.error)
                TextButton(onClick = { refresh++ }) { Text("إعادة المحاولة") }
            }
            events.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { Text("لا توجد فعاليات", color = HintColor) }
            else -> LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
                items(events, key = { it.optLong("id") }) { event ->
                    val start = parseEventDate(event.optString("starts_at"))
                    val registered = event.optBoolean("is_registered")
                    Surface(onClick = { onEventClick(event.optLong("id")) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp), color = WhiteColor, border = BorderStroke(1.dp, BorderColor)) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(10.dp), color = PrimaryBlue) {
                                Column(Modifier.width(43.dp).padding(vertical = 7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(start.first, color = WhiteColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    Text(start.third, color = WhiteColor, fontSize = 8.sp)
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(event.optString("title"), modifier = Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextColor, maxLines = 1)
                                    Surface(color = ChipBg, shape = RoundedCornerShape(7.dp)) { Text(event.optString("category", "فعالية"), fontSize = 8.sp, color = PrimaryBlue, modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(event.optString("location"), fontSize = 9.sp, color = HintColor)
                                Text("${start.second} · ${event.optInt("seats_left")} مقاعد متبقية", fontSize = 9.sp, color = HintColor)
                                Spacer(Modifier.height(5.dp))
                                Text(if (registered) "مسجل في الفعالية" else "التفاصيل والتسجيل", fontSize = 9.sp, color = if (registered) Color(0xFF248452) else PrimaryBlue, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun JSONObject.isPastDue(): Boolean = runCatching {
    val due = LocalDateTime.parse(optString("due_at").take(19), DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))
    due.isBefore(LocalDateTime.now())
}.getOrDefault(false)

private fun assignmentInfo(assignment: JSONObject, submission: JSONObject?): String {
    val max = assignment.optString("max_score").takeIf(String::isNotBlank)?.let { "$it درجة" }.orEmpty()
    val due = runCatching {
        val instant = Instant.parse(assignment.optString("due_at"))
        DateTimeFormatter.ofPattern("d MMM · h:mm a", Locale("ar")).withZone(ZoneId.systemDefault()).format(instant)
    }.getOrDefault(assignment.optString("due_at").take(10))
    return when {
        submission == null -> "$due · $max"
        !submission.isNull("score") && submission.optString("score") != "null" -> "الدرجة ${submission.optString("score")} من ${assignment.optString("max_score")}"
        else -> "تم التسليم ${submission.optString("submitted_at").take(10)} · $max"
    }
}

private fun parseEventDate(value: String): Triple<String, String, String> = runCatching {
    val instant = Instant.parse(value)
    val zoned = instant.atZone(ZoneId.systemDefault())
    Triple(zoned.format(DateTimeFormatter.ofPattern("d", Locale.US)), zoned.format(DateTimeFormatter.ofPattern("h:mm a", Locale("ar"))), zoned.format(DateTimeFormatter.ofPattern("MMM", Locale("ar"))))
}.getOrDefault(Triple("—", "", ""))
