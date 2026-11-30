package com.mrmd.homeworkout

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import kotlin.math.max
import kotlin.math.min

/** Animated stick figure that moves between two poses of an exercise. */
class StickFigureView(context: Context) : View(context) {
    private var poseA: FloatArray = Poses.STAND_FRONT
    private var poseB: FloatArray = Poses.STAND_FRONT
    private var cycleMs: Long = 800L
    private var t: Float = 0f
    private var animator: ValueAnimator? = null
    private val cur = FloatArray(22)

    var figureColor: Int = C.PRIMARY
        set(v) { field = v; invalidate() }
    var showFloor: Boolean = true

    var paused: Boolean = false
        set(v) {
            field = v
            if (v) animator?.pause() else animator?.resume()
        }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val floorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = C.LINE
    }
    private val path = Path()

    private var equip: Equip = Equip.NONE
    private val equipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = 0xFF8A8F9C.toInt()
    }

    fun setExercise(ex: Exercise) {
        poseA = ex.poseA
        poseB = ex.poseB
        cycleMs = ex.cycleMs
        equip = ex.equip
        restart()
        invalidate()
    }

    private fun restart() {
        animator?.cancel()
        if (!isAttachedToWindow) return
        val a = ValueAnimator.ofFloat(0f, 1f)
        a.duration = cycleMs
        a.repeatMode = ValueAnimator.REVERSE
        a.repeatCount = ValueAnimator.INFINITE
        a.interpolator = AccelerateDecelerateInterpolator()
        a.addUpdateListener {
            t = it.animatedValue as Float
            invalidate()
        }
        a.start()
        if (paused) a.pause()
        animator = a
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        restart()
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        animator = null
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = min(width - paddingLeft - paddingRight, height - paddingTop - paddingBottom).toFloat()
        if (size <= 0f) return
        val ox = paddingLeft + (width - paddingLeft - paddingRight - size) / 2f
        val oy = paddingTop + (height - paddingTop - paddingBottom - size) / 2f
        val s = size / 100f
        for (i in 0 until 22) cur[i] = poseA[i] + (poseB[i] - poseA[i]) * t

        fun x(i: Int) = ox + cur[i * 2] * s
        fun y(i: Int) = oy + cur[i * 2 + 1] * s

        // equipment (bar, parallel bars, pole) drawn behind the figure
        equipPaint.strokeWidth = 3.2f * s
        when (equip) {
            Equip.BAR, Equip.DIP -> {
                var hy = 1000f
                var minX = 1000f
                var maxX = -1000f
                for (j in intArrayOf(4, 6)) {
                    hy = min(hy, min(poseA[j * 2 + 1], poseB[j * 2 + 1]))
                    minX = min(minX, min(poseA[j * 2], poseB[j * 2]))
                    maxX = max(maxX, max(poseA[j * 2], poseB[j * 2]))
                }
                val y0 = oy + (hy + 1.5f) * s
                if (equip == Equip.BAR) canvas.drawLine(ox + 14 * s, y0, ox + 86 * s, y0, equipPaint)
                else canvas.drawLine(ox + (minX - 14) * s, y0, ox + (maxX + 14) * s, y0, equipPaint)
            }
            Equip.POLE -> {
                var hx = 1000f
                for (j in intArrayOf(4, 6)) hx = min(hx, min(poseA[j * 2], poseB[j * 2]))
                val x0 = ox + (hx - 1.5f) * s
                canvas.drawLine(x0, oy, x0, oy + 100 * s, equipPaint)
            }
            else -> {}
        }

        if (showFloor && equip != Equip.BAR && equip != Equip.DIP && equip != Equip.POLE) {
            var maxY = 0f
            for (i in 0 until 11) {
                maxY = max(maxY, max(poseA[i * 2 + 1], poseB[i * 2 + 1]))
            }
            floorPaint.strokeWidth = 2.2f * s
            val fy = oy + (maxY + 3f) * s
            canvas.drawLine(ox + 6 * s, fy, ox + 94 * s, fy, floorPaint)
        }

        val w = 5.2f * s
        // back limbs (left) lighter
        paint.strokeWidth = w
        paint.color = withAlpha(figureColor, 120)
        limb(canvas, x(1), y(1), x(3), y(3), x(4), y(4))
        limb(canvas, x(2), y(2), x(7), y(7), x(8), y(8))
        // body
        paint.color = figureColor
        paint.strokeWidth = w * 1.25f
        canvas.drawLine(x(1), y(1), x(2), y(2), paint)
        // front limbs (right)
        paint.strokeWidth = w
        paint.color = darker(figureColor, 0.85f)
        limb(canvas, x(2), y(2), x(9), y(9), x(10), y(10))
        limb(canvas, x(1), y(1), x(5), y(5), x(6), y(6))
        // head
        fill.color = figureColor
        canvas.drawCircle(x(0), y(0), 6.2f * s, fill)
    }

    private fun limb(c: Canvas, x0: Float, y0: Float, x1: Float, y1: Float, x2: Float, y2: Float) {
        path.reset()
        path.moveTo(x0, y0)
        path.lineTo(x1, y1)
        path.lineTo(x2, y2)
        c.drawPath(path, paint)
    }
}

