package com.butcherhero.floating

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface
import android.view.ViewGroup

class MainActivity : Activity() {
    private val red = Color.rgb(235, 65, 65)
    private val dark = Color.rgb(22, 24, 31)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 36)
            setBackgroundColor(dark)
        }
        val title = TextView(this).apply {
            text = "BUTCHER HERO\\nFIGHT BUBBLE"
            textSize = 26f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        val desc = TextView(this).apply {
            text = "Calcolatore flottante per usare sopra il gioco.\\n\\nConcedi il permesso di mostrare sopra le altre app, poi avvia la bolla."
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 22, 0, 26)
        }
        val permission = Button(this).apply {
            text = "1 · CONCEDI PERMESSO OVERLAY"
            setOnClickListener {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                    startActivity(intent)
                } else {
                    startBubble()
                }
            }
        }
        val start = Button(this).apply {
            text = "2 · AVVIA BOLLA FLOTTANTE"
            setOnClickListener {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                    startActivity(intent)
                } else startBubble()
            }
        }
        val note = TextView(this).apply {
            text = "Dopo aver autorizzato il permesso, torna qui e premi AVVIA. La bolla resta sopra il gioco finché il servizio è attivo."
            textSize = 12f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 0)
        }
        root.addView(title, LinearLayout.LayoutParams(-1, -2))
        root.addView(desc, LinearLayout.LayoutParams(-1, -2))
        root.addView(permission, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 12 })
        root.addView(start, LinearLayout.LayoutParams(-1, -2))
        root.addView(note, LinearLayout.LayoutParams(-1, -2))
        setContentView(root)
    }

    private fun startBubble() {
        val intent = Intent(this, FloatingService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
        finish()
    }
}
