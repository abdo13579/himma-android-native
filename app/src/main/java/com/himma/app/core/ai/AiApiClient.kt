package com.himma.app.core.ai

import com.himma.app.domain.model.AiApiException
import com.himma.app.domain.model.AiConfig
import com.himma.app.domain.model.AiErrorCode
import com.himma.app.domain.model.AiProvider
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

data class AiToolDefinition(
    val name: String,
    val description: String,
    val parametersSchema: JsonObject,
)

data class AiToolCall(
    val id: String,
    val name: String,
    val argumentsJson: String,
    val thoughtSignature: String? = null,
)

sealed interface AiTurnMessage {
    data class System(val text: String) : AiTurnMessage
    data class User(val text: String) : AiTurnMessage
    data class Assistant(
        val text: String?,
        val toolCalls: List<AiToolCall> = emptyList(),
    ) : AiTurnMessage
    data class ToolResult(
        val toolCallId: String,
        val toolName: String,
        val resultJson: String,
    ) : AiTurnMessage
}

data class AiCompletionResult(
    val text: String?,
    val toolCalls: List<AiToolCall>,
)

@Singleton
class AiApiClient @Inject constructor() {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun completeChat(
        config: AiConfig,
        apiKey: String,
        messages: List<AiTurnMessage>,
        tools: List<AiToolDefinition>,
    ): AiCompletionResult = withContext(Dispatchers.IO) {
        val trimmedKey = apiKey.trim()
        if (trimmedKey.isEmpty()) {
            throw AiApiException(AiErrorCode.MISSING_API_KEY, "API key is missing")
        }
        if (trimmedKey.any { it == '\r' || it == '\n' }) {
            throw AiApiException(AiErrorCode.INVALID_API_KEY, "API key contains invalid characters")
        }

        when (config.provider) {
            AiProvider.GEMINI -> completeGemini(config, trimmedKey, messages, tools)
            AiProvider.OPENAI, AiProvider.CUSTOM_OPENAI -> completeOpenAi(config, trimmedKey, messages, tools)
        }
    }

    suspend fun testConnection(config: AiConfig, apiKey: String): Result<Unit> = runCatching {
        completeChat(
            config = config,
            apiKey = apiKey,
            messages = listOf(AiTurnMessage.User("Reply with OK.")),
            tools = emptyList(),
        )
        Unit
    }

    suspend fun fetchAvailableModels(
        config: AiConfig,
        apiKey: String,
    ): Result<List<String>> = withContext(Dispatchers.IO) {
        runCatching {
            val trimmedKey = apiKey.trim()
            if (trimmedKey.isEmpty()) {
                throw AiApiException(AiErrorCode.MISSING_API_KEY, "API key is missing")
            }
            when (config.provider) {
                AiProvider.GEMINI -> fetchGeminiModels(trimmedKey)
                AiProvider.OPENAI, AiProvider.CUSTOM_OPENAI -> fetchOpenAiModels(config, trimmedKey)
            }
        }
    }

    private fun fetchGeminiModels(apiKey: String): List<String> {
        val responseStr = executeGet(
            urlString = "${AiProvider.GEMINI.defaultBaseUrl}/models",
            headers = mapOf("x-goog-api-key" to apiKey),
        )
        val root = runCatching { json.parseToJsonElement(responseStr).jsonObject }
            .getOrElse { throw AiApiException(AiErrorCode.INVALID_RESPONSE, "Malformed models JSON") }
        val models = root["models"]?.jsonArray.orEmpty()
        return models.mapNotNull { el ->
            val obj = el.jsonObject
            val methods = obj["supportedGenerationMethods"]?.jsonArray
                ?.mapNotNull { it.jsonPrimitive.contentOrNull }
                .orEmpty()
            if (methods.isNotEmpty() && "generateContent" !in methods) {
                return@mapNotNull null
            }
            obj["name"]?.jsonPrimitive?.contentOrNull?.removePrefix("models/")?.takeIf { it.isNotBlank() }
        }.sortedDescending()
    }

