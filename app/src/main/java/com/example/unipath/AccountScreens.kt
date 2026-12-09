package com.example.unipath

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.json.JSONObject

@Composable
fun EditAccountScreen(
    onSaveProfile: (String, Uri?) -> Unit,
    onChangePassword: (String, String, String) -> Unit,
    onPickAvatar: () -> Unit,
    avatar: Uri? = null
) {
    val context = LocalContext.current
    val profileViewModel: ApiResourceViewModel = viewModel(key = "account-edit", factory = ApiResourceViewModel.factory(context))
    val profileState by profileViewModel.state.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { profileViewModel.load("me") }
    LaunchedEffect(profileState.payload) {
        val user = profileState.payload?.optJSONObject("user") ?: return@LaunchedEffect
        name = user.optString("name")
        email = user.optString("email")
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(ScreenPadding)) {
        ScreenTitle("تعديل الحساب", "حدّث بيانات حسابك الجامعي")
        OutlinedTextField(value = name, onValueChange = { name = it }, modifier = Modifier.fillMaxWidth(), label = { Text("الاسم") }, singleLine = true)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = email, onValueChange = {}, modifier = Modifier.fillMaxWidth(), label = { Text("البريد الجامعي") }, enabled = false, singleLine = true)
        Spacer(Modifier.height(10.dp))
        OutlinedButton(onClick = onPickAvatar, modifier = Modifier.fillMaxWidth()) { Text(if (avatar == null) "اختيار صورة شخصية" else "تم اختيار صورة") }
        Button(onClick = { onSaveProfile(name, avatar) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("حفظ بيانات الحساب") }
        HorizontalDivider(Modifier.padding(vertical = 20.dp))
        Text("تغيير كلمة المرور", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(currentPassword, { currentPassword = it }, modifier = Modifier.fillMaxWidth(), label = { Text("كلمة المرور الحالية") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(newPassword, { newPassword = it }, modifier = Modifier.fillMaxWidth(), label = { Text("كلمة المرور الجديدة") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(confirmation, { confirmation = it }, modifier = Modifier.fillMaxWidth(), label = { Text("تأكيد كلمة المرور الجديدة") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
        Button(onClick = { onChangePassword(currentPassword, newPassword, confirmation) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("تحديث كلمة المرور") }
    }
}
