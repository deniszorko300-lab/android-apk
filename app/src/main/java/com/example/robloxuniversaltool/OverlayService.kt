package com.example.robloxuniversaltool

import android.app.*
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var current: View? = null
    private val prefs by lazy { getSharedPreferences("tool_settings", MODE_PRIVATE) }
    override fun onCreate() { super.onCreate(); wm = getSystemService(WINDOW_SERVICE) as WindowManager; startNotice(); showBubble() }
    private fun startNotice() {
        val id = "roblox_tool_overlay"
        if (Build.VERSION.SDK_INT >= 26) getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(id, "Плавающее меню", NotificationManager.IMPORTANCE_LOW))
        val n = Notification.Builder(this, if (Build.VERSION.SDK_INT >= 26) id else "").setSmallIcon(android.R.drawable.ic_menu_view).setContentTitle("Roblox Universal Tool").setContentText("Плавающая панель активна").build()
        startForeground(20, n)
    }
    private fun params(w: Int, h: Int) = WindowManager.LayoutParams(w,h,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT).apply { gravity=Gravity.TOP or Gravity.START; x=24; y=180 }
    private fun replace(v: View, p: WindowManager.LayoutParams) { current?.let { try { wm.removeView(it) } catch (_: Exception) {} }; current=v; wm.addView(v,p) }
    private fun showBubble() {
        val p=params(58,58); val b=Button(this).apply { text="R"; textSize=19f; setTextColor(Color.WHITE); setBackgroundColor(Color.rgb(190,20,45)); setOnClickListener { showPanel() } }
        drag(b,p); replace(b,p)
    }
    private fun showPanel() {
        val box=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(16,14,16,14); setBackgroundColor(Color.rgb(25,25,31)) }
        box.addView(TextView(this).apply { text="ROBLOX TOOL 2.0   ×"; textSize=17f; setTextColor(Color.rgb(255,65,85)); setPadding(4,4,4,12); setOnClickListener { showBubble() } })
        box.addView(TextView(this).apply { text="Локальные настройки панели — не игровые читы"; textSize=12f; setTextColor(Color.LTGRAY); setPadding(4,0,4,8) })
        listOf("ESP overlay", "Fly", "Speed", "High Jump", "Noclip", "Teleport", "Infinite Jump").forEach { name ->
            val key="toggle_$name"; val on=prefs.getBoolean(key,false)
            val b=Button(this).apply { text=(if(on) "●  " else "○  ")+name; setTextColor(Color.WHITE); setBackgroundColor(if(on) Color.rgb(105,28,48) else Color.rgb(55,35,42)); setOnClickListener { val next=!prefs.getBoolean(key,false); prefs.edit().putBoolean(key,next).apply(); text=(if(next) "●  " else "○  ")+name } }
            box.addView(b)
        }
        box.addView(Button(this).apply { text="Свернуть"; setOnClickListener { showBubble() } })
        box.addView(Button(this).apply { text="Закрыть панель и службу"; setOnClickListener { stopSelf() } })
        val p=params(285,WindowManager.LayoutParams.WRAP_CONTENT); drag(box,p); replace(box,p)
    }
    private fun drag(v: View,p: WindowManager.LayoutParams) {
        var sx=0; var sy=0; var tx=0f; var ty=0f
        v.setOnTouchListener { _,e -> when(e.action) { MotionEvent.ACTION_DOWN -> { sx=p.x; sy=p.y; tx=e.rawX; ty=e.rawY; false }; MotionEvent.ACTION_MOVE -> { p.x=sx+(e.rawX-tx).toInt(); p.y=sy+(e.rawY-ty).toInt(); try { wm.updateViewLayout(v,p) } catch (_:Exception) {}; true }; else -> false } }
    }
    override fun onDestroy() { current?.let { try { wm.removeView(it) } catch (_:Exception) {} }; current=null; super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
}
