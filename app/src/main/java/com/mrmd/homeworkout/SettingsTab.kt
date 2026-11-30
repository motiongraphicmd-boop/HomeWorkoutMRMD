package com.mrmd.homeworkout

import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.widget.ScrollView
import android.widget.Switch
import android.widget.Toast
import java.util.Locale

class SettingsTab(private val a: MainActivity) {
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
        val title = a.tv(tr("Settings", "الإعدادات"), 26f, C.TEXT, true)
        title.pad(a, 20, 18)
        col.addView(title)

        // Workout
        col.addView(header(tr("Workout", "التمرين")))
        val g1 = group()
        g1.addView(switchRow(tr("Voice guide", "الإرشاد الصوتي"), prefs.voice) { prefs.voice = it })
        g1.addView(a.divider())
        g1.addView(row(tr("Voice mode", "وضع الصوت"), if (prefs.voiceMode == 1) tr("Sport & Dhikr", "رياضة وذكر") else tr("Normal", "عادي")) {
            val names = arrayOf(tr("Normal (counting)", "عادي (العد)"), tr("Sport & Dhikr", "رياضة وذكر"))
            a.dialog().setTitle(tr("Voice mode", "وضع الصوت"))
                .setSingleChoiceItems(names, prefs.voiceMode) { d, which -> prefs.voiceMode = which; d.dismiss(); refresh() }
                .show()
        })
        if (prefs.voiceMode == 1) {
            g1.addView(a.divider())
            val choice = prefs.dhikrChoice
            val current = if (choice in Voice.DHIKR.indices) Voice.DHIKR[choice].text else tr("All, in order", "كل الأذكار بالترتيب")
            g1.addView(row(tr("Dhikr", "الذكر"), current) {
                val names = (listOf(tr("All, in order", "كل الأذكار بالترتيب")) + Voice.DHIKR.map { it.text }).toTypedArray()
                a.dialog().setTitle(tr("Dhikr", "الذكر"))
                    .setSingleChoiceItems(names, choice + 1) { d, which -> prefs.dhikrChoice = which - 1; d.dismiss(); refresh() }
                    .show()
            })
        }
        g1.addView(a.divider())
        g1.addView(switchRow(tr("Sound effects", "المؤثرات الصوتية"), prefs.sound) { prefs.sound = it })
        g1.addView(a.divider())
        g1.addView(row(tr("Rest time", "وقت الراحة"), "${prefs.restSec} " + tr("sec", "ث")) {
            choose(tr("Rest time", "وقت الراحة"), listOf(10, 15, 20, 30, 45, 60), prefs.restSec, tr("sec", "ث")) { prefs.restSec = it }
        })
        g1.addView(a.divider())
        g1.addView(row(tr("Countdown before start", "العد التنازلي قبل البدء"), "${prefs.readySec} " + tr("sec", "ث")) {
            choose(tr("Countdown", "العد التنازلي"), listOf(5, 10, 15), prefs.readySec, tr("sec", "ث")) { prefs.readySec = it }
        })
        g1.addView(a.divider())
        g1.addView(row(tr("Fitness level", "مستوى اللياقة"), Levels.name(prefs.level)) {
            val names = arrayOf(Levels.name(0), Levels.name(1), Levels.name(2))
            a.dialog().setTitle(tr("Fitness level", "مستوى اللياقة"))
                .setSingleChoiceItems(names, prefs.level) { d, which -> prefs.level = which; d.dismiss(); refresh() }
                .show()
        })
        col.addView(g1)

