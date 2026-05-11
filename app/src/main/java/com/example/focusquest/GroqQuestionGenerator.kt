package com.example.focusquest

import com.example.focusquest.ui.screens.game.Question
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GroqQuestionGenerator {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun generate(extractedText: String, hobby: String): Result<List<Question>> {
        return withContext(Dispatchers.IO) {
            try {
                val requestBody = buildRequestBody(extractedText, hobby)

                val request = Request.Builder()
                    .url("https://api.groq.com/openai/v1/chat/completions")
                    .addHeader("Authorization", "Bearer ${com.example.focusquest.BuildConfig.GROQ_API_KEY}")
                    .addHeader("Content-Type", "application/json")
                    .post(requestBody.toRequestBody("application/json".toMediaType()))
                    .build()

                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()

                if (!response.isSuccessful || responseBody == null) {
                    return@withContext Result.failure(
                        Exception("Groq API error ${response.code}: ${responseBody ?: "empty response"}")
                    )
                }

                val content = extractContent(responseBody)
                    ?: return@withContext Result.failure(Exception("No content in Groq response"))

                val questions = parseQuestions(content)

                if (questions.isEmpty()) {
                    Result.failure(Exception("No questions could be parsed"))
                } else {
                    Result.success(questions)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    private fun buildRequestBody(extractedText: String, hobby: String): String {
        val prompt = """
            You are a fun quiz generator for kids aged 6-16.
            
            A student photographed their homework and the following text was extracted from it:
            
            "$extractedText"
            
            Generate exactly 5 multiple choice questions based on this homework text.
            Make the questions educational and relevant to the content.
            Theme the questions around the student's favourite hobby: $hobby.
            For example if the hobby is Soccer, frame a maths question as "If a soccer player scored X goals..."
            
            Respond ONLY with a JSON array. No explanation, no markdown, no code blocks.
            Use exactly this format:
            [
              {
                "question": "Question text here?",
                "correct": "Correct answer here",
                "wrong": ["Wrong answer 1", "Wrong answer 2", "Wrong answer 3"],
                "difficulty": "Easy"
              }
            ]
            
            Rules:
            - difficulty must be one of: Easy, Medium, Hard
            - Each question must have exactly 3 wrong answers
            - Keep language simple and age-appropriate
            - Wrong answers must be plausible but clearly incorrect
        """.trimIndent()

        val body = JSONObject().apply {
            put("model", "llama-3.1-8b-instant")
            put("temperature", 0.7)
            put("max_tokens", 1024)
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            })
        }

        return body.toString()
    }

    private fun extractContent(responseBody: String): String? {
        return try {
            JSONObject(responseBody)
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
        } catch (e: JSONException) {
            null
        }
    }

    private fun parseQuestions(raw: String): List<Question> {
        val cleaned = raw
            .replace("```json", "")
            .replace("```", "")
            .trim()

        return try {
            val jsonArray = JSONArray(cleaned)
            val questions = mutableListOf<Question>()

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)

                val questionText = obj.optString("question", "").takeIf { it.isNotBlank() }
                    ?: continue
                val correct = obj.optString("correct", "").takeIf { it.isNotBlank() }
                    ?: continue
                val wrongArray = obj.optJSONArray("wrong") ?: continue
                val difficulty = obj.optString("difficulty", "Easy")

                val wrongAnswers = mutableListOf<String>()
                for (j in 0 until wrongArray.length()) {
                    wrongAnswers.add(wrongArray.getString(j))
                }

                if (wrongAnswers.size < 3) continue

                questions.add(
                    Question(
                        text = questionText,
                        correctAnswer = correct,
                        wrongAnswers = wrongAnswers,
                        difficulty = difficulty
                    )
                )
            }

            questions
        } catch (e: JSONException) {
            emptyList()
        }
    }
}