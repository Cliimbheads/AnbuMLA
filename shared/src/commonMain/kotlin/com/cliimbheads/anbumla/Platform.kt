package com.cliimbheads.anbumla

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
