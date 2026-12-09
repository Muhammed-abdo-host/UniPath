package com.example.unipath

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

private data class ApiRow(
    val id: Long,
    val title: String,
    val subtitle: String,
    val detail: String,
    val registered: Boolean = false,
    val type: String = "",
    val category: String = "",
    val isUnread: Boolean = false,
    val isUnavailable: Boolean = false
)

@Composable
fun ScheduleListScreen(onLectureClick: (Long) -> Unit) {
    val calendar = remember {
        java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
            val offset = (get(java.util.Calendar.DAY_OF_WEEK) - java.util.Calendar.MONDAY + 7) % 7
            add(java.util.Calendar.DAY_OF_MONTH, -offset)
        }
    }
    var selectedDate by remember { mutableStateOf(java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(calendar.time)) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = ScreenPadding), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val labels = listOf("الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت", "الأحد")
            labels.forEachIndexed { index, label ->
                val day = (calendar.clone() as java.util.Calendar).apply { add(java.util.Calendar.DAY_OF_MONTH, index) }
                val date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(day.time)
                FilterChip(selected = selectedDate == date, onClick = { selectedDate = date }, label = { Text(label) })
            }
        }
        ApiListScreen("الجدول", "محاضرات اليوم", "schedule?date=$selectedDate", onItemClick = onLectureClick)
    }
}

@Composable
fun AssignmentListScreen(onAssignmentClick: (Long) -> Unit) {
    var status by remember { mutableStateOf("all") }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = ScreenPadding), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("الكل" to "all", "القادمة" to "upcoming", "تم تسليمها" to "submitted", "تم تصحيحها" to "graded").forEach { (label, value) ->
                FilterChip(selected = status == value, onClick = { status = value }, label = { Text(label) })
            }
        }
        ApiListScreen("الواجبات", "التسليمات ومواعيدها", "assignments?status=$status", onItemClick = onAssignmentClick)
    }
}

