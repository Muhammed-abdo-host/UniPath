package com.example.unipath

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun AppEntry() {
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.factory(context))
    val authState by authViewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var startupState by remember { mutableStateOf<AppStartupState?>(null) }
    var mustAuthenticate by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val state = OnboardingStore.state(context)
        startupState = state
        mustAuthenticate = state.authenticationRequired
        if (state.onboardingComplete && !state.authenticationRequired) authViewModel.restoreSession()
    }
    LaunchedEffect(authState.token, mustAuthenticate) {
        if (authState.token != null && mustAuthenticate) {
            OnboardingStore.authenticationSucceeded(context)
            mustAuthenticate = false
            startupState = AppStartupState(onboardingComplete = true, authenticationRequired = false)
        }
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        when {
            startupState == null -> UniPathSplashScreen()
            !startupState!!.onboardingComplete -> OnboardingScreen {
                scope.launch {
                    OnboardingStore.complete(context)
                    mustAuthenticate = true
                    startupState = AppStartupState(onboardingComplete = true, authenticationRequired = true)
                }
            }
            mustAuthenticate -> LoginScreen(authViewModel)
            !authState.sessionChecked -> UniPathSplashScreen()
            authState.token != null -> AppRoot(onLogout = authViewModel::logout)
            else -> LoginScreen(authViewModel)
        }
    }
}

@Composable
private fun LoginScreen(viewModel: AuthViewModel) {
    val authState by viewModel.state.collectAsStateWithLifecycle()
    var email by remember { mutableStateOf("student@university.edu.eg") }
    var password by remember { mutableStateOf("password") }
    var confirmation by remember { mutableStateOf("password") }
    var studentId by remember { mutableStateOf("") }
    var resetCode by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(false) }
    var isForgot by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(authState.resetCompleted) {
        if (authState.resetCompleted) {
            isForgot = false
            isRegister = false
            password = ""
            confirmation = ""
            viewModel.clearFeedback()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(shape = RoundedCornerShape(24.dp), color = ChipBg) {
            Icon(Icons.Outlined.School, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.padding(20.dp).size(40.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("UniPath", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = TextColor)
        Text("كل جامعتك في مكان واحد", color = HintColor)
        Spacer(Modifier.height(28.dp))

        if (isRegister) {
            OutlinedTextField(name, { name = it }, label = { Text("الاسم بالكامل") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(studentId, { studentId = it }, label = { Text("الرقم الجامعي") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
        }
        OutlinedTextField(email, { email = it }, label = { Text("البريد الجامعي") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        if (isForgot && authState.resetCodeSent) {
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(resetCode, { resetCode = it }, label = { Text("رمز الاستعادة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        if (!isForgot || authState.resetCodeSent) {
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(password, { password = it }, label = { Text(if (isForgot) "كلمة المرور الجديدة" else "كلمة المرور") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        }
        if ((isRegister || (isForgot && authState.resetCodeSent))) {
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(confirmation, { confirmation = it }, label = { Text("تأكيد كلمة المرور") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        }
        (localError ?: authState.error)?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 10.dp)) }
        authState.message?.let { Text(it, color = PrimaryBlue, modifier = Modifier.padding(top = 10.dp)) }
        Spacer(Modifier.height(16.dp))
        Button(
            enabled = !authState.loading,
            onClick = {
                val needsConfirmation = isRegister || (isForgot && authState.resetCodeSent)
                if (needsConfirmation && password != confirmation) {
                    localError = "كلمتا المرور غير متطابقتين."
                } else {
                    localError = null
                    when {
                        isForgot && !authState.resetCodeSent -> viewModel.requestReset(email)
                        isForgot -> viewModel.resetPassword(email, resetCode, password, confirmation)
                        isRegister -> viewModel.register(name, studentId, email, password, confirmation)
                        else -> viewModel.login(email, password)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
        ) {
            if (authState.loading) CircularProgressIndicator(modifier = Modifier.size(22.dp), color = WhiteColor)
            else Text(
                when {
                    isForgot && !authState.resetCodeSent -> "إرسال رمز الاستعادة"
                    isForgot -> "تغيير كلمة المرور"
                    isRegister -> "إنشاء الحساب"
                    else -> "تسجيل الدخول"
                },
                fontWeight = FontWeight.Bold
            )
        }
        if (isForgot) {
            TextButton(onClick = { isForgot = false; localError = null; viewModel.clearFeedback() }) { Text("العودة لتسجيل الدخول") }
        } else {
            TextButton(onClick = { isForgot = true; isRegister = false; localError = null; viewModel.clearFeedback() }) { Text("نسيت كلمة المرور؟") }
            TextButton(onClick = { isRegister = !isRegister; localError = null; viewModel.clearFeedback() }) {
                Text(if (isRegister) "عندي حساب بالفعل" else "إنشاء حساب طالب جديد")
            }
            if (!isRegister) Text("حساب التجربة: student@university.edu.eg · password", color = HintColor, fontSize = 12.sp)
        }
    }
}
