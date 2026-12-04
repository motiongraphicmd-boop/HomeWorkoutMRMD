package com.mrmd.homeworkout

import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Build
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.NumberPicker
import android.widget.ScrollView
import android.widget.Toast
import kotlin.math.roundToInt

class NutritionTab(private val a: MainActivity) {
    private val prefs = a.prefs
    private lateinit var scroll: ScrollView

    companion object {
        private var restoreY = -1
    }

    private fun refresh() {
        restoreY = scroll.scrollY
        a.showTab(2)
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

        // header with Ramadan switch
        val head = a.hbox()
        head.pad(a, 20, 18)
        val ht = a.vbox()
        ht.addView(a.tv(tr("Nutrition", "التغذية"), 26f, C.TEXT, true))
        ht.addView(a.tv(tr("Eat well, no guessing", "كُل جيدًا بدون حيرة"), 15f, C.PRIMARY, true))
        head.addView(ht, lp(0, WRAP, 1f))
        val ram = a.tv(tr("🌙 Ramadan", "🌙 رمضان"), 13f, if (prefs.ramadan) C.ON_PRIMARY else C.SECONDARY, true, Gravity.CENTER)
        ram.background = ripple(if (prefs.ramadan) rounded(C.SECONDARY, a.dp(16).toFloat()) else rounded(C.CARD, a.dp(16).toFloat(), C.SECONDARY, a.dp(1)))
        ram.pad(a, 12, 7)
        ram.onClick { prefs.ramadan = !prefs.ramadan; refresh() }
        head.addView(ram)
        col.addView(a.withBackground("nutrition", head, 150))

        if (prefs.sex < 0) {
            val c = a.card()
            c.addView(a.tv(tr("Calculate your daily calories", "احسب سعراتك اليومية"), 18f, C.TEXT, true))
            c.addView(a.tv(tr("3 quick questions, then your meal cards are sized for you.", "3 أسئلة سريعة، ثم تُحسب كميات بطاقات وجباتك حسبك."), 14f, C.SUB), lp().margins(a, 0, 6, 0, 12))
            c.addView(a.button(tr("Start", "ابدأ")) { askProfile() })
            col.addView(c, a.run { lp().margins(this, 20, 0, 20, 0) })
        }
        val t = Nutrition.targets(prefs)
        val log = prefs.foodLog()
        if (prefs.sex >= 0) col.addView(summary(t, log))

        // tools row
        val tools = a.hbox()
        val haveCount = prefs.haveSet.size
        val have = a.outlineButton(tr("🧺 What do I have?", "🧺 ماذا يوجد عندي؟") + if (haveCount > 0) " ($haveCount)" else "", C.PRIMARY) { askHave() }
        tools.addView(have, lp(0, WRAP, 1f))
        val sticker = a.outlineButton(tr("🖨️ Sticker", "🖨️ ملصق"), C.SECONDARY) { makeSticker(t) }
        tools.addView(sticker, a.run { lp(WRAP, WRAP).margins(this, 10, 0, 0, 0) })
        col.addView(tools, a.run { lp().margins(this, 20, 16, 20, 0) })

        // meals
        val haveSet = prefs.haveSet.mapNotNull { n -> Have.values().firstOrNull { it.name == n } }.toSet()
        for (type in MealType.forMode(prefs.ramadan)) {
            val target = t.kcal * type.share
            val eaten = log.filter { it.meal == type.name }.sumOf { it.kcal }
            val sec = a.hbox()
            sec.addView(a.tv(type.title, 19f, C.TEXT, true), lp(0, WRAP, 1f))
            sec.addView(a.tv((if (eaten > 0) tr("$eaten / ", "$eaten / ") else "≈ ") + "${target.roundToInt()} " + tr("kcal", "سعرة"), 13f, if (eaten > 0) C.PRIMARY else C.SUB, true))
            col.addView(sec, a.run { lp().margins(this, 20, 24, 20, 10) })
            val all = Nutrition.cardsFor(type)
            val shown = if (haveSet.isEmpty()) all else all.filter { haveSet.containsAll(it.haves) }
            if (shown.isEmpty()) {
                col.addView(a.tv(tr("No card with what you have. Add more ingredients.", "لا توجد بطاقة بما عندك. أضف مكونات أخرى."), 13f, C.SUB), a.run { lp().margins(this, 20, 0, 20, 0) })
                continue
            }
            val fav = prefs.favorites
            val sorted = shown.sortedByDescending { fav.contains(it.id) }
            val hs = HorizontalScrollView(a)
            hs.isHorizontalScrollBarEnabled = false
            val row = a.hbox()
            row.gravity = Gravity.TOP
            row.setPaddingRelative(a.dp(20), 0, a.dp(8), a.dp(4))
            for (card in sorted) row.addView(mealCard(card, type, target, log))
            hs.addView(row)
            col.addView(hs)
        }

        // today's log
        if (log.isNotEmpty()) {
            col.addView(a.sectionTitle(tr("Eaten today", "أكلت اليوم")))
            log.forEachIndexed { idx, e ->
                val c = Nutrition.cardById(e.cardId)
                val r = a.hbox()
                r.background = rounded(C.CARD, a.dp(14).toFloat())
                r.pad(a, 14, 12)
                val mt = MealType.values().firstOrNull { it.name == e.meal }
                r.addView(a.tv((c?.name ?: "") + "  ·  " + (mt?.title ?: ""), 14f, C.TEXT), lp(0, WRAP, 1f))
                r.addView(a.tv("${e.kcal} " + tr("kcal", "سعرة"), 13f, C.PRIMARY, true))
                val x = a.tv("  ✕", 16f, C.SUB, true)
                x.onClick { prefs.removeFood(idx); refresh() }
                r.addView(x)
                col.addView(r, a.run { lp().margins(this, 20, 0, 20, 8) })
            }
        }

        if (prefs.sex >= 0) {
            col.addView(a.outlineButton(tr("Edit my info", "تعديل معلوماتي"), C.SUB) { askProfile() }, a.run { lp(WRAP, WRAP).margins(this, 20, 18, 20, 0) })
        }
        col.addView(
            a.tv(tr("Calories are estimates based on common nutrition tables. This is not medical advice.",
                "السعرات تقديرية حسب القيم الغذائية المعروفة، وليست نصيحة طبية."), 12f, C.SUB),
            a.run { lp().margins(this, 20, 14, 20, 0) }
        )
        return scroll
    }

