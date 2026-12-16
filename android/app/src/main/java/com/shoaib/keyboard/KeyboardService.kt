package com.shoaib.keyboard

import android.graphics.Color
import android.graphics.Typeface
import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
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

        val rows = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        root.addView(rows, LinearLayout.LayoutParams(-1, -2))

        val welcome = "أهلاً معاذ شعيب"
        var index = 0
        val typeTask = object : Runnable {
            override fun run() {
                if (index <= welcome.length) {
                    greeting.text = welcome.substring(0, index)
                    index++
                    handler.postDelayed(this, 65)
                } else {
                    greeting.animate().alpha(0.85f).setDuration(250).start()
                }
            }
        }
        handler.post(typeTask)

        buildRows(rows)

        val ready = TextView(this).apply {
            text = "الكيب جاهز للاستخدام ✓"
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(cyan)
            alpha = 0f
        }
        root.addView(ready, LinearLayout.LayoutParams(-1, 30))
        handler.postDelayed({
            ready.animate().alpha(1f).setDuration(450).start()
        }, 950)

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
            row.forEach { label ->
                val button = Button(this).apply {
                    text = label
                    textSize = if (label.length > 2) 11f else 16f
                    isAllCaps = false
                    setTextColor(Color.WHITE)
                    setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                        if (label == "🌐") Color.rgb(0, 115, 145) else keyColor
                    ))
                    setPadding(0, 0, 0, 0)
                    minWidth = 0
                    minimumWidth = 0
                    minHeight = 0
                    minimumHeight = 0
                    setOnClickListener { handleKey(label) }
                    alpha = 0f
                    scaleX = 0.65f
                    scaleY = 0.65f
                    animate().alpha(1f).scaleX(1f).scaleY(1f)
                        .setStartDelay((rowIndex * 90L) + (row.indexOf(label) * 24L))
                        .setDuration(260).start()
                }
                val weight = if (label == "مسافة" || label == "SPACE") 3f else if (label.length > 2 || label == "🌐") 1.4f else 1f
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
            "⌫" -> connection.deleteSurroundingText(1, 0)
            "مسافة", "SPACE" -> connection.commitText(" ", 1)
            "↵" -> connection.commitText("\n", 1)
            "🌐" -> {
                isArabic = !isArabic
                inputView?.let { view ->
                    val parent = view as? LinearLayout
                    val rows = parent?.getChildAt(1) as? LinearLayout
                    if (rows != null) buildRows(rows)
                }
            }
            "?123" -> connection.commitText("123", 1)
            else -> connection.commitText(key, 1)
        }
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