        // Reminder
        col.addView(header(tr("Reminder", "التذكير")))
        val g2 = group()
        g2.addView(switchRow(tr("Daily workout reminder", "تذكير يومي بالتمرين"), prefs.reminderOn) { on ->
            prefs.reminderOn = on
            if (on && Build.VERSION.SDK_INT >= 33 &&
                a.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                a.requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 10)
            }
            Reminder.apply(a)
        })
        g2.addView(a.divider())
        val time = String.format(Locale.US, "%02d:%02d", prefs.reminderHour, prefs.reminderMinute)
        g2.addView(row(tr("Reminder time", "وقت التذكير"), time) {
            TimePickerDialog(a, { _, h, m ->
                prefs.reminderHour = h
                prefs.reminderMinute = m
                prefs.reminderOn = true
                Reminder.apply(a)
                refresh()
            }, prefs.reminderHour, prefs.reminderMinute, true).show()
        })
        col.addView(g2)

        // Profile
        col.addView(header(tr("Profile", "الملف الشخصي")))
        val g3 = group()
        g3.addView(row(tr("Weight", "الوزن"), String.format(Locale.US, "%.0f ", prefs.weightKg) + tr("kg", "كغ")) {
            pickNumber(tr("Weight (kg)", "الوزن (كغ)"), 30, 200, prefs.weightKg.toInt()) { prefs.addWeight(it.toFloat()) }
        })
        g3.addView(a.divider())
        g3.addView(row(tr("Height", "الطول"), "${prefs.heightCm} " + tr("cm", "سم")) {
            pickNumber(tr("Height (cm)", "الطول (سم)"), 100, 230, prefs.heightCm) { prefs.heightCm = it }
        })
        g3.addView(a.divider())
        g3.addView(row(tr("Water goal", "هدف الماء"), "${prefs.waterGoal} " + tr("glasses", "أكواب")) {
            pickNumber(tr("Glasses per day", "أكواب في اليوم"), 4, 16, prefs.waterGoal) { prefs.waterGoal = it }
        })
        col.addView(g3)

        // General
        col.addView(header(tr("General", "عام")))
        val g4 = group()
        val langName = when (prefs.lang) { "ar" -> "العربية"; "en" -> "English"; else -> tr("System", "لغة الجهاز") }
        g4.addView(row(tr("Language", "اللغة"), langName) {
            val codes = arrayOf("system", "ar", "en")
            val names = arrayOf(tr("System default", "لغة الجهاز"), "العربية", "English")
            a.dialog().setTitle(tr("Language", "اللغة"))
                .setSingleChoiceItems(names, codes.indexOf(prefs.lang).coerceAtLeast(0)) { d, which ->
                    d.dismiss()
                    if (codes[which] != prefs.lang) {
                        prefs.lang = codes[which]
                        a.restartUi()
                    }
                }.show()
        })
        g4.addView(a.divider())
        g4.addView(row(tr("Share with friends", "شارك التطبيق مع أصدقائك"), "") {
            val i = Intent(Intent.ACTION_SEND)
            i.type = "text/plain"
            i.putExtra(
                Intent.EXTRA_TEXT,
                tr("Train at home with me! Home Workout with MR MD: ", "تمرّن معي في البيت! تطبيق Home Workout with MR MD: ") +
                    "https://play.google.com/store/apps/details?id=" + a.packageName
            )
            a.startActivity(Intent.createChooser(i, tr("Share", "مشاركة")))
        })
        g4.addView(a.divider())
        g4.addView(row(tr("Rate us", "قيّم التطبيق"), "⭐⭐⭐⭐⭐") {
            openUrl("market://details?id=" + a.packageName, "https://play.google.com/store/apps/details?id=" + a.packageName)
        })
        g4.addView(a.divider())
        g4.addView(row(tr("Privacy policy", "سياسة الخصوصية"), "") { openUrl(BuildConfig.PRIVACY_URL, null) })
        if (AdsManager.privacyOptionsRequired(a)) {
            g4.addView(a.divider())
            g4.addView(row(tr("Ad privacy settings", "إعدادات خصوصية الإعلانات"), "") { AdsManager.showPrivacyOptions(a) })
        }
        g4.addView(a.divider())
        g4.addView(row(tr("Reset progress", "إعادة ضبط التقدّم"), "") {
            a.confirm(
                tr("Reset progress", "إعادة ضبط التقدّم"),
                tr("This deletes your history, challenges and weight log.", "سيتم حذف السجل والتحديات وسجل الوزن."),
                tr("Reset", "حذف")
            ) {
                prefs.resetProgress()
                Toast.makeText(a, tr("Done", "تم"), Toast.LENGTH_SHORT).show()
                refresh()
            }
        })
        col.addView(g4)

        col.addView(
            a.tv("Home Workout with MR MD · v" + BuildConfig.VERSION_NAME, 12f, C.SUB, false, Gravity.CENTER),
            a.run { lp().margins(this, 20, 20, 20, 0) }
        )
        return scroll
    }

    private fun refresh() {
        restoreY = scroll.scrollY
        a.showTab(3)
    }

    private fun header(text: String): View {
        val t = a.tv(text, 13f, C.PRIMARY, true)
        t.layoutParams = a.run { lp().margins(this, 24, 18, 24, 8) }
        return t
    }

    private fun group(): LinearLayout {
        val g = a.vbox()
        g.background = rounded(C.WHITE, a.dp(16).toFloat())
        g.layoutParams = a.run { lp().margins(this, 16, 0, 16, 0) }
        return g
    }

    private fun row(title: String, value: String, action: () -> Unit): View {
        val r = a.hbox()
        r.background = ripple(rounded(0x00FFFFFF, a.dp(16).toFloat()))
        r.pad(a, 16, 15)
        r.addView(a.tv(title, 15f, C.TEXT), lp(0, WRAP, 1f))
        if (value.isNotEmpty()) r.addView(a.tv(value, 14f, C.SUB))
        r.addView(a.tv(if (Lang.ar) "  ‹" else "  ›", 18f, C.SUB))
        r.onClick(action)
        return r
    }

    private fun switchRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit): View {
        val r = a.hbox()
        r.pad(a, 16, 8)
        r.addView(a.tv(title, 15f, C.TEXT), lp(0, WRAP, 1f))
        val sw = Switch(a)
        sw.isChecked = checked
        sw.setOnCheckedChangeListener { _, v -> onChange(v) }
        r.addView(sw)
        r.onClick { sw.isChecked = !sw.isChecked }
        return r
    }

    private fun choose(title: String, values: List<Int>, current: Int, unit: String, onPick: (Int) -> Unit) {
        val names = values.map { "$it $unit" }.toTypedArray()
        a.dialog().setTitle(title)
            .setSingleChoiceItems(names, values.indexOf(current)) { d, which ->
                onPick(values[which])
                d.dismiss()
                refresh()
            }.show()
    }

    private fun pickNumber(title: String, min: Int, max: Int, current: Int, onPick: (Int) -> Unit) {
        val np = NumberPicker(a)
        np.minValue = min
        np.maxValue = max
        np.value = current.coerceIn(min, max)
        a.dialog().setTitle(title)
            .setView(np)
            .setPositiveButton(tr("Save", "حفظ")) { _, _ -> onPick(np.value); refresh() }
            .setNegativeButton(tr("Cancel", "إلغاء"), null)
            .show()
    }

    private fun openUrl(url: String, fallback: String?) {
        try {
            a.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            if (fallback != null) {
                try {
                    a.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(fallback)))
                } catch (e2: Exception) {
                    // nothing to open the link with
                }
            }
        }
    }
}
