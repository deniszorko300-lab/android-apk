package com.example.robloxuniversaltool

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL; setPadding(28, 40, 28, 28); setBackgroundColor(Color.rgb(17,17,22)) }
        root.addView(TextView(this).apply { text = "ROBLOX UNIVERSAL TOOL 2.0"; textSize = 22f; setTextColor(Color.rgb(255,65,85)) })
        root.addView(TextView(this).apply { text = "Плавающая панель Android с сохраняемыми настройками. Она не внедряется в Roblox и не изменяет игровые данные в чужих режимах."; textSize = 15f; setTextColor(Color.LTGRAY); setPadding(0,22,0,22) })
        root.addView(Button(this).apply { text = "Включить плавающее меню"; setOnClickListener { launchOverlay() } })
        root.addView(Button(this).apply { text = "Остановить меню"; setOnClickListener { stopService(Intent(this@MainActivity, OverlayService::class.java)) } })
        setContentView(root)
    }
    private fun launchOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }
        startForegroundService(Intent(this, OverlayService::class.java))
        finish()
    }
}