    private fun summary(t: NutritionTargets, log: List<Prefs.FoodEntry>): View {
        val eaten = log.sumOf { it.kcal }
        val burned = prefs.burnedToday()
        val budget = t.kcal + burned
        val left = budget - eaten
        val c = a.card()
        c.layoutParams = a.run { lp().margins(this, 20, 0, 20, 0) }
        val top = a.hbox()
        val ringBox = FrameLayout(a)
        val ring = RingView(a)
        ring.ringColor = if (left >= 0) C.PRIMARY else 0xFFFF6B6B.toInt()
        ring.progress = if (budget > 0) (eaten / budget.toFloat()).coerceIn(0f, 1f) else 0f
        ringBox.addView(ring, flp(MATCH, MATCH))
        val center = a.vbox()
        center.gravity = Gravity.CENTER
        center.addView(a.tv("${kotlin.math.abs(left)}", 24f, C.TEXT, true, Gravity.CENTER))
        center.addView(a.tv(if (left >= 0) tr("kcal left", "سعرة متبقية") else tr("kcal over", "سعرة زائدة"), 11f, C.SUB, false, Gravity.CENTER))
        ringBox.addView(center, flp(MATCH, MATCH, Gravity.CENTER))
        top.addView(ringBox, lp(a.dp(120), a.dp(120)))
        val nums = a.vbox()
        fun line(label: String, v: String, color: Int) {
            val r = a.hbox()
            r.addView(a.tv(label, 14f, C.SUB), lp(0, WRAP, 1f))
            r.addView(a.tv(v, 15f, color, true))
            nums.addView(r, a.run { lp().margins(this, 0, 4, 0, 4) })
        }
        line(tr("Goal", "الهدف"), "${t.kcal}", C.TEXT)
        line(tr("Eaten", "أكلت"), "$eaten", C.PRIMARY)
        line(tr("Burned 🔥", "حرقت 🔥"), "+$burned", C.SECONDARY)
        top.addView(nums, lp(0, WRAP, 1f).margins(a, 18, 0, 0, 0))
        c.addView(top)
        val p = log.sumOf { it.protein }
        val cb = log.sumOf { it.carbs }
        val f = log.sumOf { it.fat }
        val macros = a.hbox()
        macros.layoutParams = a.run { lp().margins(this, 0, 14, 0, 0) }
        fun macro(label: String, v: Int, goal: Int, color: Int) {
            val m = a.vbox()
            m.addView(a.tv(label, 12f, C.SUB))
            val bar = ProgressBarView(a)
            bar.barColor = color
            bar.progress = if (goal > 0) v / goal.toFloat() else 0f
            m.addView(bar, a.run { lp(MATCH, dp(6)).margins(this, 0, 4, 0, 4) })
            m.addView(a.tv("$v / $goal " + tr("g", "غ"), 12f, C.TEXT, true))
            macros.addView(m, lp(0, WRAP, 1f).margins(a, 4, 0, 4, 0))
        }
        macro(tr("Protein", "بروتين"), p, t.protein, C.PRIMARY)
        macro(tr("Carbs", "نشويات"), cb, t.carbs, C.SECONDARY)
        macro(tr("Fat", "دهون"), f, t.fat, 0xFFFFC56B.toInt())
        c.addView(macros)
        return c
    }