@Composable
fun ApiListScreen(
    title: String,
    subtitle: String,
    endpoint: String,
    actionLabel: String? = null,
    actionPath: ((Long) -> String)? = null,
    actionMethod: String = "POST",
    requireActionDescription: Boolean = false,
    onItemClick: ((Long) -> Unit)? = null,
    allowReportForm: Boolean = false
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var refresh by remember { mutableIntStateOf(0) }
    var registeredTab by remember(endpoint) { mutableStateOf(false) }
    var announcementCategory by remember(endpoint) { mutableStateOf<String?>(null) }
    var bookCategory by remember(endpoint) { mutableStateOf<String?>(null) }
    var availableBookCategories by remember(endpoint) { mutableStateOf<List<String>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    val requestEndpoint = when {
        endpoint == "events" -> "events?tab=${if (registeredTab) "mine" else "upcoming"}"
        endpoint == "announcements" -> buildList {
            announcementCategory?.let { add("category=${android.net.Uri.encode(it)}") }
            query.trim().takeIf { it.isNotEmpty() }?.let { add("q=${android.net.Uri.encode(it)}") }
        }.joinToString("&").let { "announcements${if (it.isEmpty()) "" else "?$it"}" }
        endpoint == "books" -> buildList {
            bookCategory?.let { add("category=${android.net.Uri.encode(it)}") }
            query.trim().takeIf { it.isNotEmpty() }?.let { add("q=${android.net.Uri.encode(it)}") }
        }.joinToString("&").let { "books${if (it.isEmpty()) "" else "?$it"}" }
        else -> endpoint
    }
    val viewModel: ApiResourceViewModel = viewModel(key = "list:$endpoint", factory = ApiResourceViewModel.factory(context))
    val loadState by viewModel.state.collectAsStateWithLifecycle()
    var notice by remember { mutableStateOf<String?>(null) }
    var reportDialog by remember { mutableStateOf(false) }
    var reportType by remember { mutableStateOf("lost") }
    var reportTitle by remember { mutableStateOf("") }
    var reportCategory by remember { mutableStateOf("") }
    var reportDescription by remember { mutableStateOf("") }
    var reportLocation by remember { mutableStateOf("") }
    var selectedActionRow by remember { mutableStateOf<ApiRow?>(null) }
    var actionDescription by remember { mutableStateOf("") }

    LaunchedEffect(requestEndpoint, refresh) {
        if (endpoint == "books" || endpoint == "announcements") delay(300)
        viewModel.load(requestEndpoint)
    }

    val rows = loadState.payload?.toApiRows(endpoint, context).orEmpty()
    LaunchedEffect(endpoint, rows) {
        if (endpoint == "books") {
            val discovered = rows.map { it.category }.filter { it.isNotBlank() }
            if (discovered.isNotEmpty()) availableBookCategories = (availableBookCategories + discovered).distinct()
        }
    }
    val visibleRows = rows.filter { row ->
        listOf(row.title, row.subtitle, row.detail).any { it.contains(query, ignoreCase = true) }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = ScreenPadding)) {
        ScreenTitle(title, subtitle)
        if (actionLabel != null && endpoint == "events") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("القادمة" to false, "فعالياتي" to true).forEach { (label, isMine) ->
                    FilterChip(selected = registeredTab == isMine, onClick = { registeredTab = isMine }, label = { Text(label) })
                }
            }
            Spacer(Modifier.height(8.dp))
            ApiRowsContent(endpoint, visibleRows, loadState.loading, loadState.error, notice, query, { query = it }, { refresh++ }, onItemClick, actionLabel, actionPath, actionMethod, requireActionDescription, { selectedActionRow = it }, context, scope, { notice = it; refresh++ }, loadState.hasMore, loadState.loadingMore) { viewModel.loadMore(requestEndpoint) }
        } else {
            if (endpoint == "announcements") {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("الكل" to null, "أكاديمي" to "أكاديمي", "الجامعة" to "الجامعة", "المكتبة" to "المكتبة", "مركز الوظائف" to "مركز الوظائف").forEach { (label, category) ->
                        FilterChip(selected = announcementCategory == category, onClick = { announcementCategory = category }, label = { Text(label) })
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            if (endpoint == "books") {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (listOf("الكل" to null) + availableBookCategories.map { it to it }).forEach { (label, category) ->
                        FilterChip(selected = bookCategory == category, onClick = { bookCategory = category }, label = { Text(label) })
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            if (endpoint == "notifications") {
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            runCatching { withContext(Dispatchers.IO) { ApiClient.post("notifications/read-all", JSONObject(), context) } }
                                .onSuccess { notice = "تم تحديد الإشعارات كمقروءة."; refresh++ }
                                .onFailure { notice = it.message ?: "تعذر تحديث الإشعارات." }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("تحديد الكل كمقروء") }
                Spacer(Modifier.height(8.dp))
            }
            if (allowReportForm) {
                Button(onClick = { reportDialog = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) {
                    Text("إضافة بلاغ جديد")
                }
                Spacer(Modifier.height(10.dp))
            }
            ApiRowsContent(endpoint, visibleRows, loadState.loading, loadState.error, notice, query, { query = it }, { refresh++ }, onItemClick, actionLabel, actionPath, actionMethod, requireActionDescription, { selectedActionRow = it }, context, scope, { notice = it; refresh++ }, loadState.hasMore, loadState.loadingMore) { viewModel.loadMore(requestEndpoint) }
        }
    }

    if (selectedActionRow != null && requireActionDescription) AlertDialog(
        onDismissRequest = { selectedActionRow = null },
        title = { Text("طلب استلام الغرض") },
        text = { OutlinedTextField(actionDescription, { actionDescription = it }, label = { Text("اكتب ما يثبت ملكيتك للغرض") }) },
        confirmButton = {
            TextButton(onClick = {
                val row = selectedActionRow ?: return@TextButton
                val path = actionPath?.invoke(row.id) ?: return@TextButton
                scope.launch {
                    runCatching { withContext(Dispatchers.IO) { ApiClient.post(path, JSONObject().put("description", actionDescription), context) } }
                        .onSuccess { notice = "تم إرسال طلب الاستلام."; refresh++; selectedActionRow = null; actionDescription = "" }
                        .onFailure { notice = it.message ?: "تعذر إرسال الطلب." }
                }
            }) { Text("إرسال الطلب") }
        },
        dismissButton = { TextButton(onClick = { selectedActionRow = null }) { Text("إلغاء") } }
    )

    if (reportDialog) AlertDialog(
        onDismissRequest = { reportDialog = false },
        title = { Text("بلاغ مفقودات أو معثورات") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = reportType == "lost", onClick = { reportType = "lost" }, label = { Text("مفقود") })
                    FilterChip(selected = reportType == "found", onClick = { reportType = "found" }, label = { Text("معثور عليه") })
                }
                OutlinedTextField(reportTitle, { reportTitle = it }, label = { Text("اسم الغرض") }, singleLine = true)
                OutlinedTextField(reportCategory, { reportCategory = it }, label = { Text("التصنيف") }, singleLine = true)
                OutlinedTextField(reportDescription, { reportDescription = it }, label = { Text("الوصف") })
                OutlinedTextField(reportLocation, { reportLocation = it }, label = { Text("المكان") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                scope.launch {
                    runCatching {
                        val body = JSONObject()
                            .put("type", reportType)
                            .put("title", reportTitle)
                            .put("category", reportCategory)
                            .put("description", reportDescription)
                            .put("location", reportLocation)
                            .put("occurred_on", java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date()))
                        withContext(Dispatchers.IO) { ApiClient.post("lost-found", body, context) }
                    }.onSuccess { notice = "تم نشر البلاغ."; refresh++; reportDialog = false }
                        .onFailure { notice = it.message ?: "تعذر نشر البلاغ." }
                }
            }) { Text("نشر البلاغ") }
        },
        dismissButton = { TextButton(onClick = { reportDialog = false }) { Text("إلغاء") } }
    )
}

