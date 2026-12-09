package com.example.unipath

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

data class AuthUiState(
    val loading: Boolean = false,
    val sessionChecked: Boolean = false,
    val token: String? = null,
    val message: String? = null,
    val error: String? = null,
    val resetCodeSent: Boolean = false,
    val resetCompleted: Boolean = false
)

class AuthRepository(context: Context) {
    private val appContext = context.applicationContext

    suspend fun currentToken(): String? = AuthStore.token(appContext)

    suspend fun login(email: String, password: String): String {
        val token = ApiClient.post("login", JSONObject().put("email", email).put("password", password), appContext).getString("token")
        AuthStore.save(appContext, token)
        return token
    }

    suspend fun register(name: String, studentId: String, email: String, password: String, confirmation: String): String {
        val payload = JSONObject()
            .put("name", name)
            .put("student_id", studentId)
            .put("email", email)
            .put("password", password)
            .put("password_confirmation", confirmation)
        val token = ApiClient.post("register", payload, appContext).getString("token")
        AuthStore.save(appContext, token)
        return token
    }

    suspend fun requestReset(email: String) {
        ApiClient.post("forgot-password", JSONObject().put("email", email), appContext)
    }

    suspend fun resetPassword(email: String, code: String, password: String, confirmation: String) {
        ApiClient.post("reset-password", JSONObject()
            .put("email", email)
            .put("code", code)
            .put("password", password)
            .put("password_confirmation", confirmation), appContext)
    }

    suspend fun logout() {
        runCatching { ApiClient.post("logout", JSONObject(), appContext) }
        AuthStore.clear(appContext)
    }
}

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun restoreSession() {
        if (_state.value.sessionChecked) return
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true)
            _state.value = _state.value.copy(loading = false, sessionChecked = true, token = repository.currentToken())
        }
    }

    fun login(email: String, password: String) = perform {
        val token = repository.login(email.trim(), password)
        _state.value.copy(token = token)
    }

    fun register(name: String, studentId: String, email: String, password: String, confirmation: String) = perform {
        val token = repository.register(name.trim(), studentId.trim(), email.trim(), password, confirmation)
        _state.value.copy(token = token)
    }

    fun requestReset(email: String) = perform {
        repository.requestReset(email.trim())
        _state.value.copy(resetCodeSent = true, message = "تم إرسال رمز الاستعادة إلى بريدك إذا كان مسجلًا.")
    }

    fun resetPassword(email: String, code: String, password: String, confirmation: String) = perform {
        repository.resetPassword(email.trim(), code.trim(), password, confirmation)
        _state.value.copy(resetCompleted = true, message = "تم تغيير كلمة المرور. سجّل الدخول من جديد.")
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _state.value = AuthUiState(sessionChecked = true)
        }
    }

    fun clearFeedback() {
        _state.value = _state.value.copy(message = null, error = null, resetCompleted = false, resetCodeSent = false)
    }

    private fun perform(action: suspend () -> AuthUiState) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null, message = null)
            runCatching { action() }
                .onSuccess { _state.value = it.copy(loading = false, sessionChecked = true) }
                .onFailure { _state.value = _state.value.copy(loading = false, error = it.message ?: "تعذر الاتصال بالخادم.") }
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AuthViewModel(AuthRepository(context)) as T
        }
    }
}
