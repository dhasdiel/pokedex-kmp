package com.yourname.pokedex

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform