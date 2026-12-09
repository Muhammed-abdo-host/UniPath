package com.example.unipath

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.FolderShared
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

private data class CourseGrade(val code: String, val name: String, val score: String, val grade: String)
private val courseGrades = listOf(
    CourseGrade("AI230", "الرؤية الحاسوبية", "119 / 150", "B"),
    CourseGrade("CS231", "هياكل البيانات", "87 / 100", "A-"),
    CourseGrade("IS220", "نظم قواعد البيانات", "78 / 100", "B+")
)

@Composable
fun GradesScreen(onCourseClick: () -> Unit = {}) {
    Column(Modifier.fillMaxSize().padding(horizontal = ScreenPadding)) {
        ScreenTitle("الدرجات", "الفصل الدراسي الأول · 2026/2027")
        UniPathCard(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("المعدل التراكمي", color = HintColor, fontSize = 14.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("3.42 / 4.00", color = TextColor, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                }
                Surface(shape = CircleShape, color = ChipBg) {
                    Text("جيد جدًا", color = PrimaryBlue, modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("مواد هذا الفصل", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(courseGrades) { course ->
                Surface(onClick = onCourseClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = WhiteColor, border = BorderStroke(1.dp, BorderColor)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(14.dp), color = ChipBg) {
                            Text(course.grade, color = PrimaryBlue, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(course.name, color = TextColor, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text("${course.code} · ${course.score}", color = HintColor, fontSize = 13.sp)
                        }
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = HintColor)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    onEditAccount: () -> Unit,
    onReservedBooks: () -> Unit,
    onMyEvents: () -> Unit,
    onMyReports: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val profileViewModel: ApiResourceViewModel = viewModel(key = "profile", factory = ApiResourceViewModel.factory(context))
    val profileState by profileViewModel.state.collectAsStateWithLifecycle()
    val student = profileState.payload?.optJSONObject("user")
    LaunchedEffect(Unit) { profileViewModel.load("me") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = ScreenPadding)) {
        ScreenTitle("حسابي")
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(shape = CircleShape, color = PrimaryBlue, modifier = Modifier.size(62.dp)) {
                Box(contentAlignment = Alignment.Center) { Text(student?.optString("name")?.take(1) ?: "ط", color = WhiteColor, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.height(8.dp))
            Text(student?.optString("name", "الطالب") ?: "الطالب", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextColor)
            Text(student?.optString("email", "") ?: "", color = HintColor, fontSize = 11.sp)
        }
        Spacer(Modifier.height(14.dp))
        UniPathCard(Modifier.fillMaxWidth()) {
            ProfileInfoRow("الرقم الجامعي", student?.optString("student_id").orEmpty())
            HorizontalDivider(color = BorderColor)
            ProfileInfoRow("القسم", student?.optString("department").orEmpty())
            HorizontalDivider(color = BorderColor)
            ProfileInfoRow("الفرقة", student?.optString("level").orEmpty().let(::readableStudentLevel))
        }
        Spacer(Modifier.height(12.dp))
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp), color = WhiteColor, border = BorderStroke(1.dp, BorderColor)) {
            Column {
                ProfileAction("تعديل الحساب", onEditAccount)
                HorizontalDivider(color = BorderColor)
                ProfileAction("كتبي المحجوزة", onReservedBooks)
                HorizontalDivider(color = BorderColor)
                ProfileAction("فعالياتي", onMyEvents)
                HorizontalDivider(color = BorderColor)
                ProfileAction("بلاغاتي", onMyReports)
            }
        }
        Spacer(Modifier.height(4.dp))
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
            border = BorderStroke(1.dp, Color(0xFFE5A4A0)),
            shape = RoundedCornerShape(10.dp)
        ) { Text("تسجيل الخروج", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
    }
}

private fun readableStudentLevel(level: String): String = when (level.trim()) {
    "1", "1.0" -> "الأولى"
    "2", "2.0" -> "الثانية"
    "3", "3.0" -> "الثالثة"
    "4", "4.0" -> "الرابعة"
    "5", "5.0" -> "الخامسة"
    else -> level
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = HintColor, fontSize = 11.sp)
        Text(value.ifBlank { "—" }, color = TextColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ProfileAction(title: String, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(0.dp), color = WhiteColor) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, fontWeight = FontWeight.SemiBold, color = TextColor, fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            Text("‹", color = HintColor, fontSize = 18.sp)
        }
    }
}

@Composable
fun LostFoundScreen() {
    val context = LocalContext.current
    var showForm by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    val reports = remember { mutableStateListOf("سماعة لاسلكية سوداء · مبنى الهندسة · اليوم", "بطاقة جامعية · المكتبة المركزية · أمس") }
    Column(Modifier.fillMaxSize().padding(horizontal = ScreenPadding)) {
        ScreenTitle("المفقودات والمعثورات", "شارك البلاغات مع طلاب الجامعة")
        Button(onClick = { showForm = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) {
            Text("إضافة بلاغ جديد", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(reports) { report ->
                UniPathCard(Modifier.fillMaxWidth()) {
                    Text(report, color = TextColor, modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Medium)
                }
            }
        }
    }
    if (showForm) AlertDialog(
        onDismissRequest = { showForm = false },
        title = { Text("بلاغ مفقودات") },
        text = { OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("وصف الغرض ومكانه") }, singleLine = true) },
        confirmButton = { TextButton(onClick = { if (title.isNotBlank()) reports.add(0, context.getString(R.string.new_report, title)); title = ""; showForm = false }) { Text("نشر البلاغ") } },
        dismissButton = { TextButton(onClick = { showForm = false }) { Text("إلغاء") } }
    )
}

@Composable
fun NotificationsScreen() {
    val notices = listOf(
        "تم تحديث جدول محاضراتك", "موعد تسليم واجب تعلم الآلة غدًا", "صدر إعلان جديد من شؤون الطلاب", "تم تأكيد تسجيلك في ملتقى التوظيف"
    )
    Column(Modifier.fillMaxSize().padding(horizontal = ScreenPadding)) {
        ScreenTitle("الإشعارات", "تحديثات حسابك الجامعي")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(notices) { notice ->
                UniPathCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = CircleShape, color = ChipBg, modifier = Modifier.size(42.dp)) {
                            Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Notifications, contentDescription = null, tint = PrimaryBlue) }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(notice, color = TextColor, fontWeight = FontWeight.SemiBold)
                            Text("منذ قليل", color = HintColor, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun DashboardScreen(
    onGrades: () -> Unit,
    onAssignments: () -> Unit,
    onAnnouncements: () -> Unit,
    onLostFound: () -> Unit,
    onLecture: () -> Unit,
    onNotifications: () -> Unit
) {
    val context = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    val dashboardViewModel: ApiResourceViewModel = viewModel(key = "dashboard", factory = ApiResourceViewModel.factory(context))
    val dashboardState by dashboardViewModel.state.collectAsStateWithLifecycle()
    val dashboard = dashboardState.payload
    val error = dashboardState.error
    val loading = dashboardState.loading
    LaunchedEffect(refresh) {
        dashboardViewModel.load("home")
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = ScreenPadding)) {
        val user = dashboard?.optJSONObject("user")
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                ScreenTitle(
                    stringResource(R.string.welcome_student, user?.optString("name", "طالب") ?: "طالب"),
                    java.text.SimpleDateFormat("EEEE، d MMMM yyyy", java.util.Locale("ar", "EG")).format(java.util.Date())
                )
            }
            val unreadCount = dashboard?.optJSONObject("stats")?.optInt("unread_notifications") ?: 0
            BadgedBox(badge = { if (unreadCount > 0) Badge { Text(unreadCount.toString()) } }) {
                IconButton(onClick = onNotifications) {
                    Icon(Icons.Outlined.Notifications, contentDescription = localizedUiText(context, "الإشعارات"))
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DashboardShortcut(Icons.Outlined.BarChart, "الدرجات", onGrades, Modifier.weight(1f))
            DashboardShortcut(Icons.Outlined.Assignment, "الواجبات", onAssignments, Modifier.weight(1f))
            DashboardShortcut(Icons.Outlined.Campaign, "الإعلانات", onAnnouncements, Modifier.weight(1f))
            DashboardShortcut(Icons.Outlined.Search, "المفقودات", onLostFound, Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))
        if (loading) {
            Box(Modifier.fillMaxWidth().padding(42.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = PrimaryBlue) }
        } else if (error != null) {
            UniPathCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                    Text("تعذر الاتصال بالجامعة", fontWeight = FontWeight.Bold, color = TextColor)
                    Text(error.orEmpty(), color = HintColor, fontSize = 13.sp)
                    TextButton(onClick = { refresh++ }) { Icon(Icons.Outlined.Refresh, contentDescription = null); Text("إعادة المحاولة") }
                }
            }
        } else {
            val stats = dashboard?.optJSONObject("stats") ?: JSONObject()
            UniPathCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(vertical = 18.dp)) {
                    DashboardStat(stats.optInt("lectures_today").toString(), "محاضرات", Modifier.weight(1f))
                    DashboardStat(stats.optInt("upcoming_tasks").toString(), "مهام", Modifier.weight(1f))
                    DashboardStat(stats.optInt("pending_assignments").toString(), "واجب", Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(22.dp))
            Text("محاضرتك القادمة", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
            Spacer(Modifier.height(10.dp))
            val lecture = dashboard?.optJSONObject("next_lecture")
            UniPathCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(17.dp)) {
                    if (lecture == null) {
                        Text("لا توجد محاضرات قادمة مسجلة", color = HintColor)
                    } else {
                        val course = lecture.optJSONObject("course")
                        Text(course?.optString("code", "") ?: "", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                        Text(course?.optString("name", "محاضرة") ?: "محاضرة", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
                        Spacer(Modifier.height(6.dp))
                        val lectureDate = formatLectureDate(lecture.optString("date"))
                        val lectureTime = formatLectureTime(lecture.optString("start_time"))
                        val lectureRoom = lecture.optString("room").takeIf { it.isNotBlank() }
                        Text(listOfNotNull(lectureDate, lectureTime, lectureRoom).joinToString(" · "), color = HintColor)
                        TextButton(onClick = onLecture) { Text("تفاصيل الجدول") }
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
            Text("آخر إعلان", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextColor)
            Spacer(Modifier.height(10.dp))
            val announcement = dashboard?.optJSONObject("announcement")
            UniPathCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(17.dp)) {
                    Text(announcement?.optString("title", "لا توجد إعلانات جديدة") ?: "لا توجد إعلانات جديدة", fontWeight = FontWeight.Bold, color = TextColor)
                    announcement?.optString("body")?.takeIf { it.isNotBlank() }?.let { Text(it, color = HintColor, modifier = Modifier.padding(top = 6.dp)) }
                    TextButton(onClick = onAnnouncements) { Text("كل الإعلانات") }
                }
            }
            Spacer(Modifier.height(14.dp))
            OutlinedButton(onClick = onGrades, modifier = Modifier.fillMaxWidth()) { Text("عرض الدرجات") }
            Spacer(Modifier.height(8.dp))
            Button(onClick = onAssignments, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) {
                Text("فتح واجباتي")
            }
        }
    }
}

@Composable
private fun DashboardShortcut(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 68.dp),
        shape = RoundedCornerShape(16.dp),
        color = WhiteColor,
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
            Text(label, fontSize = 11.sp, color = TextColor, maxLines = 1)
        }
    }
}

private fun formatLectureDate(value: String): String {
    val rawDate = value.substringBefore('T').takeIf { it.isNotBlank() } ?: return ""
    val parsed = runCatching {
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply { isLenient = false }.parse(rawDate)
    }.getOrNull() ?: return rawDate
    return java.text.SimpleDateFormat("EEEE، d MMMM", java.util.Locale("ar", "EG")).format(parsed)
}

private fun formatLectureTime(value: String): String {
    val rawTime = value.take(8).takeIf { it.isNotBlank() } ?: return ""
    val parsed = runCatching {
        java.text.SimpleDateFormat(if (rawTime.length == 5) "HH:mm" else "HH:mm:ss", java.util.Locale.US)
            .apply { isLenient = false }.parse(rawTime)
    }.getOrNull() ?: return rawTime
    return java.text.SimpleDateFormat("h:mm a", java.util.Locale("ar", "EG")).format(parsed)
}

@Composable
private fun DashboardStat(value: String, label: String, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
        Text(label, fontSize = 13.sp, color = HintColor)
    }
}
