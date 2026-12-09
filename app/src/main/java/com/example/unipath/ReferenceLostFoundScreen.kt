package com.example.unipath

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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

@Composable
fun ReferenceLostFoundScreen(onBack: () -> Unit, initialMine: Boolean = false) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val viewModel: ApiResourceViewModel = viewModel(key = "reference-lost-found", factory = ApiResourceViewModel.factory(context))
    val state by viewModel.state.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableStateOf(if (initialMine) "بلاغاتي" else "الموجودات") }
    var reportType by remember { mutableStateOf("lost") }
    var showReport by remember { mutableStateOf(false) }
    var claimItem by remember { mutableStateOf<JSONObject?>(null) }
    var claimDescription by remember { mutableStateOf("") }
    var reportTitle by remember { mutableStateOf("") }
    var reportCategory by remember { mutableStateOf("") }
    var reportDescription by remember { mutableStateOf("") }
    var reportLocation by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableIntStateOf(0) }
    val endpoint = if (selectedTab == "الموجودات") "lost-found?type=found" else "me/reports"
    LaunchedEffect(endpoint, refresh) { viewModel.load(endpoint) }
    val payload = state.payload
    val dataObject = payload?.optJSONObject("data")
    val array = payload?.optJSONArray("data") ?: dataObject?.optJSONArray("data") ?: JSONArray()
    val rows = (0 until array.length()).mapNotNull(array::optJSONObject)

    Column(Modifier.fillMaxSize().padding(horizontal = ScreenPadding)) {
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
            Surface(onClick = onBack, shape = RoundedCornerShape(12.dp), color = WhiteColor, border = BorderStroke(1.dp, BorderColor)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = TextColor, modifier = Modifier.padding(9.dp))
            }
            Spacer(Modifier.width(9.dp))
            Text("المفقودات", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextColor)
        }
        Spacer(Modifier.height(13.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LostFoundCreateButton("بلّغ عن غرض مفقود", Icons.Outlined.Search, Modifier.weight(1f)) { reportType = "lost"; showReport = true }
            LostFoundCreateButton("وجدت غرضًا", Icons.Outlined.Check, Modifier.weight(1f)) { reportType = "found"; showReport = true }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("الموجودات", "بلاغاتي").forEach { tab ->
                val selected = tab == selectedTab
                Surface(onClick = { selectedTab = tab }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), color = if (selected) WhiteColor else ChipBg, border = if (selected) BorderStroke(1.dp, BorderColor) else null) {
                    Text(tab, modifier = Modifier.padding(vertical = 9.dp), textAlign = TextAlign.Center, color = if (selected) PrimaryBlue else HintColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        notice?.let { Text(it, Modifier.fillMaxWidth().padding(top = 7.dp), textAlign = TextAlign.End, color = PrimaryBlue, fontSize = 11.sp) }
        Spacer(Modifier.height(10.dp))
        when {
            state.loading && state.payload == null -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = PrimaryBlue) }
            state.error != null && state.payload == null -> Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(state.error ?: "تعذر تحميل البلاغات.", color = MaterialTheme.colorScheme.error)
                TextButton(onClick = { refresh++ }) { Text("إعادة المحاولة") }
            }
            rows.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { Text("لا توجد بلاغات لعرضها", color = HintColor) }
            else -> LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
                items(rows, key = { it.optLong("id") }) { report ->
                    val owner = report.optJSONObject("user")
                    val type = report.optString("type", "found")
                    val title = report.optString("title", "غرض جامعي")
                    val location = report.optString("location")
                    val status = report.optString("status", "open")
                    val icon = when (report.optString("category").lowercase()) {
                        "بطاقة", "بطاقة جامعية" -> Icons.Outlined.CreditCard
                        "مفاتيح", "مفتاح" -> Icons.Outlined.Key
                        else -> Icons.Outlined.Work
                    }
                    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp), color = WhiteColor, border = BorderStroke(1.dp, BorderColor)) {
                        Row(Modifier.padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(modifier = Modifier.size(48.dp), shape = RoundedCornerShape(11.dp), color = ChipBg) {
                                Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = null, tint = PrimaryBlue) }
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextColor, maxLines = 1)
                                Text("${report.optString("category")} · $location", fontSize = 10.sp, color = HintColor, maxLines = 1)
                                Surface(color = Color(0xFFE6F4EB), shape = RoundedCornerShape(8.dp)) {
                                    Text(if (selectedTab == "بلاغاتي") statusLabel(status) else "${owner?.optString("name", "طالب") ?: "طالب"} · ${report.optString("occurred_on").take(10)}", color = Color(0xFF277648), fontSize = 9.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                            Spacer(Modifier.width(7.dp))
                            if (selectedTab == "الموجودات" && type == "found") {
                                Button(onClick = { claimItem = report }, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 0.dp), modifier = Modifier.height(32.dp), shape = RoundedCornerShape(9.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) { Text("هذا لي", fontSize = 10.sp) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReport) AlertDialog(
        onDismissRequest = { showReport = false },
        title = { Text(if (reportType == "lost") "بلاغ عن غرض مفقود" else "بلاغ عن غرض معثور عليه") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(reportTitle, { reportTitle = it }, label = { Text("اسم الغرض") }, singleLine = true)
                OutlinedTextField(reportCategory, { reportCategory = it }, label = { Text("التصنيف") }, singleLine = true)
                OutlinedTextField(reportDescription, { reportDescription = it }, label = { Text("الوصف") })
                OutlinedTextField(reportLocation, { reportLocation = it }, label = { Text("المكان") }, singleLine = true)
            }
        },
        confirmButton = { TextButton(onClick = {
            scope.launch {
                runCatching {
                    val payload = JSONObject().put("type", reportType).put("title", reportTitle).put("category", reportCategory).put("description", reportDescription).put("location", reportLocation).put("occurred_on", java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date()))
                    withContext(Dispatchers.IO) { ApiClient.post("lost-found", payload, context) }
                }.onSuccess { notice = "تم نشر البلاغ."; refresh++; showReport = false; reportTitle = ""; reportCategory = ""; reportDescription = ""; reportLocation = "" }
                    .onFailure { notice = it.message ?: "تعذر نشر البلاغ." }
            }
        }) { Text("نشر البلاغ") } },
        dismissButton = { TextButton(onClick = { showReport = false }) { Text("إلغاء") } }
    )

    if (claimItem != null) AlertDialog(
        onDismissRequest = { claimItem = null; claimDescription = "" },
        title = { Text("طلب استلام الغرض") },
        text = { OutlinedTextField(claimDescription, { claimDescription = it }, label = { Text("اكتب ما يثبت ملكيتك") }, minLines = 3) },
        confirmButton = { TextButton(onClick = {
            val report = claimItem ?: return@TextButton
            scope.launch {
                runCatching { withContext(Dispatchers.IO) { ApiClient.post("lost-found/${report.optLong("id")}/claims", JSONObject().put("description", claimDescription), context) } }
                    .onSuccess { notice = "تم إرسال طلب الاستلام للمراجعة."; refresh++; claimItem = null; claimDescription = "" }
                    .onFailure { notice = it.message ?: "تعذر إرسال الطلب." }
            }
        }) { Text("إرسال الطلب") } },
        dismissButton = { TextButton(onClick = { claimItem = null }) { Text("إلغاء") } }
    )
}

@Composable
private fun LostFoundCreateButton(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier.height(66.dp), shape = RoundedCornerShape(14.dp), color = WhiteColor, border = BorderStroke(1.dp, BorderColor)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, color = PrimaryBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

private fun statusLabel(status: String): String = when (status) {
    "open" -> "مفتوح"
    "pending" -> "قيد المراجعة"
    "approved" -> "تمت الموافقة"
    "rejected" -> "مرفوض"
    "claimed" -> "تم الاستلام"
    else -> status
}
