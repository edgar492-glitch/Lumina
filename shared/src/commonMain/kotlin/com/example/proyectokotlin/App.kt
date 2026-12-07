package com.example.proyectokotlin

import androidx.compose.ui.graphics.Color

val Cream = Color(0xFFFFFAF5)
val Ink = Color(0xFF322F3A)
val Lavender = Color(0xFF7463B4)
val SoftLavender = Color(0xFFE9E4F8)
val Peach = Color(0xFFFFE3D6)
val Sage = Color(0xFFDCEDE1)
val Muted = Color(0xFF77727D)

enum class Screen { Home, CheckIn, Insights, Grounding, Plan, AiMode }

enum class Energy(val label: String, val mark: String, val subtitle: String) {
    Low("Low", "◔", "A little is enough today"),
    Medium("Medium", "◑", "A gentle, steady pace"),
    High("High", "◕", "You have some room to move");

    val hint: String get() = subtitle
}

data class MicroTask(val title: String, val detail: String, val energy: Energy, val symbol: String)

val tasks = listOf(
    MicroTask("Drink a glass of water", "Small care for your body", Energy.Low, "◌"),
    MicroTask("Open the curtains", "Let a little light in", Energy.Low, "☼"),
    MicroTask("Take three slow breaths", "No need to fix anything", Energy.Low, "≈"),
    MicroTask("Reply to one message", "Just one is plenty", Energy.Medium, "✦"),
    MicroTask("Step outside for 2 minutes", "Notice the air around you", Energy.Medium, "⌁"),
    MicroTask("Tidy one small surface", "Make one corner kinder", Energy.Medium, "□"),
    MicroTask("Take a 10 minute walk", "Move with no destination", Energy.High, "↗"),
    MicroTask("Prepare something nourishing", "A gift for later-you", Energy.High, "♡"),
    MicroTask("Work on one important thing", "Set a gentle timer", Energy.High, "✎")
)
