package com.example.api

import android.util.Log
import com.example.BuildConfig
import com.example.data.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Calls Gemini API to generate personalized fitness/diet advice.
     */
    private suspend fun generateContent(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is not configured or using default placeholder.")
            return@withContext "Error: Gemini API Key is missing. Please add your GEMINI_API_KEY in the Secrets / .env configuration."
        }

        val url = "$BASE_URL?key=$apiKey"

        try {
            // Construct request JSON
            val requestJson = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    put(JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        }
                        put("parts", partsArray)
                    })
                }
                put("contents", contentsArray)
                
                // Add low temperature for structured and evidence-based coaching recommendations
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.4)
                })
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = requestJson.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .header("Content-Type", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "API call unsuccessful: ${response.code} - $errBody")
                    return@withContext "Error calling AI services (${response.code}). Please check your API key or network connection."
                }

                val responseBody = response.body?.string() ?: return@withContext "Error: Empty response from AI services."
                val responseJson = JSONObject(responseBody)
                
                // Navigate candidate hierarchy: candidates[0] -> content -> parts[0] -> text
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val contentObj = candidate.optJSONObject("content")
                    if (contentObj != null) {
                        val parts = contentObj.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            return@withContext parts.getJSONObject(0).optString("text", "No content text returned.")
                        }
                    }
                }
                "AI did not return any recommendations. Please try again."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Gemini API call", e)
            "Error: ${e.localizedMessage ?: "Failed to connect to AI services."}"
        }
    }

    /**
     * Generates a fully personalized, weekly strength training routine based on the user's details.
     */
    suspend fun generateWorkoutPlan(profile: UserProfile, recoveryPercentage: Int, localAnalyticsMsg: String): String {
        val prompt = """
            You are an elite, evidence-based strength coach and developer of FitForge.
            Generate a personalized, highly structured workout routine matching the user's profile and current recovery level.
            
            USER PROFILE:
            - Name: ${profile.name}
            - Goal: ${profile.goal.uppercase()} (e.g. Strength, Lean Gain, Fat Loss, Recomposition)
            - Equipment: ${profile.equipment.uppercase()} (e.g. Full Gym, Home Equipment, Bodyweight Only)
            - Experience Level: ${profile.experience.uppercase()} (e.g. Beginner, Intermediate, Advanced)
            - Frequency: ${profile.trainingDays} days/week
            - Average Sleep Rating: ${profile.activity}
            - Current Recovery Score: $recoveryPercentage%
            - On-Device Diagnostic: $localAnalyticsMsg
            - Limitations / Injuries: ${if (profile.limitations.isEmpty()) "None declared" else profile.limitations}

            INSTRUCTIONS:
            1. Design a weekly routine matching the specified frequency (${profile.trainingDays} days per week).
            2. Explicitly name the workout days (e.g. Day 1: Upper Push, Day 2: Lower Leg Hinge, Day 3: Rest, etc.).
            3. For each active day, provide 4-5 core exercises.
            4. Specify Sets, Reps, and target RPE (Rate of Perceived Exertion) for each exercise.
            5. Since their current recovery score is $recoveryPercentage%, adjust the starting intensity. (If score < 50%, suggest a de-load or lower-volume entry; if > 85%, encourage high intensity/PR attempts).
            6. Keep the formatting exceptionally clean, professional, and readable using Markdown headings (###), bold texts, and bullet points. Do not write a lengthy introduction.
        """.trimIndent()

        return generateContent(prompt)
    }

    /**
     * Generates a highly personalized meal plan based on the user's macronutrient targets and preferences.
     */
    suspend fun generateDietPlan(profile: UserProfile, calTarget: Int, pTarget: Int, cTarget: Int, fTarget: Int): String {
        val prompt = """
            You are a certified sports nutritionist specializing in athletic performance and recovery.
            Generate an evidence-based diet plan and meal recommendations tailored to the user's physical attributes and nutrition targets.
            
            USER NUTRITION PROFILE:
            - Goal: ${profile.goal.uppercase()}
            - Diet Style: ${profile.diet.uppercase()} (Vegetarian, Eggetarian, Vegan, or Non-Vegetarian)
            - Calculated Calorie Target: $calTarget kcal
            - Protein Target: $pTarget grams (crucial for muscle repair)
            - Carbs Target: $cTarget grams
            - Fat Target: $fTarget grams
            - Limitations / Allergies: ${if (profile.limitations.isEmpty()) "None" else profile.limitations}

            INSTRUCTIONS:
            1. Formulate a 1-day sample meal structure divided into Breakfast, Mid-Morning Snack, Lunch, Pre/Post-workout, and Dinner.
            2. For each meal, specify actual food items, estimated quantities, and rough macronutrient breakdown.
            3. Fully honor their diet style (${profile.diet}). For example, if they are VEGETARIAN, do not include chicken or fish. Prioritize local protein sources (e.g. Paneer, Tofu, Soy, Lentils, Eggs if Eggetarian).
            4. Provide 3 highly actionable nutrition tips specifically for their goal (${profile.goal}).
            5. Keep the response beautifully styled in clean Markdown with clear structural headers (###) and bulleted lists. Avoid long intros.
        """.trimIndent()

        return generateContent(prompt)
    }

    /**
     * Analyzes a meal image and returns its nutrient estimation.
     */
    suspend fun analyzeMealImage(bitmap: android.graphics.Bitmap): MealAnalysis? = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is not configured.")
            return@withContext null
        }

        val url = "$BASE_URL?key=$apiKey"

        try {
            // Compress and convert Bitmap to Base64
            val outputStream = java.io.ByteArrayOutputStream()
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 70, outputStream)
            val base64Data = android.util.Base64.encodeToString(outputStream.toByteArray(), android.util.Base64.NO_WRAP)

            val prompt = """
                You are a precise nutritional analyzer. Analyze the meal in the attached image.
                Identify what the meal is, and estimate its portion size and precise macronutrients (calories, protein in grams, carbs in grams, fat in grams).
                If the image is not a meal or food, try to give your best estimate of what food it resembles, or if completely unrelated, return a healthy snack prediction like "Fruit Bowl" with generic values.
                
                You MUST return the output ONLY as a valid JSON object in this exact format. No explanations, no markdown blocks, just raw JSON:
                {"name": "Name of the meal", "calories": 450, "protein": 30, "carbs": 45, "fat": 15}
            """.trimIndent()

            val requestJson = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    put(JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            // Text prompt part
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                            // Image part
                            put(JSONObject().apply {
                                put("inlineData", JSONObject().apply {
                                    put("mimeType", "image/jpeg")
                                    put("data", base64Data)
                                })
                            })
                        }
                        put("parts", partsArray)
                    })
                }
                put("contents", contentsArray)
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.2)
                })
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = requestJson.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .header("Content-Type", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Image analysis call failed: ${response.code} - $errBody")
                    return@withContext null
                }

                val responseBody = response.body?.string() ?: return@withContext null
                val responseJson = JSONObject(responseBody)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val contentObj = candidate.optJSONObject("content")
                    if (contentObj != null) {
                        val parts = contentObj.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            val rawText = parts.getJSONObject(0).optString("text", "").trim()
                            
                            // Clean the text from code blocks if present
                            var jsonText = rawText
                            if (jsonText.startsWith("```")) {
                                jsonText = jsonText.substringAfter("```json").substringAfter("```").substringBeforeLast("```").trim()
                            }
                            
                            val parsed = JSONObject(jsonText)
                            return@withContext MealAnalysis(
                                name = parsed.optString("name", "Analyzed Meal"),
                                calories = parsed.optInt("calories", 0),
                                protein = parsed.optInt("protein", 0),
                                carbs = parsed.optInt("carbs", 0),
                                fat = parsed.optInt("fat", 0)
                            )
                        }
                    }
                }
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during meal image analysis", e)
            null
        }
    }
}

data class MealAnalysis(
    val name: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int
)
