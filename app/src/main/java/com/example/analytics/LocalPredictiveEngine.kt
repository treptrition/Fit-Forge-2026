package com.example.analytics

import kotlin.math.max
import kotlin.math.min

/**
 * Data point for regression analysis.
 * [x] represents time (e.g. index or day count) and [y] represents strength (e1RM in kg).
 */
data class DataPoint(val x: Double, val y: Double)

/**
 * Regression analysis result containing the predicted values, the trend direction, and performance statistics.
 */
data class StrengthForecast(
    val currentEstimated1RM: Double,
    val predictedNext1RM: Double,
    val weeklyProgressRateKg: Double,
    val overallTrend: String, // "UP", "DOWN", or "FLAT"
    val progressMessage: String
)

/**
 * Subjective and objective parameters to determine muscle recovery status.
 */
data class DailyRecoveryMetrics(
    val sleepHours: Double,     // 0 to 12+
    val muscleSoreness: Int,    // 1 (fresh) to 10 (extremely sore)
    val nervousFatigue: Int,    // 1 (alert) to 10 (exhausted)
    val hydrationLiters: Double  // 0 to 5+
)

/**
 * Recovery prediction output detailing readiness and adaptive training guidelines.
 */
data class RecoveryAnalytics(
    val recoveryPercentage: Int, // 0 to 100%
    val readinessState: String,  // "PEAK", "OPTIMAL", "FATIGUED", "DELOAD"
    val recommendation: String,  // Recommended intensity adjustments
    val volumeMultiplier: Double, // Factor to adjust sets/reps (e.g. 1.0, 0.8, 1.2)
    val precautions: List<String> = emptyList()
)

object LocalPredictiveEngine {

    /**
     * Calculates the Estimated 1-Rep Max (e1RM) using the industry-standard Epley formula.
     * e1RM = Weight * (1 + Reps / 30.0)
     */
    fun calculateEpley1RM(weight: Double, reps: Int): Double {
        if (reps <= 0) return 0.0
        if (reps == 1) return weight
        return weight * (1.0 + reps / 30.0)
    }

    /**
     * Performs a Least-Squares Linear Regression on the provided lifting logs to predict strength.
     */
    fun forecastStrength(logs: List<DataPoint>): StrengthForecast {
        if (logs.isEmpty()) {
            return StrengthForecast(0.0, 0.0, 0.0, "FLAT", "No data logs available to build a predictive model.")
        }
        if (logs.size == 1) {
            val singleVal = logs.first().y
            return StrengthForecast(
                currentEstimated1RM = singleVal,
                predictedNext1RM = singleVal,
                weeklyProgressRateKg = 0.0,
                overallTrend = "FLAT",
                progressMessage = "Need more workouts to compute a predictive strength trend."
            )
        }

        val n = logs.size
        var sumX = 0.0
        var sumY = 0.0
        var sumXY = 0.0
        var sumXX = 0.0

        for (point in logs) {
            sumX += point.x
            sumY += point.y
            sumXY += point.x * point.y
            sumXX += point.x * point.x
        }

        val meanX = sumX / n
        val meanY = sumY / n

        // Calculate slope (m) and intercept (b)
        // y = m*x + b
        val denominator = sumXX - sumX * meanX
        val slope = if (denominator != 0.0) {
            (sumXY - sumX * meanY) / denominator
        } else {
            0.0
        }
        val intercept = meanY - slope * meanX

        val latestX = logs.maxOf { it.x }
        val currentE1RM = logs.last().y

        // Predict for the next training session (increment latestX by 1)
        val predictedNext = max(0.0, slope * (latestX + 1.0) + intercept)

        // Progress rate normalized to weekly (assuming ~3 sessions per week on average, or relative step of 3)
        val weeklyProgress = slope * 3.0

        val trend = when {
            slope > 0.1 -> "UP"
            slope < -0.1 -> "DOWN"
            else -> "FLAT"
        }

        val progressMessage = when (trend) {
            "UP" -> String.format("Strength is trending UP by %.2f kg/week. Keep driving progressive overload!", weeklyProgress)
            "DOWN" -> "Strength trend is slightly down. Consider increasing your recovery protocol or sleep."
            else -> "Strength is steady and stable. Focus on minor increments or active recovery to break the plateau."
        }

        return StrengthForecast(
            currentEstimated1RM = currentE1RM,
            predictedNext1RM = predictedNext,
            weeklyProgressRateKg = weeklyProgress,
            overallTrend = trend,
            progressMessage = progressMessage
        )
    }

