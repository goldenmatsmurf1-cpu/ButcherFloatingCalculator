package com.butcherhero.floating

import android.app.*
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.Build
import android.os.IBinder
import android.view.*
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.*
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

class FloatingService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: View? = null
    private var panel: View? = null
    private lateinit var bubbleParams: WindowManager.LayoutParams
    private val red = Color.rgb(232, 65, 65)
    private val bg = Color.rgb(25, 27, 35)
    private val card = Color.rgb(39, 42, 52)
    private val white = Color.WHITE
    private val grey = Color.rgb(185, 190, 202)
    private val fields = mutableMapOf<String, EditText>()
    private var resultText: TextView? = null
    private var detailText: TextView? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotification()
        showBubble()
    }

    private fun createNotification() {
        val channelId = "butcher_overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Butcher Fight Bubble", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val notification = Notification.Builder(this, channelId)
            .setContentTitle("Butcher Fight Bubble attiva")
            .setContentText("Tocca la bolla flottante per aprire il calcolatore.")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(
                41,
                notification,
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(41, notification)
        }
    }

    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE

    private fun lp(width: Int, height: Int, gravity: Int): WindowManager.LayoutParams =
        WindowManager.LayoutParams(width, height, overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT).apply { this.gravity = gravity }

    private fun showBubble() {
        if (bubble != null) return
        val b = TextView(this).apply {
            text = "BH"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(white)
            setBackgroundColor(red)
            elevation = 12f
            contentDescription = "Apri Butcher Fight Calculator"
        }
        bubbleParams = lp(dp(54), dp(54), Gravity.TOP or Gravity.START).apply {
            x = dp(12); y = dp(180)
        }
        var downX = 0f
        var downY = 0f
        var startX = 0
        var startY = 0
        var moved = false
        b.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX; downY = event.rawY
                    startX = bubbleParams.x; startY = bubbleParams.y
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downX).toInt()
                    val dy = (event.rawY - downY).toInt()
                    if (kotlin.math.abs(dx) + kotlin.math.abs(dy) > dp(5)) moved = true
                    bubbleParams.x = startX + dx
                    bubbleParams.y = startY + dy
                    try { wm.updateViewLayout(b, bubbleParams) } catch (_: Exception) {}
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) togglePanel()
                    true
                }
                else -> true
            }
        }
        bubble = b
        try { wm.addView(b, bubbleParams) } catch (_: Exception) { bubble = null; stopSelf() }
    }

    private fun togglePanel() {
        if (panel != null) {
            closePanel()
            return
        }
        showPanel()
    }

    private fun showPanel() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            setBackgroundColor(bg)
            elevation = 18f
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(this).apply {
            text = "BUTCHER FIGHT"
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
        }
        val close = TextView(this).apply {
            text = "✕"
            textSize = 20f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(dp(12), 0, dp(4), 0)
            setOnClickListener { closePanel() }
        }
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(close, LinearLayout.LayoutParams(-2, -2))
        root.addView(header)

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        addSection(content, "NEMICO")
        addField(content, "enemyHp", "HP nemico", "950000")
        addField(content, "enemyDmg", "Danno nemico per colpo", "18500")
        addSection(content, "TUO PERSONAGGIO")
        addField(content, "myHp", "I tuoi HP massimi", "194000")
        addField(content, "myDmg", "Tuo danno base", "68500")
        addField(content, "regen", "Regen ogni 5 secondi", "2630")
        addSection(content, "STATISTICHE SPECIALI")
        addField(content, "evasion", "Evasione (%)", "9.62")
        addField(content, "critChance", "Crit chance (%)", "16.6")
        addField(content, "critDamage", "Crit damage totale (%)", "221")

        resultText = TextView(this).apply {
            text = "Inserisci le statistiche e premi CALCOLA"
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            setPadding(0, dp(12), 0, dp(4))
        }
        detailText = TextView(this).apply {
            textSize = 12f
            setTextColor(grey)
        }
        content.addView(resultText)
        content.addView(detailText)

        val calculate = Button(this).apply {
            text = "CALCOLA SCONTRO"
            setTextColor(white)
            setBackgroundColor(red)
            setOnClickListener { calculate() }
        }
        root.addView(calculate, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(10) })
        val minimize = TextView(this).apply {
            text = "Riduci a bolla"
            gravity = Gravity.CENTER
            textSize = 12f
            setTextColor(grey)
            setPadding(0, dp(8), 0, 0)
            setOnClickListener { closePanel() }
        }
        root.addView(minimize)

        val params = lp(dp(330), dp(560), Gravity.TOP or Gravity.END).apply {
            x = dp(8); y = dp(70)
            flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        }
        panel = root
        try { wm.addView(root, params) } catch (_: Exception) { panel = null }
    }

    private fun addSection(parent: LinearLayout, text: String) {
        parent.addView(TextView(this).apply {
            this.text = text
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(red)
            setPadding(0, dp(12), 0, dp(3))
        })
    }

    private fun addField(parent: LinearLayout, key: String, label: String, default: String) {
        val wrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(9), dp(4), dp(9), dp(4))
            setBackgroundColor(card)
        }
        wrap.addView(TextView(this).apply {
            text = label; textSize = 11f; setTextColor(grey)
        })
        val edit = EditText(this).apply {
            setText(default)
            textSize = 15f
            setTextColor(white)
            setSingleLine(true)
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            setPadding(0, 0, 0, 0)
            backgroundTintList = android.content.res.ColorStateList.valueOf(red)
        }
        fields[key] = edit
        wrap.addView(edit, LinearLayout.LayoutParams(-1, dp(34)))
        parent.addView(wrap, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(5) })
    }

    private fun value(key: String, fallback: Double = 0.0): Double =
        fields[key]?.text?.toString()?.replace(',', '.')?.toDoubleOrNull() ?: fallback

    private fun calculate() {
        val enemyHp = max(0.0, value("enemyHp"))
        val enemyDmg = max(0.0, value("enemyDmg"))
        val maxHp = max(0.0, value("myHp"))
        val myDmg = max(0.0, value("myDmg"))
        val regen = max(0.0, value("regen"))
        val evasion = (value("evasion") / 100.0).coerceIn(0.0, 1.0)
        val critChance = (value("critChance") / 100.0).coerceIn(0.0, 1.0)
        val critMult = (value("critDamage", 221.0) / 100.0).coerceAtLeast(1.0)

        if (enemyHp <= 0 || myDmg <= 0 || maxHp <= 0) {
            resultText?.text = "DATI NON VALIDI"
            detailText?.text = "HP nemico, tuoi HP e danno devono essere maggiori di zero."
            return
        }

        val hits = kotlin.math.ceil(enemyHp / myDmg).toInt()
        var hp = maxHp
        var alive = true
        for (i in 1 until hits) {
            hp = min(maxHp, hp + regen)
            hp -= enemyDmg
            if (hp <= 0) { alive = false; break }
        }
        val guaranteed = alive && hits > 0
        val guaranteedHp = if (guaranteed) hp else hp

        // Monte Carlo estimate: independent crits and enemy dodges, with 20,000 simulated fights.
        val trials = 20000
        var wins = 0
        val rng = Random(81273)
        repeat(trials) {
            var enemy = enemyHp
            var player = maxHp
            var steps = 0
            var won = false
            while (player > 0 && enemy > 0 && steps < 500) {
                val crit = rng.nextDouble() < critChance
                enemy -= myDmg * if (crit) critMult else 1.0
                if (enemy <= 0) { won = true; break }
                player = min(maxHp, player + regen)
                if (rng.nextDouble() >= evasion) player -= enemyDmg
                steps++
            }
            if (won && player > 0) wins++
        }
        val probability = wins.toDouble() / trials * 100.0
        resultText?.text = if (guaranteed) "✓ KILL GARANTITA" else "✕ NON GARANTITA"
        resultText?.setTextColor(if (guaranteed) Color.rgb(90, 220, 150) else red)
        val time = max(0, hits - 1) * 5
        detailText?.text = "Attacchi necessari senza crit: $hits\\nTempo stimato: $time sec\\nHP tuoi nel caso peggiore: ${if (guaranteed) guaranteedHp.toLong() else 0} (regen inclusa)\\n\\nProbabilità stimata con crit + evasione: ${"%.1f".format(java.util.Locale.ITALIAN, probability)}%\\nSimulazione: $trials scontri. Crit 221% = 2,21x.\\n\\nAssunzione: il nemico contrattacca dopo ogni tuo colpo non letale; la regen scatta ogni 5 secondi e non supera gli HP massimi."
    }

    private fun closePanel() {
        panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        panel = null
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        closePanel()
        bubble?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        bubble = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
