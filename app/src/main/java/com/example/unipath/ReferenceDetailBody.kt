package com.example.unipath

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

@Composable
fun ReferenceDetailBody(type: String, item: JSONObject, course: JSONObject?, hasSubmission: Boolean, onPickFile: () -> Unit, modifier: Modifier = Modifier) {
    val title = item.optString("title", "التفاصيل")
    val description = item.optString("description").takeUnless { it == "null" }.orEmpty()
        .ifBlank { item.optString("body").takeUnless { it == "null" }.orEmpty() }
    Column(modifier.verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.End) {
        when (type) {
            "grade" -> GradeDetail(item, course)
            "lecture" -> LectureDetail(item, course, description)
            "event" -> EventDetail(item, title, description)
            "book" -> BookDetail(item, title, description)
            "assignment" -> AssignmentDetail(item, course, title, description, hasSubmission, onPickFile)
            else -> AnnouncementDetail(item, title, description)
        }
    }
}

@Composable
private fun GradeDetail(item: JSONObject, course: JSONObject?) {
    val percent = item.optDouble("percentage", 0.0).toFloat().coerceIn(0f, 100f)
    val letter = item.optString("letter", "—")
    Text(course?.optString("name", "المادة") ?: "المادة", color = TextColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Text("${course?.optString("code", "").orEmpty()} · ${item.optString("credit_hours")} ساعات معتمدة", color = HintColor, fontSize = 12.sp)
    Spacer(Modifier.height(20.dp))
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(132.dp)) {
            drawArc(ChipBg, -90f, 360f, false, style = Stroke(10.dp.toPx(), cap = StrokeCap.Round))
            drawArc(PrimaryBlue, -90f, 360f * percent / 100f, false, style = Stroke(10.dp.toPx(), cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(letter, color = PrimaryBlue, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text("${percent.toInt()}%", color = HintColor, fontSize = 12.sp)
        }
    }
    Spacer(Modifier.height(12.dp))
    Surface(color = ChipBg, shape = CircleShape) {
        Text("المجموع: ${item.optString("score")} من ${item.optString("max_score")}", modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp), color = TextColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
    Spacer(Modifier.height(15.dp))
    val grades = item.optJSONArray("items")
    if (grades != null) repeat(grades.length()) { index ->
        val row = grades.optJSONObject(index) ?: JSONObject()
        Surface(Modifier.fillMaxWidth().padding(bottom = 7.dp), color = WhiteColor, shape = RoundedCornerShape(13.dp), border = BorderStroke(1.dp, BorderColor)) {
            Column(Modifier.padding(11.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${row.optString("score")} / ${row.optString("max_score")}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextColor)
                    Text(row.optString("item_name"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextColor)
                }
                Spacer(Modifier.height(7.dp))
                LinearProgressIndicator(progress = { (row.optDouble("percentage", 0.0) / 100).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(4.dp), color = PrimaryBlue, trackColor = ChipBg)
            }
        }
    }
}

@Composable
private fun LectureDetail(item: JSONObject, course: JSONObject?, description: String) {
    Surface(Modifier.fillMaxWidth(), color = PrimaryBlue, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(17.dp), horizontalAlignment = Alignment.End) {
            Text(course?.optString("code", "").orEmpty(), color = WhiteColor.copy(alpha = .8f), fontSize = 11.sp)
            Text(course?.optString("name", "تفاصيل المحاضرة") ?: "تفاصيل المحاضرة", color = WhiteColor, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(course?.optString("instructor_name", "").orEmpty(), color = WhiteColor.copy(alpha = .9f), fontSize = 12.sp)
        }
    }
    Spacer(Modifier.height(10.dp))
    Surface(Modifier.fillMaxWidth(), color = WhiteColor, shape = RoundedCornerShape(15.dp), border = BorderStroke(1.dp, BorderColor)) {
        Column(Modifier.padding(14.dp)) {
            ReferenceDetailRow("الوقت", "${formatUiTime(item.optString("start_time"))} – ${formatUiTime(item.optString("end_time"))}")
            HorizontalDivider(color = BorderColor)
            ReferenceDetailRow("اليوم", formatUiDate(item.optString("date")))
            HorizontalDivider(color = BorderColor)
            ReferenceDetailRow("المكان", item.optString("room"))
            HorizontalDivider(color = BorderColor)
            ReferenceDetailRow("الحالة", readableDetailStatus(item.optString("status")))
        }
    }
    if (description.isNotBlank()) {
        Spacer(Modifier.height(14.dp)); Text("عن المادة", color = TextColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(description, color = HintColor, fontSize = 12.sp, lineHeight = 19.sp, textAlign = TextAlign.End)
    }
    if (item.optString("status") == "cancelled") Text(item.optString("cancel_reason"), color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 9.dp))
}

@Composable
private fun EventDetail(item: JSONObject, title: String, description: String) {
    Surface(Modifier.fillMaxWidth().height(95.dp), color = PrimaryBlue, shape = RoundedCornerShape(16.dp)) {
        Box(contentAlignment = Alignment.Center) { Text("☆", color = WhiteColor, fontSize = 42.sp) }
    }
    Spacer(Modifier.height(9.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        DetailChip(item.optString("category", "فعالية")); DetailChip(if (item.optBoolean("is_free")) "دخول مجاني" else "تسجيل مطلوب")
    }
    Spacer(Modifier.height(8.dp))
    Text(title, color = TextColor, fontSize = 19.sp, fontWeight = FontWeight.Bold)
    if (description.isNotBlank()) Text(description, color = HintColor, fontSize = 12.sp, lineHeight = 18.sp)
    Spacer(Modifier.height(12.dp))
    Surface(Modifier.fillMaxWidth(), color = WhiteColor, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, BorderColor)) {
        Column(Modifier.padding(13.dp)) {
            ReferenceDetailRow("الموعد", formatUiDateTime(item.optString("starts_at")), Icons.Outlined.CalendarMonth)
            ReferenceDetailRow("المكان", item.optString("location"), Icons.Outlined.LocationOn)
        }
    }
    Spacer(Modifier.height(8.dp))
    Surface(Modifier.fillMaxWidth(), color = WhiteColor, shape = RoundedCornerShape(13.dp), border = BorderStroke(1.dp, BorderColor)) {
        Column(Modifier.padding(12.dp)) {
            Text("${item.optInt("registered_count")} من ${item.optInt("capacity")} مسجل", color = TextColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            LinearProgressIndicator(progress = { if (item.optInt("capacity") > 0) item.optInt("registered_count").toFloat() / item.optInt("capacity") else 0f }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(5.dp), color = PrimaryBlue, trackColor = ChipBg)
            Text("متبقي ${item.optInt("seats_left")} مقعدًا", color = HintColor, fontSize = 10.sp, modifier = Modifier.padding(top = 5.dp))
        }
    }
    if (description.isNotBlank()) { Spacer(Modifier.height(13.dp)); Text("عن الفعالية", color = TextColor, fontWeight = FontWeight.Bold); Text(description, color = HintColor, fontSize = 12.sp, lineHeight = 18.sp) }
}

@Composable
private fun BookDetail(item: JSONObject, title: String, description: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(Modifier.size(74.dp), color = PrimaryBlue, shape = RoundedCornerShape(13.dp)) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.MenuBook, null, tint = WhiteColor, modifier = Modifier.size(34.dp)) } }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
            Text(title, color = TextColor, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text(item.optString("author"), color = HintColor, fontSize = 12.sp)
            Text("${item.optString("rating")} تقييم", color = HintColor, fontSize = 10.sp)
            DetailChip(item.optString("category", "كتاب"))
        }
    }
    Spacer(Modifier.height(16.dp))
    Text("عن الكتاب", color = TextColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    Text(description.ifBlank { "تفاصيل الكتاب ومعلوماته." }, color = HintColor, fontSize = 12.sp, lineHeight = 19.sp)
    Spacer(Modifier.height(12.dp))
    val bookFields = listOf("الناشر" to item.optString("publisher"), "سنة النشر" to item.optString("publication_year"), "اللغة" to item.optString("language"), "عدد الصفحات" to item.optString("pages"))
    bookFields.chunked(2).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { (label, value) ->
                Surface(Modifier.weight(1f).padding(bottom = 7.dp), color = WhiteColor, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, BorderColor)) {
                    Column(Modifier.padding(10.dp)) {
                        Text(label, color = HintColor, fontSize = 10.sp)
                        Text(value.ifBlank { "—" }, color = TextColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AssignmentDetail(item: JSONObject, course: JSONObject?, title: String, description: String, hasSubmission: Boolean, onPickFile: () -> Unit) {
    Text("${course?.optString("code").orEmpty()} · ${course?.optString("name").orEmpty()}", color = PrimaryBlue, fontSize = 11.sp)
    Text(title, color = TextColor, fontSize = 19.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(11.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MetricCard("موعد التسليم", formatUiDateTime(item.optString("due_at")), Modifier.weight(1f))
        MetricCard("الدرجة", "${item.optString("max_score")} (${item.optString("weight_percent")}%)", Modifier.weight(1f))
    }
    Spacer(Modifier.height(14.dp)); Text("الوصف", color = TextColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    Text(description.ifBlank { "لا يوجد وصف مرفق لهذا الواجب." }, color = HintColor, fontSize = 12.sp, lineHeight = 19.sp)
    val attachments = item.optJSONArray("attachments")
    if (attachments != null && attachments.length() > 0) {
        Spacer(Modifier.height(13.dp)); Text("المرفقات (${attachments.length()})", color = TextColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        repeat(attachments.length()) { i ->
            val attachment = attachments.optJSONObject(i)?.optString("name") ?: attachments.optString(i)
            Surface(Modifier.fillMaxWidth().padding(top = 6.dp), color = WhiteColor, shape = RoundedCornerShape(11.dp), border = BorderStroke(1.dp, BorderColor)) { Text(attachment, modifier = Modifier.padding(11.dp), color = TextColor, fontSize = 12.sp) }
        }
    }
    Spacer(Modifier.height(12.dp))
    Surface(onClick = onPickFile, modifier = Modifier.fillMaxWidth().height(78.dp), color = BackgroundColor, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, HintColor)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { Text("↑", color = PrimaryBlue, fontSize = 22.sp); Text(if (hasSubmission) "اختيار ملف بديل للتسليم" else "اضغط لاختيار ملف التسليم", color = PrimaryBlue, fontSize = 12.sp) }
    }
}

@Composable
private fun AnnouncementDetail(item: JSONObject, title: String, description: String) {
    DetailChip(item.optString("category", "إعلان"))
    Spacer(Modifier.height(10.dp))
    Text(title, color = TextColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Text(formatUiDateTime(item.optString("published_at")), color = HintColor, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
    Spacer(Modifier.height(14.dp))
    Text(description, color = TextColor, fontSize = 14.sp, lineHeight = 23.sp)
}

@Composable
private fun ReferenceDetailRow(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) Icon(icon, null, tint = PrimaryBlue, modifier = Modifier.padding(end = 8.dp))
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) { Text(label, color = HintColor, fontSize = 10.sp); Text(value.ifBlank { "—" }, color = TextColor, fontSize = 12.sp, fontWeight = FontWeight.Medium) }
    }
}

@Composable
private fun DetailChip(text: String) {
    Surface(color = ChipBg, shape = RoundedCornerShape(8.dp)) { Text(text, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), color = PrimaryBlue, fontSize = 10.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier) {
    Surface(modifier, color = WhiteColor, shape = RoundedCornerShape(13.dp), border = BorderStroke(1.dp, BorderColor)) { Column(Modifier.padding(11.dp), horizontalAlignment = Alignment.End) { Text(label, color = HintColor, fontSize = 10.sp); Text(value.ifBlank { "—" }, color = TextColor, fontSize = 12.sp, fontWeight = FontWeight.Bold) } }
}
