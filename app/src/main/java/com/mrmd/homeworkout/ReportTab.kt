package com.mrmd.homeworkout

import android.view.Gravity
import android.view.View
import android.widget.NumberPicker
import android.widget.ScrollView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class ReportTab(private val a: MainActivity) {
    private val prefs = a.prefs

    fun build(): View {
        val scroll = ScrollView(a)
        val col = a.vbox()
        col.setPadding(0, 0, 0, a.dp(24))
        scroll.addView(col)
        val history = prefs.history()

        val title = a.tv(tr("Report", "التقرير"), 26f, C.TEXT, true)
        title.pad(a, 20, 18)
        col.addView(title)

        // Totals
        val totals = a.card()
        val row = a.hbox()
        val totalMin = history.sumOf { it.durationSec } / 60
        val totalKcal = history.sumOf { it.kcal }.roundToInt()
        row.addView(a.statBlock("${history.size}", tr("Workouts", "تمارين"), C.PRIMARY), lp(0, WRAP, 1f))
        row.addView(a.statBlock("$totalKcal", tr("Kcal", "سعرة"), C.PRIMARY), lp(0, WRAP, 1f))
        row.addView(a.statBlock("$totalMin", tr("Minutes", "دقيقة"), C.PRIMARY), lp(0, WRAP, 1f))
        totals.addView(row)
        col.addView(totals, a.run { lp().margins(this, 20, 0, 20, 0) })

        // Week chart
        col.addView(a.sectionTitle(tr("This week (minutes)", "هذا الأسبوع (دقائق)")))
        val chartCard = a.card()
        val chart = BarChartView(a)
        chart.setData(Stats.weekMinutes(history), Stats.dayShortNames(), Stats.todayIndex())
        chartCard.addView(chart, lp(MATCH, a.dp(170)))
        col.addView(chartCard, a.run { lp().margins(this, 20, 0, 20, 0) })

        // Weight + BMI
        col.addView(a.sectionTitle(tr("Weight", "الوزن")))
        val wCard = a.card()
        val wTop = a.hbox()
        val wt = a.vbox()
        wt.addView(a.tv(tr("Current", "الحالي"), 13f, C.SUB))
        wt.addView(a.tv(String.format(Locale.US, "%.1f ", prefs.weightKg) + tr("kg", "كغ"), 24f, C.TEXT, true))
        wTop.addView(wt, lp(0, WRAP, 1f))
        wTop.addView(a.outlineButton(tr("Update", "تحديث")) { askWeight() })
        wCard.addView(wTop)
        val weights = prefs.weights().takeLast(14)
        if (weights.size >= 2) {
            val lc = LineChartView(a)
            lc.setData(weights.map { it.kg })
            wCard.addView(lc, a.run { lp(MATCH, dp(150)).margins(this, 0, 12, 0, 0) })
        }
        wCard.addView(a.divider(), a.run { lp(MATCH, dp(1)).margins(this, 0, 14, 0, 14) })
        val bmi = Stats.bmi(prefs.weightKg, prefs.heightCm)
        val (label, color) = Stats.bmiLabel(bmi)
        val bRow = a.hbox()
        val bt = a.vbox()
        bt.addView(a.tv("BMI", 13f, C.SUB))
        bt.addView(a.tv(String.format(Locale.US, "%.1f", bmi), 24f, color, true))
        bRow.addView(bt, lp(0, WRAP, 1f))
        val chip = a.tv(label, 13f, color, true, Gravity.CENTER)
        chip.background = rounded(withAlpha(color, 30), a.dp(14).toFloat())
        chip.pad(a, 12, 6)
        bRow.addView(chip)
        wCard.addView(bRow)
        wCard.addView(a.tv(tr("Height: ", "الطول: ") + "${prefs.heightCm} " + tr("cm", "سم"), 13f, C.SUB), a.run { lp().margins(this, 0, 6, 0, 0) })
        col.addView(wCard, a.run { lp().margins(this, 20, 0, 20, 0) })

        // Water
        col.addView(a.sectionTitle(tr("Water today", "الماء اليوم")))
        col.addView(waterCard())

        // History
        col.addView(a.sectionTitle(tr("History", "السجل")))
        if (history.isEmpty()) {
            col.addView(
                a.tv(tr("No workouts yet. Start your first one today! 💪", "لا توجد تمارين بعد. ابدأ أول تمرين لك اليوم! 💪"), 15f, C.SUB, false, Gravity.CENTER),
                a.run { lp().margins(this, 20, 8, 20, 8) }
            )
        } else {
            val fmt = SimpleDateFormat("dd/MM/yyyy  HH:mm", Locale.US)
            for (h in history.take(20)) {
                val r = a.hbox()
                r.background = rounded(C.WHITE, a.dp(14).toFloat())
                r.pad(a, 14, 12)
                val t = a.vbox()
                t.addView(a.tv(h.title, 15f, C.TEXT, true))
                t.addView(a.tv(fmt.format(Date(h.time)), 12f, C.SUB))
                r.addView(t, lp(0, WRAP, 1f))
                val right = a.vbox()
                right.gravity = Gravity.END
                right.addView(a.tv(fmtTime(h.durationSec), 14f, C.TEXT, true))
                right.addView(a.tv("${h.kcal.roundToInt()} " + tr("kcal", "سعرة"), 12f, C.PRIMARY))
                r.addView(right)
                col.addView(r, a.run { lp().margins(this, 20, 0, 20, 8) })
            }
        }
        return scroll
    }

    private fun waterCard(): View {
        val c = a.card()
        val row = a.hbox()
        val goal = prefs.waterGoal
        val t = a.vbox()
        val count = a.tv("", 22f, C.BLUE, true)
        t.addView(count)
        t.addView(a.tv(tr("glasses (250 ml)", "أكواب (250 مل)"), 13f, C.SUB))
        row.addView(t, lp(0, WRAP, 1f))
        val bar = ProgressBarView(a)
        bar.barColor = C.BLUE
        fun refresh() {
            val cur = prefs.waterToday
            count.text = "💧 $cur / $goal"
            bar.progress = cur / goal.toFloat().coerceAtLeast(1f)
        }
        val minus = a.tv("−", 24f, C.BLUE, true, Gravity.CENTER)
        minus.background = ripple(rounded(withAlpha(C.BLUE, 30), a.dp(22).toFloat()))
        minus.onClick { prefs.waterToday = prefs.waterToday - 1; refresh() }
        val plus = a.tv("+", 24f, C.WHITE, true, Gravity.CENTER)
        plus.background = ripple(rounded(C.BLUE, a.dp(22).toFloat()), 0x44FFFFFF)
        plus.onClick { prefs.waterToday = prefs.waterToday + 1; refresh() }
        row.addView(minus, lp(a.dp(44), a.dp(44)))
        row.addView(plus, a.run { lp(dp(44), dp(44)).margins(this, 10, 0, 0, 0) })
        c.addView(row)
        c.addView(bar, a.run { lp(MATCH, dp(8)).margins(this, 0, 12, 0, 0) })
        refresh()
        c.layoutParams = a.run { lp().margins(this, 20, 0, 20, 0) }
        return c
    }

    private fun askWeight() {
        val np = NumberPicker(a)
        np.minValue = 30
        np.maxValue = 200
        np.value = prefs.weightKg.roundToInt().coerceIn(30, 200)
        a.dialog()
            .setTitle(tr("Weight (kg)", "الوزن (كغ)"))
            .setView(np)
            .setPositiveButton(tr("Save", "حفظ")) { _, _ ->
                prefs.addWeight(np.value.toFloat())
                a.showTab(1)
            }
            .setNegativeButton(tr("Cancel", "إلغاء"), null)
            .show()
    }
}
