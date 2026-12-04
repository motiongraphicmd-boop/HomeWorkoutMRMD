package com.mrmd.homeworkout

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

/** App colors. */
/** App colors: always-dark theme, lime green + purple. Change the brand colors here only. */
object C {
    val PRIMARY = 0xFFC6F432.toInt()        // lime green: buttons, progress, highlights
    val SECONDARY = 0xFFA78BFA.toInt()      // purple: rest, Sport & Dhikr, challenges
    val ON_PRIMARY = 0xFF111214.toInt()     // text on lime
    val PRIMARY_DARK = 0xFF9BC21F.toInt()
    val PRIMARY_LIGHT = 0xFF26301A.toInt()  // lime tint on dark
    val SECONDARY_LIGHT = 0xFF2A2440.toInt()
    val BG = 0xFF0E0F12.toInt()
    val CARD = 0xFF1A1B20.toInt()
    val CARD2 = 0xFF24252C.toInt()
    val TEXT = 0xFFF5F6F8.toInt()
    val SUB = 0xFF9A9CA5.toInt()
    val LINE = 0xFF2C2D34.toInt()
    val GREEN = 0xFF4ADE80.toInt()
    val BLUE = SECONDARY
    val REST_BG = 0xFF15131F.toInt()
    val NOTE_TEXT = 0xFFFFC56B.toInt()
    val NOTE_BG = 0xFF2B2414.toInt()
    val WHITE = Color.WHITE
}

const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

fun fmtTime(totalSec: Int): String {
    val s = totalSec.coerceAtLeast(0)
    return String.format(Locale.US, "%02d:%02d", s / 60, s % 60)
}

fun Context.dp(v: Number): Int = (v.toFloat() * resources.displayMetrics.density + 0.5f).toInt()

fun rounded(color: Int, radiusPx: Float, strokeColor: Int = 0, strokeWidthPx: Int = 0): GradientDrawable {
    val d = GradientDrawable()
    d.shape = GradientDrawable.RECTANGLE
    d.cornerRadius = radiusPx
    d.setColor(color)
    if (strokeWidthPx > 0) d.setStroke(strokeWidthPx, strokeColor)
    return d
}

fun gradient(c1: Int, c2: Int, radiusPx: Float): GradientDrawable {
    val d = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(c1, c2))
    d.cornerRadius = radiusPx
    return d
}

fun oval(color: Int): GradientDrawable {
    val d = GradientDrawable()
    d.shape = GradientDrawable.OVAL
    d.setColor(color)
    return d
}

fun ripple(content: Drawable, rippleColor: Int = 0x33FFFFFF): Drawable =
    RippleDrawable(ColorStateList.valueOf(rippleColor), content, null)

fun darker(color: Int, f: Float = 0.82f): Int {
    val r = (Color.red(color) * f).toInt()
    val g = (Color.green(color) * f).toInt()
    val b = (Color.blue(color) * f).toInt()
    return Color.argb(Color.alpha(color), r, g, b)
}

fun withAlpha(color: Int, alpha: Int): Int =
    Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))

fun Context.tv(
    text: CharSequence,
    sizeSp: Float = 15f,
    color: Int = C.TEXT,
    bold: Boolean = false,
    gravity: Int = Gravity.START
): TextView {
    val t = TextView(this)
    t.text = text
    t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
    t.setTextColor(color)
    if (bold) t.typeface = Typeface.DEFAULT_BOLD
    t.gravity = gravity
    t.textAlignment = View.TEXT_ALIGNMENT_GRAVITY
    return t
}

fun Context.vbox(): LinearLayout {
    val l = LinearLayout(this)
    l.orientation = LinearLayout.VERTICAL
    return l
}

fun Context.hbox(): LinearLayout {
    val l = LinearLayout(this)
    l.orientation = LinearLayout.HORIZONTAL
    l.gravity = Gravity.CENTER_VERTICAL
    return l
}

fun lp(w: Int = MATCH, h: Int = WRAP, weight: Float = 0f): LinearLayout.LayoutParams =
    LinearLayout.LayoutParams(w, h, weight)

fun LinearLayout.LayoutParams.margins(ctx: Context, l: Int = 0, t: Int = 0, r: Int = 0, b: Int = 0): LinearLayout.LayoutParams {
    setMargins(ctx.dp(l), ctx.dp(t), ctx.dp(r), ctx.dp(b))
    marginStart = ctx.dp(l)
    marginEnd = ctx.dp(r)
    return this
}

fun flp(w: Int = MATCH, h: Int = WRAP, gravity: Int = Gravity.NO_GRAVITY): FrameLayout.LayoutParams =
    FrameLayout.LayoutParams(w, h, gravity)

fun View.pad(ctx: Context, all: Int) {
    val p = ctx.dp(all)
    setPaddingRelative(p, p, p, p)
}

fun View.pad(ctx: Context, h: Int, v: Int) {
    setPaddingRelative(ctx.dp(h), ctx.dp(v), ctx.dp(h), ctx.dp(v))
}

fun View.onClick(action: () -> Unit) {
    isClickable = true
    setOnClickListener { action() }
}

/** A big rounded button. */
fun Context.button(
    text: String,
    bg: Int = C.PRIMARY,
    fg: Int = if (bg == C.PRIMARY) C.ON_PRIMARY else C.WHITE,
    sizeSp: Float = 17f,
    action: () -> Unit
): TextView {
    val b = tv(text, sizeSp, fg, true, Gravity.CENTER)
    b.background = ripple(rounded(bg, dp(28).toFloat()), 0x33000000)
    b.setPadding(dp(20), dp(14), dp(20), dp(14))
    b.minHeight = dp(52)
    b.onClick(action)
    return b
}

fun Context.outlineButton(text: String, color: Int = C.PRIMARY, action: () -> Unit): TextView {
    val b = tv(text, 15f, color, true, Gravity.CENTER)
    b.background = ripple(rounded(C.CARD, dp(24).toFloat(), color, dp(2)))
    b.setPadding(dp(16), dp(10), dp(16), dp(10))
    b.onClick(action)
    return b
}

fun Context.card(): LinearLayout {
    val c = vbox()
    c.background = rounded(C.CARD, dp(18).toFloat())
    c.elevation = dp(2).toFloat()
    c.pad(this, 16)
    return c
}

fun Context.sectionTitle(text: String): TextView {
    val t = tv(text, 19f, C.TEXT, true)
    t.layoutParams = lp().margins(this, 20, 22, 20, 10)
    return t
}

/** Small statistic block: big value + label. */
fun Context.statBlock(value: String, label: String, valueColor: Int = C.TEXT): LinearLayout {
    val b = vbox()
    b.gravity = Gravity.CENTER
    b.addView(tv(value, 22f, valueColor, true, Gravity.CENTER))
    b.addView(tv(label, 12f, C.SUB, false, Gravity.CENTER))
    return b
}

fun Context.divider(): View {
    val v = View(this)
    v.setBackgroundColor(C.LINE)
    v.layoutParams = lp(MATCH, dp(1))
    return v
}

fun Context.spacer(heightDp: Int): View {
    val v = View(this)
    v.layoutParams = lp(MATCH, dp(heightDp))
    return v
}
