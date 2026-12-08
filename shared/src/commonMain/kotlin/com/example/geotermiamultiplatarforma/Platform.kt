package com.example.geotermiamultiplatarforma

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
