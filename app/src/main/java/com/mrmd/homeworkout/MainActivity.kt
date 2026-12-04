package com.mrmd.homeworkout

import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/** Main screen with 3 tabs: Training, Report, Settings. Holds the banner ad. */
class MainActivity : BaseActivity() {
    private lateinit var content: FrameLayout
    private lateinit var tabBar: LinearLayout
    private var tab = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!prefs.onboarded) {
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
            return
        }
        tab = savedInstanceState?.getInt("tab") ?: intent.getIntExtra("tab", 0)
        val root = vbox()
        root.setBackgroundColor(C.BG)
        content = FrameLayout(this)
        root.addView(content, lp(MATCH, 0, 1f))

        val bannerBox = FrameLayout(this)
        bannerBox.setBackgroundColor(C.CARD)
        root.addView(bannerBox, lp(MATCH, WRAP))

        root.addView(divider())
        tabBar = hbox()
        tabBar.setBackgroundColor(C.CARD)
        root.addView(tabBar, lp(MATCH, dp(64)))
        setRoot(root)

        AdsManager.gatherConsentAndInit(this)
        attachBanner(bannerBox)
        Reminder.apply(this)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("tab", tab)
    }

    override fun onResume() {
        super.onResume()
        if (::content.isInitialized) showTab(tab)
    }

    override fun handleBack(): Boolean {
        if (tab != 0) {
            showTab(0)
            return true
        }
        return false
    }

    fun showTab(index: Int) {
        tab = index
        content.removeAllViews()
        val v: View = when (index) {
            1 -> CalisthenicsTab(this).build()
            2 -> NutritionTab(this).build()
            3 -> ReportTab(this).build()
            4 -> SettingsTab(this).build()
            else -> TrainTab(this).build()
        }
        content.addView(v, flp(MATCH, MATCH))
        buildTabs()
    }

    private fun buildTabs() {
        tabBar.removeAllViews()
        val names = listOf(tr("Home", "التمارين"), tr("Calisthenics", "كاليستنيكس"), tr("Nutrition", "التغذية"), tr("Report", "التقرير"), tr("Settings", "الإعدادات"))
        for (i in names.indices) {
            val selected = i == tab
            val item = vbox()
            item.gravity = Gravity.CENTER
            val icon = TabIcon(this, when (i) { 0 -> 0; 1 -> 1; 3 -> 2; else -> 3 }).also { if (i == 2) it.nutrition = true }
            icon.color = if (selected) C.PRIMARY else C.SUB
            item.addView(icon, lp(dp(26), dp(26)))
            val label: TextView = tv(names[i], 12f, if (selected) C.PRIMARY else C.SUB, selected, Gravity.CENTER)
            item.addView(label, lp(WRAP, WRAP).margins(this, 0, 2, 0, 0))
            item.background = ripple(oval(0x00000000), 0x22FF5A1F)
            item.onClick { if (tab != i) showTab(i) }
            tabBar.addView(item, lp(0, MATCH, 1f))
        }
    }

    /** Restarts the app UI (used after changing language). */
    fun restartUi() {
        val i = Intent(this, MainActivity::class.java)
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        i.putExtra("tab", 4)
        startActivity(i)
        finish()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}

/** Simple drawn icons for the bottom tabs (no image files needed). */
class TabIcon(context: android.content.Context, private val kind: Int) : View(context) {
    var color: Int = C.SUB
    var nutrition = false
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()

    override fun onDraw(canvas: Canvas) {
        val s = width / 24f
        p.color = color
        p.strokeWidth = 2.2f * s
        if (nutrition) { // bowl with steam
            path.reset()
            path.moveTo(3 * s, 12 * s)
            path.lineTo(21 * s, 12 * s)
            path.quadTo(20 * s, 20 * s, 12 * s, 20.5f * s)
            path.quadTo(4 * s, 20 * s, 3 * s, 12 * s)
            canvas.drawPath(path, p)
            canvas.drawLine(9 * s, 4 * s, 9 * s, 8.5f * s, p)
            canvas.drawLine(12 * s, 3 * s, 12 * s, 8.5f * s, p)
            canvas.drawLine(15 * s, 4 * s, 15 * s, 8.5f * s, p)
            return
        }
        when (kind) {
            0 -> { // dumbbell
                canvas.drawLine(7 * s, 12 * s, 17 * s, 12 * s, p)
                canvas.drawLine(5 * s, 7 * s, 5 * s, 17 * s, p)
                canvas.drawLine(8 * s, 8 * s, 8 * s, 16 * s, p)
                canvas.drawLine(19 * s, 7 * s, 19 * s, 17 * s, p)
                canvas.drawLine(16 * s, 8 * s, 16 * s, 16 * s, p)
                canvas.drawLine(2 * s, 12 * s, 4 * s, 12 * s, p)
                canvas.drawLine(20 * s, 12 * s, 22 * s, 12 * s, p)
            }
            1 -> { // figure on a bar
                canvas.drawLine(3 * s, 3 * s, 21 * s, 3 * s, p)
                canvas.drawLine(8 * s, 3 * s, 10 * s, 9 * s, p)
                canvas.drawLine(16 * s, 3 * s, 14 * s, 9 * s, p)
                canvas.drawCircle(12 * s, 8 * s, 2.2f * s, p)
                canvas.drawLine(12 * s, 10.5f * s, 12 * s, 16 * s, p)
                canvas.drawLine(12 * s, 16 * s, 9 * s, 21 * s, p)
                canvas.drawLine(12 * s, 16 * s, 15 * s, 21 * s, p)
            }
            2 -> { // chart
                canvas.drawLine(3 * s, 21 * s, 21 * s, 21 * s, p)
                canvas.drawLine(6 * s, 17 * s, 6 * s, 12 * s, p)
                canvas.drawLine(12 * s, 17 * s, 12 * s, 5 * s, p)
                canvas.drawLine(18 * s, 17 * s, 18 * s, 9 * s, p)
            }
            else -> { // gear-like circle
                canvas.drawCircle(12 * s, 12 * s, 3.5f * s, p)
                path.reset()
                for (k in 0 until 8) {
                    val a = Math.toRadians(k * 45.0)
                    val x1 = 12 * s + (6.5f * s * Math.cos(a)).toFloat()
                    val y1 = 12 * s + (6.5f * s * Math.sin(a)).toFloat()
                    val x2 = 12 * s + (9.5f * s * Math.cos(a)).toFloat()
                    val y2 = 12 * s + (9.5f * s * Math.sin(a)).toFloat()
                    canvas.drawLine(x1, y1, x2, y2, p)
                }
                canvas.drawCircle(12 * s, 12 * s, 6.5f * s, p)
            }
        }
    }
}
