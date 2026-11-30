package com.mrmd.homeworkout

import android.os.Bundle
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.NumberPicker
import android.widget.ScrollView
import kotlin.math.roundToInt

/** Shown after finishing a workout. */
class ResultActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val color = intent.getIntExtra("color", C.PRIMARY)
        val title = tr(intent.getStringExtra("title_en") ?: "", intent.getStringExtra("title_ar") ?: "")
        val duration = intent.getIntExtra("duration", 0)
        val kcal = intent.getDoubleExtra("kcal", 0.0)
        val count = intent.getIntExtra("count", 0)

        val root = vbox()
        root.setBackgroundColor(C.BG)
        val scroll = ScrollView(this)
        val col = vbox()
        scroll.addView(col)
        root.addView(scroll, lp(MATCH, 0, 1f))

        val header = vbox()
        header.gravity = Gravity.CENTER_HORIZONTAL
        header.background = gradient(color, darker(color, 0.7f), 0f)
        header.pad(this, 24)
        header.addView(tv("🏆", 54f, C.WHITE, false, Gravity.CENTER))
        header.addView(tv(tr("Workout Complete!", "أحسنت! أكملت التمرين"), 26f, C.WHITE, true, Gravity.CENTER), lp().margins(this, 0, 6, 0, 4))
        header.addView(tv(title, 15f, withAlpha(C.WHITE, 230), false, Gravity.CENTER))
        col.addView(header)

        val card = card()
        val row = hbox()
        row.addView(statBlock("$count", tr("Exercises", "تمارين"), color), lp(0, WRAP, 1f))
        row.addView(statBlock(fmtTime(duration), tr("Duration", "المدة"), color), lp(0, WRAP, 1f))
        row.addView(statBlock("${kcal.roundToInt()}", tr("Kcal", "سعرة"), color), lp(0, WRAP, 1f))
        card.addView(row)
        col.addView(card, lp().margins(this, 20, 20, 20, 0))

        val dhikr = intent.getIntExtra("dhikr", 0)
        if (dhikr > 0) {
            val dc = card()
            dc.gravity = Gravity.CENTER_HORIZONTAL
            dc.addView(tv("📿", 30f, C.TEXT, false, Gravity.CENTER))
            dc.addView(tv(tr("You remembered Allah $dhikr times", "ذكرت الله $dhikr مرة"), 18f, C.GREEN, true, Gravity.CENTER))
            dc.addView(tv(tr("during this workout", "خلال هذا التمرين"), 13f, C.SUB, false, Gravity.CENTER))
            col.addView(dc, lp().margins(this, 20, 14, 20, 0))
        }

        val wcard = card()
        wcard.addView(tv(tr("Update your weight", "حدّث وزنك"), 16f, C.TEXT, true))
        wcard.addView(tv(tr("Track your progress in the Report tab.", "تابع تقدّمك في صفحة التقرير."), 13f, C.SUB), lp().margins(this, 0, 4, 0, 10))
        wcard.addView(outlineButton(tr("Current: ", "الحالي: ") + "${prefs.weightKg.roundToInt()} " + tr("kg", "كغ"), color) { askWeight() })
        col.addView(wcard, lp().margins(this, 20, 14, 20, 0))

        val bottom = vbox()
        bottom.setBackgroundColor(C.WHITE)
        bottom.addView(button(tr("Done", "تم"), color) { finish() }, lp().margins(this, 20, 12, 20, 12))
        val bannerBox = FrameLayout(this)
        bottom.addView(bannerBox, lp(MATCH, WRAP).margins(this, 0, 4, 0, 0))
        root.addView(bottom, lp(MATCH, WRAP))
        setRoot(root)
        attachBanner(bannerBox)
    }

    private fun askWeight() {
        val np = NumberPicker(this)
        np.minValue = 30
        np.maxValue = 200
        np.value = prefs.weightKg.roundToInt().coerceIn(30, 200)
        dialog()
            .setTitle(tr("Weight (kg)", "الوزن (كغ)"))
            .setView(np)
            .setPositiveButton(tr("Save", "حفظ")) { _, _ ->
                prefs.addWeight(np.value.toFloat())
                recreate()
            }
            .setNegativeButton(tr("Cancel", "إلغاء"), null)
            .show()
    }
}
