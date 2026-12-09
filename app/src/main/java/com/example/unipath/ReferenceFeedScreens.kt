package com.example.unipath

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun JSONObject?.arrayItems(): List<JSONObject> {
    val outer = this ?: return emptyList()
    val direct = outer.optJSONArray("data")
    val array = direct ?: outer.optJSONObject("data")?.optJSONArray("data") ?: JSONArray()
    return (0 until array.length()).mapNotNull(array::optJSONObject)
}

@Composable
fun ReferenceAnnouncementsScreen(onAnnouncementClick: (Long) -> Unit) {
    val context = LocalContext.current
    val viewModel: ApiResourceViewModel = viewModel(key = "reference-announcements", factory = ApiResourceViewModel.factory(context))
    val state by viewModel.state.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("الكل") }
    var expandedId by remember { mutableStateOf<Long?>(null) }
    var refresh by remember { mutableIntStateOf(0) }

    LaunchedEffect(refresh) { viewModel.load("announcements") }
    val categories = listOf("الكل", "أكاديمي", "الجامعة", "المكتبة", "مركز الوظائف")
    val entries = state.payload.arrayItems().filter { item ->
        val category = item.optString("category")
        (selectedCategory == "الكل" || category == selectedCategory) &&
            (query.isBlank() || item.optString("title").contains(query, true) || item.optString("body").contains(query, true))
    }

    Column(Modifier.fillMaxSize().padding(horizontal = ScreenPadding)) {
        ScreenTitle("الإعلانات")
        Text("أحدث أخبار جامعتك", color = HintColor, fontSize = 14.sp)
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp),
            placeholder = { Text("ابحث في الإعلانات", color = HintColor, fontSize = 14.sp) },
            singleLine = true,
            shape = RoundedCornerShape(15.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = WhiteColor,
                unfocusedContainerColor = WhiteColor,
                focusedBorderColor = PrimaryBlue,
                unfocusedBorderColor = BorderColor
            )
        )
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { category ->
                val selected = selectedCategory == category
                Surface(
                    onClick = { selectedCategory = category },
                    shape = RoundedCornerShape(50),
                    color = if (selected) PrimaryBlue else WhiteColor,
                    border = if (selected) null else BorderStroke(1.dp, BorderColor)
                ) {
                    Text(category, color = if (selected) WhiteColor else TextColor, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        when {
            state.loading && state.payload == null -> ReferenceLoading()
            state.error != null && state.payload == null -> ReferenceError(state.error ?: "تعذر تحميل الإعلانات.") { refresh++ }
            entries.isEmpty() -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { Text("لا توجد إعلانات", color = HintColor) }
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                items(entries, key = { it.optLong("id") }) { item ->
                    val id = item.optLong("id")
                    val expanded = (expandedId ?: entries.firstOrNull()?.optLong("id")) == id
                    ReferenceAnnouncementCard(
                        category = item.optString("category", "الجامعة"),
                        title = item.optString("title"),
                        body = item.optString("body"),
                        date = publishedDate(item.optString("published_at")),
                        expanded = expanded,
                        onExpand = { expandedId = if (expanded) Long.MIN_VALUE else id },
                        onOpen = { onAnnouncementClick(id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReferenceAnnouncementCard(
    category: String,
    title: String,
    body: String,
    date: String,
    expanded: Boolean,
    onExpand: () -> Unit,
    onOpen: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        color = WhiteColor,
        border = BorderStroke(1.dp, if (expanded) PrimaryBlue else BorderColor)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = ChipBg, shape = RoundedCornerShape(9.dp)) {
                    Text(category, color = PrimaryBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onExpand, modifier = Modifier.size(28.dp)) {
                    Icon(if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = HintColor)
                }
            }
            Text(title, modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen), textAlign = TextAlign.End, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextColor)
            Spacer(Modifier.height(5.dp))
            Text(body, modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen), textAlign = TextAlign.End, fontSize = 13.sp, lineHeight = 21.sp, color = if (expanded) TextColor else HintColor, maxLines = if (expanded) Int.MAX_VALUE else 1)
            if (expanded && date.isNotBlank()) {
                Spacer(Modifier.height(7.dp))
                Text("$date · الإدارة", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start, fontSize = 11.sp, color = HintColor)
            }
        }
    }
}

@Composable
fun ReferenceNotificationsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val viewModel: ApiResourceViewModel = viewModel(key = "reference-notifications", factory = ApiResourceViewModel.factory(context))
    val state by viewModel.state.collectAsStateWithLifecycle()
    var refresh by remember { mutableIntStateOf(0) }
    var notice by remember { mutableStateOf<String?>(null) }
    val notifications = state.payload.arrayItems()
    val unreadCount = state.payload?.optInt("unread_count", notifications.count { it.isUnread() }) ?: notifications.count { it.isUnread() }
    LaunchedEffect(refresh) { viewModel.load("notifications") }

    Column(Modifier.fillMaxSize().padding(horizontal = ScreenPadding)) {
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(onClick = onBack, shape = RoundedCornerShape(12.dp), color = WhiteColor, border = BorderStroke(1.dp, BorderColor)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = TextColor, modifier = Modifier.padding(9.dp))
                }
                Text("الإشعارات", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextColor)
            }
            TextButton(onClick = {
                scope.launch {
                    runCatching { withContext(Dispatchers.IO) { ApiClient.post("notifications/read-all", JSONObject(), context) } }
                        .onSuccess { notice = "تم تحديد الإشعارات كمقروءة."; refresh++ }
                        .onFailure { notice = it.message ?: "تعذر تحديث الإشعارات." }
                }
            }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("تحديد الكل كمقروء", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue) }
        }
        Text("$unreadCount إشعارات جديدة", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End, color = HintColor, fontSize = 12.sp)
        notice?.let { Text(it, modifier = Modifier.fillMaxWidth().padding(top = 6.dp), textAlign = TextAlign.End, color = PrimaryBlue, fontSize = 12.sp) }
        Spacer(Modifier.height(10.dp))
        when {
            state.loading && state.payload == null -> ReferenceLoading()
            state.error != null && state.payload == null -> ReferenceError(state.error ?: "تعذر تحميل الإشعارات.") { refresh++ }
            notifications.isEmpty() -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { Text("لا توجد إشعارات", color = HintColor) }
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
                items(notifications, key = { it.optLong("id") }) { item ->
                    val id = item.optLong("id")
                    ReferenceNotificationCard(item) {
                        if (item.isUnread()) scope.launch {
                            runCatching { withContext(Dispatchers.IO) { ApiClient.post("notifications/$id/read", JSONObject(), context) } }
                                .onSuccess { refresh++ }
                                .onFailure { notice = it.message ?: "تعذر تحديث الإشعار." }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReferenceNotificationCard(item: JSONObject, onRead: () -> Unit) {
    val unread = item.isUnread()
    val (category, color) = notificationCategory(item.optString("type"))
    Surface(
        onClick = onRead,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        color = if (unread) WhiteColor else Color(0xFFF0F3F9),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (unread) Surface(Modifier.size(8.dp), shape = CircleShape, color = color) {}
                else Spacer(Modifier.size(8.dp))
                Spacer(Modifier.width(7.dp))
                Surface(color = ChipBg, shape = RoundedCornerShape(9.dp)) {
                    Text(category, color = PrimaryBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
                }
                Spacer(Modifier.weight(1f))
                Text(timeAgo(item.optString("created_at")), color = HintColor, fontSize = 11.sp)
            }
            Spacer(Modifier.height(7.dp))
            Text(item.optString("title"), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextColor)
            Spacer(Modifier.height(4.dp))
            Text(item.optString("body"), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End, fontSize = 12.sp, lineHeight = 18.sp, color = HintColor, maxLines = 2)
        }
    }
}

@Composable
private fun ReferenceLoading() {
    Box(Modifier.fillMaxWidth().heightIn(min = 130.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = PrimaryBlue) }
}

@Composable
private fun ReferenceError(message: String, onRetry: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(message, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
        TextButton(onClick = onRetry) { Text("إعادة المحاولة") }
    }
}

private fun JSONObject.isUnread(): Boolean = isNull("read_at") || optString("read_at").isBlank() || optString("read_at") == "null"

private fun notificationCategory(type: String): Pair<String, Color> = when (type.lowercase(Locale.ROOT)) {
    "announcement", "academic" -> "أكاديمي" to Color(0xFFC62828)
    "assignment" -> "واجب" to Color(0xFFC62828)
    "event", "university" -> "الجامعة" to Color(0xFFC62828)
    "claim", "lost_found" -> "مفقودات" to Color(0xFFC62828)
    "library", "book" -> "المكتبة" to Color(0xFFC62828)
    else -> "الجامعة" to Color(0xFFC62828)
}

private fun timeAgo(value: String): String = runCatching {
    val time = Instant.parse(value)
    val minutes = Duration.between(time, Instant.now()).toMinutes().coerceAtLeast(0)
    when {
        minutes < 60 -> "منذ $minutes دقيقة"
        minutes < 24 * 60 -> "منذ ${minutes / 60} ساعة"
        else -> "أمس"
    }
}.getOrDefault("منذ قليل")

private fun publishedDate(value: String): String = runCatching {
    LocalDate.parse(value.take(10)).format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ar")))
}.getOrDefault(value.take(10))
