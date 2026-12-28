package com.yami.keyboard

import android.content.ClipboardManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.Button
import android.widget.LinearLayout

class YamiKeyboardService : InputMethodService() {

    private var mode = 0 // 0 عربي, 1 إنجليزي, 2 إيموجي
    private var theme = 0

    private val themes = listOf(
        Pair("#FFF0F5", "#FFFFFF"),
        Pair("#1A1A2E", "#16213E"),
        Pair("#E8F5E9", "#FFFFFF"),
        Pair("#FFF3E0", "#FFFFFF"),
        Pair("#F3E5F5", "#FFFFFF")
    )

    private val arabic = listOf(
        "١٢٣٤٥٦٧٨٩٠",
        "ضصثقفغعهخحجد",
        "شسيبلاتنمكط",
        "ئءؤرلاىةوزظ"
    )
    private val english = listOf(
        "1234567890",
        "qwertyuiop",
        "asdfghjkl",
        "zxcvbnm"
    )
    private val emojis = listOf(
        "😂❤️😍🥰😘😎🤔😴🥺😭",
        "🔥✨🌸💖🎀⭐🌙☀️🍓🍑",
        "👍👏🙏💪👀🫶🤝✌️🤙👌",
        "🐱🐶🦊🐼🦄🐰🌹🌷💐🎁"
    )

    override fun onCreateInputView(): View = buildKeyboard()

    private fun keyButton(label: String, weight: Float = 1f, onClick: () -> Unit): Button {
        val dark = theme == 1
        return Button(this).apply {
            text = label
            textSize = if (label.length > 2) 14f else 19f
            isAllCaps = false
            setTextColor(if (dark) Color.WHITE else Color.parseColor("#333333"))
            background = GradientDrawable().apply {
                cornerRadius = 24f
                setColor(Color.parseColor(themes[theme].second))
            }
            layoutParams = LinearLayout.LayoutParams(
                0, (54 * resources.displayMetrics.density).toInt(), weight
            ).apply { setMargins(4, 4, 4, 4) }
            setOnClickListener { onClick() }
        }
    }

    private fun buildKeyboard(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(8, 8, 8, 8)
            setBackgroundColor(Color.parseColor(themes[theme].first))
        }

        // شريط الأدوات
        val toolbar = LinearLayout(this).apply { gravity = Gravity.CENTER }
        toolbar.addView(keyButton("🎨 ثيم") {
            theme = (theme + 1) % themes.size
            setInputView(buildKeyboard())
        })
        toolbar.addView(keyButton("📋 لصق") {
            val cb = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            val text = cb.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString()
            if (!text.isNullOrEmpty()) currentInputConnection?.commitText(text, 1)
        })
        toolbar.addView(keyButton("✨ زخرفة") {
            currentInputConnection?.commitText("✨  ✨", 1)
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_LEFT)
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_LEFT)
        })
        toolbar.addView(keyButton("😊") {
            mode = if (mode == 2) 0 else 2
            setInputView(buildKeyboard())
        })
        root.addView(toolbar)

        // صفوف الحروف
        val rows = when (mode) { 0 -> arabic; 1 -> english; else -> emojis }
        for (row in rows) {
            val line = LinearLayout(this).apply { gravity = Gravity.CENTER }
            // الإيموجي ثنائية، نقسمها صح
            val keys = if (mode == 2) splitEmoji(row) else row.map { it.toString() }
            for (k in keys) {
                line.addView(keyButton(k) {
                    currentInputConnection?.commitText(k, 1)
                })
            }
            root.addView(line)
        }

        // الصف السفلي
        val bottom = LinearLayout(this).apply { gravity = Gravity.CENTER }
        bottom.addView(keyButton(if (mode == 1) "عربي" else "EN", 1.5f) {
            mode = if (mode == 1) 0 else 1
            setInputView(buildKeyboard())
        })
        bottom.addView(keyButton("،", 0.8f) {
            currentInputConnection?.commitText("،", 1)
        })
        bottom.addView(keyButton("مسافة 🌸", 4f) {
            currentInputConnection?.commitText(" ", 1)
        })
        bottom.addView(keyButton(".", 0.8f) {
            currentInputConnection?.commitText(".", 1)
        })
        bottom.addView(keyButton("⌫", 1.5f) {
            currentInputConnection?.deleteSurroundingText(1, 0)
        })
        bottom.addView(keyButton("⏎", 1.2f) {
            currentInputConnection?.commitText("\n", 1)
        })
        root.addView(bottom)

        return root
    }

    private fun splitEmoji(s: String): List<String> {
        val result = mutableListOf<String>()
        val it = java.text.BreakIterator.getCharacterInstance()
        it.setText(s)
        var start = it.first()
        var end = it.next()
        while (end != java.text.BreakIterator.DONE) {
            result.add(s.substring(start, end))
            start = end
            end = it.next()
        }
        return result
    }
}
