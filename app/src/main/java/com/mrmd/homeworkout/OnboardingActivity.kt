package com.mrmd.homeworkout

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.widget.ScrollView

/** First launch: language, goal, level, weight and height. */
class OnboardingActivity : BaseActivity() {
    private var step = 0
    private lateinit var content: FrameLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        step = savedInstanceState?.getInt("step") ?: intent.getIntExtra("step", 0)
        val root = vbox()
        root.setBackgroundColor(C.BG)
        content = FrameLayout(this)
        root.addView(content, lp(MATCH, 0, 1f))
        setRoot(root)
        render()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("step", step)
    }

    override fun handleBack(): Boolean {
        if (step > 0) {
            step--
            render()
            return true
        }
        return false
    }

    private fun page(title: String, subtitle: String): LinearLayout {
        val col = vbox()
        col.pad(this, 24)
        val dots = hbox()
        dots.gravity = Gravity.CENTER
        for (i in 0..4) {
            val d = android.view.View(this)
            d.background = rounded(if (i <= step) C.PRIMARY else C.LINE, dp(4).toFloat())
            dots.addView(d, lp(dp(if (i == step) 28 else 10), dp(8)).margins(this, 3, 0, 3, 0))
        }
        col.addView(dots, lp().margins(this, 0, 8, 0, 28))
        col.addView(tv(title, 26f, C.TEXT, true))
        col.addView(tv(subtitle, 15f, C.SUB), lp().margins(this, 0, 8, 0, 24))
        return col
    }

    private fun option(title: String, sub: String, selected: Boolean, action: () -> Unit): LinearLayout {
        val c = vbox()
        c.background = ripple(
            rounded(if (selected) C.PRIMARY_LIGHT else C.CARD, dp(16).toFloat(), if (selected) C.PRIMARY else C.LINE, dp(2))
        )
        c.pad(this, 18, 16)
        c.addView(tv(title, 17f, C.TEXT, true))
        if (sub.isNotEmpty()) c.addView(tv(sub, 13f, C.SUB), lp().margins(this, 0, 4, 0, 0))
        c.onClick(action)
        c.layoutParams = lp().margins(this, 0, 0, 0, 12)
        return c
    }

    private fun render() {
        content.removeAllViews()
        val scroll = ScrollView(this)
        scroll.isFillViewport = true
        val col: LinearLayout
        when (step) {
            0 -> {
                col = page("Home Workout\nwith MR MD", tr("Choose your language", "اختر لغتك"))
                val intro = ExerciseVisual(this)
                intro.setColor(C.PRIMARY)
                intro.setExercise(Exercises.get("jumping_jacks"))
                col.addView(intro, lp(MATCH, dp(200)).margins(this, 0, 0, 0, 20))
                col.addView(option("العربية", "", Lang.ar) { setLang("ar") })
                col.addView(option("English", "", !Lang.ar) { setLang("en") })
            }
            1 -> {
                col = page(tr("Choose your coach voice", "اختر صوت المدرّب"), tr("You can switch anytime during a workout.", "يمكنك التبديل في أي وقت أثناء التمرين."))
                col.addView(option(tr("🔢 Normal", "🔢 عادي"), tr("The coach counts your reps and guides you.", "المدرّب يعدّ تكراراتك ويرشدك."), prefs.voiceMode == 0) { prefs.voiceMode = 0; render() })
                col.addView(option(tr("📿 Sport & Dhikr", "📿 رياضة وذكر"), tr("Remember Allah with every movement: SubhanAllah, Alhamdulillah...", "اذكر الله مع كل حركة: سبحان الله، الحمد لله..."), prefs.voiceMode == 1) { prefs.voiceMode = 1; render() })
            }
            2 -> {
                col = page(tr("What is your goal?", "ما هو هدفك؟"), tr("We will suggest the right plan for you.", "سنقترح عليك الخطة المناسبة."))
                val goals = listOf(
                    Triple(tr("Lose weight", "خسارة الوزن"), tr("Burn fat and get lean", "احرق الدهون واحصل على جسم رشيق"), 0),
                    Triple(tr("Build muscle", "بناء العضلات"), tr("Get stronger at home", "كن أقوى من البيت"), 1),
                    Triple(tr("Stay fit", "الحفاظ على اللياقة"), tr("Keep healthy and active", "ابقَ بصحة ونشاط"), 2)
                )
                for (g in goals) col.addView(option(g.first, g.second, prefs.goal == g.third) { prefs.goal = g.third; render() })
            }
            3 -> {
                col = page(tr("Your fitness level", "مستوى لياقتك"), tr("You can change it anytime.", "يمكنك تغييره في أي وقت."))
                val lv = listOf(
                    tr("Rarely exercise", "نادرًا ما أتمرن"),
                    tr("Exercise sometimes", "أتمرن أحيانًا"),
                    tr("Exercise regularly", "أتمرن بانتظام")
                )
                for (i in 0..2) col.addView(option(Levels.name(i), lv[i], prefs.level == i) { prefs.level = i; render() })
            }
            else -> {
                col = page(tr("About you", "معلومات عنك"), tr("Used to estimate calories burned.", "تُستعمل لحساب السعرات المحروقة."))
                val row = hbox()
                row.gravity = Gravity.CENTER
                val wp = NumberPicker(this)
                wp.minValue = 30
                wp.maxValue = 200
                wp.value = prefs.weightKg.toInt().coerceIn(30, 200)
                wp.setOnValueChangedListener { _, _, v -> prefs.weightKg = v.toFloat() }
                val hp = NumberPicker(this)
                hp.minValue = 100
                hp.maxValue = 230
                hp.value = prefs.heightCm.coerceIn(100, 230)
                hp.setOnValueChangedListener { _, _, v -> prefs.heightCm = v }
                val c1 = vbox(); c1.gravity = Gravity.CENTER_HORIZONTAL
                c1.addView(tv(tr("Weight (kg)", "الوزن (كغ)"), 15f, C.SUB, true, Gravity.CENTER))
                c1.addView(wp)
                val c2 = vbox(); c2.gravity = Gravity.CENTER_HORIZONTAL
                c2.addView(tv(tr("Height (cm)", "الطول (سم)"), 15f, C.SUB, true, Gravity.CENTER))
                c2.addView(hp)
                row.addView(c1, lp(0, WRAP, 1f))
                row.addView(c2, lp(0, WRAP, 1f))
                col.addView(row)
            }
        }
        val spacer = android.view.View(this)
        col.addView(spacer, lp(MATCH, 0, 1f))
        val next = button(if (step == 4) tr("Start training", "ابدأ التمرين") else tr("Next", "التالي")) { next() }
        col.addView(next, lp().margins(this, 0, 20, 0, 8))
        scroll.addView(col, FrameLayout.LayoutParams(MATCH, MATCH))
        content.addView(scroll, flp(MATCH, MATCH))
    }

    private fun setLang(code: String) {
        prefs.lang = code
        val i = Intent(this, OnboardingActivity::class.java)
        i.putExtra("step", 0)
        startActivity(i)
        finish()
        overridePendingTransition(0, 0)
    }

    private fun next() {
        if (step < 4) {
            step++
            render()
            return
        }
        prefs.addWeight(prefs.weightKg)
        prefs.onboarded = true
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