    private fun placeholder(card: MealCard): View {
        val res = Media.drawable(a, "meal_" + card.id)
        val box = FrameLayout(a)
        box.background = rounded(C.CARD2, a.dp(14).toFloat())
        box.clipToOutline = true
        if (res != 0) {
            val img = ImageView(a)
            img.scaleType = ImageView.ScaleType.CENTER_CROP
            img.setImageResource(res)
            box.addView(img, flp(MATCH, MATCH))
        } else {
            val emojis = card.items.map { Nutrition.food(it.food) }.filter { it.have != null }.map { it.emoji }.distinct().take(3)
            val e = a.tv(emojis.joinToString(" ").ifEmpty { "🍽️" }, 34f, C.TEXT, false, Gravity.CENTER)
            box.addView(e, flp(MATCH, MATCH, Gravity.CENTER))
        }
        return box
    }

    private fun mealCard(card: MealCard, type: MealType, target: Double, log: List<Prefs.FoodEntry>): View {
        val portions = Nutrition.portions(card, target)
        val kcal = portions.sumOf { it.kcal }.roundToInt()
        val c = a.vbox()
        c.background = rounded(C.CARD, a.dp(18).toFloat())
        c.pad(a, 12)
        c.addView(placeholder(card), lp(MATCH, a.dp(96)))
        val tr1 = a.hbox()
        tr1.addView(a.tv(card.name, 16f, C.TEXT, true), lp(0, WRAP, 1f))
        val isFav = prefs.favorites.contains(card.id)
        val star = a.tv(if (isFav) "★" else "☆", 20f, if (isFav) 0xFFFFC56B.toInt() else C.SUB, true)
        star.onClick {
            prefs.favorites = if (isFav) prefs.favorites - card.id else prefs.favorites + card.id
            refresh()
        }
        tr1.addView(star)
        c.addView(tr1, a.run { lp().margins(this, 0, 10, 0, 6) })
        for (p in portions) c.addView(a.tv("• " + p.text, 13f, C.SUB), a.run { lp().margins(this, 0, 1, 0, 1) })
        val chip = a.tv("≈ $kcal " + tr("kcal", "سعرة"), 14f, C.ON_PRIMARY, true, Gravity.CENTER)
        chip.background = rounded(C.PRIMARY, a.dp(12).toFloat())
        chip.pad(a, 10, 5)
        c.addView(chip, a.run { lp(WRAP, WRAP).margins(this, 0, 10, 0, 10) })
        val done = log.any { it.cardId == card.id && it.meal == type.name }
        if (done) {
            c.addView(a.tv(tr("✓ Eaten", "✓ أكلتها"), 14f, C.PRIMARY, true, Gravity.CENTER), lp())
        } else {
            c.addView(a.button(tr("I ate this ✓", "أكلت هذه ✓"), C.CARD2, C.TEXT, 14f) {
                prefs.addFood(
                    Prefs.FoodEntry(
                        type.name, card.id, kcal,
                        portions.sumOf { it.food.proteinFor(it.amount) }.roundToInt(),
                        portions.sumOf { it.food.carbsFor(it.amount) }.roundToInt(),
                        portions.sumOf { it.food.fatFor(it.amount) }.roundToInt()
                    )
                )
                Toast.makeText(a, tr("Added ✓", "تمت الإضافة ✓"), Toast.LENGTH_SHORT).show()
                refresh()
            })
        }
        c.layoutParams = a.run { lp(dp(250), WRAP).margins(this, 0, 0, 12, 0) }
        return c
    }

