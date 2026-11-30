package com.mrmd.homeworkout

import android.content.Intent
import android.view.Gravity
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.ScrollView

class TrainTab(private val a: MainActivity) {
    private val prefs = a.prefs
    private lateinit var scroll: ScrollView

    companion object {
        private var restoreY = -1
    }

    fun build(): View {
        scroll = ScrollView(a)
        if (restoreY >= 0) {
            val y = restoreY
            restoreY = -1
            scroll.post { scroll.scrollTo(0, y) }
        }
        val col = a.vbox()
        col.setPadding(0, 0, 0, a.dp(24))
        scroll.addView(col)

        // Header
        val header = a.vbox()
        header.pad(a, 20, 18)
        header.addView(a.tv("Home Workout", 26f, C.TEXT, true))
        header.addView(a.tv("with MR MD", 15f, C.PRIMARY, true))
        col.addView(header)

        col.addView(weekCard())

        // Challenges
        col.addView(a.sectionTitle(tr("30-Day Challenges", "تحديات 30 يومًا")))
        val hs = HorizontalScrollView(a)
        hs.isHorizontalScrollBarEnabled = false
        val row = a.hbox()
        row.setPaddingRelative(a.dp(20), 0, a.dp(8), a.dp(6))
        for (p in Workouts.plans) row.addView(planCard(p))
        hs.addView(row)
        col.addView(hs)

        // Social media challenges
        col.addView(a.sectionTitle(tr("Viral Challenges 🔥", "تحديات السوشيال ميديا 🔥")))
        val hs2 = HorizontalScrollView(a)
        hs2.isHorizontalScrollBarEnabled = false
        val row2 = a.hbox()
        row2.setPaddingRelative(a.dp(20), 0, a.dp(8), a.dp(6))
        for (p in Workouts.social) row2.addView(planCard(p))
        hs2.addView(row2)
        col.addView(hs2)

        // Quick workouts
        col.addView(a.sectionTitle(tr("Quick Workouts", "تمارين سريعة")))
        for (w in Workouts.quickWorkouts) {
            col.addView(workoutCard(w.title, "${w.estimatedMinutes(prefs.restSec)} ${tr("min", "دقيقة")} · ${w.steps.size} ${tr("exercises", "تمارين")} · ${w.subtitle}", w.color, w.steps[0].ex) {
                openWorkout(w.id)
            })
        }

        // Body focus
        col.addView(a.sectionTitle(tr("Body Focus", "تمارين حسب الجزء")))
        col.addView(levelSelector())
        val level = prefs.level
        for (cat in Category.values()) {
            val w = Workouts.categoryWorkout(cat, if (cat == Category.STRETCH) 0 else level)
            val sub = "${w.estimatedMinutes(prefs.restSec)} ${tr("min", "دقيقة")} · ${w.steps.size} ${tr("exercises", "تمارين")} · " +
                (if (cat == Category.STRETCH) tr("All levels", "لكل المستويات") else Levels.name(level))
            col.addView(workoutCard(cat.title, sub, cat.color, Exercises.get(cat.icon)) { openWorkout(w.id) })
        }
        return scroll
    }

    private fun openWorkout(id: String) {
        val i = Intent(a, WorkoutDetailActivity::class.java)
        i.putExtra("id", id)
        a.startActivity(i)
    }

    private fun weekCard(): View {
        val history = prefs.history()
        val week = Stats.weekMinutes(history)
        val doneDays = week.count { it > 0f }
        val card = a.card()
        card.layoutParams = a.run { lp().margins(this, 20, 4, 20, 0) }
        val top = a.hbox()
        val t = a.vbox()
        t.addView(a.tv(tr("This week", "هذا الأسبوع"), 16f, C.TEXT, true))
        t.addView(a.tv("$doneDays/7 " + tr("days active", "أيام نشاط"), 13f, C.SUB))
        top.addView(t, lp(0, WRAP, 1f))
        val streak = Stats.streak(history)
        val sb = a.vbox()
        sb.gravity = Gravity.CENTER
        sb.background = rounded(C.PRIMARY_LIGHT, a.dp(14).toFloat())
        sb.pad(a, 12, 6)
        sb.addView(a.tv("🔥 $streak", 16f, C.PRIMARY, true, Gravity.CENTER))
        sb.addView(a.tv(tr("day streak", "أيام متتالية"), 11f, C.PRIMARY, false, Gravity.CENTER))
        top.addView(sb)
        card.addView(top)

        val days = a.hbox()
        days.layoutParams = a.run { lp().margins(this, 0, 14, 0, 0) }
        val names = Stats.dayShortNames()
        val today = Stats.todayIndex()
        for (i in 0..6) {
            val c = a.vbox()
            c.gravity = Gravity.CENTER
            c.addView(a.tv(names[i], 12f, if (i == today) C.PRIMARY else C.SUB, i == today, Gravity.CENTER))
            val done = week[i] > 0f
            val dot = a.tv(if (done) "✓" else "", 14f, C.WHITE, true, Gravity.CENTER)
            dot.background = if (done) oval(C.PRIMARY) else rounded(C.WHITE, a.dp(16).toFloat(), if (i == today) C.PRIMARY else C.LINE, a.dp(2))
            c.addView(dot, a.run { lp(dp(30), dp(30)).margins(this, 0, 6, 0, 0) })
            days.addView(c, lp(0, WRAP, 1f))
        }
        card.addView(days)
        return card
    }

