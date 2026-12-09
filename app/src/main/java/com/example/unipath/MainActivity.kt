package com.example.unipath

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = UniPathColorScheme) {
                CompositionLocalProvider(LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = UniPathFont)) {
                    AppEntry()
                }
            }
        }
    }
}

@Composable
fun AppRoot(onLogout: () -> Unit = {}) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "home"
    val currentTab = when (currentRoute) {
        "schedule" -> BottomTab.Schedule
        "library", "library/reserved" -> BottomTab.Library
        "events", "events/mine" -> BottomTab.Events
        "profile" -> BottomTab.Profile
        else -> BottomTab.Home
    }
    var selectedSubmissionUri by remember { mutableStateOf<Uri?>(null) }
    var selectedAvatarUri by remember { mutableStateOf<Uri?>(null) }
    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> selectedAvatarUri = uri }
    val documentPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        selectedSubmissionUri = uri
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = BackgroundColor,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (currentRoute in setOf("home", "schedule", "library", "library/reserved", "events", "events/mine", "profile", "grades", "assignments", "announcements")) AppBottomBar(currentTab) { tab ->
                    val route = when (tab) {
                        BottomTab.Home -> "home"
                        BottomTab.Schedule -> "schedule"
                        BottomTab.Library -> "library"
                        BottomTab.Events -> "events"
                        BottomTab.Profile -> "profile"
                    }
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }
        ) { padding ->
            NavHost(navController = navController, startDestination = "home", modifier = Modifier.fillMaxSize().padding(padding)) {
                composable("home") {
                    DashboardScreen(
                        onGrades = { navController.navigate("grades") },
                        onAssignments = { navController.navigate("assignments") },
                        onAnnouncements = { navController.navigate("announcements") },
                        onLostFound = { navController.navigate("lostFound") },
                        onLecture = { navController.navigate("schedule") },
                        onNotifications = { navController.navigate("notifications") }
                    )
                }
                composable("schedule") {
                    ReferenceScheduleScreen(onLectureClick = { id -> navController.navigate("apiDetail/lecture/$id") })
                }
                composable("library") {
                    ReferenceLibraryScreen(onBookClick = { id -> navController.navigate("apiDetail/book/$id") })
                }
                composable("library/reserved") { ReferenceLibraryScreen(onBookClick = { id -> navController.navigate("apiDetail/book/$id") }, initialMine = true) }
                composable("events") {
                    ReferenceEventsScreen(
                        onEventClick = { id -> navController.navigate("apiDetail/event/$id") }
                    )
                }
                composable("events/mine") { ReferenceEventsScreen(onEventClick = { id -> navController.navigate("apiDetail/event/$id") }, initialMine = true) }
                composable("profile") {
                    ProfileScreen(
                        onEditAccount = { navController.navigate("editAccount") },
                        onReservedBooks = { navController.navigate("library/reserved") },
                        onMyEvents = { navController.navigate("events/mine") },
                        onMyReports = { navController.navigate("lostFound/mine") },
                        onLogout = onLogout
                    )
                }
                composable("grades") {
                    ReferenceGradesScreen(
                        onNotifications = { navController.navigate("notifications") },
                        onCourseClick = { id -> navController.navigate("apiDetail/grade/$id") }
                    )
                }
                composable("gradeDetails") { GradeDetailsScreen(onBack = { navController.popBackStack() }) }
                composable("assignments") {
                    ReferenceAssignmentsScreen(
                        onAssignmentClick = { id -> navController.navigate("apiDetail/assignment/$id") },
                        onNotifications = { navController.navigate("notifications") }
                    )
                }
                composable(
                    route = "apiDetail/{type}/{id}",
                    arguments = listOf(navArgument("type") { type = NavType.StringType }, navArgument("id") { type = NavType.LongType })
                ) { entry ->
                    val type = entry.arguments?.getString("type").orEmpty()
                    val id = entry.arguments?.getLong("id") ?: 0L
                    ApiDetailScreen(
                        type = type,
                        id = id,
                        onBack = { navController.popBackStack() },
                        onPickFile = { documentPicker.launch(arrayOf("*/*")) },
                        onSubmitFile = {
                            val uri = selectedSubmissionUri
                            if (uri == null || type != "assignment" || id == 0L) {
                                scope.launch { snackbarHostState.showSnackbar(localizedUiText(context, "اختار ملف التسليم الأول.")) }
                            } else {
                                scope.launch {
                                    runCatching {
                                        withContext(Dispatchers.IO) { ApiClient.upload("assignments/$id/submission", uri, context) }
                                    }.onSuccess {
                                        selectedSubmissionUri = null
                                        snackbarHostState.showSnackbar(localizedUiText(context, "تم تسليم الواجب."))
                                    }.onFailure {
                                        snackbarHostState.showSnackbar(it.message ?: localizedUiText(context, "تعذر تسليم الواجب."))
                                    }
                                }
                            }
                        },
                        onReadPdf = { path ->
                            if (!path.startsWith("books/")) {
                                scope.launch { snackbarHostState.showSnackbar(localizedUiText(context, "ملف الكتاب غير متاح.")) }
                            } else {
                                val encodedPath = path.split('/').joinToString("/") { Uri.encode(it) }
                                val serverRoot = BuildConfig.API_BASE_URL.substringBefore("/api/").trimEnd('/')
                                val pdfUri = Uri.parse("$serverRoot/storage/$encodedPath")
                                val intent = Intent(Intent.ACTION_VIEW).setDataAndType(pdfUri, "application/pdf")
                                runCatching { context.startActivity(Intent.createChooser(intent, localizedUiText(context, "فتح ملف PDF"))) }
                                    .onFailure { scope.launch { snackbarHostState.showSnackbar(localizedUiText(context, "لا يوجد تطبيق لفتح ملفات PDF.")) } }
                            }
                        }
                    )
                }
                composable("announcements") {
                    ReferenceAnnouncementsScreen(onAnnouncementClick = { id -> navController.navigate("apiDetail/announcement/$id") })
                }
                composable("lostFound") {
                    ReferenceLostFoundScreen(onBack = { navController.popBackStack() })
                }
                composable("lostFound/mine") { ReferenceLostFoundScreen(onBack = { navController.popBackStack() }, initialMine = true) }
                composable("notifications") {
                    ReferenceNotificationsScreen(onBack = { navController.popBackStack() })
                }
                composable("editAccount") {
                    EditAccountScreen(
                        onPickAvatar = { avatarPicker.launch(arrayOf("image/*")) },
                        avatar = selectedAvatarUri,
                        onSaveProfile = { name, avatar ->
                            scope.launch {
                                runCatching {
                                    withContext(Dispatchers.IO) {
                                        if (avatar != null) ApiClient.upload("me", avatar, context, "avatar", mapOf("name" to name), "PUT")
                                        else ApiClient.put("me", JSONObject().put("name", name), context)
                                    }
                                }.onSuccess { snackbarHostState.showSnackbar(localizedUiText(context, "تم حفظ بيانات الحساب.")) }
                                    .onFailure { snackbarHostState.showSnackbar(it.message ?: localizedUiText(context, "تعذر تحديث الحساب.")) }
                            }
                        },
                        onChangePassword = { currentPassword, newPassword, confirmation ->
                            if (newPassword != confirmation) {
                                scope.launch { snackbarHostState.showSnackbar(localizedUiText(context, "كلمتا المرور غير متطابقتين.")) }
                            } else {
                                scope.launch {
                                    runCatching {
                                        withContext(Dispatchers.IO) {
                                            ApiClient.patch(
                                                "me/password",
                                                JSONObject().put("current_password", currentPassword)
                                                    .put("password", newPassword)
                                                    .put("password_confirmation", confirmation),
                                                context
                                            )
                                        }
                                    }.onSuccess { snackbarHostState.showSnackbar(localizedUiText(context, "تم تحديث كلمة المرور.")) }
                                        .onFailure { snackbarHostState.showSnackbar(it.message ?: localizedUiText(context, "تعذر تحديث كلمة المرور.")) }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