/** Simple rounded progress bar. */
class ProgressBarView(context: Context) : View(context) {
    var progress: Float = 0f
        set(v) { field = v.coerceIn(0f, 1f); invalidate() }
    var trackColor: Int = C.LINE
    var barColor: Int = C.PRIMARY
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val r = RectF()

    override fun onDraw(canvas: Canvas) {
        val h = height.toFloat()
        val rad = h / 2f
        p.color = trackColor
        r.set(0f, 0f, width.toFloat(), h)
        canvas.drawRoundRect(r, rad, rad, p)
        if (progress > 0f) {
            p.color = barColor
            val w = max(h, width * progress)
            if (layoutDirection == LAYOUT_DIRECTION_RTL) r.set(width - w, 0f, width.toFloat(), h)
            else r.set(0f, 0f, w, h)
            canvas.drawRoundRect(r, rad, rad, p)
        }
    }
}

/** Circular countdown ring. */
class RingView(context: Context) : View(context) {
    var progress: Float = 1f
        set(v) { field = v.coerceIn(0f, 1f); invalidate() }
    var ringColor: Int = C.PRIMARY
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val r = RectF()

    override fun onDraw(canvas: Canvas) {
        val sw = min(width, height) * 0.07f
        p.strokeWidth = sw
        val size = min(width, height) - sw
        val l = (width - size) / 2f
        val t = (height - size) / 2f
        r.set(l, t, l + size, t + size)
        p.color = withAlpha(ringColor, 50)
        canvas.drawArc(r, 0f, 360f, false, p)
        p.color = ringColor
        canvas.drawArc(r, -90f, 360f * progress, false, p)
    }
}

/** Minimal bar chart (used for weekly activity). */
class BarChartView(context: Context) : View(context) {
    private var values: List<Float> = emptyList()
    private var labels: List<String> = emptyList()
    private var highlight: Int = -1
    private val bar = Paint(Paint.ANTI_ALIAS_FLAG)
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        color = C.SUB
    }
    private val r = RectF()

    fun setData(values: List<Float>, labels: List<String>, highlight: Int) {
        this.values = values
        this.labels = labels
        this.highlight = highlight
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        if (values.isEmpty()) return
        val density = resources.displayMetrics.density
        text.textSize = 11f * resources.displayMetrics.scaledDensity
        val labelH = 22f * density
        val valueH = 16f * density
        val chartH = height - labelH - valueH
        val n = values.size
        val slot = width.toFloat() / n
        val bw = min(slot * 0.5f, 28f * density)
        val maxV = max(values.maxOrNull() ?: 0f, 1f)
        val rtl = layoutDirection == LAYOUT_DIRECTION_RTL
        for (i in 0 until n) {
            val idx = if (rtl) n - 1 - i else i
            val cx = slot * i + slot / 2f
            val v = values[idx]
            val h = if (v <= 0f) 4f * density else max(6f * density, chartH * v / maxV)
            r.set(cx - bw / 2f, valueH + chartH - h, cx + bw / 2f, valueH + chartH)
            bar.color = if (idx == highlight) C.PRIMARY else if (v > 0f) withAlpha(C.PRIMARY, 110) else C.LINE
            canvas.drawRoundRect(r, bw / 2f, bw / 2f, bar)
            if (v > 0f) {
                text.color = C.TEXT
                canvas.drawText(v.toInt().toString(), cx, valueH + chartH - h - 4f * density, text)
            }
            text.color = if (idx == highlight) C.PRIMARY else C.SUB
            canvas.drawText(labels.getOrElse(idx) { "" }, cx, height - 6f * density, text)
        }
    }
}

/** Minimal line chart (used for weight). */
class LineChartView(context: Context) : View(context) {
    private var values: List<Float> = emptyList()
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = C.PRIMARY
    }
    private val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = C.PRIMARY }
    private val grid = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = C.LINE }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = C.SUB }
    private val path = Path()

    fun setData(values: List<Float>) {
        this.values = values
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val d = resources.displayMetrics.density
        text.textSize = 11f * resources.displayMetrics.scaledDensity
        line.strokeWidth = 3f * d
        grid.strokeWidth = 1f * d
        val padL = 36f * d
        val padT = 12f * d
        val padB = 12f * d
        val w = width - padL - 12f * d
        val h = height - padT - padB
        if (values.isEmpty()) return
        var minV = values.minOrNull() ?: 0f
        var maxV = values.maxOrNull() ?: 0f
        if (maxV - minV < 2f) { minV -= 1f; maxV += 1f }
        for (k in 0..2) {
            val gy = padT + h * k / 2f
            canvas.drawLine(padL, gy, padL + w, gy, grid)
            val label = (maxV - (maxV - minV) * k / 2f)
            canvas.drawText(String.format(java.util.Locale.US, "%.1f", label), 0f, gy + 4f * d, text)
        }
        path.reset()
        val n = values.size
        for (i in 0 until n) {
            val x = if (n == 1) padL + w / 2f else padL + w * i / (n - 1).toFloat()
            val y = padT + h * (1f - (values[i] - minV) / (maxV - minV))
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            canvas.drawCircle(x, y, 4f * d, dot)
        }
        canvas.drawPath(path, line)
    }
}