    private fun planCard(p: Program): View {
        val done = prefs.planDone(p.id)
        val c = a.vbox()
        c.background = a.run { ripple(gradient(p.color, darker(p.color, 0.75f), dp(20).toFloat()), 0x33FFFFFF) }
        c.pad(a, 18)
        c.addView(a.tv(p.title, 18f, C.WHITE, true))
        c.addView(a.tv(p.desc, 13f, withAlpha(C.WHITE, 220)), a.run { lp().margins(this, 0, 4, 0, 10) })
        val fig = StickFigureView(a)
        fig.figureColor = C.WHITE
        fig.showFloor = false
        fig.setExercise(p.iconEx)
        c.addView(fig, lp(MATCH, a.dp(90)))
        val day = (done + 1).coerceAtMost(30)
        c.addView(a.tv(if (done >= 30) tr("Completed! 🎉", "مكتمل! 🎉") else tr("Day $day of 30", "اليوم $day من 30"), 14f, C.WHITE, true), a.run { lp().margins(this, 0, 8, 0, 6) })
        val bar = ProgressBarView(a)
        bar.trackColor = withAlpha(C.WHITE, 70)
        bar.barColor = C.WHITE
        bar.progress = done / 30f
        c.addView(bar, lp(MATCH, a.dp(8)))
        c.onClick {
            val i = Intent(a, PlanActivity::class.java)
            i.putExtra("plan", p.id)
            a.startActivity(i)
        }
        c.layoutParams = a.run { lp(dp(250), WRAP).margins(this, 0, 0, 12, 0) }
        return c
    }

    private fun workoutCard(title: String, sub: String, color: Int, ex: Exercise, action: () -> Unit): View {
        val c = a.hbox()
        c.background = a.run { ripple(rounded(C.WHITE, dp(18).toFloat())) }
        c.elevation = a.dp(1).toFloat()
        c.pad(a, 14)
        val bar = View(a)
        bar.background = rounded(color, a.dp(3).toFloat())
        c.addView(bar, a.run { lp(dp(6), dp(56)).margins(this, 0, 0, 12, 0) })
        val texts = a.vbox()
        texts.addView(a.tv(title, 17f, C.TEXT, true))
        texts.addView(a.tv(sub, 13f, C.SUB), a.run { lp().margins(this, 0, 4, 0, 0) })
        c.addView(texts, lp(0, WRAP, 1f))
        val figBox = android.widget.FrameLayout(a)
        figBox.background = rounded(withAlpha(color, 30), a.dp(16).toFloat())
        val fig = StickFigureView(a)
        fig.figureColor = color
        fig.setExercise(ex)
        fig.setPadding(a.dp(6), a.dp(6), a.dp(6), a.dp(6))
        figBox.addView(fig, flp(MATCH, MATCH))
        c.addView(figBox, lp(a.dp(72), a.dp(72)))
        c.onClick(action)
        c.layoutParams = a.run { lp().margins(this, 20, 0, 20, 12) }
        return c
    }

    private fun levelSelector(): View {
        val row = a.hbox()
        row.layoutParams = a.run { lp().margins(this, 20, 0, 20, 14) }
        row.background = rounded(C.WHITE, a.dp(22).toFloat())
        row.pad(a, 4)
        for (i in 0..2) {
            val sel = prefs.level == i
            val chip = a.tv(Levels.name(i), 14f, if (sel) C.WHITE else C.SUB, sel, Gravity.CENTER)
            chip.background = if (sel) rounded(C.PRIMARY, a.dp(18).toFloat()) else null
            chip.pad(a, 6, 9)
            chip.onClick {
                prefs.level = i
                restoreY = scroll.scrollY
                a.showTab(0)
            }
            row.addView(chip, lp(0, WRAP, 1f))
        }
        return row
    }
}
