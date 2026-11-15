package com.mrmd.homeworkout

import java.util.Calendar

object Stats {
    /** Start of the current week (Monday 00:00). */
    fun weekStart(): Calendar {
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        val dow = c.get(Calendar.DAY_OF_WEEK) // Sunday = 1
        val diff = (dow + 5) % 7 // days since Monday
        c.add(Calendar.DAY_OF_YEAR, -diff)
        return c
    }

    /** Index 0..6 (Monday..Sunday) of today. */
    fun todayIndex(): Int {
        val dow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        return (dow + 5) % 7
    }

    /** Minutes trained on each day of the current week. */
    fun weekMinutes(history: List<HistoryItem>): List<Float> {
        val start = weekStart().timeInMillis
        val out = FloatArray(7)
        for (h in history) {
            if (h.time < start) continue
            val idx = ((h.time - start) / 86_400_000L).toInt()
            if (idx in 0..6) out[idx] += h.durationSec / 60f
        }
        return out.map { if (it > 0f && it < 1f) 1f else it }
    }

    fun dayShortNames(): List<String> =
        if (Lang.ar) listOf("ن", "ث", "ر", "خ", "ج", "س", "ح")
        else listOf("M", "T", "W", "T", "F", "S", "S")

    fun streak(history: List<HistoryItem>): Int {
        if (history.isEmpty()) return 0
        val days = HashSet<Long>()
        for (h in history) days.add(dayIndex(h.time))
        var d = dayIndex(System.currentTimeMillis())
        if (!days.contains(d)) d -= 1
        var count = 0
        while (days.contains(d)) {
            count++
            d -= 1
        }
        return count
    }

    private fun dayIndex(time: Long): Long {
        val c = Calendar.getInstance()
        c.timeInMillis = time
        val offset = c.get(Calendar.ZONE_OFFSET) + c.get(Calendar.DST_OFFSET)
        return (time + offset) / 86_400_000L
    }

    fun bmi(weightKg: Float, heightCm: Int): Float {
        val m = heightCm / 100f
        return if (m <= 0f) 0f else weightKg / (m * m)
    }

    fun bmiLabel(bmi: Float): Pair<String, Int> = when {
        bmi < 18.5f -> tr("Underweight", "نقص في الوزن") to C.BLUE
        bmi < 25f -> tr("Healthy weight", "وزن صحي") to C.GREEN
        bmi < 30f -> tr("Overweight", "وزن زائد") to 0xFFFFA000.toInt()
        else -> tr("Obese", "سمنة") to 0xFFE53935.toInt()
    }
}
