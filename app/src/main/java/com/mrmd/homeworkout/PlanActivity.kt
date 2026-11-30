package com.mrmd.homeworkout

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView

/** 30-day challenge overview: grid of days. */
class PlanActivity : BaseActivity() {
    private lateinit var plan: Program
    private lateinit var body: FrameLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        plan = Workouts.program(intent.getStringExtra("plan") ?: "full")
        val root = vbox()
        root.setBackgroundColor(C.BG)
        body = FrameLayout(this)
        root.addView(body, lp(MATCH, 0, 1f))
        val bannerBox = FrameLayout(this)
        root.addView(bannerBox, lp(MATCH, WRAP))
        setRoot(root)
        attachBanner(bannerBox)
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        body.removeAllViews()
        val done = prefs.planDone(plan.id)
        val scroll = ScrollView(this)
        val col = vbox()
        scroll.addView(col)

        val header = vbox()
        header.background = gradient(plan.color, darker(plan.color, 0.7f), 0f)
        header.pad(this, 20)
        val back = tv(if (Lang.ar) "→" else "←", 26f, C.WHITE, true)
        back.onClick { finish() }
        header.addView(back)
        header.addView(tv(plan.title, 24f, C.WHITE, true), lp().margins(this, 0, 10, 0, 4))
        header.addView(tv(plan.desc, 14f, withAlpha(C.WHITE, 230)))
        if (plan.usesLevel) {
            header.addView(tv(tr("Level: ", "المستوى: ") + Levels.name(prefs.level), 14f, C.WHITE, true), lp().margins(this, 0, 8, 0, 12))
        } else {
            header.addView(spacer(12))
        }
        val bar = ProgressBarView(this)
        bar.trackColor = withAlpha(C.WHITE, 70)
        bar.barColor = C.WHITE
        bar.progress = done / 30f
        header.addView(bar, lp(MATCH, dp(10)))
        header.addView(tv(tr("$done / 30 days completed", "$done / 30 يوم مكتمل"), 13f, C.WHITE), lp().margins(this, 0, 6, 0, 0))
        col.addView(header)

        val grid = vbox()
        grid.pad(this, 16)
        var row: LinearLayout? = null
        for (day in 1..30) {
            if ((day - 1) % 4 == 0) {
                row = hbox()
                grid.addView(row, lp().margins(this, 0, 0, 0, 10))
            }
            row?.addView(dayCell(day, done), lp(0, dp(78), 1f).margins(this, 5, 0, 5, 0))
        }
        // fill the last row so cells keep the same size
        val remainder = 30 % 4
        if (remainder != 0) {
            for (k in 0 until 4 - remainder) {
                row?.addView(android.view.View(this), lp(0, dp(78), 1f).margins(this, 5, 0, 5, 0))
            }
        }
        col.addView(grid)

        if (done < 30) {
            val next = done + 1
            val btn = button(
                if (plan.isRestDay(next)) tr("Day $next: Rest day", "اليوم $next: يوم راحة")
                else tr("Start Day $next", "ابدأ اليوم $next")
            ) { openDay(next) }
            col.addView(btn, lp().margins(this, 20, 6, 20, 10))
        } else {
            col.addView(button(tr("Restart challenge", "إعادة التحدي"), C.SUB) {
                confirm(tr("Restart", "إعادة"), tr("Start this challenge again from day 1?", "هل تريد بدء التحدي من اليوم الأول؟"), tr("Restart", "إعادة")) {
                    prefs.setPlanDone(plan.id, 0)
                    render()
                }
            }, lp().margins(this, 20, 6, 20, 10))
        }
        body.addView(scroll, flp(MATCH, MATCH))
    }

    private fun dayCell(day: Int, done: Int): android.view.View {
        val c = vbox()
        c.gravity = Gravity.CENTER
        val isDone = day <= done
        val isNext = day == done + 1
        val rest = plan.isRestDay(day)
        val bg = when {
            isDone -> plan.color
            isNext -> C.WHITE
            else -> C.WHITE
        }
        c.background = ripple(rounded(bg, dp(16).toFloat(), if (isNext) plan.color else C.LINE, dp(if (isNext) 3 else 1)))
        val fg = if (isDone) C.WHITE else if (isNext) plan.color else C.TEXT
        c.addView(tv(tr("Day", "يوم"), 11f, if (isDone) C.WHITE else C.SUB, false, Gravity.CENTER))
        c.addView(tv(day.toString(), 20f, fg, true, Gravity.CENTER))
        val sc = plan as? SocialChallenge
        val mark = when {
            isDone -> "✓"
            rest -> "☕"
            sc != null -> {
                val total = sc.total(day)
                if (Exercises.get(sc.exerciseId).type == ExType.TIME) fmtTime(total) else "x$total"
            }
            else -> ""
        }
        if (mark.isNotEmpty()) c.addView(tv(mark, 13f, if (isDone) C.WHITE else C.SUB, true, Gravity.CENTER))
        c.onClick {
            if (day <= done + 1) openDay(day)
            else toast(tr("Finish the previous days first.", "أكمل الأيام السابقة أولًا."))
        }
        return c
    }

    private fun toast(msg: String) {
        android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_SHORT).show()
    }

    private fun openDay(day: Int) {
        val done = prefs.planDone(plan.id)
        if (plan.isRestDay(day)) {
            if (day == done + 1) {
                dialog()
                    .setTitle(tr("Rest day ☕", "يوم راحة ☕"))
                    .setMessage(tr("Rest helps your muscles recover. Mark today as done?", "الراحة تساعد عضلاتك على التعافي. هل تريد تسجيل هذا اليوم كمكتمل؟"))
                    .setPositiveButton(tr("Done", "تم")) { _, _ ->
                        prefs.setPlanDone(plan.id, day)
                        render()
                    }
                    .setNegativeButton(tr("Cancel", "إلغاء"), null)
                    .show()
            } else {
                toast(tr("This was a rest day.", "هذا كان يوم راحة."))
            }
            return
        }
        val w = plan.workoutFor(day, prefs.level)
        val i = Intent(this, WorkoutDetailActivity::class.java)
        i.putExtra("id", w.id)
        i.putExtra("plan", plan.id)
        i.putExtra("day", day)
        startActivity(i)
    }
}
