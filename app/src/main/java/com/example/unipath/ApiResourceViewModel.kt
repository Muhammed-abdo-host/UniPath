package com.example.unipath

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

data class ApiScreenState(
    val loading: Boolean = true,
    val loadingMore: Boolean = false,
    val payload: JSONObject? = null,
    val error: String? = null,
    val hasMore: Boolean = false
)

class ApiResourceViewModel(private val repository: ApiRepository) : ViewModel() {
    private val _state = MutableStateFlow(ApiScreenState())
    val state: StateFlow<ApiScreenState> = _state.asStateFlow()

    fun load(path: String) {
        _state.value = _state.value.copy(loading = true, error = null)
        viewModelScope.launch {
            runCatching { repository.fetch(path) }
                .onSuccess { _state.value = ApiScreenState(loading = false, payload = it, hasMore = it.hasNextPage()) }
                .onFailure { _state.value = ApiScreenState(loading = false, error = it.message ?: "تعذر تحميل البيانات.") }
        }
    }

    fun loadMore(path: String) {
        val currentPayload = _state.value.payload ?: return
        val pageInfo = currentPayload.paginationInfo() ?: return
        if (_state.value.loadingMore || pageInfo.first >= pageInfo.second) return

        _state.value = _state.value.copy(loadingMore = true)
        viewModelScope.launch {
            runCatching { repository.fetch(path.withPage(pageInfo.first + 1)) }
                .onSuccess { nextPage ->
                    _state.value = _state.value.copy(
                        payload = currentPayload.appendPage(nextPage),
                        loadingMore = false,
                        hasMore = nextPage.hasNextPage(),
                        error = null
                    )
                }
                .onFailure {
                    _state.value = _state.value.copy(
                        loadingMore = false,
                        error = it.message ?: "تعذر تحميل المزيد من البيانات."
                    )
                }
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ApiResourceViewModel(ApiRepository(context)) as T
        }
    }
}

private fun JSONObject.paginationInfo(): Pair<Int, Int>? {
    val container = optJSONObject("data") ?: this
    val pagination = container.optJSONObject("meta") ?: container
    val current = pagination.optInt("current_page", 1)
    val last = pagination.optInt("last_page", current)
    return current to last
}

private fun JSONObject.hasNextPage(): Boolean = paginationInfo()?.let { it.first < it.second } ?: false

private fun JSONObject.appendPage(nextPage: JSONObject): JSONObject {
    val result = JSONObject(toString())
    val currentContainer = result.dataContainer() ?: return nextPage
    val newContainer = nextPage.dataContainer() ?: return result
    val merged = JSONArray()
    val oldRows = currentContainer.optJSONArray("data") ?: JSONArray()
    val newRows = newContainer.optJSONArray("data") ?: JSONArray()
    for (index in 0 until oldRows.length()) merged.put(oldRows.opt(index))
    for (index in 0 until newRows.length()) merged.put(newRows.opt(index))
    currentContainer.put("data", merged)
    newContainer.optJSONObject("links")?.let { currentContainer.put("links", it) }
    newContainer.optJSONObject("meta")?.let { currentContainer.put("meta", it) }
    listOf("current_page", "last_page", "from", "to", "path", "per_page", "total").forEach { key ->
        if (newContainer.has(key)) currentContainer.put(key, newContainer.opt(key))
    }
    return result
}

private fun JSONObject.dataContainer(): JSONObject? =
    optJSONObject("data")?.takeIf { it.has("data") } ?: this.takeIf { has("data") && optJSONArray("data") != null }

private fun String.withPage(page: Int): String =
    if (contains('?')) "$this&page=$page" else "$this?page=$page"
