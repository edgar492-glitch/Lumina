package com.example.proyectokotlin

import app.cash.sqldelight.coroutines.asFlow
import com.example.proyectokotlin.db.LuminaDatabase
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

data class ChatMessage(
    val id: String,
    val role: ChatRole,
    val content: String,
    val timestamp: Long
)

enum class ChatRole { User, Model }

/**
 * Configure this from the host application before calling [App]. Desktop also reads
 * the GEMINI_API_KEY environment variable when this value is empty.
 */
object GeminiConfig {
    var apiKey: String = "API_KEY"
    const val model: String = "gemini-3.5-flash-lite"
}

class ChatRepository(
    database: LuminaDatabase,
    private val client: HttpClient = geminiHttpClient(),
    private val apiKey: () -> String = { GeminiConfig.apiKey.ifBlank { defaultGeminiApiKey() } }
) {
    private val queries = database.luminaQueries

    fun observeMessages(): Flow<List<ChatMessage>> = queries.selectAllChatMessages().asFlow().map { query ->
        query.executeAsList().map {
            ChatMessage(it.id, if (it.role == "user") ChatRole.User else ChatRole.Model, it.content, it.timestamp)
        }
    }

    suspend fun sendUserMessage(content: String) {
        val cleaned = content.trim()
        require(cleaned.isNotEmpty())
        save(ChatRole.User, cleaned)
        val key = apiKey().trim()
        check(key.isNotEmpty()) { "Configura GeminiConfig.apiKey o la variable GEMINI_API_KEY antes de usar Modo IA." }
        val history = queries.selectAllChatMessages().executeAsList().map {
            GeminiContent(if (it.role == "user") "user" else "model", listOf(GeminiPart(it.content)))
        }
        val httpResponse = client.post {
            url("https://generativelanguage.googleapis.com/v1beta/models/${GeminiConfig.model}:generateContent")
            contentType(ContentType.Application.Json)
            header("x-goog-api-key", key)
            setBody(GeminiRequest(history))
        }
        val responseBody = httpResponse.bodyAsText()
        if (!httpResponse.status.isSuccess()) {
            val apiError = runCatching {
                GeminiJson.decodeFromString<GeminiErrorResponse>(responseBody).error
            }.getOrNull()
            val serverMessage = apiError?.message ?: responseBody.take(1_000).ifBlank { "Sin detalles del servidor." }
            val message = "Gemini respondió HTTP ${httpResponse.status.value}: $serverMessage"
            println(message)
            throw GeminiApiException(message)
        }

        val response = runCatching { GeminiJson.decodeFromString<GeminiResponse>(responseBody) }
            .getOrElse { error ->
                val message = "Gemini respondió HTTP ${httpResponse.status.value}, pero el JSON no se pudo leer: ${error.message}. Cuerpo: ${responseBody.take(1_000)}"
                println(message)
                throw GeminiApiException(message)
            }
        val reply = response.candidates.firstOrNull()?.content?.parts
            ?.joinToString("") { it.text.orEmpty() }
            ?.trim()
            .orEmpty()
        if (reply.isEmpty()) {
            val candidate = response.candidates.firstOrNull()
            val details = listOfNotNull(
                response.promptFeedback?.blockReason?.let { "prompt bloqueado: $it" },
                candidate?.finishReason?.let { "finishReason: $it" },
                candidate?.finishMessage?.let { "detalle: $it" }
            ).joinToString("; ").ifBlank { "sin candidates ni detalles de bloqueo" }
            val message = "Gemini respondió HTTP ${httpResponse.status.value} sin texto ($details)."
            println("$message Cuerpo: ${responseBody.take(1_000)}")
            throw GeminiApiException(message)
        }
        save(ChatRole.Model, reply)
    }

    fun clearHistory() = queries.deleteAllChatMessages()

    private fun save(role: ChatRole, content: String) {
        queries.insertChatMessage(
            id = "${Clock.System.now().toEpochMilliseconds()}-${role.name}-${content.hashCode()}",
            role = if (role == ChatRole.User) "user" else "model",
            content = content,
            timestamp = Clock.System.now().toEpochMilliseconds()
        )
    }
}

private fun geminiHttpClient() = HttpClient {
    install(ContentNegotiation) { json(GeminiJson) }
}

private val GeminiJson = Json { ignoreUnknownKeys = true; explicitNulls = false }

@Serializable private data class GeminiRequest(val contents: List<GeminiContent>)
@Serializable private data class GeminiContent(val role: String, val parts: List<GeminiPart>)
@Serializable private data class GeminiPart(val text: String)
@Serializable private data class GeminiResponse(
    val candidates: List<GeminiCandidate> = emptyList(),
    val promptFeedback: GeminiPromptFeedback? = null
)
@Serializable private data class GeminiCandidate(
    val content: GeminiResponseContent? = null,
    val finishReason: String? = null,
    val finishMessage: String? = null
)
@Serializable private data class GeminiResponseContent(val parts: List<GeminiResponsePart> = emptyList())
@Serializable private data class GeminiResponsePart(val text: String? = null)
@Serializable private data class GeminiPromptFeedback(val blockReason: String? = null)
@Serializable private data class GeminiErrorResponse(val error: GeminiError? = null)
@Serializable private data class GeminiError(val code: Int? = null, val message: String? = null, val status: String? = null)

private class GeminiApiException(message: String) : IllegalStateException(message)

expect fun defaultGeminiApiKey(): String