    /**
     * Performs a multi-factorial prediction of recovery percentage and training readiness.
     */
    fun analyzeRecovery(metrics: DailyRecoveryMetrics): RecoveryAnalytics {
        // Base points allocation (ideal conditions):
        // 1. Sleep: up to 45 pts (ideal sleep >= 8 hours)
        // 2. Soreness: up to 25 pts (1/10 soreness gives 25 pts, 10/10 gives 0 pts)
        // 3. Central Nervous System Fatigue: up to 20 pts (1/10 fatigue gives 20 pts, 10/10 gives 0)
        // 4. Hydration: up to 10 pts (ideal hydration >= 3.0 Liters)

        // Sleep points
        val sleepScore = if (metrics.sleepHours >= 8.0) {
            45.0
        } else {
            (metrics.sleepHours / 8.0) * 45.0
        }

        // Soreness deduction (higher soreness = lower score)
        // scale 1-10 mapped to 0-25 points
        val sorenessScore = ((10 - metrics.muscleSoreness).toDouble() / 9.0) * 25.0
        val boundedSorenessScore = max(0.0, min(25.0, sorenessScore))

        // Nervous fatigue deduction
        // scale 1-10 mapped to 0-20 points
        val fatigueScore = ((10 - metrics.nervousFatigue).toDouble() / 9.0) * 20.0
        val boundedFatigueScore = max(0.0, min(20.0, fatigueScore))

        // Hydration points
        val hydrationScore = if (metrics.hydrationLiters >= 3.0) {
            10.0
        } else {
            (metrics.hydrationLiters / 3.0) * 10.0
        }

        val totalRecovery = Math.round(sleepScore + boundedSorenessScore + boundedFatigueScore + hydrationScore).toInt()
        val finalRecovery = max(0, min(100, totalRecovery))

        val listPrecautions = mutableListOf<String>()
        if (metrics.sleepHours < 6.0) {
            listPrecautions.add("⚠️ Sleep Deprivation (${String.format("%.1f", metrics.sleepHours)}h): Elevated risk of cognitive and neuromuscular lapse. Avoid unspotted barbell lifts. Prefer pin-selected machines.")
        }
        if (metrics.muscleSoreness >= 6) {
            listPrecautions.add("⚠️ Severe Soreness (${metrics.muscleSoreness}/10): Muscular inflammation is high. Avoid high-impact training on these sore muscle groups today.")
        }
        if (metrics.nervousFatigue >= 6) {
            listPrecautions.add("⚠️ High CNS Fatigue (${metrics.nervousFatigue}/10): Systemic fatigue is elevated. Swap heavy spinal-loading compounds (squats, deadlifts) with machine exercises.")
        }
        if (metrics.hydrationLiters < 2.0) {
            listPrecautions.add("⚠️ Dehydration Warning (${String.format("%.1f", metrics.hydrationLiters)}L): Elasticity of muscles and joint lubrication are reduced. Consume 500ml water before starting.")
        }

        return when {
            finalRecovery >= 85 -> RecoveryAnalytics(
                recoveryPercentage = finalRecovery,
                readinessState = "PEAK",
                recommendation = "Nervous system and muscles fully hyper-compensated. Perfect day for high-intensity training, attempting a PR, or increasing volume (+10-15%).",
                volumeMultiplier = 1.15,
                precautions = listPrecautions
            )
            finalRecovery >= 65 -> RecoveryAnalytics(
                recoveryPercentage = finalRecovery,
                readinessState = "OPTIMAL",
                recommendation = "Good recovery level. Proceed with standard planned workout volume and intensity. Progressive overload is highly recommended today.",
                volumeMultiplier = 1.0,
                precautions = listPrecautions
            )
            finalRecovery >= 45 -> RecoveryAnalytics(
                recoveryPercentage = finalRecovery,
                readinessState = "FATIGUED",
                recommendation = "Partial fatigue accumulated. Recommend reducing training volume by 15-20% and keeping intensity moderate (RPE <= 8). Prioritize hydration and immediate sleep.",
                volumeMultiplier = 0.8,
                precautions = listPrecautions
            )
            else -> RecoveryAnalytics(
                recoveryPercentage = finalRecovery,
                readinessState = "DELOAD",
                recommendation = "Severe exhaustion or muscle damage predicted. High injury risk. Strongly recommend an active recovery session (mobility work, light walking) or a complete deload/rest day.",
                volumeMultiplier = 0.5,
                precautions = listPrecautions
            )
        }
    }
}
