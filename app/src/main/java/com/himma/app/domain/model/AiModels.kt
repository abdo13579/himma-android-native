package com.himma.app.domain.model

enum class AiProvider(
    val key: String,
    val defaultModel: String,
    val defaultBaseUrl: String,
) {
    GEMINI(
        key = "gemini",
        defaultModel = "gemini-flash-lite-latest",
        defaultBaseUrl = "https://generativelanguage.googleapis.com/v1beta",
    ),
    OPENAI(
        key = "openai",
        defaultModel = "gpt-4o-mini",
        defaultBaseUrl = "https://api.openai.com/v1",
    ),
    CUSTOM_OPENAI(
        key = "custom_openai",
        defaultModel = "gpt-4o-mini",
        defaultBaseUrl = "",
    );

    fun allowsEmptyApiKey(customBaseUrl: String): Boolean {
        if (this != CUSTOM_OPENAI) return false
        val host = runCatching { java.net.URI(customBaseUrl.trim()).host?.lowercase() }.getOrNull()
        return host == "localhost" || host == "127.0.0.1" || host == "::1" || host == "[::1]" || host == "10.0.2.2"
    }

    companion object {
        fun fromKey(key: String?): AiProvider {
            return entries.firstOrNull { it.key == key } ?: GEMINI
        }
    }
}

data class AiPermissions(
    val allowReadWorkoutData: Boolean = true,
    val allowCreate: Boolean = true,
    val allowEdit: Boolean = true,
    val allowDelete: Boolean = false,
)

data class AiConfig(
    val provider: AiProvider = AiProvider.GEMINI,
    val modelName: String = AiProvider.GEMINI.defaultModel,
    val customBaseUrl: String = "",
    val hasApiKey: Boolean = false,
    val permissions: AiPermissions = AiPermissions(),
)

enum class AiMessageRole(val wireName: String) {
    USER("user"),
    ASSISTANT("assistant");

    companion object {
        fun fromWireName(name: String): AiMessageRole {
            return entries.firstOrNull { it.wireName == name } ?: ASSISTANT
        }
    }
}

data class AiConversation(
    val id: String,
    val title: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

data class AiChatMessage(
    val id: String,
    val conversationId: String = "default_conv",
    val role: AiMessageRole,
    val content: String,
    val actionsSummary: List<String> = emptyList(),
    val isError: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

data class PendingAiConfirmation(
    val id: String,
    val toolName: String,
    val title: String,
    val description: String,
    val argumentsJson: String,
)

enum class AiErrorCode {
    MISSING_API_KEY,
    INVALID_API_KEY,
    INVALID_MODEL_OR_URL,
    RATE_LIMITED,
    SERVER_ERROR,
    NETWORK_UNAVAILABLE,
    BAD_REQUEST,
    INVALID_RESPONSE,
}

class AiApiException(
    val code: AiErrorCode,
    override val message: String,
) : Exception(message)