    private fun fetchOpenAiModels(config: AiConfig, apiKey: String): List<String> {
        val baseUrl = resolveValidatedOpenAiBaseUrl(config)
        val responseStr = executeGet(
            urlString = "$baseUrl/models",
            headers = mapOf("Authorization" to "Bearer $apiKey"),
        )
        val root = runCatching { json.parseToJsonElement(responseStr).jsonObject }
            .getOrElse { throw AiApiException(AiErrorCode.INVALID_RESPONSE, "Malformed models JSON") }
        val data = root["data"]?.jsonArray.orEmpty()
        return data.mapNotNull { el ->
            el.jsonObject["id"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
        }.sorted()
    }

    private fun completeGemini(
        config: AiConfig,
        apiKey: String,
        messages: List<AiTurnMessage>,
        tools: List<AiToolDefinition>,
    ): AiCompletionResult {
        val model = config.modelName.trim().removePrefix("models/").ifEmpty { AiProvider.GEMINI.defaultModel }
        val encodedModel = URLEncoder.encode(model, "UTF-8").replace("+", "%20")
        val url = "${AiProvider.GEMINI.defaultBaseUrl}/models/$encodedModel:generateContent"

        val systemText = messages.filterIsInstance<AiTurnMessage.System>().joinToString("\n\n") { it.text }
        val contentsArray = buildJsonArray {
            for (msg in messages) {
                when (msg) {
                    is AiTurnMessage.System -> Unit
                    is AiTurnMessage.User -> add(
                        buildJsonObject {
                            put("role", "user")
                            put("parts", buildJsonArray { add(buildJsonObject { put("text", msg.text) }) })
                        },
                    )
                    is AiTurnMessage.Assistant -> add(
                        buildJsonObject {
                            put("role", "model")
                            put(
                                "parts",
                                buildJsonArray {
                                    if (!msg.text.isNullOrBlank()) {
                                        add(buildJsonObject { put("text", msg.text) })
                                    }
                                    msg.toolCalls.forEach { call ->
                                        val argsObj = runCatching {
                                            json.parseToJsonElement(call.argumentsJson).jsonObject
                                        }.getOrDefault(buildJsonObject {})
                                        add(
                                            buildJsonObject {
                                                put(
                                                    "functionCall",
                                                    buildJsonObject {
                                                        put("name", call.name)
                                                        put("args", argsObj)
                                                    },
                                                )
                                                call.thoughtSignature?.let { sig ->
                                                    put("thoughtSignature", sig)
                                                }
                                            },
                                        )
                                    }
                                },
                            )
                        },
                    )
                    is AiTurnMessage.ToolResult -> add(
                        buildJsonObject {
                            put("role", "user")
                            put(
                                "parts",
                                buildJsonArray {
                                    add(
                                        buildJsonObject {
                                            put(
                                                "functionResponse",
                                                buildJsonObject {
                                                    put("name", msg.toolName)
                                                    put(
                                                        "response",
                                                        buildJsonObject {
                                                            put("result", msg.resultJson)
                                                        },
                                                    )
                                                },
                                            )
                                        },
                                    )
                                },
                            )
                        },
                    )
                }
            }
        }

        val requestBody = buildJsonObject {
            if (systemText.isNotBlank()) {
                put(
                    "system_instruction",
                    buildJsonObject {
                        put("parts", buildJsonArray { add(buildJsonObject { put("text", systemText) }) })
                    },
                )
            }
            put("contents", contentsArray)
            if (tools.isNotEmpty()) {
                put(
                    "tools",
                    buildJsonArray {
                        add(
                            buildJsonObject {
                                put(
                                    "function_declarations",
                                    buildJsonArray {
                                        tools.forEach { tool ->
                                            add(
                                                buildJsonObject {
                                                    put("name", tool.name)
                                                    put("description", tool.description)
                                                    put("parameters", tool.parametersSchema)
                                                },
                                            )
                                        }
                                    },
                                )
                            },
                        )
                    },
                )
            }
        }

        val responseStr = executePost(
            urlString = url,
            headers = mapOf(
                "Content-Type" to "application/json",
                "x-goog-api-key" to apiKey,
            ),
            body = requestBody.toString(),
        )

        return parseGeminiResponse(responseStr)
    }

    internal fun parseGeminiResponse(rawResponse: String): AiCompletionResult {
        val root = runCatching { json.parseToJsonElement(rawResponse).jsonObject }
            .getOrElse { throw AiApiException(AiErrorCode.INVALID_RESPONSE, "Malformed Gemini JSON") }

        val candidates = root["candidates"]?.jsonArray
        if (candidates.isNullOrEmpty()) {
            throw AiApiException(AiErrorCode.INVALID_RESPONSE, "Empty Gemini response")
        }
        val parts = candidates[0].jsonObject["content"]?.jsonObject?.get("parts")?.jsonArray.orEmpty()

        val textParts = mutableListOf<String>()
        val toolCalls = mutableListOf<AiToolCall>()
        parts.forEachIndexed { idx, partElement ->
            val part = partElement.jsonObject
            part["text"]?.jsonPrimitive?.contentOrNull?.let { if (it.isNotBlank()) textParts.add(it) }
            part["functionCall"]?.jsonObject?.let { fnCall ->
                val name = fnCall["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
                if (name.isNotBlank()) {
                    val args = fnCall["args"]?.toString() ?: "{}"
                    val thoughtSig = part["thoughtSignature"]?.jsonPrimitive?.contentOrNull
                        ?: part["thought_signature"]?.jsonPrimitive?.contentOrNull
                    toolCalls.add(
                        AiToolCall(
                            id = "gemini_call_${System.nanoTime()}_$idx",
                            name = name,
                            argumentsJson = args,
                            thoughtSignature = thoughtSig,
                        ),
                    )
                }
            }
        }

        return AiCompletionResult(
            text = textParts.joinToString("\n").takeIf { it.isNotBlank() },
            toolCalls = toolCalls,
        )
    }

    private fun completeOpenAi(
        config: AiConfig,
        apiKey: String,
        messages: List<AiTurnMessage>,
        tools: List<AiToolDefinition>,
    ): AiCompletionResult {
        val baseUrl = resolveValidatedOpenAiBaseUrl(config)
        val model = config.modelName.trim().ifEmpty { config.provider.defaultModel }
        val url = "$baseUrl/chat/completions"

        val messagesArray = buildJsonArray {
            for (msg in messages) {
                when (msg) {
                    is AiTurnMessage.System -> add(
                        buildJsonObject {
                            put("role", "system")
                            put("content", msg.text)
                        },
                    )
                    is AiTurnMessage.User -> add(
                        buildJsonObject {
                            put("role", "user")
                            put("content", msg.text)
                        },
                    )
                    is AiTurnMessage.Assistant -> add(
                        buildJsonObject {
                            put("role", "assistant")
                            if (msg.text != null) {
                                put("content", msg.text)
                            } else {
                                put("content", JsonPrimitive(""))
                            }
                            if (msg.toolCalls.isNotEmpty()) {
                                put(
                                    "tool_calls",
                                    buildJsonArray {
                                        msg.toolCalls.forEach { call ->
                                            add(
                                                buildJsonObject {
                                                    put("id", call.id)
                                                    put("type", "function")
                                                    put(
                                                        "function",
                                                        buildJsonObject {
                                                            put("name", call.name)
                                                            put("arguments", call.argumentsJson)
                                                        },
                                                    )
                                                },
                                            )
                                        }
                                    },
                                )
                            }
                        },
                    )
                    is AiTurnMessage.ToolResult -> add(
                        buildJsonObject {
                            put("role", "tool")
                            put("tool_call_id", msg.toolCallId)
                            put("content", msg.resultJson)
                        },
                    )
                }
            }
        }

        val requestBody = buildJsonObject {
            put("model", model)
            put("messages", messagesArray)
            if (tools.isNotEmpty()) {
                put(
                    "tools",
                    buildJsonArray {
                        tools.forEach { tool ->
                            add(
                                buildJsonObject {
                                    put("type", "function")
                                    put(
                                        "function",
                                        buildJsonObject {
                                            put("name", tool.name)
                                            put("description", tool.description)
                                            put("parameters", tool.parametersSchema)
                                        },
                                    )
                                },
                            )
                        }
                    },
                )
            }
        }

        val responseStr = executePost(
            urlString = url,
            headers = mapOf(
                "Content-Type" to "application/json",
                "Authorization" to "Bearer $apiKey",
            ),
            body = requestBody.toString(),
        )

        return parseOpenAiResponse(responseStr)
    }

    internal fun parseOpenAiResponse(rawResponse: String): AiCompletionResult {
        val root = runCatching { json.parseToJsonElement(rawResponse).jsonObject }
            .getOrElse { throw AiApiException(AiErrorCode.INVALID_RESPONSE, "Malformed OpenAI JSON") }

        val choices = root["choices"]?.jsonArray
        if (choices.isNullOrEmpty()) {
            throw AiApiException(AiErrorCode.INVALID_RESPONSE, "Empty choices in response")
        }
        val messageObj = choices[0].jsonObject["message"]?.jsonObject
            ?: throw AiApiException(AiErrorCode.INVALID_RESPONSE, "Missing message in response")

        val content = messageObj["content"]?.let { element ->
            if (element is JsonPrimitive && element.isString) element.contentOrNull else null
        }?.takeIf { it.isNotBlank() }

        val toolCalls = messageObj["tool_calls"]?.jsonArray.orEmpty().mapIndexedNotNull { idx, element ->
            val obj = element.jsonObject
            val fn = obj["function"]?.jsonObject ?: return@mapIndexedNotNull null
            val name = fn["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
            if (name.isBlank()) return@mapIndexedNotNull null
            val args = fn["arguments"]?.jsonPrimitive?.contentOrNull ?: "{}"
            val id = obj["id"]?.jsonPrimitive?.contentOrNull ?: "openai_call_$idx"
            AiToolCall(id = id, name = name, argumentsJson = args)
        }

        return AiCompletionResult(text = content, toolCalls = toolCalls)
    }

    private fun executeGet(
        urlString: String,
        headers: Map<String, String>,
    ): String {
        val connection = try {
            (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                headers.forEach { (k, v) -> setRequestProperty(k, v) }
            }
        } catch (e: IOException) {
            throw AiApiException(AiErrorCode.INVALID_MODEL_OR_URL, e.message ?: "Invalid URL")
        }

        return try {
            val code = connection.responseCode
            if (code in 300..399) {
                throw AiApiException(AiErrorCode.INVALID_MODEL_OR_URL, "Redirects are not allowed ($code)")
            }
            val isSuccess = code in 200..299
            val stream = if (isSuccess) connection.inputStream else connection.errorStream
            val maxBytes = if (isSuccess) MAX_RESPONSE_BYTES else MAX_ERROR_BYTES
            val responseText = stream?.use { readStreamBounded(it, maxBytes) }.orEmpty()
            if (isSuccess) {
                responseText
            } else {
                throw mapHttpError(code, responseText)
            }
        } catch (e: AiApiException) {
            throw e
        } catch (e: IOException) {
            throw AiApiException(AiErrorCode.NETWORK_UNAVAILABLE, e.message ?: "Network error")
        } finally {
            connection.disconnect()
        }
    }

    private fun executePost(
        urlString: String,
        headers: Map<String, String>,
        body: String,
    ): String {
        val connection = try {
            (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                instanceFollowRedirects = false
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                doOutput = true
                headers.forEach { (k, v) -> setRequestProperty(k, v) }
            }
        } catch (e: IOException) {
            throw AiApiException(AiErrorCode.INVALID_MODEL_OR_URL, e.message ?: "Invalid URL")
        }

        return try {
            connection.outputStream.use { out ->
                out.write(body.toByteArray(Charsets.UTF_8))
            }
            val code = connection.responseCode
            if (code in 300..399) {
                throw AiApiException(AiErrorCode.INVALID_MODEL_OR_URL, "Redirects are not allowed ($code)")
            }
            val isSuccess = code in 200..299
            val stream = if (isSuccess) connection.inputStream else connection.errorStream
            val maxBytes = if (isSuccess) MAX_RESPONSE_BYTES else MAX_ERROR_BYTES
            val responseText = stream?.use { readStreamBounded(it, maxBytes) }.orEmpty()

            if (isSuccess) {
                responseText
            } else {
                throw mapHttpError(code, responseText)
            }
        } catch (e: AiApiException) {
            throw e
        } catch (e: IOException) {
            throw AiApiException(AiErrorCode.NETWORK_UNAVAILABLE, e.message ?: "Network error")
        } finally {
            connection.disconnect()
        }
    }

    internal fun readStreamBounded(stream: InputStream, maxBytes: Int): String {
        val buffer = ByteArray(8 * 1024)
        val output = ByteArrayOutputStream()
        var total = 0
        while (true) {
            val read = stream.read(buffer)
            if (read <= 0) break
            total += read
            if (total > maxBytes) {
                throw AiApiException(AiErrorCode.INVALID_RESPONSE, "Response exceeds maximum allowed size")
            }
            output.write(buffer, 0, read)
        }
        return output.toString(Charsets.UTF_8.name())
    }

    internal fun mapHttpError(statusCode: Int, errorBody: String): AiApiException {
        val detail = extractErrorMessage(errorBody)
        val lower = (detail + " " + errorBody).lowercase()
        return when {
            statusCode == 401 || statusCode == 403 ||
                lower.contains("api_key_invalid") ||
                lower.contains("invalid api key") ||
                lower.contains("incorrect api key") -> {
                AiApiException(AiErrorCode.INVALID_API_KEY, detail.ifBlank { "Invalid API key ($statusCode)" })
            }
            statusCode == 404 -> {
                AiApiException(AiErrorCode.INVALID_MODEL_OR_URL, detail.ifBlank { "Model or endpoint not found (404)" })
            }
            statusCode == 429 -> {
                AiApiException(AiErrorCode.RATE_LIMITED, detail.ifBlank { "Rate limit or quota exceeded (429)" })
            }
            statusCode in 500..599 -> {
                AiApiException(AiErrorCode.SERVER_ERROR, detail.ifBlank { "AI provider server error ($statusCode)" })
            }
            else -> {
                AiApiException(AiErrorCode.BAD_REQUEST, detail.ifBlank { "Request failed ($statusCode)" })
            }
        }
    }

    private fun extractErrorMessage(errorBody: String): String {
        if (errorBody.isBlank()) return ""
        return runCatching {
            val root = json.parseToJsonElement(errorBody).jsonObject
            val errObj = root["error"]
            when (errObj) {
                is JsonObject -> errObj["message"]?.jsonPrimitive?.contentOrNull.orEmpty()
                is JsonPrimitive -> errObj.contentOrNull.orEmpty()
                else -> root["message"]?.jsonPrimitive?.contentOrNull.orEmpty()
            }
        }.getOrDefault("")
    }

    internal fun resolveValidatedOpenAiBaseUrl(config: AiConfig): String {
        val raw = when (config.provider) {
            AiProvider.OPENAI -> AiProvider.OPENAI.defaultBaseUrl
            AiProvider.CUSTOM_OPENAI -> config.customBaseUrl.trim().trimEnd('/')
            AiProvider.GEMINI -> AiProvider.GEMINI.defaultBaseUrl
        }
        val uri = runCatching { URI(raw) }.getOrNull()
            ?: throw AiApiException(AiErrorCode.INVALID_MODEL_OR_URL, "Invalid custom base URL")
        val scheme = uri.scheme?.lowercase()
        val host = uri.host?.lowercase()
        if (host.isNullOrBlank() || uri.userInfo != null || uri.rawQuery != null || uri.rawFragment != null) {
            throw AiApiException(AiErrorCode.INVALID_MODEL_OR_URL, "Invalid custom base URL")
        }
        val isLoopback = host == "localhost" || host == "127.0.0.1" || host == "::1" || host == "[::1]"
        if (scheme != "https" && !(scheme == "http" && isLoopback)) {
            throw AiApiException(AiErrorCode.INVALID_MODEL_OR_URL, "HTTPS is required for remote endpoints")
        }
        return raw
    }

    private companion object {
        const val CONNECT_TIMEOUT_MS = 20_000
        const val READ_TIMEOUT_MS = 60_000
        const val MAX_RESPONSE_BYTES = 2 * 1024 * 1024
        const val MAX_ERROR_BYTES = 64 * 1024
    }
}
