package com.example.proyectokotlin

import com.example.proyectokotlin.db.LuminaDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import app.cash.sqldelight.coroutines.asFlow

data class SafetyPlan(
    val distractions: String = "",
    val safePlaces: String = "",
    val trustedContactName: String = "",
    val trustedContactPhone: String = ""
)

class LuminaRepository(private val database: LuminaDatabase) {
    private val queries = database.luminaQueries

    fun observeHistory(): Flow<List<DayRecord>> = queries.selectAllDayRecords()
        .asFlow()
        .map { query -> query.executeAsList().map { DayRecord(it.date, it.tasksCompleted.toInt(), it.mood.toInt()) } }

    fun saveDays(records: List<DayRecord>) = records.forEach {
        queries.upsertDayRecord(it.date, it.tasksCompleted.toLong(), it.mood.toLong())
    }

    fun observeSafetyPlan(): Flow<SafetyPlan> = queries.selectSafetyPlan().asFlow().map { query ->
        query.executeAsOneOrNull()?.let { SafetyPlan(it.distractions, it.safePlaces, it.trustedContactName, it.trustedContactPhone) } ?: SafetyPlan()
    }

    fun saveSafetyPlan(plan: SafetyPlan) = queries.upsertSafetyPlan(
        plan.distractions, plan.safePlaces, plan.trustedContactName, plan.trustedContactPhone
    )
}

expect fun createLuminaDatabase(): LuminaDatabase
