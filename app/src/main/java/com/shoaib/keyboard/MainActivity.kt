package com.shoaib.keyboard

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 32)
            setBackgroundColor(0xFF080B12.toInt())
        }

        val title = TextView(this).apply {
            text = "SHOHAIB KEYBOARD"
            textSize = 25f
            setTextColor(0xFF00E5FF.toInt())
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "كيبوردك، بطريقتك."
            textSize = 17f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 30)
        }
        val enable = Button(this).apply {
            text = "تفعيل الكيبورد"
            setOnClickListener {
                startActivity(android.content.Intent(android.provider.Settings.ACTION_INPUT_METHOD_SETTINGS))
            }
        }
        val choose = Button(this).apply {
            text = "اختيار SHOHAIB KEYBOARD"
            setOnClickListener {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            }
        }
        val note = TextView(this).apply {
            text = "فعّل الكيبورد من إعدادات أندرويد، ثم اختره من قائمة لوحات المفاتيح."
            textSize = 13f
            setTextColor(0xFFB8C3D1.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 22, 0, 0)
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(enable, LinearLayout.LayoutParams(-1, -2))
        root.addView(choose, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 12 })
        root.addView(note)
        setContentView(root)
    }
}
