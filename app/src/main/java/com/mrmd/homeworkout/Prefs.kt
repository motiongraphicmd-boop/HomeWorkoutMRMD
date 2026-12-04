package com.mrmd.homeworkout

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

class HistoryItem(
    val time: Long,
    val workoutId: String,
    val titleEn: String,
    val titleAr: String,
    val durationSec: Int,
    val kcal: Double,
    val exercises: Int
) {
    val title: String get() = tr(titleEn, titleAr)
}

class WeightEntry(val time: Long, val kg: Float)

/** Simple local storage based on SharedPreferences. */
class Prefs(context: Context) {
    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences("mrmd_prefs", Context.MODE_PRIVATE)

    var onboarded: Boolean
        get() = sp.getBoolean("onboarded", false)
        set(v) = sp.edit().putBoolean("onboarded", v).apply()

    /** "system", "en" or "ar" */
    var lang: String
        get() = sp.getString("lang", "system") ?: "system"
        set(v) = sp.edit().putString("lang", v).apply()

    /** 0 = lose weight, 1 = build muscle, 2 = stay fit */
    var goal: Int
        get() = sp.getInt("goal", 0)
        set(v) = sp.edit().putInt("goal", v).apply()

    /** 0 = beginner, 1 = intermediate, 2 = advanced */
    var level: Int
        get() = sp.getInt("level", 0)
        set(v) = sp.edit().putInt("level", v).apply()

    var weightKg: Float
        get() = sp.getFloat("weight", 70f)
        set(v) = sp.edit().putFloat("weight", v).apply()

    var heightCm: Int
        get() = sp.getInt("height", 170)
        set(v) = sp.edit().putInt("height", v).apply()

    var voice: Boolean
        get() = sp.getBoolean("voice", true)
        set(v) = sp.edit().putBoolean("voice", v).apply()

    var sound: Boolean
        get() = sp.getBoolean("sound", true)
        set(v) = sp.edit().putBoolean("sound", v).apply()

    /** 0 = normal (counting), 1 = "Sport & Dhikr" */
    var voiceMode: Int
        get() = sp.getInt("voice_mode", 0)
        set(v) = sp.edit().putInt("voice_mode", v).apply()

    /** -1 = rotate all adhkar, otherwise index in Voice.DHIKR */
    var dhikrChoice: Int
        get() = sp.getInt("dhikr_choice", -1)
        set(v) = sp.edit().putInt("dhikr_choice", v).apply()

    var restSec: Int
        get() = sp.getInt("rest", 20)
        set(v) = sp.edit().putInt("rest", v).apply()

    var readySec: Int
        get() = sp.getInt("ready", 10)
        set(v) = sp.edit().putInt("ready", v).apply()

    var reminderOn: Boolean
        get() = sp.getBoolean("reminder_on", false)
        set(v) = sp.edit().putBoolean("reminder_on", v).apply()

    var reminderHour: Int
        get() = sp.getInt("reminder_h", 18)
        set(v) = sp.edit().putInt("reminder_h", v).apply()

    var reminderMinute: Int
        get() = sp.getInt("reminder_m", 0)
        set(v) = sp.edit().putInt("reminder_m", v).apply()

    var waterGoal: Int
        get() = sp.getInt("water_goal", 8)
        set(v) = sp.edit().putInt("water_goal", v).apply()

    // ---------------- Nutrition profile ----------------
    /** -1 = not set, 0 = male, 1 = female */
    var sex: Int
        get() = sp.getInt("sex", -1)
        set(v) = sp.edit().putInt("sex", v).apply()

    var age: Int
        get() = sp.getInt("age", 25)
        set(v) = sp.edit().putInt("age", v).apply()

    /** 0 little, 1 light, 2 moderate, 3 very active */
    var activity: Int
        get() = sp.getInt("activity", 1)
        set(v) = sp.edit().putInt("activity", v).apply()

    var ramadan: Boolean
        get() = sp.getBoolean("ramadan", false)
        set(v) = sp.edit().putBoolean("ramadan", v).apply()

    var haveSet: Set<String>
        get() = sp.getStringSet("have", emptySet())?.toSet() ?: emptySet()
        set(v) = sp.edit().putStringSet("have", v).apply()

    var favorites: Set<String>
        get() = sp.getStringSet("fav_meals", emptySet())?.toSet() ?: emptySet()
        set(v) = sp.edit().putStringSet("fav_meals", v).apply()

