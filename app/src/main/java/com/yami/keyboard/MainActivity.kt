package com.yami.keyboard

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(60, 60, 60, 60)
            setBackgroundColor(Color.parseColor("#FFF0F5"))
        }

        layout.addView(TextView(this).apply {
            text = "⌨️ YAMI Keyboard 🌸"
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#D6336C"))
        })

        layout.addView(TextView(this).apply {
            text = "\n1) فعّل الكيبورد من الإعدادات\n2) اختره ككيبورد أساسي\n3) جرّبه بأي مكان كتابة 💖\n"
            textSize = 18f
            gravity = Gravity.CENTER
        })

        layout.addView(Button(this).apply {
            text = "① تفعيل الكيبورد"
            textSize = 20f
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            }
        })

        layout.addView(Button(this).apply {
            text = "② اختيار الكيبورد"
            textSize = 20f
            setOnClickListener {
                val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            }
        })

        setContentView(layout)
    }
}
