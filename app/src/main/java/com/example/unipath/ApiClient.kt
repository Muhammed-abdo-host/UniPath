package com.example.unipath

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.google.gson.Gson
import com.google.gson.JsonElement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import okio.BufferedSink
import okio.source
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PATCH
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Url
import java.io.IOException

interface UniPathApi {
    @GET suspend fun get(@Url url: String): Response<ResponseBody>
    @POST suspend fun post(@Url url: String, @Body body: RequestBody): Response<ResponseBody>
    @PUT suspend fun put(@Url url: String, @Body body: RequestBody): Response<ResponseBody>
    @PATCH suspend fun patch(@Url url: String, @Body body: RequestBody): Response<ResponseBody>
    @DELETE suspend fun delete(@Url url: String): Response<ResponseBody>

    @Multipart
    @POST
    suspend fun upload(
        @Url url: String,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part file: MultipartBody.Part
    ): Response<ResponseBody>
}

object ApiClient {
    private val gson = Gson()
    @Volatile private var retrofit: Retrofit? = null
    @Volatile private var api: UniPathApi? = null

    suspend fun get(path: String, context: Context): JSONObject {
        val key = path
        return try {
            val payload = execute(service(context).get(url(path)), context)
            LocalDatabase.get(context).cacheDao().save(CachedApiResponse(key, payload.toString(), System.currentTimeMillis()))
            payload
        } catch (error: ApiException) {
            throw error
        } catch (error: IOException) {
            val cached = LocalDatabase.get(context).cacheDao().find(key)
            if (cached != null) JSONObject(cached.payload) else throw error
        }
    }

    suspend fun post(path: String, body: JSONObject, context: Context): JSONObject =
        execute(service(context).post(url(path), body.toJsonRequestBody()), context)

    suspend fun patch(path: String, body: JSONObject, context: Context): JSONObject =
        execute(service(context).patch(url(path), body.toJsonRequestBody()), context)

    suspend fun put(path: String, body: JSONObject, context: Context): JSONObject =
        execute(service(context).put(url(path), body.toJsonRequestBody()), context)

    suspend fun delete(path: String, context: Context): JSONObject = execute(service(context).delete(url(path)), context)

    suspend fun upload(
        path: String,
        uri: Uri,
        context: Context,
        fieldName: String = "file",
        fields: Map<String, String> = emptyMap(),
        method: String = "POST"
    ): JSONObject {
        val resolver = context.contentResolver
        val name = resolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex >= 0) cursor.getString(nameIndex) else "upload"
        } ?: "upload"
        val contentType = resolver.getType(uri)?.toMediaTypeOrNull() ?: "application/octet-stream".toMediaTypeOrNull()
        val fileBody = object : RequestBody() {
            override fun contentType() = contentType

            override fun writeTo(sink: BufferedSink) {
                val stream = resolver.openInputStream(uri) ?: throw IOException("تعذر قراءة الملف المحدد.")
                stream.source().use { sink.writeAll(it) }
            }
        }
        val safeName = name.replace("\"", "").replace("\\", "").replace("\r", "").replace("\n", "")
        val parts = fields.toMutableMap()
        if (method == "PUT" || method == "PATCH") parts["_method"] = method
        val fieldParts = parts.mapValues { (_, value) -> value.toRequestBody("text/plain".toMediaTypeOrNull()) }
        val file = MultipartBody.Part.createFormData(fieldName, safeName, fileBody)

        return execute(service(context).upload(url(path), fieldParts, file), context)
    }

    private fun service(context: Context): UniPathApi {
        api?.let { return it }
        return synchronized(this) {
            api ?: createRetrofit(context.applicationContext).create(UniPathApi::class.java).also { api = it }
        }
    }

    private fun createRetrofit(context: Context): Retrofit {
        retrofit?.let { return it }
        return synchronized(this) {
            retrofit ?: run {
                val authHeader = Interceptor { chain ->
                    val token = runBlocking(Dispatchers.IO) { AuthStore.token(context) }
                    val request = chain.request().newBuilder()
                        .header("Accept", "application/json")
                        .apply { if (!token.isNullOrBlank()) header("Authorization", "Bearer $token") }
                        .build()
                    chain.proceed(request)
                }
                val client = OkHttpClient.Builder().addInterceptor(authHeader).build()
                Retrofit.Builder()
                    .baseUrl(BuildConfig.API_BASE_URL.trimEnd('/') + "/")
                    .client(client)
                    .build()
                    .also { retrofit = it }
            }
        }
    }

    private fun url(path: String): String = BuildConfig.API_BASE_URL.trimEnd('/') + "/" + path.trimStart('/')

    private fun JSONObject.toJsonRequestBody(): RequestBody {
        val json = gson.fromJson(toString(), JsonElement::class.java)
        return gson.toJson(json).toRequestBody(JSON_MEDIA_TYPE)
    }

    private suspend fun execute(response: Response<ResponseBody>, context: Context): JSONObject = withContext(Dispatchers.IO) {
        val bodyText = (if (response.isSuccessful) response.body() else response.errorBody())?.string().orEmpty()
        val payload = if (bodyText.isBlank()) JSONObject() else JSONObject(gson.toJson(gson.fromJson(bodyText, JsonElement::class.java)))
        if (response.isSuccessful) return@withContext payload

        val errors = payload.optJSONObject("errors")
        val firstError = errors?.let { errorObject ->
            errorObject.keys().asSequence().mapNotNull { key -> errorObject.optJSONArray(key)?.optString(0) }.firstOrNull()
        }
        throw ApiException(firstError ?: payload.optString("message", context.getString(R.string.http_error, response.code())), response.code())
    }

    suspend fun clearCache(context: Context) {
        LocalDatabase.get(context).cacheDao().clear()
    }

    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaTypeOrNull()
}

class ApiException(message: String, val statusCode: Int) : IOException(message)
