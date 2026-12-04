package com.example.counter.platform

import kotlin.random.Random

/** Rastgele kimlik (eski sürümdeki UUID'nin yerine; biçimi aynı kalır). */
fun randomId(): String {
    val hex = "0123456789abcdef"
    val sb = StringBuilder(36)
    for (i in 0 until 36) {
        when (i) {
            8, 13, 18, 23 -> sb.append('-')
            14 -> sb.append('4')
            else -> sb.append(hex[Random.nextInt(16)])
        }
    }
    return sb.toString()
}
