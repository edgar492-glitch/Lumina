package com.example.proyectokotlin

import kotlinx.datetime.LocalDate

/** A small, deliberately pure model used by both the UI and insight tests. */
data class DayRecord(val date: String, val tasksCompleted: Int, val mood: Int)

object CorrelationMath {
    fun calculatePearson(records: List<DayRecord>): Double {
        if (records.size < 2) return 0.0
        val n = records.size.toDouble()
        val meanTasks = records.sumOf { it.tasksCompleted }.toDouble() / n
        val meanMood = records.sumOf { it.mood }.toDouble() / n
        var numerator = 0.0
        var taskSquares = 0.0
        var moodSquares = 0.0
        records.forEach {
            val tasksDelta = it.tasksCompleted - meanTasks
            val moodDelta = it.mood - meanMood
            numerator += tasksDelta * moodDelta
            taskSquares += tasksDelta * tasksDelta
            moodSquares += moodDelta * moodDelta
        }
        val denominator = kotlin.math.sqrt(taskSquares * moodSquares)
        return if (denominator == 0.0) 0.0 else (numerator / denominator).coerceIn(-1.0, 1.0)
    }

    fun generateDemo14Days(): List<DayRecord> {
        val tasks = listOf(0, 1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7)
        val moods = listOf(1, 1, 2, 2, 2, 3, 3, 3, 4, 4, 4, 5, 5, 5)
        return tasks.indices.map { index ->
            DayRecord(LocalDate(2026, 11, index + 1).toString(), tasks[index], moods[index])
        }
    }
}

fun generateDemo14Days(): List<DayRecord> = CorrelationMath.generateDemo14Days()
