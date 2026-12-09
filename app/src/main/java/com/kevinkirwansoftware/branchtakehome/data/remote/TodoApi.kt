package com.kevinkirwansoftware.branchtakehome.data.remote

import com.kevinkirwansoftware.branchtakehome.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.coroutines.executeAsync
import javax.inject.Inject

class TodoApi @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json,
    @param:TodoApiBaseUrl private val baseUrl: HttpUrl,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    suspend fun getTodos(): List<TodoDto> = get(baseUrl.resolve("todos")!!)

    private suspend inline fun <reified T> get(url: HttpUrl): T = withContext(ioDispatcher) {
        val request = Request.Builder().url(url).get().build()
        client.newCall(request).executeAsync().use { response ->
            if (!response.isSuccessful) throw ApiException(response.code, response.message)
            json.decodeFromString<T>(response.body.string())
        }
    }
}
