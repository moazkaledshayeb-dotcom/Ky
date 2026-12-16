package com.shoaib.keyboard

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class KeyboardService : InputMethodService() {
    private var isArabic = true
    private val handler = Handler(Looper.getMainLooper())
    private val cyan = Color.rgb(0, 229, 255)
    private val panel = Color.rgb(13, 19, 31)
    private val keyColor = Color.rgb(28, 40, 58)
    private var keyboardRows: LinearLayout? = null

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(8, 10, 8, 12)
            setBackgroundColor(panel)
        }

        val greeting = TextView(this).apply {
            text = ""
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(cyan)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(4, 5, 4, 8)
        }
        root.addView(greeting, LinearLayout.LayoutParams(-1, 42))

        val rows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        keyboardRows = rows
        root.addView(rows, LinearLayout.LayoutParams(-1, -2))

        val ready = TextView(this).apply {
            text = "الكيب جاهز للاستخدام ✓"
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(cyan)
            alpha = 0f
        }
        root.addView(ready, LinearLayout.LayoutParams(-1, 30))

        buildRows(rows)

        val welcome = "أهلاً معاذ شعيب"
        var index = 0
        val typeTask = object : Runnable {
            override fun run() {
                if (index <= welcome.length) {
                    greeting.text = welcome.substring(0, index)
                    index++
                    handler.postDelayed(this, 65)
                } else {
                    ready.animate().alpha(1f).setDuration(450).start()
                }
            }
        }
        handler.post(typeTask)
        return root
    }

    private fun buildRows(container: LinearLayout) {
        container.removeAllViews()
        val layout = if (isArabic) {
            listOf(
                listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج"),
                listOf("ش","س","ي","ب","ل","ا","ت","ن","م","ك"),
                listOf("ئ","ء","ؤ","ر","لا","ى","ة","و","ز","⌫"),
                listOf("?123","🌐","،","مسافة",".","↵")
            )
        } else {
            listOf(
                listOf("Q","W","E","R","T","Y","U","I","O","P"),
                listOf("A","S","D","F","G","H","J","K","L"),
                listOf("⇧","Z","X","C","V","B","N","M","⌫"),
                listOf("?123","🌐",",","SPACE",".","↵")
            )
        }

        layout.forEachIndexed { rowIndex, row ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            row.forEachIndexed { keyIndex, label ->
                val button = Button(this)
                button.text = label
                button.textSize = if (label.length > 2) 11f else 16f
                button.isAllCaps = false
                button.setTextColor(Color.WHITE)
                val tint = if (label == "🌐") Color.rgb(0, 115, 145) else keyColor
                button.backgroundTintList = ColorStateList.valueOf(tint)
                button.setPadding(0, 0, 0, 0)
                button.minWidth = 0
                button.minimumWidth = 0
                button.minHeight = 0
                button.minimumHeight = 0
                button.setOnClickListener { handleKey(label) }
                button.alpha = 0f
                button.scaleX = 0.65f
                button.scaleY = 0.65f
                button.animate().alpha(1f).scaleX(1f).scaleY(1f)
                    .setStartDelay((rowIndex * 90L) + (keyIndex * 24L))
                    .setDuration(260).start()

                val weight = if (label == "مسافة" || label == "SPACE") 3f
                    else if (label.length > 2 || label == "🌐") 1.4f else 1f
                val params = LinearLayout.LayoutParams(0, 48, weight).apply {
                    setMargins(2, 3, 2, 3)
                }
                line.addView(button, params)
            }
            container.addView(line, LinearLayout.LayoutParams(-1, -2))
        }
    }

    private fun handleKey(key: String) {
        val connection = currentInputConnection ?: return
        when (key) {
            "⌫" -> { connection.deleteSurroundingText(1, 0); Unit }
            "مسافة", "SPACE" -> { connection.commitText(" ", 1); Unit }
            "↵" -> { connection.commitText("\n", 1); Unit }
            "🌐" -> {
                isArabic = !isArabic
                keyboardRows?.let { buildRows(it) }
                Unit
            }
            "?123" -> { connection.commitText("123", 1); Unit }
            else -> { connection.commitText(key, 1); Unit }
        }
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        keyboardRows = null
        super.onDestroy()
    }
}
