package com.example.proyectokotlin

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform