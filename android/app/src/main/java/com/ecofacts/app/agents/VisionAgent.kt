package com.ecofacts.app.agents

import android.graphics.Bitmap
import android.util.Log
import com.ecofacts.app.data.model.WasteAnalysisResult
import com.ecofacts.app.data.remote.WaterfallGeminiClient
import com.google.ai.client.generativeai.type.content
import com.google.gson.Gson
import javax.inject.Inject

/**
 * AI-powered vision agent for analyzing waste items.
 * Uses Gemini API to identify recyclability.
 * @author Irtiza Aziz
 */
// this agent handles camera scanning with gemini AI
// took forever to get the json parsing right lol

class VisionAgent @Inject constructor(
    private val gemini: WaterfallGeminiClient
) {
    private val gson = Gson()
    // val debug = true

    // main scan function - sends image to AI
    suspend fun analyzeWaste(img: Bitmap): AgentResult<WasteAnalysisResult> {
        return try {
            Log.d("SCAN", "analyzing image...")
            // println("starting vision analysis")
            
            val res = gemini.generateContent(
                content {
                    image(img)
                    text("Analyze this image and identify the waste item. return a JSON object with the following fields:\n" +
                            "- itemName: Short name of the item\n" +
                            "- category: One of [Recyclable, Landfill, Compost, Hazardous]\n" +
                            "- materialCode: The material type code if applicable (e.g. PET-1, ALU, PAP-20), or empty string if unknown.\n" +
                            "- description: A one sentence description.\n" +
                            "- tips: A list of 2-3 short disposal tips.\n" +
                            "- ecoPoints: An integer score (10-50) representing the eco-value of properly disposing this item.\n\n" +
                            "Return ONLY the raw JSON. Schema: { \"itemName\": \"string\", \"category\": \"string\", \"materialCode\": \"string\", \"description\": \"string\", \"tips\": [\"string\"], \"ecoPoints\": int }")
                }
            )

            val txt = res.text ?: return AgentResult.Error("Agent returned empty response")
            val json = extractJson(txt)

            if (json != null) {
                try {
                   val data = gson.fromJson(json, WasteAnalysisResult::class.java)
                   Log.d("SCAN", "scan success - ${data.itemName}")
                   AgentResult.Success(data)
                } catch (e: Exception) {
                    Log.e("VisionAgent", "JSON Parse Error: ${e.message} \nJSON: $json")
                    AgentResult.Error("Failed to parse agent response: ${e.message}")
                }
            } else {
                Log.e("VisionAgent", "No JSON found in response: $txt")
                AgentResult.Error("Agent returned invalid response format")
            }
        } catch (e: Exception) {
            Log.e("VisionAgent", "Vision Analysis Error", e)
            AgentResult.Error("Vision analysis failed: ${e.message}")
        }
    }

    // TODO: add barcode scanning later


    // helper to find json in response
    private fun extractJson(txt: String): String? {
        val start = txt.indexOf('{')
        val end = txt.lastIndexOf('}')
        if (start != -1 && end != -1 && end > start) {
            return txt.substring(start, end + 1)
        }
        return null
    }
}
