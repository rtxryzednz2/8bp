package com.ultron.eightballpool

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.view.MotionEvent
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val red = Color.rgb(255,45,65)
    private lateinit var root: LinearLayout
    private lateinit var table: PoolTable
    private lateinit var panelHost: LinearLayout
    private var guides = true
    private var power = 60
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18,18,18,18); setBackgroundColor(Color.rgb(12,12,16)) }
        val header = TextView(this).apply { text = "◉  ULTRON  /  8 BALL POOL"; textSize = 21f; setTextColor(red); setPadding(8,18,8,18) }
        root.addView(header)
        val tabs = LinearLayout(this)
        listOf("BALLS","AIM","MATCH","SETTINGS").forEach { label ->
            val b = Button(this).apply { text = label; setTextColor(Color.WHITE); setBackgroundColor(Color.rgb(40,20,25)); setOnClickListener { showTab(label) } }
            tabs.addView(b, LinearLayout.LayoutParams(0, -2, 1f))
        }
        root.addView(tabs)
        panelHost = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(panelHost)
        table = PoolTable()
        root.addView(table, LinearLayout.LayoutParams(-1,0,1f))
        status = TextView(this).apply { text = "PRACTICE MODE • drag the cue and target markers"; setTextColor(Color.LTGRAY); textSize = 12f; setPadding(6,10,6,10) }
        root.addView(status)
        showTab("BALLS")
        setContentView(root)
    }

    private fun showTab(tab: String) {
        panelHost.removeAllViews()
        val panel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(6,8,6,8) }
        fun action(label: String, run: () -> Unit) {
            panel.addView(Button(this).apply { text = label; setOnClickListener { run() } })
        }
        when(tab) {
            "BALLS" -> {
                action(if(guides) "GUIDE LINES: ON" else "GUIDE LINES: OFF") { guides = !guides; table.guides = guides; table.invalidate(); showTab("BALLS") }
                action("RESET BALL POSITIONS") { table.reset(); status.text = "Practice table reset." }
            }
            "AIM" -> {
                action("POWER  −") { power = (power-5).coerceAtLeast(5); status.text = "Practice power: $power%" }
                action("POWER  +") { power = (power+5).coerceAtMost(100); status.text = "Practice power: $power%" }
                action("SHOT ANALYSIS") { status.text = "Aim along the guide line; adjust the target marker manually." }
            }
            "MATCH" -> {
                action("8-BALL PRACTICE NOTES") { status.text = "Plan a clear route and avoid blocking your next shot." }
                action("9-BALL PRACTICE NOTES") { status.text = "Practice contacting the lowest-numbered ball first." }
            }
            else -> {
                action("ABOUT") { status.text = "ULTRON offline practice helper • no account access." }
                action("RESET APP TABLE") { table.reset(); guides = true; table.guides = true; status.text = "Settings reset." }
            }
        }
        panelHost.addView(panel)
    }

    inner class PoolTable : View(this) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        var guides = true
        var cueX = .25f; var cueY = .5f
        var targetX = .72f; var targetY = .5f
        private var draggingCue = true
        override fun onDraw(c: Canvas) {
            super.onDraw(c)
            c.drawColor(Color.rgb(12,12,16))
            val l=width*.06f; val t=height*.12f; val r=width*.94f; val b=height*.88f
            p.color=Color.rgb(100,45,35); c.drawRoundRect(l-14,t-14,r+14,b+14,28f,28f,p)
            p.color=Color.rgb(15,105,66); c.drawRoundRect(l,t,r,b,18f,18f,p)
            p.color=Color.WHITE; p.style=Paint.Style.STROKE; p.strokeWidth=2f
            c.drawRoundRect(l,t,r,b,18f,18f,p); p.style=Paint.Style.FILL
            val cx=l+(r-l)*cueX; val cy=t+(b-t)*cueY
            val tx=l+(r-l)*targetX; val ty=t+(b-t)*targetY
            if(guides) { p.color=Color.argb(210,255,255,255); p.strokeWidth=3f; c.drawLine(cx,cy,tx,ty,p); p.color=Color.argb(90,255,255,255); c.drawCircle(tx,ty,24f,p) }
            p.color=Color.WHITE; c.drawCircle(cx,cy,15f,p)
            p.color=red; c.drawCircle(tx,ty,15f,p)
            p.color=Color.BLACK; p.textSize=24f; c.drawText("CUE",l+4,t-26,p); c.drawText("TARGET",r-105,t-26,p)
            p.color=Color.WHITE; p.textSize=13f; c.drawText("DRAG MARKERS TO SET UP A PRACTICE SHOT",l,b+38,p)
        }
        fun reset(){ cueX=.25f; cueY=.5f; targetX=.72f; targetY=.5f; invalidate() }
        override fun onTouchEvent(e: MotionEvent): Boolean {
            val l=width*.06f; val t=height*.12f; val r=width*.94f; val b=height*.88f
            if(e.action==MotionEvent.ACTION_DOWN) { val cx=l+(r-l)*cueX; val cy=t+(b-t)*cueY; draggingCue = kotlin.math.hypot(e.x-cx,e.y-cy) < kotlin.math.hypot(e.x-(l+(r-l)*targetX),e.y-(t+(b-t)*targetY)); return true }
            if(e.action==MotionEvent.ACTION_MOVE || e.action==MotionEvent.ACTION_UP) {
                val nx=((e.x-l)/(r-l)).coerceIn(0f,1f); val ny=((e.y-t)/(b-t)).coerceIn(0f,1f)
                if(draggingCue){cueX=nx;cueY=ny}else{targetX=nx;targetY=ny}; invalidate(); return true
            }
            return true
        }
    }
}
