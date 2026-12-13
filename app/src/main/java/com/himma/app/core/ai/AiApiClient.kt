package com.himma.app.core.ai

import com.himma.app.domain.model.AiApiException
import com.himma.app.domain.model.AiConfig
import com.himma.app.domain.model.AiErrorCode
import com.himma.app.domain.model.AiProvider
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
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
        val trimmedKey = validateApiKey(config, apiKey)
        when (config.provider) {
            AiProvider.GEMINI -> completeGemini(config, trimmedKey, messages, tools)
            AiProvider.OPENAI, AiProvider.CUSTOM_OPENAI -> completeOpenAi(config, trimmedKey, messages, tools)
        }
    }

    suspend fun streamChat(
        config: AiConfig,
        apiKey: String,
        messages: List<AiTurnMessage>,
        tools: List<AiToolDefinition>,
        onTextDelta: suspend (String) -> Unit,
    ): AiCompletionResult = withContext(Dispatchers.IO) {
        val trimmedKey = validateApiKey(config, apiKey)
        when (config.provider) {
            AiProvider.GEMINI -> streamGemini(config, trimmedKey, messages, tools, onTextDelta)
            AiProvider.OPENAI, AiProvider.CUSTOM_OPENAI -> streamOpenAi(config, trimmedKey, messages, tools, onTextDelta)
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
            val trimmedKey = validateApiKey(config, apiKey)
            when (config.provider) {
                AiProvider.GEMINI -> fetchGeminiModels(trimmedKey)
                AiProvider.OPENAI, AiProvider.CUSTOM_OPENAI -> fetchOpenAiModels(config, trimmedKey)
            }
        }
    }

    private fun validateApiKey(config: AiConfig, apiKey: String): String {
        val trimmedKey = apiKey.trim()
        if (trimmedKey.isEmpty() && !config.provider.allowsEmptyApiKey(config.customBaseUrl)) {
            throw AiApiException(AiErrorCode.MISSING_API_KEY, "API key is missing")
        }
        if (trimmedKey.any { it == '\r' || it == '\n' }) {
            throw AiApiException(AiErrorCode.INVALID_API_KEY, "API key contains invalid characters")
        }
        return trimmedKey
    }

    private suspend fun fetchGeminiModels(apiKey: String): List<String> {
        val responseStr = executeGet(
            urlString = "${AiProvider.GEMINI.defaultBaseUrl}/models",
            headers = mapOf("x-goog-api-key" to apiKey),
        )
        val root = parseJsonObjectOrThrow(responseStr, "Malformed models JSON")
        val models = root["models"].asJsonArrayOrNull().orEmpty()
        return models.mapNotNull { el ->
            val obj = el.asJsonObjectOrNull() ?: return@mapNotNull null
            val methods = obj["supportedGenerationMethods"].asJsonArrayOrNull()
                ?.mapNotNull { it.asStringOrNull() }
                .orEmpty()
            if (methods.isNotEmpty() && "generateContent" !in methods) {
                return@mapNotNull null
            }
            obj["name"].asStringOrNull()?.removePrefix("models/")?.takeIf { it.isNotBlank() }
        }.sortedDescending()
    }

    private suspend fun fetchOpenAiModels(config: AiConfig, apiKey: String): List<String> {
        val baseUrl = resolveValidatedOpenAiBaseUrl(config)
        val headers = buildMap {
            if (apiKey.isNotBlank()) put("Authorization", "Bearer $apiKey")
        }
        val responseStr = executeGet(
            urlString = "$baseUrl/models",
            headers = headers,
        )
        val root = parseJsonObjectOrThrow(responseStr, "Malformed models JSON")
        val data = root["data"].asJsonArrayOrNull().orEmpty()
        return data.mapNotNull { el ->
            el.asJsonObjectOrNull()?.get("id").asStringOrNull()?.takeIf { it.isNotBlank() }
        }.sorted()
    }

    private suspend fun completeGemini(
        config: AiConfig,
        apiKey: String,
        messages: List<AiTurnMessage>,
        tools: List<AiToolDefinition>,
    ): AiCompletionResult {
        val model = config.modelName.trim().removePrefix("models/").ifEmpty { AiProvider.GEMINI.defaultModel }
        val encodedModel = URLEncoder.encode(model, "UTF-8").replace("+", "%20")
        val url = "${AiProvider.GEMINI.defaultBaseUrl}/models/$encodedModel:generateContent"
        val requestBody = buildGeminiRequestBody(messages, tools)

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

    private suspend fun streamGemini(
        config: AiConfig,
        apiKey: String,
        messages: List<AiTurnMessage>,
        tools: List<AiToolDefinition>,
        onTextDelta: suspend (String) -> Unit,
    ): AiCompletionResult {
        val model = config.modelName.trim().removePrefix("models/").ifEmpty { AiProvider.GEMINI.defaultModel }
        val encodedModel = URLEncoder.encode(model, "UTF-8").replace("+", "%20")
        val url = "${AiProvider.GEMINI.defaultBaseUrl}/models/$encodedModel:streamGenerateContent?alt=sse"
        val requestBody = buildGeminiRequestBody(messages, tools)

        return executeStreamingPost(
            urlString = url,
            headers = mapOf(
                "Content-Type" to "application/json",
                "Accept" to "text/event-stream",
                "x-goog-api-key" to apiKey,
            ),
            body = requestBody.toString(),
        ) { stream ->
            parseGeminiSseStream(stream, onTextDelta)
        }
    }

    internal fun buildGeminiRequestBody(
        messages: List<AiTurnMessage>,
        tools: List<AiToolDefinition>,
    ): JsonObject {
        val systemText = messages.filterIsInstance<AiTurnMessage.System>().joinToString("\n\n") { it.text }
        val contentsArray = buildJsonArray {
            var index = 0
            while (index < messages.size) {
                when (val msg = messages[index]) {
                    is AiTurnMessage.System -> index++
                    is AiTurnMessage.User -> {
                        add(
                            buildJsonObject {
                                put("role", "user")
                                put("parts", buildJsonArray { add(buildJsonObject { put("text", msg.text) }) })
                            },
                        )
                        index++
                    }
                    is AiTurnMessage.Assistant -> {
                        add(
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
                                                json.parseToJsonElement(call.argumentsJson).asJsonObjectOrNull()
                                            }.getOrNull() ?: buildJsonObject {}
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
                        index++
                    }
                    is AiTurnMessage.ToolResult -> {
                        // Group consecutive ToolResult turns into a single user turn for parallel function calls
                        val groupedResults = mutableListOf<AiTurnMessage.ToolResult>()
                        while (index < messages.size && messages[index] is AiTurnMessage.ToolResult) {
                            groupedResults += messages[index] as AiTurnMessage.ToolResult
                            index++
                        }
                        add(
                            buildJsonObject {
                                put("role", "user")
                                put(
                                    "parts",
                                    buildJsonArray {
                                        groupedResults.forEach { toolResult ->
                                            val responseObj = runCatching {
                                                json.parseToJsonElement(toolResult.resultJson).asJsonObjectOrNull()
                                            }.getOrNull() ?: buildJsonObject {
                                                put("result", toolResult.resultJson)
                                            }
                                            add(
                                                buildJsonObject {
                                                    put(
                                                        "functionResponse",
                                                        buildJsonObject {
                                                            put("name", toolResult.toolName)
                                                            put("response", responseObj)
                                                        },
                                                    )
                                                },
                                            )
                                        }
                                    },
                                )
                            },
                        )
                    }
                }
            }
        }

        return buildJsonObject {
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
    }

    internal fun parseGeminiResponse(rawResponse: String): AiCompletionResult {
        val root = parseJsonObjectOrThrow(rawResponse, "Malformed Gemini JSON")
        return extractGeminiChunk(root, isStreaming = false)
    }

    internal suspend fun parseGeminiSseStream(
        stream: InputStream,
        onTextDelta: suspend (String) -> Unit,
    ): AiCompletionResult {
        val textBuilder = StringBuilder()
        val toolCalls = mutableListOf<AiToolCall>()

        BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
            val dataLines = mutableListOf<String>()
            while (true) {
                currentCoroutineContext().ensureActive()
                val line = reader.readLine() ?: break
                if (line.isBlank()) {
                    if (dataLines.isNotEmpty()) {
                        val payload = dataLines.joinToString("\n").trim()
                        dataLines.clear()
                        if (payload.isNotEmpty() && payload != "[DONE]") {
                            val root = parseJsonObjectOrThrow(payload, "Malformed Gemini SSE JSON")
                            val chunk = extractGeminiChunk(root, isStreaming = true)
                            val delta = chunk.text
                            if (!delta.isNullOrEmpty()) {
                                textBuilder.append(delta)
                                onTextDelta(delta)
                            }
                            toolCalls += chunk.toolCalls
                        }
                    }
                } else if (line.startsWith("data:")) {
                    dataLines += line.removePrefix("data:").trimStart()
                }
            }
            if (dataLines.isNotEmpty()) {
                val payload = dataLines.joinToString("\n").trim()
                if (payload.isNotEmpty() && payload != "[DONE]") {
                    val root = parseJsonObjectOrThrow(payload, "Malformed Gemini SSE JSON")
                    val chunk = extractGeminiChunk(root, isStreaming = true)
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        textBuilder.append(delta)
                        onTextDelta(delta)
                    }
                    toolCalls += chunk.toolCalls
                }
            }
        }

        return AiCompletionResult(
            text = textBuilder.toString().takeIf { it.isNotBlank() },
            toolCalls = toolCalls,
        )
    }

    private fun extractGeminiChunk(root: JsonObject, isStreaming: Boolean): AiCompletionResult {
        val promptBlockReason = root["promptFeedback"]
            .asJsonObjectOrNull()
            ?.get("blockReason")
            .asStringOrNull()
        if (!promptBlockReason.isNullOrBlank()) {
            throw AiApiException(
                AiErrorCode.BAD_REQUEST,
                "Response blocked by safety filter ($promptBlockReason)",
            )
        }

        val candidates = root["candidates"].asJsonArrayOrNull()
        if (candidates.isNullOrEmpty()) {
            if (isStreaming) {
                return AiCompletionResult(text = null, toolCalls = emptyList())
            }
            throw AiApiException(AiErrorCode.INVALID_RESPONSE, "Empty Gemini response")
        }

        val candidate = candidates[0].asJsonObjectOrNull()
            ?: throw AiApiException(AiErrorCode.INVALID_RESPONSE, "Malformed Gemini candidate")
        val finishReason = candidate["finishReason"].asStringOrNull()
        val parts = candidate["content"]
            .asJsonObjectOrNull()
            ?.get("parts")
            .asJsonArrayOrNull()
            .orEmpty()

        if (parts.isEmpty() && finishReason in BLOCKED_GEMINI_FINISH_REASONS) {
            throw AiApiException(
                AiErrorCode.BAD_REQUEST,
                "Response blocked by safety filter ($finishReason)",
            )
        }

        val textParts = mutableListOf<String>()
        val toolCalls = mutableListOf<AiToolCall>()
        parts.forEachIndexed { idx, partElement ->
            val part = partElement.asJsonObjectOrNull() ?: return@forEachIndexed
            val isThought = (part["thought"] as? JsonPrimitive)?.booleanOrNull == true
            if (isThought) return@forEachIndexed

            part["text"].asStringOrNull()?.let { text ->
                if (if (isStreaming) text.isNotEmpty() else text.isNotBlank()) {
                    textParts.add(text)
                }
            }
            part["functionCall"].asJsonObjectOrNull()?.let { fnCall ->
                val name = fnCall["name"].asStringOrNull().orEmpty()
                if (name.isNotBlank()) {
                    val args = fnCall["args"]?.takeUnless { it is JsonNull }?.toString() ?: "{}"
                    val thoughtSig = part["thoughtSignature"].asStringOrNull()
                        ?: part["thought_signature"].asStringOrNull()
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
            text = if (isStreaming) {
                textParts.joinToString("").takeIf { it.isNotEmpty() }
            } else {
                textParts.joinToString("\n").takeIf { it.isNotBlank() }
            },
            toolCalls = toolCalls,
        )
    }

    private suspend fun completeOpenAi(
        config: AiConfig,
        apiKey: String,
        messages: List<AiTurnMessage>,
        tools: List<AiToolDefinition>,
    ): AiCompletionResult {
        val baseUrl = resolveValidatedOpenAiBaseUrl(config)
        val url = "$baseUrl/chat/completions"
        val requestBody = buildOpenAiRequestBody(config, messages, tools, stream = false)
        val headers = buildMap {
            put("Content-Type", "application/json")
            if (apiKey.isNotBlank()) put("Authorization", "Bearer $apiKey")
        }

        val responseStr = executePost(
            urlString = url,
            headers = headers,
            body = requestBody.toString(),
        )
        return parseOpenAiResponse(responseStr)
    }

    private suspend fun streamOpenAi(
        config: AiConfig,
        apiKey: String,
        messages: List<AiTurnMessage>,
        tools: List<AiToolDefinition>,
        onTextDelta: suspend (String) -> Unit,
    ): AiCompletionResult {
        val baseUrl = resolveValidatedOpenAiBaseUrl(config)
        val url = "$baseUrl/chat/completions"
        val requestBody = buildOpenAiRequestBody(config, messages, tools, stream = true)
        val headers = buildMap {
            put("Content-Type", "application/json")
            put("Accept", "text/event-stream")
            if (apiKey.isNotBlank()) put("Authorization", "Bearer $apiKey")
        }

        return executeStreamingPost(
            urlString = url,
            headers = headers,
            body = requestBody.toString(),
        ) { stream ->
            parseOpenAiSseStream(stream, onTextDelta)
        }
    }

    private fun buildOpenAiRequestBody(
        config: AiConfig,
        messages: List<AiTurnMessage>,
        tools: List<AiToolDefinition>,
        stream: Boolean,
    ): JsonObject {
        val model = config.modelName.trim().ifEmpty { config.provider.defaultModel }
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

        return buildJsonObject {
            put("model", model)
            put("messages", messagesArray)
            if (stream) {
                put("stream", true)
            }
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
    }

    internal fun parseOpenAiResponse(rawResponse: String): AiCompletionResult {
        val root = parseJsonObjectOrThrow(rawResponse, "Malformed OpenAI JSON")
        val choices = root["choices"].asJsonArrayOrNull()
        if (choices.isNullOrEmpty()) {
            throw AiApiException(AiErrorCode.INVALID_RESPONSE, "Empty choices in response")
        }
        val firstChoice = choices[0].asJsonObjectOrNull()
            ?: throw AiApiException(AiErrorCode.INVALID_RESPONSE, "Malformed choice in response")
        val messageObj = firstChoice["message"].asJsonObjectOrNull()
            ?: throw AiApiException(AiErrorCode.INVALID_RESPONSE, "Missing message in response")

        val content = messageObj["content"].asStringOrNull()?.takeIf { it.isNotBlank() }

        val toolCalls = messageObj["tool_calls"].asJsonArrayOrNull().orEmpty().mapIndexedNotNull { idx, element ->
            val obj = element.asJsonObjectOrNull() ?: return@mapIndexedNotNull null
            val fn = obj["function"].asJsonObjectOrNull() ?: return@mapIndexedNotNull null
            val name = fn["name"].asStringOrNull().orEmpty()
            if (name.isBlank()) return@mapIndexedNotNull null
            val args = extractArgumentsJson(fn["arguments"])
            val id = obj["id"].asStringOrNull() ?: "openai_call_$idx"
            AiToolCall(id = id, name = name, argumentsJson = args)
        }

        return AiCompletionResult(text = content, toolCalls = toolCalls)
    }

    internal suspend fun parseOpenAiSseStream(
        stream: InputStream,
        onTextDelta: suspend (String) -> Unit,
    ): AiCompletionResult {
        val textBuilder = StringBuilder()
        val toolCallBuilders = sortedMapOf<Int, OpenAiToolCallBuilder>()

        BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
            val dataLines = mutableListOf<String>()
            suspend fun processPayload(payload: String) {
                if (payload.isEmpty() || payload == "[DONE]") return
                val root = parseJsonObjectOrThrow(payload, "Malformed OpenAI SSE JSON")
                val choices = root["choices"].asJsonArrayOrNull() ?: return
                val choiceObj = choices.firstOrNull()?.asJsonObjectOrNull() ?: return
                val delta = choiceObj["delta"].asJsonObjectOrNull() ?: return

                delta["content"].asStringOrNull()?.let { deltaText ->
                    if (deltaText.isNotEmpty()) {
                        textBuilder.append(deltaText)
                        onTextDelta(deltaText)
                    }
                }

                delta["tool_calls"].asJsonArrayOrNull()?.forEachIndexed { fallbackIdx, element ->
                    val tcObj = element.asJsonObjectOrNull() ?: return@forEachIndexed
                    val idx = (tcObj["index"] as? JsonPrimitive)?.contentOrNull?.toIntOrNull() ?: fallbackIdx
                    val builder = toolCallBuilders.getOrPut(idx) { OpenAiToolCallBuilder() }
                    tcObj["id"].asStringOrNull()?.takeIf { it.isNotBlank() }?.let { builder.id = it }
                    tcObj["function"].asJsonObjectOrNull()?.let { fn ->
                        fn["name"].asStringOrNull()?.takeIf { it.isNotBlank() }?.let { builder.name += it }
                        fn["arguments"]?.let { argsEl ->
                            when (argsEl) {
                                is JsonPrimitive -> argsEl.contentOrNull?.let { builder.arguments.append(it) }
                                is JsonObject -> builder.arguments.append(argsEl.toString())
                                else -> Unit
                            }
                        }
                    }
                }
            }

            while (true) {
                currentCoroutineContext().ensureActive()
                val line = reader.readLine() ?: break
                if (line.isBlank()) {
                    if (dataLines.isNotEmpty()) {
                        val payload = dataLines.joinToString("\n").trim()
                        dataLines.clear()
                        processPayload(payload)
                    }
                } else if (line.startsWith("data:")) {
                    dataLines += line.removePrefix("data:").trimStart()
                }
            }
            if (dataLines.isNotEmpty()) {
                processPayload(dataLines.joinToString("\n").trim())
            }
        }

        val toolCalls = toolCallBuilders.entries.mapNotNull { (idx, b) ->
            if (b.name.isBlank()) return@mapNotNull null
            AiToolCall(
                id = b.id ?: "openai_call_$idx",
                name = b.name,
                argumentsJson = b.arguments.toString().ifBlank { "{}" },
            )
        }

        return AiCompletionResult(
            text = textBuilder.toString().takeIf { it.isNotBlank() },
            toolCalls = toolCalls,
        )
    }

    private class OpenAiToolCallBuilder {
        var id: String? = null
        var name: String = ""
        val arguments = StringBuilder()
    }

    private fun extractArgumentsJson(element: JsonElement?): String {
        return when (element) {
            is JsonPrimitive -> element.contentOrNull?.takeIf { it.isNotBlank() } ?: "{}"
            is JsonObject -> element.toString()
            else -> "{}"
        }
    }

    private suspend fun executeGet(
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

        val cancelHandle = currentCoroutineContext()[Job]?.invokeOnCompletion { cause ->
            if (cause != null) {
                runCatching { connection.disconnect() }
            }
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
        } catch (e: CancellationException) {
            throw e
        } catch (e: AiApiException) {
            throw e
        } catch (e: IOException) {
            currentCoroutineContext().ensureActive()
            throw AiApiException(AiErrorCode.NETWORK_UNAVAILABLE, e.message ?: "Network error")
        } finally {
            cancelHandle?.dispose()
            connection.disconnect()
        }
    }

    private suspend fun executePost(
        urlString: String,
        headers: Map<String, String>,
        body: String,
    ): String {
        return executeStreamingPost(urlString, headers, body) { stream ->
            readStreamBounded(stream, MAX_RESPONSE_BYTES)
        }
    }

    private suspend fun <T> executeStreamingPost(
        urlString: String,
        headers: Map<String, String>,
        body: String,
        onSuccessStream: suspend (InputStream) -> T,
    ): T {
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

        val cancelHandle = currentCoroutineContext()[Job]?.invokeOnCompletion { cause ->
            if (cause != null) {
                runCatching { connection.disconnect() }
            }
        }

        return try {
            connection.outputStream.use { out ->
                out.write(body.toByteArray(Charsets.UTF_8))
            }
            val code = connection.responseCode
            if (code in 300..399) {
                throw AiApiException(AiErrorCode.INVALID_MODEL_OR_URL, "Redirects are not allowed ($code)")
            }
            if (code in 200..299) {
                connection.inputStream.use { onSuccessStream(it) }
            } else {
                val errorText = connection.errorStream?.use { readStreamBounded(it, MAX_ERROR_BYTES) }.orEmpty()
                throw mapHttpError(code, errorText)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: AiApiException) {
            throw e
        } catch (e: IOException) {
            currentCoroutineContext().ensureActive()
            throw AiApiException(AiErrorCode.NETWORK_UNAVAILABLE, e.message ?: "Network error")
        } finally {
            cancelHandle?.dispose()
            connection.disconnect()
        }
    }

    internal suspend fun readStreamBounded(stream: InputStream, maxBytes: Int): String {
        val buffer = ByteArray(8 * 1024)
        val output = ByteArrayOutputStream()
        var total = 0
        while (true) {
            currentCoroutineContext().ensureActive()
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
            val root = json.parseToJsonElement(errorBody).asJsonObjectOrNull() ?: return ""
            when (val errObj = root["error"]) {
                is JsonObject -> errObj["message"].asStringOrNull().orEmpty()
                is JsonPrimitive -> errObj.asStringOrNull().orEmpty()
                else -> root["message"].asStringOrNull().orEmpty()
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
        val isLoopback = host == "localhost" || host == "127.0.0.1" || host == "::1" || host == "[::1]" || host == "10.0.2.2"
        if (scheme != "https" && !(scheme == "http" && isLoopback)) {
            throw AiApiException(AiErrorCode.INVALID_MODEL_OR_URL, "HTTPS is required for remote endpoints")
        }
        return raw
    }

    private fun parseJsonObjectOrThrow(raw: String, errorMessage: String): JsonObject {
        return runCatching { json.parseToJsonElement(raw).asJsonObjectOrNull() }
            .getOrNull()
            ?: throw AiApiException(AiErrorCode.INVALID_RESPONSE, errorMessage)
    }

    private fun JsonElement?.asJsonObjectOrNull(): JsonObject? = this as? JsonObject

    private fun JsonElement?.asJsonArrayOrNull(): JsonArray? = this as? JsonArray

    private fun JsonElement?.asStringOrNull(): String? {
        val prim = this as? JsonPrimitive ?: return null
        return if (prim.isString) prim.content else null
    }

    private companion object {
        const val CONNECT_TIMEOUT_MS = 20_000
        const val READ_TIMEOUT_MS = 60_000
        const val MAX_RESPONSE_BYTES = 2 * 1024 * 1024
        const val MAX_ERROR_BYTES = 64 * 1024
        val BLOCKED_GEMINI_FINISH_REASONS = setOf("SAFETY", "RECITATION", "BLOCKLIST", "PROHIBITED_CONTENT", "SPII")
    }
}
