package com.ecofacts.app.agents

import android.util.Log
import com.ecofacts.app.data.model.EcoFact
import com.ecofacts.app.data.model.QuizQuestion
import com.ecofacts.app.data.model.RecyclingMistake
import com.ecofacts.app.data.remote.WaterfallGeminiClient
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import javax.inject.Inject

/**
 * AI agent responsible for generating content (facts, quizzes).
 * @author Irtiza Aziz
 * @author Irtiza Aziz
 */
// this agent gets content from gemini
// daily facts, mistakes, quiz questions etc

// DTOs for parsing gemini response
private data class EcoFactDto(
    val title: String,
    val description: String,
    val impact: String
)

private data class QuizDto(
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String
)

class CuratorAgent @Inject constructor(
    private val gemini: WaterfallGeminiClient
) {

    private val gson = Gson()
    // val testMode = false

    // get daily eco fact
    suspend fun getDailyFact(): AgentResult<EcoFact> {
        return try {
            val prompt = "Generate an interesting and verified eco-friendly fact or recycling tip. Return as JSON: { \"title\": \"string\", \"description\": \"string\", \"impact\": \"string\" }"
            Log.d("CURATOR", "fetching daily fact...")
            val res = gemini.generateContent(prompt)
            val json = extractJson(res.text)
            
            if (json != null) {
                val dto = gson.fromJson(json, EcoFactDto::class.java)
                val fact = EcoFact(
                    fact = "${dto.title}: ${dto.description}",
                    impact = dto.impact
                )
                AgentResult.Success(fact)
            } else {
                AgentResult.Error("Empty response")
            }
        } catch (e: Exception) {
            Log.e("CuratorAgent", "Fact Error", e)
            AgentResult.Error("Failed to fetch fact: ${e.message}")
        }
    }

    // get common recycling mistakes
    suspend fun getRecyclingMistakes(): AgentResult<List<RecyclingMistake>> {
        return try {
            val prompt = "List 3 common recycling mistakes people make. Return as JSON array: [{ \"icon\": \"⚠️\", \"title\": \"string\", \"description\": \"string\", \"severity\": \"Medium\", \"level\": 1 }]"
            val res = gemini.generateContent(prompt)
            val json = extractJson(res.text)
            // println("mistakes json: $json")

            if (json != null) {
                val type = object : TypeToken<List<RecyclingMistake>>() {}.type
                val list: List<RecyclingMistake> = gson.fromJson(json, type)
                AgentResult.Success(list)
            } else {
                AgentResult.Error("Empty response")
            }
        } catch (e: Exception) {
             Log.e("CuratorAgent", "Mistakes Error", e)
             AgentResult.Error("Failed to fetch mistakes: ${e.message}")
        }
    }

    // generate quiz question
    suspend fun getQuizQuestion(): AgentResult<QuizQuestion> {
        return try {
            val prompt = "Generate a multiple-choice question about recycling or sustainability. Return as JSON: { \"question\": \"string\", \"options\": [\"string\", \"string\", \"string\", \"string\"], \"correctAnswerIndex\": int, \"explanation\": \"string\" }"
            Log.d("CURATOR", "Irtiza: generating quiz...")
            val res = gemini.generateContent(prompt)
            val json = extractJson(res.text)

            if (json != null) {
                val dto = gson.fromJson(json, QuizDto::class.java)
                val q = QuizQuestion(
                    question = dto.question,
                    options = dto.options,
                    correctAnswerIndex = dto.correctAnswerIndex,
                    explanation = dto.explanation
                )
                AgentResult.Success(q)
            } else {
                 AgentResult.Error("Empty response")
            }
        } catch (e: Exception) {
            Log.e("CuratorAgent", "Quiz Error", e)
            AgentResult.Error("Failed to generate quiz: ${e.message}")
        }
    }

    // TODO: add caching for daily fact
    // TODO: add more quiz categories

    // helper to extract json from response
    private fun extractJson(txt: String?): String? {
        if (txt == null) return null
        val objStart = txt.indexOf('{')
        val arrStart = txt.indexOf('[')
        
        // find first bracket
        var start = -1
        if (objStart != -1 && arrStart != -1) {
            start = Math.min(objStart, arrStart)
        } else if (objStart != -1) {
            start = objStart
        } else if (arrStart != -1) {
            start = arrStart
        }
        
        val objEnd = txt.lastIndexOf('}')
        val arrEnd = txt.lastIndexOf(']')
        
        // find last bracket
        var end = -1
        if (objEnd != -1 && arrEnd != -1) {
            end = Math.max(objEnd, arrEnd)
        } else if (objEnd != -1) {
            end = objEnd
        } else if (arrEnd != -1) {
            end = arrEnd
        }

        if (start != -1 && end != -1 && end > start) {
            return txt.substring(start, end + 1)
        }
        return null
    }
}
