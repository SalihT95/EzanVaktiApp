package com.turkoglu.ezanvaktiapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform