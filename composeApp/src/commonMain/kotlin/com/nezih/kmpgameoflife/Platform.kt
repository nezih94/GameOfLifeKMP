package com.nezih.kmpgameoflife

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform