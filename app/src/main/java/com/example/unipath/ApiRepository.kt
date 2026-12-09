package com.example.unipath

import android.content.Context
import android.net.Uri
import org.json.JSONObject

class ApiRepository(context: Context) {
    private val appContext = context.applicationContext

    suspend fun fetch(path: String): JSONObject = ApiClient.get(path, appContext)

    suspend fun post(path: String, body: JSONObject = JSONObject()): JSONObject = ApiClient.post(path, body, appContext)

    suspend fun patch(path: String, body: JSONObject = JSONObject()): JSONObject = ApiClient.patch(path, body, appContext)

    suspend fun put(path: String, body: JSONObject = JSONObject()): JSONObject = ApiClient.put(path, body, appContext)

    suspend fun delete(path: String): JSONObject = ApiClient.delete(path, appContext)

    suspend fun upload(
        path: String,
        uri: Uri,
        fieldName: String = "file",
        fields: Map<String, String> = emptyMap(),
        method: String = "POST"
    ): JSONObject = ApiClient.upload(path, uri, appContext, fieldName, fields, method)
}
