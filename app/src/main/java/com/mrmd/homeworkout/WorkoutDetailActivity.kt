package com.mrmd.homeworkout

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ScrollView

/** Shows the list of exercises of a workout and the Start button. */
class WorkoutDetailActivity : BaseActivity() {
    private lateinit var workout: Workout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        workout = Workouts.byId(intent.getStringExtra("id") ?: "")
        val root = vbox()
        root.setBackgroundColor(C.BG)

        val scroll = ScrollView(this)
        val col = vbox()
        scroll.addView(col)
        root.addView(scroll, lp(MATCH, 0, 1f))

        // Header
        val header = vbox()
        header.background = gradient(workout.color, darker(workout.color, 0.7f), 0f)
        header.pad(this, 20)
        val back = tv(if (Lang.ar) "→" else "←", 26f, C.WHITE, true)
        back.onClick { finish() }
        header.addView(back)
        header.addView(tv(workout.title, 24f, C.WHITE, true), lp().margins(this, 0, 10, 0, 16))
        val stats = hbox()
        stats.background = rounded(withAlpha(C.WHITE, 40), dp(16).toFloat())
        stats.pad(this, 8, 12)
        stats.addView(statBlock("${workout.estimatedMinutes(prefs.restSec)}", tr("Minutes", "دقائق"), C.WHITE).also { recolor(it) }, lp(0, WRAP, 1f))
        stats.addView(statBlock("${workout.steps.size}", tr("Exercises", "تمارين"), C.WHITE).also { recolor(it) }, lp(0, WRAP, 1f))
        stats.addView(statBlock("~${workout.estimatedKcal(prefs.weightKg)}", tr("Kcal", "سعرة"), C.WHITE).also { recolor(it) }, lp(0, WRAP, 1f))
        header.addView(stats)
        col.addView(header)

        val notes = workout.equipmentNotes()
        if (notes.isNotEmpty()) {
            val n = tv("ℹ️ " + tr("Note: ", "ملاحظة: ") + notes.joinToString(" "), 13f, 0xFFB26A00.toInt())
            n.background = rounded(0xFFFFF4E0.toInt(), dp(12).toFloat())
            n.pad(this, 12, 10)
            col.addView(n, lp().margins(this, 20, 14, 20, 0))
        }

        col.addView(sectionTitle(tr("Exercises", "التمارين")))
        for ((index, step) in workout.steps.withIndex()) {
            col.addView(stepRow(index, step))
        }
        col.addView(tv(tr("Tap an exercise to see how to do it.", "اضغط على أي تمرين لمعرفة طريقة أدائه."), 13f, C.SUB, false, Gravity.CENTER), lp().margins(this, 20, 6, 20, 16))

        // Bottom: start button + banner
        val bottom = vbox()
        bottom.setBackgroundColor(C.WHITE)
        bottom.elevation = dp(6).toFloat()
        val start = button(tr("START", "ابدأ")) { startWorkout() }
        bottom.addView(start, lp().margins(this, 20, 12, 20, 12))
        val bannerBox = FrameLayout(this)
        bottom.addView(bannerBox, lp(MATCH, WRAP).margins(this, 0, 4, 0, 0))
        root.addView(bottom, lp(MATCH, WRAP))
        setRoot(root)
        attachBanner(bannerBox)
    }

    private fun recolor(block: android.widget.LinearLayout) {
        for (i in 0 until block.childCount) {
            val v = block.getChildAt(i)
            if (v is android.widget.TextView) v.setTextColor(C.WHITE)
        }
    }

    private fun stepRow(index: Int, step: Step): View {
        val row = hbox()
        row.background = ripple(rounded(C.WHITE, dp(16).toFloat()))
        row.pad(this, 10)
        val figBox = FrameLayout(this)
        figBox.background = rounded(withAlpha(workout.color, 25), dp(12).toFloat())
        val fig = StickFigureView(this)
        fig.figureColor = workout.color
        fig.setExercise(step.ex)
        fig.setPadding(dp(4), dp(4), dp(4), dp(4))
        figBox.addView(fig, flp(MATCH, MATCH))
        row.addView(figBox, lp(dp(64), dp(64)))
        val t = vbox()
        t.addView(tv(step.ex.name, 16f, C.TEXT, true))
        t.addView(tv(step.amountText, 14f, workout.color, true), lp().margins(this, 0, 4, 0, 0))
        row.addView(t, lp(0, WRAP, 1f).margins(this, 14, 0, 8, 0))
        row.addView(tv("${index + 1}", 14f, C.SUB, true))
        row.onClick { showExercise(this, step.ex, workout.color) }
        row.layoutParams = lp().margins(this, 20, 0, 20, 10)
        return row
    }

    private fun startWorkout() {
        val i = Intent(this, PlayerActivity::class.java)
        i.putExtra("id", workout.id)
        i.putExtra("plan", intent.getStringExtra("plan"))
        i.putExtra("day", intent.getIntExtra("day", 0))
        startActivity(i)
        finish()
    }

    companion object {
        /** Dialog with a big animation and the description of an exercise. */
        fun showExercise(a: BaseActivity, ex: Exercise, color: Int) {
            val col = a.vbox()
            col.pad(a, 20)
            val figBox = FrameLayout(a)
            figBox.background = rounded(withAlpha(color, 25), a.dp(18).toFloat())
            val fig = ExerciseVisual(a)
            fig.setColor(color)
            fig.setFigurePadding(a.dp(10))
            fig.setExercise(ex)
            figBox.addView(fig, flp(MATCH, MATCH))
            col.addView(figBox, lp(MATCH, a.dp(220)))
            col.addView(a.tv(ex.name, 20f, C.TEXT, true), lp().margins(a, 0, 16, 0, 8))
            col.addView(a.tv(ex.desc, 15f, C.SUB))
            val sc = ScrollView(a)
            sc.addView(col)
            a.dialog()
                .setView(sc)
                .setPositiveButton(tr("Got it", "فهمت"), null)
                .setOnDismissListener { fig.release() }
                .show()
        }
    }
}
