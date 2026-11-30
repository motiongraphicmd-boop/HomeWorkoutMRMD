package com.mrmd.homeworkout

import android.content.Intent
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ScrollView

class CalisthenicsTab(private val a: MainActivity) {
    private val prefs = a.prefs

    fun build(): View {
        val scroll = ScrollView(a)
        val col = a.vbox()
        col.setPadding(0, 0, 0, a.dp(24))
        scroll.addView(col)

        val header = a.vbox()
        header.pad(a, 20, 18)
        header.addView(a.tv(tr("Calisthenics", "كاليستنيكس"), 26f, C.TEXT, true))
        header.addView(a.tv(tr("Master your body weight", "تحكّم في وزن جسمك"), 15f, C.PRIMARY, true))
        col.addView(header)

        col.addView(a.sectionTitle(tr("Calisthenics Workouts", "تمارين كاليستنيكس")))
        for (w in Skills.workouts) {
            col.addView(card(w.title, "${w.estimatedMinutes(prefs.restSec)} ${tr("min", "دقيقة")} · ${w.steps.size} ${tr("exercises", "تمارين")} · ${w.subtitle}", w.color, w.steps[1].ex, null) {
                val i = Intent(a, WorkoutDetailActivity::class.java)
                i.putExtra("id", w.id)
                a.startActivity(i)
            })
        }

        col.addView(a.sectionTitle(tr("Learn the Skills", "تعلّم الحركات")))
        for (s in Skills.all) {
            val done = prefs.planDone("skill_" + s.id)
            val total = s.stages.size
            val sub = if (done >= total) tr("Mastered! 🏆", "أتقنتها! 🏆")
            else tr("Stage ${done + 1} of $total", "المرحلة ${done + 1} من $total")
            col.addView(card(s.title, sub, s.color, s.stages.last().ex, done / total.toFloat()) {
                val i = Intent(a, SkillActivity::class.java)
                i.putExtra("skill", s.id)
                a.startActivity(i)
            })
        }
        return scroll
    }

    private fun card(title: String, sub: String, color: Int, ex: Exercise, progress: Float?, action: () -> Unit): View {
        val c = a.hbox()
        c.background = a.run { ripple(rounded(C.WHITE, dp(18).toFloat())) }
        c.elevation = a.dp(1).toFloat()
        c.pad(a, 14)
        val texts = a.vbox()
        texts.addView(a.tv(title, 17f, C.TEXT, true))
        texts.addView(a.tv(sub, 13f, C.SUB), a.run { lp().margins(this, 0, 4, 0, 0) })
        if (progress != null) {
            val bar = ProgressBarView(a)
            bar.barColor = color
            bar.progress = progress
            texts.addView(bar, a.run { lp(MATCH, dp(6)).margins(this, 0, 10, 16, 0) })
        }
        c.addView(texts, lp(0, WRAP, 1f))
        val figBox = FrameLayout(a)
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
}

/** The road map of one skill. */
class SkillActivity : BaseActivity() {
    private lateinit var skill: Skill
    private lateinit var body: FrameLayout

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        skill = Skills.get(intent.getStringExtra("skill") ?: "")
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
        val done = prefs.planDone("skill_" + skill.id)
        val scroll = ScrollView(this)
        val col = vbox()
        scroll.addView(col)
        val header = vbox()
        header.background = gradient(skill.color, darker(skill.color, 0.7f), 0f)
        header.pad(this, 20)
        val back = tv(if (Lang.ar) "→" else "←", 26f, C.WHITE, true)
        back.onClick { finish() }
        header.addView(back)
        header.addView(tv(skill.title, 24f, C.WHITE, true), lp().margins(this, 0, 10, 0, 4))
        header.addView(tv(skill.desc, 14f, withAlpha(C.WHITE, 230)), lp().margins(this, 0, 0, 0, 12))
        val bar = ProgressBarView(this)
        bar.trackColor = withAlpha(C.WHITE, 70)
        bar.barColor = C.WHITE
        bar.progress = done / skill.stages.size.toFloat()
        header.addView(bar, lp(MATCH, dp(10)))
        header.addView(tv(tr("$done / ${skill.stages.size} stages", "$done / ${skill.stages.size} مراحل"), 13f, C.WHITE), lp().margins(this, 0, 6, 0, 0))
        col.addView(header)
        col.addView(tv(tr("Tap a stage to see how to do it.", "اضغط على مرحلة لترى طريقة أدائها."), 13f, C.SUB, false, Gravity.CENTER), lp().margins(this, 20, 14, 20, 0))
        val map = SkillMapView(this, skill, done) { n ->
            val i = Intent(this, StageActivity::class.java)
            i.putExtra("skill", skill.id)
            i.putExtra("stage", n)
            startActivity(i)
        }
        col.addView(map, lp(MATCH, WRAP))
        body.addView(scroll, flp(MATCH, MATCH))
    }
}

