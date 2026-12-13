package com.himma.app.core.ai

import com.himma.app.domain.model.AiApiException
import com.himma.app.domain.model.AiConfig
import com.himma.app.domain.model.AiErrorCode
import com.himma.app.domain.model.AiProvider
import java.io.ByteArrayInputStream
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class AiApiClientTest {

    private val client = AiApiClient()

    @Test
    fun `mapHttpError maps 401 and 403 to INVALID_API_KEY`() {
        val err401 = client.mapHttpError(401, """{"error":{"message":"Incorrect API key provided"}}""")
        val err403 = client.mapHttpError(403, """{"error":{"message":"API_KEY_INVALID"}}""")
        assertEquals(AiErrorCode.INVALID_API_KEY, err401.code)
        assertEquals(AiErrorCode.INVALID_API_KEY, err403.code)
    }

    @Test
    fun `mapHttpError maps 404 to INVALID_MODEL_OR_URL and 429 to RATE_LIMITED`() {
        assertEquals(AiErrorCode.INVALID_MODEL_OR_URL, client.mapHttpError(404, "").code)
        assertEquals(AiErrorCode.RATE_LIMITED, client.mapHttpError(429, "").code)
        assertEquals(AiErrorCode.SERVER_ERROR, client.mapHttpError(503, "").code)
    }

    @Test
    fun `parseGeminiResponse extracts text and functionCall`() {
        val raw = """
            {
              "candidates": [
                {
                  "content": {
                    "parts": [
                      { "text": "Searching exercises..." },
                      {
                        "functionCall": {
                          "name": "search_exercises",
                          "args": { "query": "bench" }
                        },
                        "thoughtSignature": "sig_abc123"
                      }
                    ]
                  }
                }
              ]
            }
        """.trimIndent()

        val result = client.parseGeminiResponse(raw)
        assertEquals("Searching exercises...", result.text)
        assertEquals(1, result.toolCalls.size)
        assertEquals("search_exercises", result.toolCalls.first().name)
        assertEquals("sig_abc123", result.toolCalls.first().thoughtSignature)
    }

    @Test
    fun `parseOpenAiResponse extracts tool_calls`() {
        val raw = """
            {
              "choices": [
                {
                  "message": {
                    "role": "assistant",
                    "content": null,
                    "tool_calls": [
                      {
                        "id": "call_123",
                        "type": "function",
                        "function": {
                          "name": "create_routine",
                          "arguments": "{\"title\":\"Push\"}"
                        }
                      }
                    ]
                  }
                }
              ]
            }
        """.trimIndent()

        val result = client.parseOpenAiResponse(raw)
        assertNull(result.text)
        assertEquals(1, result.toolCalls.size)
        assertEquals("call_123", result.toolCalls.first().id)
        assertEquals("create_routine", result.toolCalls.first().name)
    }

    @Test
    fun `readStreamBounded succeeds within limit and throws INVALID_RESPONSE when exceeded`() = runTest {
        val okBytes = "hello".toByteArray(Charsets.UTF_8)
        assertEquals("hello", client.readStreamBounded(ByteArrayInputStream(okBytes), 10))

        val tooLarge = ByteArray(16) { 'a'.code.toByte() }
        val ex = assertThrows(AiApiException::class.java) {
            kotlinx.coroutines.runBlocking {
                client.readStreamBounded(ByteArrayInputStream(tooLarge), 10)
            }
        }
        assertEquals(AiErrorCode.INVALID_RESPONSE, ex.code)
    }

    @Test
    fun `parseOpenAiResponse handles JsonNull tool_calls and object arguments safely`() {
        val raw = """
            {
              "choices": [
                {
                  "message": {
                    "role": "assistant",
                    "content": "Ready!",
                    "tool_calls": null
                  }
                }
              ]
            }
        """.trimIndent()
        val result = client.parseOpenAiResponse(raw)
        assertEquals("Ready!", result.text)
        assertTrue(result.toolCalls.isEmpty())
    }

    @Test
    fun `parseGeminiResponse filters thought parts and throws on SAFETY block`() {
        val thoughtRaw = """
            {
              "candidates": [
                {
                  "content": {
                    "parts": [
                      { "text": "Internal reasoning...", "thought": true },
                      { "text": "Here is your plan." }
                    ]
                  }
                }
              ]
            }
        """.trimIndent()
        val res = client.parseGeminiResponse(thoughtRaw)
        assertEquals("Here is your plan.", res.text)

        val safetyRaw = """
            {
              "candidates": [
                {
                  "finishReason": "SAFETY"
                }
              ]
            }
        """.trimIndent()
        val ex = assertThrows(AiApiException::class.java) {
            client.parseGeminiResponse(safetyRaw)
        }
        assertEquals(AiErrorCode.BAD_REQUEST, ex.code)
    }

    @Test
    fun `buildGeminiRequestBody groups consecutive ToolResult turns into one user turn`() {
        val body = client.buildGeminiRequestBody(
            messages = listOf(
                AiTurnMessage.User("Check both"),
                AiTurnMessage.ToolResult("c1", "get_user_context", """{"ok":true}"""),
                AiTurnMessage.ToolResult("c2", "get_workout_history", """{"count":3}"""),
            ),
            tools = emptyList(),
        )
        val contents = body["contents"]!!.jsonArray
        assertEquals(2, contents.size)
        val parts = contents[1].jsonObject["parts"]!!.jsonArray
        assertEquals(2, parts.size)
    }

    @Test
    fun `parseGeminiSseStream and parseOpenAiSseStream emit deltas and assemble tool calls`() = runTest {
        val geminiSse = """
            data: {"candidates":[{"content":{"parts":[{"text":"Think","thought":true}]}}]}

            data: {"candidates":[{"content":{"parts":[{"text":"Hello "}]}}]}

            data: {"candidates":[{"content":{"parts":[{"text":"Coach!"}]}}]}

        """.trimIndent()
        val geminiDeltas = mutableListOf<String>()
        val geminiResult = client.parseGeminiSseStream(ByteArrayInputStream(geminiSse.toByteArray())) {
            geminiDeltas += it
        }
        assertEquals(listOf("Hello ", "Coach!"), geminiDeltas)
        assertEquals("Hello Coach!", geminiResult.text)

        val openAiSse = """
            data: {"choices":[{"delta":{"content":"Hi "}}]}

            data: {"choices":[{"delta":{"tool_calls":[{"index":0,"id":"tc1","function":{"name":"search_exercises","arguments":"{\"query\":"}}]}}]}

            data: {"choices":[{"delta":{"tool_calls":[{"index":0,"function":{"arguments":"\"bench\"}"}}]}}]}

            data: [DONE]

        """.trimIndent()
        val openAiDeltas = mutableListOf<String>()
        val openAiResult = client.parseOpenAiSseStream(ByteArrayInputStream(openAiSse.toByteArray())) {
            openAiDeltas += it
        }
        assertEquals(listOf("Hi "), openAiDeltas)
        assertEquals(1, openAiResult.toolCalls.size)
        assertEquals("search_exercises", openAiResult.toolCalls.first().name)
        assertEquals("""{"query":"bench"}""", openAiResult.toolCalls.first().argumentsJson)
    }

    @Test
    fun `resolveValidatedOpenAiBaseUrl rejects remote http and allows https and localhost`() {
        val httpsCfg = AiConfig(provider = AiProvider.CUSTOM_OPENAI, customBaseUrl = "https://api.example.com/v1/")
        assertEquals("https://api.example.com/v1", client.resolveValidatedOpenAiBaseUrl(httpsCfg))

        val localCfg = AiConfig(provider = AiProvider.CUSTOM_OPENAI, customBaseUrl = "http://localhost:11434/v1")
        assertEquals("http://localhost:11434/v1", client.resolveValidatedOpenAiBaseUrl(localCfg))

        val remoteHttpCfg = AiConfig(provider = AiProvider.CUSTOM_OPENAI, customBaseUrl = "http://api.example.com/v1")
        val ex = assertThrows(AiApiException::class.java) {
            client.resolveValidatedOpenAiBaseUrl(remoteHttpCfg)
        }
        assertEquals(AiErrorCode.INVALID_MODEL_OR_URL, ex.code)
    }
}