@Composable
private fun ApiRowsContent(
    endpoint: String,
    rows: List<ApiRow>,
    loading: Boolean,
    error: String?,
    notice: String?,
    query: String,
    onQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onItemClick: ((Long) -> Unit)?,
    actionLabel: String?,
    actionPath: ((Long) -> String)?,
    actionMethod: String,
    requireActionDescription: Boolean,
    onAskDescription: (ApiRow) -> Unit,
    context: android.content.Context,
    scope: kotlinx.coroutines.CoroutineScope,
    onActionDone: (String) -> Unit,
    hasMore: Boolean,
    loadingMore: Boolean,
    onLoadMore: () -> Unit
) {
    OutlinedTextField(query, onQueryChange, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("بحث") })
    notice?.let { Text(it, color = PrimaryBlue, modifier = Modifier.padding(top = 6.dp)) }
    when {
        loading -> Box(Modifier.fillMaxWidth().padding(36.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = PrimaryBlue) }
        error != null && rows.isEmpty() -> Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(error, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = onRetry) { Text("إعادة المحاولة") }
        }
        rows.isEmpty() -> Text("لا توجد بيانات لعرضها", color = HintColor, modifier = Modifier.padding(20.dp))
        else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)) {
            if (error != null) {
                item {
                    TextButton(onClick = onLoadMore) {
                        Text(error)
                    }
                }
            }
            items(rows) { row ->
                Surface(
                    onClick = { onItemClick?.invoke(row.id) },
                    enabled = onItemClick != null,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(17.dp),
                    color = WhiteColor,
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(row.title, modifier = Modifier.weight(1f), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (row.isUnread) PrimaryBlue else TextColor)
                            if (row.isUnread) {
                                Surface(shape = RoundedCornerShape(50), color = ChipBg) {
                                    Text("جديد", fontSize = 11.sp, color = PrimaryBlue, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
                                }
                            }
                        }
                        if (row.subtitle.isNotBlank()) Text(row.subtitle, color = PrimaryBlue, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                        if (row.detail.isNotBlank()) Text(row.detail, color = HintColor, fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp))
                        val canClaimReport = endpointActionCanApply(row, requireActionDescription)
                        if (actionLabel != null && actionPath != null && canClaimReport) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                enabled = (row.type == "event" && row.registered) || (!row.registered && !row.isUnavailable),
                                onClick = {
                                    if (requireActionDescription) {
                                        onAskDescription(row)
                                    } else {
                                        scope.launch {
                                            runCatching { withContext(Dispatchers.IO) {
                                                when {
                                                    row.registered && row.type == "event" -> ApiClient.delete(actionPath(row.id), context)
                                                    actionMethod == "PATCH" -> ApiClient.patch(actionPath(row.id), JSONObject(), context)
                                                    else -> ApiClient.post(actionPath(row.id), JSONObject(), context)
                                                }
                                            } }
                                                .onSuccess { onActionDone(when {
                                                    row.registered && row.type == "event" -> "تم إلغاء التسجيل في الفعالية."
                                                    actionMethod == "PATCH" -> "تم تحديث الإشعار."
                                                    row.type == "event" -> "تم التسجيل في الفعالية."
                                                    else -> "تم تأكيد طلبك."
                                                }) }
                                                .onFailure { onActionDone(it.message ?: "تعذر تنفيذ الطلب.") }
                                        }
                                    }
                                }
                            ) {
                                Text(when {
                                    row.registered && row.type == "event" -> "إلغاء التسجيل"
                                    row.registered && endpoint == "books" -> "تم الحجز"
                                    row.registered && endpoint == "notifications" -> "مقروء"
                                    row.isUnavailable && endpoint == "books" -> "غير متاح"
                                    row.isUnavailable && endpoint == "events" -> "اكتملت المقاعد"
                                    else -> actionLabel
                                })
                            }
                        }
                    }
                }
            }
            if (hasMore) {
                item {
                    TextButton(onClick = onLoadMore, modifier = Modifier.fillMaxWidth(), enabled = !loadingMore) {
                        if (loadingMore) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PrimaryBlue)
                        else Text("تحميل المزيد")
                    }
                }
            }
        }
    }
}

