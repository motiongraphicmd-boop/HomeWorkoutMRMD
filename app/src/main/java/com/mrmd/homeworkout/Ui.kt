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
object C {
    val PRIMARY = 0xFFFF5A1F.toInt()
    val PRIMARY_DARK = 0xFFD9440F.toInt()
    val PRIMARY_LIGHT = 0xFFFFEDE5.toInt()
    val BG = 0xFFF5F6FA.toInt()
    val CARD = Color.WHITE
    val TEXT = 0xFF1C1C28.toInt()
    val SUB = 0xFF7A7F8C.toInt()
    val LINE = 0xFFE6E8EF.toInt()
    val GREEN = 0xFF22B573.toInt()
    val BLUE = 0xFF2F80ED.toInt()
    val REST_BG = 0xFFEAF4FF.toInt()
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

fun ripple(content: Drawable, rippleColor: Int = 0x33000000): Drawable =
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
    fg: Int = C.WHITE,
    sizeSp: Float = 17f,
    action: () -> Unit
): TextView {
    val b = tv(text, sizeSp, fg, true, Gravity.CENTER)
    b.background = ripple(rounded(bg, dp(28).toFloat()), 0x44FFFFFF)
    b.setPadding(dp(20), dp(14), dp(20), dp(14))
    b.minHeight = dp(52)
    b.onClick(action)
    return b
}

fun Context.outlineButton(text: String, color: Int = C.PRIMARY, action: () -> Unit): TextView {
    val b = tv(text, 15f, color, true, Gravity.CENTER)
    b.background = ripple(rounded(C.WHITE, dp(24).toFloat(), color, dp(2)))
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
