package com.liquilabs.vankoo.investor

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform