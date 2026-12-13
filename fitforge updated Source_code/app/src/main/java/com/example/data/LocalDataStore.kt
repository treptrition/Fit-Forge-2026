package com.example.data

import android.content.Context
import android.util.Log
import com.example.analytics.DailyRecoveryMetrics
import com.example.analytics.LocalPredictiveEngine
import org.json.JSONArray
import org.json.JSONObject

data class UserProfile(
    val name: String = "Utkarsh",
    val age: Int = 19,
    val sex: String = "male",
    val weight: Double = 74.0,
    val height: Double = 175.0,
    val goal: String = "recomposition", // fat_loss, recomposition, lean_gain, strength
    val activity: String = "moderate",   // sedentary, light, moderate, high, athlete
    val diet: String = "vegetarian",     // vegetarian, eggetarian, nonveg, vegan
    val experience: String = "intermediate", // beginner, intermediate, advanced
    val trainingDays: Int = 4,
    val equipment: String = "full_gym", // full_gym, basic_gym, home, bodyweight
    val limitations: String = ""
)

data class WorkoutLog(
    val id: String,
    val dateString: String,
    val exerciseName: String,
    val weight: Double,
    val reps: Int,
    val rpe: Int,
    val estimated1RM: Double
)

data class RecoveryLog(
    val dateString: String,
    val sleepHours: Double,
    val soreness: Int,
    val fatigue: Int,
    val hydrationLiters: Double
)

data class FoodLog(
    val id: String,
    val dateString: String,
    val name: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int
)

data class AIRecommendations(
    val generatedWorkoutPlan: String = "",
    val generatedDietPlan: String = ""
)

data class DailyProgressSummary(
    val dateString: String,
    val totalCalories: Int,
    val caloriesTarget: Int,
    val totalProtein: Int,
    val totalCarbs: Int,
    val totalFat: Int,
    val recoveryPercentage: Int,
    val readinessState: String,
    val sleepHours: Double,
    val workoutCount: Int,
    val completedExercises: List<String> = emptyList()
)

class LocalDataStore(context: Context) {

    private val sharedPrefs = context.getSharedPreferences("fitforge_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_PROFILE = "user_profile"
        private const val KEY_WORKOUTS = "workout_logs"
        private const val KEY_RECOVERY = "recovery_logs"
        private const val KEY_FOODS = "food_logs"
        private const val KEY_AI_PLANS = "ai_plans"
        private const val KEY_SETUP_COMPLETE = "setup_complete"
        private const val KEY_DAILY_PROGRESS = "daily_progress_logs"
        private const val KEY_LAST_ACTIVE_DATE = "last_active_date"
        private const val TAG = "LocalDataStore"
    }

    var isSetupComplete: Boolean
        get() = sharedPrefs.getBoolean(KEY_SETUP_COMPLETE, false)
        set(value) = sharedPrefs.edit().putBoolean(KEY_SETUP_COMPLETE, value).apply()

    fun saveUserProfile(profile: UserProfile) {
        val json = JSONObject().apply {
            put("name", profile.name)
            put("age", profile.age)
            put("sex", profile.sex)
            put("weight", profile.weight)
            put("height", profile.height)
            put("goal", profile.goal)
            put("activity", profile.activity)
            put("diet", profile.diet)
            put("experience", profile.experience)
            put("trainingDays", profile.trainingDays)
            put("equipment", profile.equipment)
            put("limitations", profile.limitations)
        }
        sharedPrefs.edit().putString(KEY_PROFILE, json.toString()).apply()
        isSetupComplete = true
    }

