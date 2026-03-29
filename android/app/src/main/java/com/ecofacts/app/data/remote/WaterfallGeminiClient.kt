package com.ecofacts.app.data.remote

import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.Content
import com.google.ai.client.generativeai.type.GenerateContentResponse
import com.google.ai.client.generativeai.type.content
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Resilient Gemini API client with waterfall fallback strategy.
 * @author Irtiza Aziz
 */
@Singleton
class WaterfallGeminiClient @Inject constructor() {

    // User requested strict usage of "gemini-2.5-flash".
    private val MODELS = listOf("gemini-2.5-flash")
    
    // Provided Keys
    // TODO: Add your Gemini API keys here or use BuildConfig for security.
    private val API_KEYS = listOf(
        "YOUR_GEMINI_API_KEY_1",
        "YOUR_GEMINI_API_KEY_2",
        "YOUR_GEMINI_API_KEY_3"
    )

    suspend fun generateContent(prompt: String): GenerateContentResponse {
        return generateContent(content { text(prompt) })
    }

    suspend fun generateContent(content: Content): GenerateContentResponse {
        var lastException: Exception? = null

        // Waterfall Strategy:
        // Level 1: Iterate Models (Primary -> Fallback)
        for (modelName in MODELS) {
            // Level 2: Iterate Keys
            for (apiKey in API_KEYS) {
                try {
                    Log.d("WaterfallGemini", "Attempting Model: $modelName with Key: ...${apiKey.takeLast(4)}")
                    val model = GenerativeModel(
                        modelName = modelName,
                        apiKey = apiKey
                    )
                    
                    val response = model.generateContent(content)
                    Log.d("WaterfallGemini", "Success with Model: $modelName")
                    return response

                } catch (e: Exception) {
                    Log.e("WaterfallGemini", "Failed: Model=$modelName, Key=...${apiKey.takeLast(4)}", e)
                    lastException = e
                    // Continue to next key
                }
            }
            // If all keys fail for this model, continue to next model (Fallback)
        }

        throw lastException ?: Exception("All Gemini keys and models exhausted.")
    }
}