    // ---------------- dialogs ----------------

    private fun askProfile() {
        val sexes = arrayOf(tr("Male", "ذكر"), tr("Female", "أنثى"))
        a.dialog().setTitle(tr("You are", "أنت"))
            .setSingleChoiceItems(sexes, prefs.sex.coerceAtLeast(-1)) { d, which ->
                d.dismiss()
                val np = NumberPicker(a)
                np.minValue = 12
                np.maxValue = 90
                np.value = prefs.age.coerceIn(12, 90)
                a.dialog().setTitle(tr("Your age", "عمرك"))
                    .setView(np)
                    .setPositiveButton(tr("Next", "التالي")) { _, _ ->
                        val acts = arrayOf(
                            tr("Little activity (office, home)", "نشاط قليل (مكتب، بيت)"),
                            tr("Light (sport 1-3 days/week)", "خفيف (رياضة 1-3 أيام في الأسبوع)"),
                            tr("Moderate (sport 3-5 days/week)", "متوسط (رياضة 3-5 أيام في الأسبوع)"),
                            tr("Very active (sport 6-7 days or physical job)", "نشيط جدًا (رياضة 6-7 أيام أو عمل بدني)")
                        )
                        a.dialog().setTitle(tr("Daily activity", "نشاطك اليومي"))
                            .setSingleChoiceItems(acts, prefs.activity) { d2, act ->
                                d2.dismiss()
                                prefs.sex = which
                                prefs.age = np.value
                                prefs.activity = act
                                val t = Nutrition.targets(prefs)
                                a.dialog().setTitle(tr("Your daily goal", "هدفك اليومي"))
                                    .setMessage(
                                        tr("${t.kcal} kcal per day\nProtein ${t.protein} g · Carbs ${t.carbs} g · Fat ${t.fat} g",
                                            "${t.kcal} سعرة في اليوم\nبروتين ${t.protein} غ · نشويات ${t.carbs} غ · دهون ${t.fat} غ")
                                    )
                                    .setPositiveButton(tr("Got it", "فهمت"), null)
                                    .setOnDismissListener { refresh() }
                                    .show()
                            }.show()
                    }
                    .setNegativeButton(tr("Cancel", "إلغاء"), null)
                    .show()
            }.show()
    }

    private fun askHave() {
        val all = Have.values()
        val names = all.map { it.emoji + "  " + it.label }.toTypedArray()
        val current = prefs.haveSet
        val checked = BooleanArray(all.size) { current.contains(all[it].name) }
        a.dialog().setTitle(tr("What do you have at home?", "ماذا يوجد عندك في البيت؟"))
            .setMultiChoiceItems(names, checked) { _, which, isChecked -> checked[which] = isChecked }
            .setPositiveButton(tr("Show my cards", "أظهر بطاقاتي")) { _, _ ->
                prefs.haveSet = all.filterIndexed { i, _ -> checked[i] }.map { it.name }.toSet()
                refresh()
            }
            .setNeutralButton(tr("Show all", "أظهر الكل")) { _, _ ->
                prefs.haveSet = emptySet()
                refresh()
            }
            .show()
    }

    // ---------------- sticker ----------------

