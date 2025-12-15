package com.chatway.data.model

data class AIAssistant(
    val id: String = "ai_assistant",
    val name: String = "ChatWay Assistant",
    val avatar: String = "",
    val isOnline: Boolean = true,
    val capabilities: List<AICapability> = AICapability.values().toList()
)

enum class AICapability {
    TEXT_GENERATION,
    TRANSLATION,
    SUMMARIZATION,
    QUICK_REPLIES,
    CONVERSATION_ANALYSIS,
    SMART_SUGGESTIONS,
    LANGUAGE_DETECTION,
    SENTIMENT_ANALYSIS
}

data class AIMessage(
    val id: String,
    val content: String,
    val type: AIMessageType,
    val timestamp: Long = System.currentTimeMillis(),
    val confidence: Float = 1.0f,
    val suggestions: List<String> = emptyList()
)

enum class AIMessageType {
    RESPONSE,
    SUGGESTION,
    TRANSLATION,
    SUMMARY,
    QUICK_REPLY
}

data class ConversationSummary(
    val conversationId: String,
    val summary: String,
    val keyPoints: List<String>,
    val sentiment: Sentiment,
    val generatedAt: Long = System.currentTimeMillis()
)

enum class Sentiment {
    POSITIVE, NEGATIVE, NEUTRAL, MIXED
}

data class SmartSuggestion(
    val id: String,
    val text: String,
    val type: SuggestionType,
    val confidence: Float,
    val context: String
)

enum class SuggestionType {
    QUICK_REPLY,
    AUTO_COMPLETE,
    TRANSLATION,
    CORRECTION,
    EMOJI_SUGGESTION
}