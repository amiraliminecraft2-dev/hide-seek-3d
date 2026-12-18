package com.hideseek.game

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View
import kotlin.math.sqrt

class GameControls(
    context: Context,
    private val onMove: (Float, Float) -> Unit
) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    private var centerX = 0f
    private var centerY = 0f
    private var knobX = 0f
    private var knobY = 0f
    private var active = false

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        centerX = width * 0.18f
        centerY = height * 0.75f

        if (!active) {
            knobX = centerX
            knobY = centerY
        }

        paint.color = Color.argb(90, 255, 255, 255)
        canvas.drawCircle(centerX, centerY, 95f, paint)

        paint.color = Color.argb(180, 40, 190, 120)
        canvas.drawCircle(knobX, knobY, 42f, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN,
            MotionEvent.ACTION_MOVE -> {
                active = true

                val dx = event.x - centerX
                val dy = event.y - centerY

                val distance = sqrt(dx * dx + dy * dy)
                val maxDistance = 75f

                val scale = if (distance > maxDistance) {
                    maxDistance / distance
                } else {
                    1f
                }

                knobX = centerX + dx * scale
                knobY = centerY + dy * scale

                val forward = -(knobY - centerY) / maxDistance
                val sideways = (knobX - centerX) / maxDistance

                onMove(forward, sideways)
                invalidate()
                return true
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {
                active = false
                knobX = centerX
                knobY = centerY
                onMove(0f, 0f)
                invalidate()
                return true
            }
        }

        return true
    }
}
