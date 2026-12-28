package com.dualspacelite
import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    data class AppItem(val label:String,val packageName:String,val icon:android.graphics.drawable.Drawable)
    private lateinit var list:LinearLayout
    private lateinit var search:EditText
    private val apps=mutableListOf<AppItem>()
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(20,28,20,12); setBackgroundColor(0xFFF5F6FA.toInt()) }
        root.addView(TextView(this).apply { text="Dual Space Lite"; textSize=25f; setTextColor(0xFF172554.toInt()); typeface=Typeface.DEFAULT_BOLD })
        root.addView(TextView(this).apply { text="Your installed apps, in one place"; textSize=14f; setTextColor(0xFF64748B.toInt()); setPadding(0,4,0,16) })
        search=EditText(this).apply { hint="Search apps"; singleLine=true }
        root.addView(search,LinearLayout.LayoutParams(-1,-2))
        val scroll=ScrollView(this); list=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(0,12,0,0) }; scroll.addView(list)
        root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        root.addView(TextView(this).apply { text="Apps open normally. Separate cloned app data and accounts are not provided."; textSize=12f; setTextColor(0xFF64748B.toInt()); setPadding(0,10,0,4) })
        setContentView(root); loadApps()
        search.addTextChangedListener(object:android.text.TextWatcher {
            override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int) {}
            override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int) { render(s?.toString().orEmpty()) }
            override fun afterTextChanged(s:android.text.Editable?) {}
        })
    }
    private fun loadApps() {
        val intent=Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        packageManager.queryIntentActivities(intent,PackageManager.MATCH_ALL).mapNotNull { info ->
            val pkg=info.activityInfo.packageName
            if(pkg==packageName) null else AppItem(info.loadLabel(packageManager).toString(),pkg,info.loadIcon(packageManager))
        }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }.forEach { apps.add(it) }
        render("")
    }
    private fun render(filter:String) {
        list.removeAllViews()
        apps.filter { it.label.contains(filter,true) }.forEach { app ->
            val row=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL; setPadding(14,12,14,12); setBackgroundColor(0xFFFFFFFF.toInt()) }
            row.addView(ImageView(this).apply { setImageDrawable(app.icon) },LinearLayout.LayoutParams(48,48))
            row.addView(TextView(this).apply { text=app.label; textSize=16f; setTextColor(0xFF1E293B.toInt()); setPadding(14,0,8,0) },LinearLayout.LayoutParams(0,-2,1f))
            row.addView(Button(this).apply { text="Open"; setOnClickListener {
                packageManager.getLaunchIntentForPackage(app.packageName)?.let { startActivity(it) } ?: Toast.makeText(this@MainActivity,"App cannot be opened",Toast.LENGTH_SHORT).show()
            } })
            val lp=LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=8; list.addView(row,lp)
        }
        if(list.childCount==0) list.addView(TextView(this).apply { text="No apps found"; setPadding(8,20,8,20); textSize=15f })
    }
}
