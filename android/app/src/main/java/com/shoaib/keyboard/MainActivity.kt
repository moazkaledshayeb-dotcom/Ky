package com.shoaib.keyboard

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.*
import android.view.ViewGroup

class MainActivity : Activity() {
    private val p by lazy { getSharedPreferences("keyboard_settings", Context.MODE_PRIVATE) }
    private val palette = intArrayOf(Color.rgb(0,229,255), Color.rgb(255,64,129), Color.rgb(174,120,255), Color.rgb(0,220,130), Color.rgb(255,180,60), Color.WHITE)
    private val names = arrayOf("سماوي","وردي","بنفسجي","أخضر","ذهبي","أبيض")
    private fun dp(n:Int)=(n*resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); render() }

    private fun render() {
        val scroll=ScrollView(this)
        val root=LinearLayout(this).apply { orientation=1; setPadding(dp(20),dp(24),dp(20),dp(30)); setBackgroundColor(Color.rgb(7,10,17)) }
        scroll.addView(root)
        val title=TextView(this).apply { text="SHOHAIB\nKEYBOARD"; textSize=29f; typeface=Typeface.DEFAULT_BOLD; gravity=Gravity.CENTER; setTextColor(p.getInt("accent",palette[0])) }
        root.addView(title,LinearLayout.LayoutParams(-1,dp(100)))
        label(root,"مساحتك الخاصة للكتابة",15,Color.LTGRAY)
        section(root,"ابدأ الاستخدام")
        button(root,"تفعيل الكيبورد") { startActivity(Intent("android.settings.INPUT_METHOD_SETTINGS")) }
        button(root,"اختيار SHOHAIB KEYBOARD") { (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker() }
        section(root,"الثيمات والألوان")
        button(root,"اختيار ثيم جاهز") { themes() }
        button(root,"لون أزرار الكيبورد") { color("key","لون الأزرار") }
        button(root,"لون خلفية الكيبورد") { color("panel","لون الخلفية") }
        button(root,"لون الحروف") { color("text","لون الحروف") }
        button(root,"اختيار صورة من المعرض للخلفية") {
            val i=Intent(Intent.ACTION_OPEN_DOCUMENT).apply { type="image/*"; addCategory(Intent.CATEGORY_OPENABLE); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION) }
            startActivityForResult(i,41)
        }
        button(root,"إزالة صورة الخلفية") { p.edit().remove("background_uri").apply(); toast("تمت إزالة الصورة") }
        section(root,"حجم وشكل الأزرار")
        label(root,"ارتفاع الأزرار",14,Color.WHITE)
        seek(root,38,68,p.getInt("key_height",48)) { p.edit().putInt("key_height",it).apply() }
        label(root,"استدارة الزوايا",14,Color.WHITE)
        seek(root,0,30,p.getInt("key_radius",12)) { p.edit().putInt("key_radius",it).apply() }
        section(root,"الترحيب")
        button(root,if(p.getBoolean("welcome_enabled",true)) "إيقاف الترحيب" else "تشغيل الترحيب") {
            p.edit().putBoolean("welcome_enabled",!p.getBoolean("welcome_enabled",true)).apply(); render()
        }
        button(root,"تعديل رسالة الترحيب") {
            val input=EditText(this).apply { setText(p.getString("welcome_text","أهلاً معاذ شعيب")) }
            AlertDialog.Builder(this).setTitle("رسالة الترحيب").setView(input).setPositiveButton("حفظ") { _,_-> p.edit().putString("welcome_text",input.text.toString()).apply(); toast("تم الحفظ") }.setNegativeButton("إلغاء",null).show()
        }
        section(root,"تجربة")
        button(root,"إظهار قائمة اختيار الكيبورد") { (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker() }
        label(root,"التعديلات محفوظة على جهازك. افتح الكيبورد من جديد لرؤية التغييرات.",12,Color.LTGRAY)
        setContentView(scroll)
    }

    private fun label(root:LinearLayout,s:String,size:Int,color:Int) { root.addView(TextView(this).apply { text=s; textSize=size.toFloat(); setTextColor(color); gravity=Gravity.CENTER; setPadding(0,dp(9),0,dp(9)) }) }
    private fun section(root:LinearLayout,s:String) { root.addView(TextView(this).apply { text=s; textSize=19f; typeface=Typeface.DEFAULT_BOLD; setTextColor(p.getInt("accent",palette[0])); setPadding(0,dp(24),0,dp(9)) }) }
    private fun button(root:LinearLayout,s:String,click:()->Unit) {
        val b=Button(this).apply { text=s; isAllCaps=false; setTextColor(Color.WHITE); background=GradientDrawable().apply { setColor(Color.rgb(24,33,48)); cornerRadius=dp(14).toFloat(); setStroke(dp(1),p.getInt("accent",palette[0])) }; setOnClickListener { click() } }
        root.addView(b,LinearLayout.LayoutParams(-1,dp(52)).apply { bottomMargin=dp(8) })
    }
    private fun seek(root:LinearLayout,min:Int,max:Int,value:Int,onChange:(Int)->Unit) {
        root.addView(SeekBar(this).apply { this.max=max-min; progress=(value-min).coerceIn(0,this.max); setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s:SeekBar?,v:Int,user:Boolean) { onChange(v+min) }
            override fun onStartTrackingTouch(s:SeekBar?) {}
            override fun onStopTrackingTouch(s:SeekBar?) {}
        }) },LinearLayout.LayoutParams(-1,dp(48)))
    }
    private fun color(key:String,title:String) {
        AlertDialog.Builder(this).setTitle(title).setItems(names) { _,i-> p.edit().putInt(key,palette[i]).apply(); toast("تم حفظ اللون؛ افتح الكيبورد من جديد") }.show()
    }
    private fun themes() {
        val panels=intArrayOf(Color.rgb(10,17,29),Color.rgb(24,10,22),Color.rgb(20,13,35),Color.rgb(5,22,14),Color.rgb(25,19,10))
        val keys=intArrayOf(Color.rgb(28,40,58),Color.rgb(62,25,48),Color.rgb(48,31,72),Color.rgb(20,55,34),Color.rgb(65,48,23))
        val titles=arrayOf("Cyber Cyan","Neon Pink","Purple Night","Matrix Green","Gold Dark")
        AlertDialog.Builder(this).setTitle("اختر ثيمًا").setItems(titles) { _,i-> p.edit().putInt("accent",palette[i]).putInt("panel",panels[i]).putInt("key",keys[i]).putInt("text",Color.WHITE).remove("background_uri").apply(); render(); toast("تم تطبيق الثيم") }.show()
    }
    override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?) {
        super.onActivityResult(requestCode,resultCode,data)
        if(requestCode==41 && resultCode==RESULT_OK) data?.data?.let { uri:Uri->
            try { contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_:Exception) {}
            p.edit().putString("background_uri",uri.toString()).apply(); toast("تم حفظ صورة الخلفية")
        }
    }
    private fun toast(s:String)=Toast.makeText(this,s,Toast.LENGTH_SHORT).show()
}