package com.shoaib.keyboard

import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.BitmapDrawable
import android.inputmethodservice.InputMethodService
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class KeyboardService : InputMethodService() {
    private var arabic=true
    private var numbers=false
    private val handler=Handler(Looper.getMainLooper())
    private var rowsView:LinearLayout?=null
    private fun pref(k:String,d:Int)=getSharedPreferences("keyboard_settings",MODE_PRIVATE).getInt(k,d)
    override fun onCreateInputView():View {
        val p=getSharedPreferences("keyboard_settings",MODE_PRIVATE)
        val accent=p.getInt("accent",Color.rgb(0,229,255))
        val panel=p.getInt("panel",Color.rgb(13,19,31))
        val root=LinearLayout(this).apply { orientation=1; setPadding(7,7,7,8); setBackgroundColor(panel) }
        if(p.getBoolean("welcome_enabled",true)) {
            val greeting=TextView(this).apply { textSize=18f; gravity=Gravity.CENTER; setTextColor(accent); typeface=Typeface.DEFAULT_BOLD }
            root.addView(greeting,LinearLayout.LayoutParams(-1,38))
            val welcome=p.getString("welcome_text","أهلاً معاذ شعيب") ?: "أهلاً معاذ شعيب"
            var n=0
            val task=object:Runnable { override fun run() { if(n<=welcome.length) { greeting.text=welcome.substring(0,n++); handler.postDelayed(this,55) } } }
            handler.post(task)
        }
        rowsView=LinearLayout(this).apply { orientation=1 }
        root.addView(rowsView,LinearLayout.LayoutParams(-1,-2))
        buildRows()
        val ready=TextView(this).apply { text="الكيب جاهز للاستخدام ✓"; textSize=12f; gravity=Gravity.CENTER; setTextColor(accent); alpha=0f }
        root.addView(ready,LinearLayout.LayoutParams(-1,25))
        ready.animate().alpha(1f).setStartDelay(500).setDuration(400).start()
        p.getString("background_uri",null)?.let { raw->
            try { contentResolver.openInputStream(Uri.parse(raw))?.use { stream-> BitmapFactory.decodeStream(stream)?.let { root.background=BitmapDrawable(resources,it) } } } catch (_:Exception) { root.setBackgroundColor(panel) }
        }
        return root
    }
    private fun buildRows() {
        val container=rowsView ?: return
        container.removeAllViews()
        val accent=pref("accent",Color.rgb(0,229,255))
        val keyColor=pref("key",Color.rgb(28,40,58))
        val textColor=pref("text",Color.WHITE)
        val height=(pref("key_height",48)*resources.displayMetrics.density).toInt()
        val radius=pref("key_radius",12)*resources.displayMetrics.density
        val layout=when {
            numbers -> listOf(listOf("1","2","3"),listOf("4","5","6"),listOf("7","8","9"),listOf("?ABC","0","⌫"),listOf("🌐","،","مسافة",".","↵"))
            arabic -> listOf(listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج"),listOf("ش","س","ي","ب","ل","ا","ت","ن","م","ك"),listOf("ئ","ء","ؤ","ر","لا","ى","ة","و","ز","⌫"),listOf("?123","🌐","،","مسافة",".","↵"))
            else -> listOf(listOf("Q","W","E","R","T","Y","U","I","O","P"),listOf("A","S","D","F","G","H","J","K","L"),listOf("⇧","Z","X","C","V","B","N","M","⌫"),listOf("?123","🌐",",","SPACE",".","↵"))
        }
        layout.forEachIndexed { ri,row->
            val line=LinearLayout(this).apply {
                orientation=0
                gravity=Gravity.CENTER
                layoutDirection = if (arabic && !numbers) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
            }
            row.forEachIndexed { ki,label->
                val b=Button(this).apply {
                    text=label; textSize=if(label.length>2)10f else 16f; isAllCaps=false; setTextColor(textColor)
                    background=GradientDrawable().apply { setColor(if(label=="🌐") accent else keyColor); cornerRadius=radius }
                    setPadding(0,0,0,0); minWidth=0; minimumWidth=0; minHeight=0; minimumHeight=0
                    setOnClickListener { press(label) }; alpha=0f; scaleX=.7f; scaleY=.7f
                    animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(ri*65L+ki*18L).setDuration(230).start()
                }
                val weight=if(label=="مسافة"||label=="SPACE")3f else if(label.length>2||label=="🌐")1.4f else 1f
                line.addView(b,LinearLayout.LayoutParams(0,height,weight).apply { setMargins(2,2,2,2) })
            }
            container.addView(line,LinearLayout.LayoutParams(-1,-2))
        }
    }
    private fun press(k:String) {
        val c=currentInputConnection
        when(k) {
            "⌫"->c?.deleteSurroundingText(1,0)
            "مسافة","SPACE"->c?.commitText(" ",1)
            "↵"->c?.commitText("\n",1)
            "🌐"->{arabic=!arabic;buildRows()}
            "?123"->{numbers=true;buildRows()}
            "?ABC"->{numbers=false;buildRows()}
            "⇧"->Unit
            else->c?.commitText(k,1)
        }
    }
    override fun onStartInput(attribute:EditorInfo?,restarting:Boolean) { super.onStartInput(attribute,restarting) }
    override fun onDestroy() { handler.removeCallbacksAndMessages(null); rowsView=null; super.onDestroy() }
}