package com.hideseek.game

import kotlin.math.sqrt

class PlayerController {

    var x = 0f
        private set

    var z = 0f
        private set

    private val speed = 0.12f

    fun move(forward: Float, sideways: Float) {
        val length = sqrt(
            forward * forward + sideways * sideways
        )

        if (length > 1f) return

        x += sideways * speed
        z -= forward * speed

        x = x.coerceIn(-7f, 7f)
        z = z.coerceIn(-7f, 7f)
    }

    fun reset() {
        x = 0f
        z = 0f
    }
}
