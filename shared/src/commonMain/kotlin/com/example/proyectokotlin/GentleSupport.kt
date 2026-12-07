package com.example.proyectokotlin

enum class CrisisCountry(val label: String, val number: String, val description: String) {
    Peru("Perú", "113", "Línea 113, opción 5"),
    Mexico("México", "8009112000", "Línea de la Vida"),
    Spain("España", "024", "Línea 024"),
    UnitedStates("EE. UU.", "988", "988 Suicide & Crisis Lifeline"),
    International("Internacional", "", "Busca una línea local en findahelpline.com")
}

/** Opens platform help without putting platform APIs in compassionate UI code. */
expect object SupportActions {
    fun call(phone: String)
    fun message(phone: String)
    fun copy(phone: String)
}

expect class GentleReminderScheduler() {
    /** Returns the person's saved preference; it does not create or replace work. */
    fun isEnabled(): Boolean
    fun setEnabled(enabled: Boolean)
}
