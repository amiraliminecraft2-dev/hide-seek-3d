package com.hideseek.game

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private val backgroundColor = Color.rgb(18, 30, 42)
    private val greenColor = Color.rgb(40, 190, 120)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showMenu()
    }

    private fun showMenu() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(30, 30, 30, 30)
            setBackgroundColor(backgroundColor)
        }

        val title = TextView(this).apply {
            text = "HIDE & SEEK 3D"
            textSize = 32f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "تو مخفی شو، هوش مصنوعی پیدایت می‌کند!"
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        val start = makeButton("شروع بازی")
        val settings = makeButton("تنظیمات")
        val about = makeButton("درباره بازی")

        start.setOnClickListener {
            showGame()
        }

        settings.setOnClickListener {
            showSettings()
        }

        about.setOnClickListener {
            android.app.AlertDialog.Builder(this)
                .setTitle("درباره بازی")
                .setMessage("یک بازی سه‌بعدی قایم‌باش با جست‌وجوگرهای هوشمند.")
                .setPositiveButton("باشه", null)
                .show()
        }

        layout.addView(title)
        layout.addView(subtitle)
        addSpace(layout, 35)
        layout.addView(start)
        layout.addView(settings)
        layout.addView(about)

        setContentView(layout)
    }

    private fun makeButton(text: String): Button {
        return Button(this).apply {
            this.text = text
            textSize = 18f
            setTextColor(Color.WHITE)
            setBackgroundColor(greenColor)
        }
    }

    private fun addSpace(layout: LinearLayout, height: Int) {
        layout.addView(View(this), LinearLayout.LayoutParams(
            1, height
        ))
    }

    private fun showSettings() {
        android.app.AlertDialog.Builder(this)
            .setTitle("تنظیمات")
            .setItems(arrayOf("صدا", "کیفیت گرافیک", "حساسیت کنترل")) { _, which ->
                val message = when (which) {
                    0 -> "تنظیم صدا به‌زودی اضافه می‌شود."
                    1 -> "تنظیم گرافیک به‌زودی اضافه می‌شود."
                    else -> "تنظیم حساسیت به‌زودی اضافه می‌شود."
                }

                android.widget.Toast.makeText(
                    this, message, android.widget.Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("بستن", null)
            .show()
    }

    private fun showGame() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(100, 160, 100))
        }

        val message = TextView(this).apply {
            text = "محیط بازی در مرحله بعد ساخته می‌شود!"
            textSize = 24f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val back = makeButton("بازگشت به منو")
        back.setOnClickListener { showMenu() }

        layout.addView(message)
        layout.addView(back)

        setContentView(layout)
    }
}
