package com.example.myapplication3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        var current by remember {
            mutableStateOf(BottomTab.entries.first { it.label == "الرئيسية" })
        }
        val stack = remember { mutableStateListOf<String>() }
        val page = stack.lastOrNull()

        fun open(name: String) { stack.add(name) }
        fun back() { if (stack.isNotEmpty()) stack.removeAt(stack.lastIndex) }

        BackHandler(enabled = stack.isNotEmpty()) { back() }

        Scaffold(
            containerColor = BackgroundColor,
            bottomBar = {
                if (page == null || page in listOf("grades", "assignments", "announcements")) {
                    AppBottomBar(selected = current, onSelect = {
                        stack.clear()
                        current = it
                    })
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                when (page) {
                    "grades" -> GradesScreen(onCourseClick = { open("gradeDetails") })
                    "gradeDetails" -> GradeDetailsScreen(onBack = { back() })
                    "assignments" -> AssignmentsScreen(onActionClick = { open("assignmentDetails") })
                    "assignmentDetails" -> AssignmentDetailsScreen(onBack = { back() })
                    "announcements" -> AnnouncementsScreen()
                    "lectureDetails" -> LectureDetailsScreen(onBack = { back() })
                    "bookDetails" -> BookDetailsScreen(onBack = { back() })
                    "eventDetails" -> EventDetailsScreen(onBack = { back() })

                    else -> when (current.label) {
                        "الرئيسية" -> HomeScreen(
                            onGrades = { open("grades") },
                            onAssignments = { open("assignments") },
                            onAnnouncements = { open("announcements") },
                            onLecture = { open("lectureDetails") }
                        )
                        "الجدول" -> ScheduleScreen(onLectureClick = { open("lectureDetails") })
                        "المكتبة" -> LibraryScreen(
                            onBookClick = { open("bookDetails") },
                            onActionClick = { open("bookDetails") }
                        )
                        "الفعاليات" -> EventsScreen(onEventClick = { open("eventDetails") })
                        else -> PlaceholderScreen(current.label)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = HintColor)
    }
}
