package com.mrmd.homeworkout

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.text.TextPaint
import android.text.TextUtils
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot

/** A game-like map: the stages of a skill connected by a winding road. */
class SkillMapView(
    context: Context,
    private val skill: Skill,
    private val done: Int,
    private val onTap: (Int) -> Unit
) : View(context) {
    private val d = resources.displayMetrics.density
    private val spacing = 118f * d
    private val radius = 30f * d
    private val top = 50f * d
    private val xs = floatArrayOf(0.5f, 0.76f, 0.5f, 0.24f)
    private val cx = FloatArray(skill.stages.size)
    private val cy = FloatArray(skill.stages.size)

    private val road = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = 10f * d
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val text = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val label = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val path = Path()
    private val dash = DashPathEffect(floatArrayOf(14f * d, 12f * d), 0f)

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val h = (top + spacing * (skill.stages.size - 1) + 110f * d).toInt()
        setMeasuredDimension(w, h)
    }

    private fun layoutNodes() {
        val rtl = layoutDirection == LAYOUT_DIRECTION_RTL
        for (i in skill.stages.indices) {
            val fx = xs[i % xs.size]
            cx[i] = width * (if (rtl) 1f - fx else fx)
            cy[i] = top + spacing * i
        }
    }

    override fun onDraw(canvas: Canvas) {
        layoutNodes()
        val n = skill.stages.size
        // road
        for (i in 0 until n - 1) {
            path.reset()
            path.moveTo(cx[i], cy[i])
            val my = (cy[i] + cy[i + 1]) / 2f
            path.cubicTo(cx[i], my, cx[i + 1], my, cx[i + 1], cy[i + 1])
            val reached = i + 1 < done
            road.color = if (reached) skill.color else C.LINE
            road.pathEffect = if (reached) null else dash
            canvas.drawPath(path, road)
        }
        // nodes
        label.textSize = 13f * resources.displayMetrics.scaledDensity
        for (i in 0 until n) {
            val number = i + 1
            val isDone = number <= done
            val isNext = number == done + 1
            val isLast = number == n
            val r = if (isLast) radius * 1.15f else radius
            if (isNext) {
                fill.color = withAlpha(skill.color, 45)
                canvas.drawCircle(cx[i], cy[i], r * 1.45f, fill)
            }
            fill.color = when {
                isDone -> skill.color
                isNext -> C.WHITE
                else -> 0xFFE9EBF1.toInt()
            }
            canvas.drawCircle(cx[i], cy[i], r, fill)
            stroke.strokeWidth = (if (isNext) 4f else 2f) * d
            stroke.color = if (isDone || isNext) skill.color else C.LINE
            canvas.drawCircle(cx[i], cy[i], r, stroke)

            val sym = when {
                isDone -> "✓"
                isLast -> "🏆"
                isNext -> number.toString()
                else -> "🔒"
            }
            text.textSize = (if (sym.length > 1 && !isLast) 18f else 22f) * resources.displayMetrics.scaledDensity
            text.color = when {
                isDone -> C.WHITE
                isNext -> skill.color
                else -> C.SUB
            }
            text.isFakeBoldText = true
            val ty = cy[i] - (text.descent() + text.ascent()) / 2f
            canvas.drawText(sym, cx[i], ty, text)

            val name = skill.stages[i].ex.name
            label.color = if (isDone || isNext) C.TEXT else C.SUB
            label.isFakeBoldText = isNext
            val maxW = minOf(width * 0.62f, 2f * minOf(cx[i], width - cx[i]) - 16f * d)
            val shown = TextUtils.ellipsize(tr("Stage $number · ", "المرحلة $number · ") + name, label, maxW, TextUtils.TruncateAt.END)
            canvas.drawText(shown, 0, shown.length, cx[i], cy[i] + r + 20f * d, label)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> return true
            MotionEvent.ACTION_UP -> {
                layoutNodes()
                for (i in skill.stages.indices) {
                    if (hypot(event.x - cx[i], event.y - cy[i]) < radius * 1.6f) {
                        performClick()
                        onTap(i + 1)
                        return true
                    }
                }
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