    private fun makeSticker(t: NutritionTargets) {
        if (Build.VERSION.SDK_INT < 29) {
            Toast.makeText(a, tr("Available on Android 10 and newer.", "متاح على أندرويد 10 فما فوق."), Toast.LENGTH_LONG).show()
            return
        }
        val fav = prefs.favorites
        val types = MealType.forMode(prefs.ramadan)
        val chosen = ArrayList<Pair<MealType, MealCard>>()
        for (type in types) {
            val cs = Nutrition.cardsFor(type)
            val picks = cs.filter { fav.contains(it.id) }.ifEmpty { cs.take(1) }
            for (c in picks) chosen.add(type to c)
        }
        val w = 1080
        val pad = 60f
        val title = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = C.PRIMARY; textSize = 64f; isFakeBoldText = true }
        val head = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = C.TEXT; textSize = 42f; isFakeBoldText = true }
        val body = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFCFD1D8.toInt(); textSize = 34f }
        val kc = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = C.ON_PRIMARY; textSize = 34f; isFakeBoldText = true }
        val align = if (Lang.ar) Layout.Alignment.ALIGN_OPPOSITE else Layout.Alignment.ALIGN_NORMAL
        fun layout(text: String, p: TextPaint, width: Int): StaticLayout =
            StaticLayout.Builder.obtain(text, 0, text.length, p, width).setAlignment(align).build()
        val inner = (w - pad * 2 - 60).toInt()
        val blocks = chosen.map { (type, card) ->
            val ps = Nutrition.portions(card, t.kcal * type.share)
            val k = ps.sumOf { it.kcal }.roundToInt()
            Triple(layout(type.title + " · " + card.name, head, inner), layout(ps.joinToString("\n") { "• " + it.text }, body, inner), k)
        }
        var h = 300f
        for (b in blocks) h += b.first.height + b.second.height + 150f
        val bmp = Bitmap.createBitmap(w, h.toInt() + 80, Bitmap.Config.ARGB_8888)
        val cv = Canvas(bmp)
        cv.drawColor(C.BG)
        val tl = layout(tr("My meal cards", "بطاقات وجباتي"), title, (w - pad * 2).toInt())
        cv.save(); cv.translate(pad, pad); tl.draw(cv); cv.restore()
        val sub = layout("Home Workout with MR MD · ${t.kcal} " + tr("kcal / day", "سعرة / يوم"), body, (w - pad * 2).toInt())
        cv.save(); cv.translate(pad, pad + tl.height + 14); sub.draw(cv); cv.restore()
        var y = pad + tl.height + sub.height + 60
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = C.CARD }
        val chipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = C.PRIMARY }
        for ((l1, l2, k) in blocks) {
            val ch = l1.height + l2.height + 120f
            cv.drawRoundRect(RectF(pad, y, w - pad, y + ch), 36f, 36f, cardPaint)
            cv.save(); cv.translate(pad + 30, y + 26); l1.draw(cv); cv.restore()
            cv.save(); cv.translate(pad + 30, y + 40 + l1.height); l2.draw(cv); cv.restore()
            val label = "≈ $k " + tr("kcal", "سعرة")
            val lw = kc.measureText(label) + 40
            val cx = if (Lang.ar) pad + 30 else w - pad - 30 - lw
            val cy = y + ch - 66
            cv.drawRoundRect(RectF(cx, cy, cx + lw, cy + 50), 25f, 25f, chipPaint)
            cv.drawText(label, cx + 20, cy + 37, kc)
            y += ch + 30
        }
        try {
            val values = ContentValues()
            values.put(MediaStore.Images.Media.DISPLAY_NAME, "MRMD_meals_" + System.currentTimeMillis() + ".png")
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/MRMD")
            val uri = a.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: throw IllegalStateException()
            a.contentResolver.openOutputStream(uri)?.use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            Toast.makeText(a, tr("Saved in your photos (Pictures/MRMD)", "حُفظ في صورك (Pictures/MRMD)"), Toast.LENGTH_LONG).show()
            val share = Intent(Intent.ACTION_SEND)
            share.type = "image/png"
            share.putExtra(Intent.EXTRA_STREAM, uri)
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            a.startActivity(Intent.createChooser(share, tr("Share or print", "مشاركة أو طباعة")))
        } catch (e: Exception) {
            Toast.makeText(a, tr("Could not save the sticker.", "تعذّر حفظ الملصق."), Toast.LENGTH_LONG).show()
        }
    }
}