/** Details of one stage: video, goal, explanation, practice and "I did it". */
class StageActivity : BaseActivity() {
    private var visual: ExerciseVisual? = null

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        val skill = Skills.get(intent.getStringExtra("skill") ?: "")
        val number = intent.getIntExtra("stage", 1).coerceIn(1, skill.stages.size)
        val stage = skill.stages[number - 1]
        val done = prefs.planDone("skill_" + skill.id)

        val root = vbox()
        root.setBackgroundColor(C.BG)
        val scroll = ScrollView(this)
        val col = vbox()
        scroll.addView(col)
        root.addView(scroll, lp(MATCH, 0, 1f))

        val top = hbox()
        top.pad(this, 16, 10)
        val back = tv(if (Lang.ar) "→" else "←", 26f, C.TEXT, true)
        back.onClick { finish() }
        top.addView(back)
        top.addView(tv(skill.title, 16f, C.SUB, true), lp(0, WRAP, 1f).margins(this, 12, 0, 0, 0))
        col.addView(top)

        val box = FrameLayout(this)
        box.background = rounded(0xFF101014.toInt(), dp(20).toFloat())
        val v = ExerciseVisual(this)
        v.setColor(C.WHITE)
        v.setFigurePadding(dp(16))
        v.setExercise(stage.ex)
        box.addView(v, flp(MATCH, MATCH))
        col.addView(box, lp(MATCH, dp(240)).margins(this, 20, 4, 20, 0))
        visual = v

        col.addView(tv(tr("Stage $number of ${skill.stages.size}", "المرحلة $number من ${skill.stages.size}"), 14f, skill.color, true), lp().margins(this, 20, 18, 20, 2))
        col.addView(tv(stage.ex.name, 24f, C.TEXT, true), lp().margins(this, 20, 0, 20, 10))

        val goal = hbox()
        goal.background = rounded(withAlpha(skill.color, 30), dp(14).toFloat())
        goal.pad(this, 14, 10)
        goal.addView(tv("🎯 " + tr("Goal: ", "الهدف: ") + stage.goalText, 15f, darker(skill.color, 0.8f), true))
        col.addView(goal, lp(WRAP, WRAP).margins(this, 20, 0, 20, 12))

        if (stage.ex.equip != Equip.NONE) {
            col.addView(tv("ℹ️ " + stage.ex.equip.note, 13f, C.SUB), lp().margins(this, 20, 0, 20, 10))
        }
        val desc = card()
        desc.addView(tv(tr("How to do it", "طريقة الأداء"), 16f, C.TEXT, true))
        desc.addView(tv(stage.ex.desc, 15f, C.SUB), lp().margins(this, 0, 6, 0, 0))
        desc.addView(tv(
            tr("When you can do the goal with good form, mark it as achieved to unlock the next stage.",
                "عندما تستطيع تحقيق الهدف بشكل صحيح، اضغط \"حققت الهدف\" لفتح المرحلة التالية."),
            13f, C.SUB), lp().margins(this, 0, 10, 0, 0))
        col.addView(desc, lp().margins(this, 20, 0, 20, 16))

        val bottom = vbox()
        bottom.setBackgroundColor(C.WHITE)
        bottom.elevation = dp(6).toFloat()
        val practice = button(tr("Start practice", "ابدأ التمرين"), skill.color) {
            val i = Intent(this, WorkoutDetailActivity::class.java)
            i.putExtra("id", Skills.stageWorkout(skill, number).id)
            startActivity(i)
        }
        bottom.addView(practice, lp().margins(this, 20, 12, 20, 0))
        when {
            number <= done -> bottom.addView(tv(tr("✓ Achieved", "✓ تم تحقيقها"), 15f, C.GREEN, true, Gravity.CENTER), lp().margins(this, 20, 12, 20, 12))
            number == done + 1 -> bottom.addView(outlineButton(tr("I achieved the goal ✓", "حققت الهدف ✓"), skill.color) {
                confirm(
                    tr("Well done!", "أحسنت!"),
                    tr("Mark this stage as achieved and unlock the next one?", "هل تريد تسجيل هذه المرحلة كمكتملة وفتح المرحلة التالية؟"),
                    tr("Yes", "نعم")
                ) {
                    prefs.setPlanDone("skill_" + skill.id, number)
                    finish()
                }
            }, lp().margins(this, 20, 10, 20, 12))
            else -> bottom.addView(tv(tr("🔒 Finish the previous stages first", "🔒 أكمل المراحل السابقة أولًا"), 14f, C.SUB, false, Gravity.CENTER), lp().margins(this, 20, 12, 20, 12))
        }
        val bannerBox = FrameLayout(this)
        bottom.addView(bannerBox, lp(MATCH, WRAP))
        root.addView(bottom, lp(MATCH, WRAP))
        setRoot(root)
        attachBanner(bannerBox)
    }

    override fun onPause() {
        visual?.paused = true
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        visual?.paused = false
    }

    override fun onDestroy() {
        visual?.release()
        super.onDestroy()
    }
}