    fun getUserProfile(): UserProfile {
        val str = sharedPrefs.getString(KEY_PROFILE, null) ?: return UserProfile()
        return try {
            val json = JSONObject(str)
            UserProfile(
                name = json.optString("name", "Utkarsh"),
                age = json.optInt("age", 19),
                sex = json.optString("sex", "male"),
                weight = json.optDouble("weight", 74.0),
                height = json.optDouble("height", 175.0),
                goal = json.optString("goal", "recomposition"),
                activity = json.optString("activity", "moderate"),
                diet = json.optString("diet", "vegetarian"),
                experience = json.optString("experience", "intermediate"),
                trainingDays = json.optInt("trainingDays", 4),
                equipment = json.optString("equipment", "full_gym"),
                limitations = json.optString("limitations", "")
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing profile", e)
            UserProfile()
        }
    }

    fun getWorkoutLogs(): List<WorkoutLog> {
        val str = sharedPrefs.getString(KEY_WORKOUTS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(str)
            val list = mutableListOf<WorkoutLog>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    WorkoutLog(
                        id = obj.optString("id", ""),
                        dateString = obj.optString("dateString", ""),
                        exerciseName = obj.optString("exerciseName", ""),
                        weight = obj.optDouble("weight", 0.0),
                        reps = obj.optInt("reps", 0),
                        rpe = obj.optInt("rpe", 8),
                        estimated1RM = obj.optDouble("estimated1RM", 0.0)
                    )
                )
            }
            list
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing workouts", e)
            emptyList()
        }
    }

    fun saveWorkoutLog(exerciseName: String, weight: Double, reps: Int, rpe: Int, date: String) {
        val workouts = getWorkoutLogs().toMutableList()
        val e1RM = LocalPredictiveEngine.calculateEpley1RM(weight, reps)
        val log = WorkoutLog(
            id = System.currentTimeMillis().toString(),
            dateString = date,
            exerciseName = exerciseName,
            weight = weight,
            reps = reps,
            rpe = rpe,
            estimated1RM = e1RM
        )
        workouts.add(log)
        saveWorkoutsInternal(workouts)
    }

    fun deleteWorkoutLog(id: String) {
        val workouts = getWorkoutLogs().filter { it.id != id }
        saveWorkoutsInternal(workouts)
    }

    private fun saveWorkoutsInternal(list: List<WorkoutLog>) {
        val arr = JSONArray()
        for (item in list) {
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("dateString", item.dateString)
                put("exerciseName", item.exerciseName)
                put("weight", item.weight)
                put("reps", item.reps)
                put("rpe", item.rpe)
                put("estimated1RM", item.estimated1RM)
            })
        }
        sharedPrefs.edit().putString(KEY_WORKOUTS, arr.toString()).apply()
    }

    fun getRecoveryLogs(): List<RecoveryLog> {
        val str = sharedPrefs.getString(KEY_RECOVERY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(str)
            val list = mutableListOf<RecoveryLog>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    RecoveryLog(
                        dateString = obj.optString("dateString", ""),
                        sleepHours = obj.optDouble("sleepHours", 8.0),
                        soreness = obj.optInt("soreness", 1),
                        fatigue = obj.optInt("fatigue", 1),
                        hydrationLiters = obj.optDouble("hydrationLiters", 2.0)
                    )
                )
            }
            list
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing recovery", e)
            emptyList()
        }
    }

    fun saveRecoveryLog(metrics: DailyRecoveryMetrics, date: String) {
        val list = getRecoveryLogs().filter { it.dateString != date }.toMutableList() // keep one per day
        list.add(
            RecoveryLog(
                dateString = date,
                sleepHours = metrics.sleepHours,
                soreness = metrics.muscleSoreness,
                fatigue = metrics.nervousFatigue,
                hydrationLiters = metrics.hydrationLiters
            )
        )
        val arr = JSONArray()
        for (item in list) {
            arr.put(JSONObject().apply {
                put("dateString", item.dateString)
                put("sleepHours", item.sleepHours)
                put("soreness", item.soreness)
                put("fatigue", item.fatigue)
                put("hydrationLiters", item.hydrationLiters)
            })
        }
        sharedPrefs.edit().putString(KEY_RECOVERY, arr.toString()).apply()
    }

    fun getFoodLogs(): List<FoodLog> {
        val str = sharedPrefs.getString(KEY_FOODS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(str)
            val list = mutableListOf<FoodLog>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    FoodLog(
                        id = obj.optString("id", ""),
                        dateString = obj.optString("dateString", ""),
                        name = obj.optString("name", ""),
                        calories = obj.optInt("calories", 0),
                        protein = obj.optInt("protein", 0),
                        carbs = obj.optInt("carbs", 0),
                        fat = obj.optInt("fat", 0)
                    )
                )
            }
            list
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing food", e)
            emptyList()
        }
    }

    fun saveFoodLog(name: String, calories: Int, protein: Int, carbs: Int, fat: Int, date: String) {
        val list = getFoodLogs().toMutableList()
        list.add(
            FoodLog(
                id = System.currentTimeMillis().toString(),
                dateString = date,
                name = name,
                calories = calories,
                protein = protein,
                carbs = carbs,
                fat = fat
            )
        )
        saveFoodsInternal(list)
    }

    fun deleteFoodLog(id: String) {
        val list = getFoodLogs().filter { it.id != id }
        saveFoodsInternal(list)
    }

    fun clearFoodLogsForDate(date: String) {
        val list = getFoodLogs().filter { it.dateString != date }
        saveFoodsInternal(list)
    }

    private fun saveFoodsInternal(list: List<FoodLog>) {
        val arr = JSONArray()
        for (item in list) {
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("dateString", item.dateString)
                put("name", item.name)
                put("calories", item.calories)
                put("protein", item.protein)
                put("carbs", item.carbs)
                put("fat", item.fat)
            })
        }
        sharedPrefs.edit().putString(KEY_FOODS, arr.toString()).apply()
    }

    fun getAIRecommendations(): AIRecommendations {
        val str = sharedPrefs.getString(KEY_AI_PLANS, null) ?: return AIRecommendations()
        return try {
            val json = JSONObject(str)
            AIRecommendations(
                generatedWorkoutPlan = json.optString("workout", ""),
                generatedDietPlan = json.optString("diet", "")
            )
        } catch (e: Exception) {
            AIRecommendations()
        }
    }

    fun saveAIRecommendations(workout: String, diet: String) {
        val json = JSONObject().apply {
            put("workout", workout)
            put("diet", diet)
        }
        sharedPrefs.edit().putString(KEY_AI_PLANS, json.toString()).apply()
    }

    // Workout split
    fun getSelectedWorkoutSplit(): String {
        return sharedPrefs.getString("selected_workout_split", "Push Pull Legs") ?: "Push Pull Legs"
    }

    fun saveSelectedWorkoutSplit(split: String) {
        sharedPrefs.edit().putString("selected_workout_split", split).apply()
    }

    // Split schedule exercises (JSON representing daily split days and lists of exercises)
    fun getWorkoutSplitScheduleJson(): String? {
        return sharedPrefs.getString("workout_split_schedule", null)
    }

    fun saveWorkoutSplitScheduleJson(jsonStr: String) {
        sharedPrefs.edit().putString("workout_split_schedule", jsonStr).apply()
    }

    // Supplement checklist (reset daily when date changes)
    fun getSupplementLogsForDate(date: String): List<String> {
        val str = sharedPrefs.getString("supplement_logs_$date", null) ?: return emptyList()
        return try {
            val arr = JSONArray(str)
            val list = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                list.add(arr.getString(i))
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveSupplementLogsForDate(date: String, list: List<String>) {
        val arr = JSONArray()
        for (item in list) {
            arr.put(item)
        }
        sharedPrefs.edit().putString("supplement_logs_$date", arr.toString()).apply()
    }

    fun getSupplementTime(name: String): String {
        return sharedPrefs.getString("supplement_time_$name", "08:00 AM") ?: "08:00 AM"
    }

    fun saveSupplementTime(name: String, time: String) {
        sharedPrefs.edit().putString("supplement_time_$name", time).apply()
    }

    fun getLastActiveDate(): String {
        return sharedPrefs.getString(KEY_LAST_ACTIVE_DATE, "") ?: ""
    }

    fun setLastActiveDate(date: String) {
        sharedPrefs.edit().putString(KEY_LAST_ACTIVE_DATE, date).apply()
    }

    fun getDailyProgressLogs(): List<DailyProgressSummary> {
        val str = sharedPrefs.getString(KEY_DAILY_PROGRESS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(str)
            val list = mutableListOf<DailyProgressSummary>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val exArr = obj.optJSONArray("completedExercises") ?: JSONArray()
                val exList = mutableListOf<String>()
                for (j in 0 until exArr.length()) {
                    exList.add(exArr.getString(j))
                }
                list.add(
                    DailyProgressSummary(
                        dateString = obj.optString("dateString", ""),
                        totalCalories = obj.optInt("totalCalories", 0),
                        caloriesTarget = obj.optInt("caloriesTarget", 2200),
                        totalProtein = obj.optInt("totalProtein", 0),
                        totalCarbs = obj.optInt("totalCarbs", 0),
                        totalFat = obj.optInt("totalFat", 0),
                        recoveryPercentage = obj.optInt("recoveryPercentage", 80),
                        readinessState = obj.optString("readinessState", "OPTIMAL"),
                        sleepHours = obj.optDouble("sleepHours", 7.5),
                        workoutCount = obj.optInt("workoutCount", 0),
                        completedExercises = exList
                    )
                )
            }
            list.sortedBy { it.dateString }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing daily progress", e)
            emptyList()
        }
    }

    fun saveDailyProgress(summary: DailyProgressSummary) {
        val list = getDailyProgressLogs().filter { it.dateString != summary.dateString }.toMutableList()
        list.add(summary)
        saveDailyProgressInternal(list)
    }

    fun getDailyProgressForDate(date: String): DailyProgressSummary? {
        return getDailyProgressLogs().find { it.dateString == date }
    }

    private fun saveDailyProgressInternal(list: List<DailyProgressSummary>) {
        val arr = JSONArray()
        for (item in list) {
            val obj = JSONObject().apply {
                put("dateString", item.dateString)
                put("totalCalories", item.totalCalories)
                put("caloriesTarget", item.caloriesTarget)
                put("totalProtein", item.totalProtein)
                put("totalCarbs", item.totalCarbs)
                put("totalFat", item.totalFat)
                put("recoveryPercentage", item.recoveryPercentage)
                put("readinessState", item.readinessState)
                put("sleepHours", item.sleepHours)
                put("workoutCount", item.workoutCount)
                val exArr = JSONArray()
                for (ex in item.completedExercises) {
                    exArr.put(ex)
                }
                put("completedExercises", exArr)
            }
            arr.put(obj)
        }
        sharedPrefs.edit().putString(KEY_DAILY_PROGRESS, arr.toString()).apply()
    }

    fun archiveDaySummary(date: String, caloriesTarget: Int = 2200) {
        val daysFoods = getFoodLogs().filter { it.dateString == date }
        val daysRecovery = getRecoveryLogs().find { it.dateString == date }
        val daysWorkouts = getWorkoutLogs().filter { it.dateString == date }

        val totalCalories = daysFoods.sumOf { it.calories }
        val totalProtein = daysFoods.sumOf { it.protein }
        val totalCarbs = daysFoods.sumOf { it.carbs }
        val totalFat = daysFoods.sumOf { it.fat }

        val sleepHours = daysRecovery?.sleepHours ?: 7.5
        val soreness = daysRecovery?.soreness ?: 2
        val fatigue = daysRecovery?.fatigue ?: 2
        val hydration = daysRecovery?.hydrationLiters ?: 2.5

        val recoveryPrediction = LocalPredictiveEngine.analyzeRecovery(
            DailyRecoveryMetrics(
                sleepHours = sleepHours,
                muscleSoreness = soreness,
                nervousFatigue = fatigue,
                hydrationLiters = hydration
            )
        )

        val completedExercises = daysWorkouts.map { it.exerciseName }.distinct()

        val summary = DailyProgressSummary(
            dateString = date,
            totalCalories = totalCalories,
            caloriesTarget = caloriesTarget,
            totalProtein = totalProtein,
            totalCarbs = totalCarbs,
            totalFat = totalFat,
            recoveryPercentage = recoveryPrediction.recoveryPercentage,
            readinessState = recoveryPrediction.readinessState,
            sleepHours = sleepHours,
            workoutCount = daysWorkouts.size,
            completedExercises = completedExercises
        )
        saveDailyProgress(summary)
    }

    fun resetAll() {
        sharedPrefs.edit().clear().apply()
    }

    fun getExportBackupString(): String {
        val backup = JSONObject().apply {
            put("profile", sharedPrefs.getString(KEY_PROFILE, ""))
            put("workouts", sharedPrefs.getString(KEY_WORKOUTS, ""))
            put("recovery", sharedPrefs.getString(KEY_RECOVERY, ""))
            put("foods", sharedPrefs.getString(KEY_FOODS, ""))
            put("ai_plans", sharedPrefs.getString(KEY_AI_PLANS, ""))
            put("daily_progress", sharedPrefs.getString(KEY_DAILY_PROGRESS, ""))
            put("last_active_date", sharedPrefs.getString(KEY_LAST_ACTIVE_DATE, ""))
            put("setup_complete", sharedPrefs.getBoolean(KEY_SETUP_COMPLETE, false))
        }
        return backup.toString()
    }

    fun importBackupString(backupStr: String): Boolean {
        return try {
            val backup = JSONObject(backupStr)
            val editor = sharedPrefs.edit()
            if (backup.has("profile")) editor.putString(KEY_PROFILE, backup.getString("profile"))
            if (backup.has("workouts")) editor.putString(KEY_WORKOUTS, backup.getString("workouts"))
            if (backup.has("recovery")) editor.putString(KEY_RECOVERY, backup.getString("recovery"))
            if (backup.has("foods")) editor.putString(KEY_FOODS, backup.getString("foods"))
            if (backup.has("ai_plans")) editor.putString(KEY_AI_PLANS, backup.getString("ai_plans"))
            if (backup.has("daily_progress")) editor.putString(KEY_DAILY_PROGRESS, backup.getString("daily_progress"))
            if (backup.has("last_active_date")) editor.putString(KEY_LAST_ACTIVE_DATE, backup.getString("last_active_date"))
            if (backup.has("setup_complete")) editor.putBoolean(KEY_SETUP_COMPLETE, backup.getBoolean("setup_complete"))
            editor.apply()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Backup import failed", e)
            false
        }
    }
}
