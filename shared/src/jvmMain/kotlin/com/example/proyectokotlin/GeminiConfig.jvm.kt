package com.example.proyectokotlin

actual fun defaultGeminiApiKey(): String = System.getenv("GEMINI_API_KEY").orEmpty()
