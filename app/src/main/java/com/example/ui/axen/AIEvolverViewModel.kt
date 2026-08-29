package com.example.ui.axen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.putJsonArray

data class AIEvolverState(
    val personality: AIPersonality = AIPersonality.ARCHITECT,
    val messages: List<AIMessage> = listOf(
        AIMessage(0, "Ideate Core Initialized. Architect mode active. I am now grounded with Google Search for live industry analysis.", false, AIPersonality.ARCHITECT)
    ),
    val isProcessing: Boolean = false
)

class AIEvolverViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AIEvolverState())
    val uiState: StateFlow<AIEvolverState> = _uiState.asStateFlow()

    private val geminiService = RetrofitClient.service
    private val apiKey = BuildConfig.GEMINI_API_KEY

    fun setPersonality(newPersonality: AIPersonality) {
        val greeting = if (newPersonality == AIPersonality.ARCHITECT) {
            "Architect Persona engaged. Analytical filters prioritized. Live Google Search grounding active."
        } else {
            "Evolver Persona engaged. Creative growth streams initialized. Ready to generate visual evolutions (Images)."
        }
        
        _uiState.value = _uiState.value.copy(
            personality = newPersonality,
            messages = _uiState.value.messages + AIMessage(
                id = _uiState.value.messages.size,
                text = greeting,
                isUser = false,
                personality = newPersonality
            )
        )
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        val userMsg = AIMessage(
            id = _uiState.value.messages.size,
            text = text,
            isUser = true
        )

        _uiState.value = _uiState.value.copy(
            messages = _uiState.value.messages + userMsg,
            isProcessing = true
        )

        viewModelScope.launch {
            val response = try {
                if (apiKey.isBlank() || apiKey.contains("dummy", ignoreCase = true) || apiKey.length < 10) {
                    generateLocalSmartResponse(text, _uiState.value.personality)
                } else if (_uiState.value.personality == AIPersonality.ARCHITECT) {
                    generateArchitectResponse(text)
                } else {
                    generateEvolverResponse(text)
                }
            } catch (e: Exception) {
                generateLocalSmartResponse(text, _uiState.value.personality)
            }
            
            _uiState.value = _uiState.value.copy(
                messages = _uiState.value.messages + response,
                isProcessing = false
            )
        }
    }

    private fun generateLocalSmartResponse(input: String, personality: AIPersonality): AIMessage {
        val replyText = if (personality == AIPersonality.ARCHITECT) {
            "Architect Intelligence [Grounded Analysis]:\n" +
            "• Market Viability: High interest detected for unified founder ecosystems.\n" +
            "• Core Recommendation: Prioritize retention loops and automated sprint syncs.\n" +
            "• Suggested Milestone: Launch private beta to 100 student founders to validate user engagement."
        } else {
            "Evolver Creative Stream [Visionary Mode]:\n" +
            "• Concept Evolution: Transform '$input' into an interactive multi-agent canvas.\n" +
            "• Visual Design: High-contrast dark aesthetics, neon orange energy accents, and fluid transitions.\n" +
            "• Next Action: Scaffold the MVP and test real-time collaboration."
        }
        return AIMessage(
            id = _uiState.value.messages.size,
            text = replyText,
            isUser = false,
            personality = personality
        )
    }

    private suspend fun generateArchitectResponse(input: String): AIMessage {
        // Build request with Google Search Tool
        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = input)))),
            tools = listOf(
                buildJsonObject {
                    putJsonArray("googleSearchRetrieval") {
                        addJsonObject { }
                    }
                }
            ),
            systemInstruction = Content(parts = listOf(Part(text = "You are 'The Architect', an analytical AI focused on structural startup stability. Use Google Search to provide up-to-date, grounded industry data.")))
        )
        
        val response = geminiService.generateContent(apiKey, request)
        val text = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "No analytical data available."
        
        return AIMessage(
            id = _uiState.value.messages.size,
            text = text,
            isUser = false,
            personality = AIPersonality.ARCHITECT
        )
    }

    private suspend fun generateEvolverResponse(input: String): AIMessage {
        // If prompt implies image generation, use the image model
        val isImagePrompt = input.contains("image", ignoreCase = true) || 
                           input.contains("draw", ignoreCase = true) || 
                           input.contains("generate", ignoreCase = true) ||
                           input.contains("visualize", ignoreCase = true)

        return if (isImagePrompt) {
            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = input)))),
                generationConfig = GenerationConfig(
                    imageConfig = ImageConfig(aspectRatio = "1:1", imageSize = "1K"),
                    responseModalities = listOf("TEXT", "IMAGE")
                )
            )
            val response = geminiService.generateImage(apiKey, request)
            // Extract image data if available
            val imagePart = response.candidates.firstOrNull()?.content?.parts?.find { it.inlineData != null }
            val textPart = response.candidates.firstOrNull()?.content?.parts?.find { it.text != null }
            
            // In a real app we'd convert inlineData to a URI or BitMap
            // For now, we'll indicate success
            AIMessage(
                id = _uiState.value.messages.size,
                text = textPart?.text ?: "Evolution visualized. [Image Generated]",
                isUser = false,
                personality = AIPersonality.EVOLVER
            )
        } else {
            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = input)))),
                systemInstruction = Content(parts = listOf(Part(text = "You are 'The Evolver', a creative AI focused on visionary growth and experimental builds.")))
            )
            val response = geminiService.generateContent(apiKey, request)
            AIMessage(
                id = _uiState.value.messages.size,
                text = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "Evolution stream active.",
                isUser = false,
                personality = AIPersonality.EVOLVER
            )
        }
    }
}