    class FoodEntry(val meal: String, val cardId: String, val kcal: Int, val protein: Int, val carbs: Int, val fat: Int)

    fun foodLog(): List<FoodEntry> {
        val raw = sp.getString("food_" + dayKey(), null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                FoodEntry(o.optString("m"), o.optString("c"), o.optInt("k"), o.optInt("p"), o.optInt("cb"), o.optInt("f"))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun saveFoodLog(list: List<FoodEntry>) {
        val arr = JSONArray()
        for (e in list) {
            val o = JSONObject()
            o.put("m", e.meal); o.put("c", e.cardId); o.put("k", e.kcal); o.put("p", e.protein); o.put("cb", e.carbs); o.put("f", e.fat)
            arr.put(o)
        }
        sp.edit().putString("food_" + dayKey(), arr.toString()).apply()
    }

    fun addFood(e: FoodEntry) = saveFoodLog(foodLog() + e)

    fun removeFood(index: Int) {
        val l = foodLog().toMutableList()
        if (index in l.indices) l.removeAt(index)
        saveFoodLog(l)
    }

    /** Calories burned today by workouts. */
    fun burnedToday(): Int {
        val k = dayKey()
        return history().filter { dayKey(it.time) == k }.sumOf { it.kcal }.toInt()
    }

    // ---------------- Water ----------------
    private fun dayKey(time: Long = System.currentTimeMillis()): String {
        val c = Calendar.getInstance()
        c.timeInMillis = time
        return "${c.get(Calendar.YEAR)}_${c.get(Calendar.DAY_OF_YEAR)}"
    }

    var waterToday: Int
        get() = sp.getInt("water_" + dayKey(), 0)
        set(v) = sp.edit().putInt("water_" + dayKey(), v.coerceIn(0, 30)).apply()

    // ---------------- Challenge progress ----------------
    fun planDone(planId: String): Int = sp.getInt("plan_$planId", 0)

    fun setPlanDone(planId: String, days: Int) {
        sp.edit().putInt("plan_$planId", days.coerceIn(0, 30)).apply()
    }

    // ---------------- History ----------------
    fun history(): List<HistoryItem> {
        val raw = sp.getString("history", null) ?: return emptyList()
        val out = ArrayList<HistoryItem>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out.add(
                    HistoryItem(
                        o.getLong("t"),
                        o.optString("id"),
                        o.optString("en"),
                        o.optString("ar"),
                        o.optInt("d"),
                        o.optDouble("k", 0.0),
                        o.optInt("n")
                    )
                )
            }
        } catch (e: Exception) {
            return emptyList()
        }
        return out.sortedByDescending { it.time }
    }

    fun addHistory(item: HistoryItem) {
        val list = history().toMutableList()
        list.add(0, item)
        val arr = JSONArray()
        for (h in list.take(500)) {
            val o = JSONObject()
            o.put("t", h.time)
            o.put("id", h.workoutId)
            o.put("en", h.titleEn)
            o.put("ar", h.titleAr)
            o.put("d", h.durationSec)
            o.put("k", h.kcal)
            o.put("n", h.exercises)
            arr.put(o)
        }
        sp.edit().putString("history", arr.toString()).apply()
    }

    // ---------------- Weight log ----------------
    fun weights(): List<WeightEntry> {
        val raw = sp.getString("weights", null) ?: return emptyList()
        val out = ArrayList<WeightEntry>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out.add(WeightEntry(o.getLong("t"), o.getDouble("kg").toFloat()))
            }
        } catch (e: Exception) {
            return emptyList()
        }
        return out.sortedBy { it.time }
    }

    fun addWeight(kg: Float) {
        weightKg = kg
        val today = dayKey()
        val list = weights().filter { dayKey(it.time) != today }.toMutableList()
        list.add(WeightEntry(System.currentTimeMillis(), kg))
        val arr = JSONArray()
        for (w in list.sortedBy { it.time }.takeLast(365)) {
            val o = JSONObject()
            o.put("t", w.time)
            o.put("kg", w.kg.toDouble())
            arr.put(o)
        }
        sp.edit().putString("weights", arr.toString()).apply()
    }

    fun resetProgress() {
        val e = sp.edit()
        for (k in sp.all.keys) {
            if (k == "history" || k == "weights" || k.startsWith("plan_") || k.startsWith("water_") || k.startsWith("food_")) e.remove(k)
        }
        e.apply()
    }
}
