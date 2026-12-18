package com.hideseek.game

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.opengl.GLSurfaceView
import android.view.Gravity
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private var glView: GLSurfaceView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showMenu()
    }

    private fun showMenu() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(30, 30, 30, 30)
            setBackgroundColor(Color.rgb(18, 30, 42))
        }

        val title = TextView(this).apply {
            text = "HIDE & SEEK 3D"
            textSize = 32f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val start = Button(this).apply {
            text = "شروع بازی"
            setOnClickListener { startGame() }
        }

        val settings = Button(this).apply {
            text = "تنظیمات"
            setOnClickListener { showSettings() }
        }

        layout.addView(title)
        layout.addView(start)
        layout.addView(settings)

        setContentView(layout)
    }

    private fun startGame() {
        val renderer = GameRenderer()

        glView = GLSurfaceView(this).apply {
            setEGLContextClientVersion(2)
            setRenderer(renderer)
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }

        val root = FrameLayout(this)

        root.addView(
            glView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        val joystick = GameControls(this) { forward, sideways ->
            glView?.queueEvent {
                renderer.player.move(forward, sideways)
            }
        }

        root.addView(
            joystick,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        val back = Button(this).apply {
            text = "منو"
            setOnClickListener {
                glView?.onPause()
                glView = null
                showMenu()
            }
        }

        root.addView(
            back,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.END
            )
        )

        setContentView(root)
        glView?.onResume()
    }

    private fun showSettings() {
        android.app.AlertDialog.Builder(this)
            .setTitle("تنظیمات")
            .setMessage("تنظیمات بازی به‌زودی کامل می‌شود.")
            .setPositiveButton("باشه", null)
            .show()
    }

    override fun onPause() {
        glView?.onPause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        glView?.onResume()
    }
}