private fun JSONObject.toApiRows(endpoint: String, context: android.content.Context): List<ApiRow> {
    val outerData = optJSONObject("data")
    val array = optJSONArray("data") ?: outerData?.optJSONArray("data") ?: return emptyList()
    return buildList {
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val course = item.optJSONObject("course")
            val book = item.optJSONObject("book")
            val submit = item.optJSONArray("submissions")?.optJSONObject(0)
            val title = firstText(item, "title", "name", "item_name")
                .ifBlank { firstText(book, "title").ifBlank { firstText(course, "name", "code").ifBlank { "عنصر جامعي" } } }
            val claims = item.optJSONArray("claims")
            val itemType = when (item.optString("type")) {
                "lost" -> "مفقود"
                "found" -> "معثور عليه"
                else -> firstText(item, "category", "type", "room", "location")
            }
            val subtitle = listOfNotNull(
                firstText(course, "code").takeIf { it.isNotBlank() },
                itemType.takeIf { it.isNotBlank() },
                firstText(item, "letter").takeIf { it.isNotBlank() }?.let { context.getString(R.string.grade_label, it) },
                claims?.let { context.getString(R.string.claim_count, it.length()) }
            ).joinToString(" · ")
            val claimStates = claims?.let { claimArray ->
                (0 until claimArray.length()).mapNotNull { claimIndex ->
                    claimArray.optJSONObject(claimIndex)?.optString("status")?.takeIf { it.isNotBlank() }?.let(::readableStatus)
                }.distinct().joinToString("، ").takeIf { it.isNotBlank() }
            }
            val detail = listOfNotNull(
                firstText(item, "body", "description", "date", "starts_at", "due_at", "published_at", "occurred_on", "start_time").takeIf { it.isNotBlank() },
                item.optString("status").takeIf { it.isNotBlank() && it != "null" }?.let(::readableStatus),
                claimStates,
                item.opt("score")?.takeIf { it != JSONObject.NULL }?.let { context.getString(R.string.score_of_total, it.toString(), item.optString("max_score")) },
                submit?.let {
                    val score = it.optString("score")
                    if (score.isNotBlank() && score != "null") context.getString(R.string.submission_score, score)
                    else context.getString(R.string.submission_received)
                },
                item.optBoolean("is_registered").takeIf { it }?.let { "مسجل" },
                item.optInt("seats_left").takeIf { it > 0 }?.let { context.getString(R.string.available_seats, it) },
                item.optInt("available_copies", -1).takeIf { endpoint == "books" && it >= 0 }?.let {
                    if (it == 0) context.getString(R.string.no_available_copies) else context.getString(R.string.available_copies, it)
                },
                firstText(item, "location", "instructor_name").takeIf { it.isNotBlank() }
            ).joinToString(" · ")
            val itemId = item.optLong("id").takeIf { it > 0 } ?: course?.optLong("id", 0L) ?: 0L
            val isRead = !item.optString("read_at").isNullOrBlank() && item.optString("read_at") != "null"
            val isReserved = item.optBoolean("is_reserved")
            val unavailable = (endpoint == "books" && item.optInt("available_copies", -1) == 0 && !isReserved) ||
                (endpoint == "events" && item.optInt("seats_left", -1) == 0 && !item.optBoolean("is_registered"))
            add(ApiRow(
                itemId,
                title,
                subtitle,
                detail,
                item.optBoolean("is_registered") || isReserved || (endpoint == "notifications" && isRead),
                if (endpoint == "events") "event" else item.optString("type"),
                firstText(item, "category"),
                endpoint == "notifications" && !isRead,
                unavailable
            ))
        }
    }
}

private fun readableStatus(status: String): String = when (status.lowercase()) {
    "pending", "under_review" -> "قيد المراجعة"
    "approved", "accepted" -> "مقبول"
    "reserved" -> "محجوز"
    "rejected", "declined" -> "مرفوض"
    "cancelled", "canceled" -> "ملغي"
    "open" -> "مفتوح"
    "closed", "completed" -> "مكتمل"
    else -> status
}

private fun firstText(json: JSONObject?, vararg names: String): String {
    if (json == null) return ""
    for (name in names) {
        val value = json.optString(name).takeUnless { it == "null" }.orEmpty()
        if (value.isNotBlank()) return value.replace('T', ' ').take(100)
    }
    return ""
}


private fun endpointActionCanApply(row: ApiRow, requireDescription: Boolean): Boolean =
    !requireDescription || row.type == "found"
