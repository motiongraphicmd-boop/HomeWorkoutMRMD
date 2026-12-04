package com.mrmd.homeworkout

import android.content.Context
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView

/**
 * Finds the MD character media of an exercise:
 *  - video: res/raw/ex_<id>.mp4
 *  - thumbnail: res/drawable-nodpi/thumb_<id>.webp
 * Stages that use exactly the same movement share one video (aliases below).
 */
object Media {
    private val alias = mapOf(
        "sk_pull_up_7" to "sk_pull_up_6",
        "sk_muscle_up_1" to "sk_pull_up_6",
        "sk_dips_5" to "sk_dips_4",
        "sk_dips_6" to "sk_dips_4",
        "sk_l_sit_6" to "sk_l_sit_5",
        "sk_handstand_7" to "sk_handstand_6",
        "sk_pistol_6" to "sk_pistol_5",
        "sk_handstand_3" to "sk_handstand_2",
        "sk_hspu_3" to "sk_handstand_2",
        "sk_one_arm_pushup_1" to "wide_pushups"
    )

    fun mediaId(ex: Exercise): String = alias[ex.id] ?: ex.id

    fun video(context: Context, ex: Exercise): Int =
        context.resources.getIdentifier("ex_" + mediaId(ex), "raw", context.packageName)

    fun thumb(context: Context, ex: Exercise): Int =
        context.resources.getIdentifier("thumb_" + mediaId(ex), "drawable", context.packageName)

    fun drawable(context: Context, name: String): Int =
        context.resources.getIdentifier(name, "drawable", context.packageName)
}

/** Exercise icon for lists: the MD character picture, or the animated figure if there is no video yet. */
fun Context.exerciseIcon(ex: Exercise, color: Int): View {
    val box = FrameLayout(this)
    val res = Media.thumb(this, ex)
    if (res != 0) {
        box.background = rounded(0xFF000000.toInt(), dp(14).toFloat())
        box.clipToOutline = true
        val img = ImageView(this)
        img.scaleType = ImageView.ScaleType.CENTER_CROP
        img.setImageResource(res)
        box.addView(img, flp(MATCH, MATCH))
    } else {
        box.background = rounded(withAlpha(color, 30), dp(14).toFloat())
        val fig = StickFigureView(this)
        fig.figureColor = color
        fig.setExercise(ex)
        fig.setPadding(dp(5), dp(5), dp(5), dp(5))
        box.addView(fig, flp(MATCH, MATCH))
    }
    return box
}

/**
 * Puts an optional background picture (res/drawable-nodpi/bg_<name>.webp) behind [content],
 * darkened so the text stays readable. Without the picture, [content] is returned as it is.
 */
fun Context.withBackground(name: String, content: View, heightDp: Int = 0): View {
    val res = Media.drawable(this, "bg_$name")
    if (res == 0) return content
    val box = FrameLayout(this)
    val img = ImageView(this)
    img.scaleType = ImageView.ScaleType.CENTER_CROP
    img.setImageResource(res)
    box.addView(img, flp(MATCH, MATCH))
    val shade = View(this)
    shade.background = android.graphics.drawable.GradientDrawable(
        android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
        intArrayOf(0x66000000, 0xCC0E0F12.toInt())
    )
    box.addView(shade, flp(MATCH, MATCH))
    box.addView(content, flp(MATCH, if (heightDp > 0) MATCH else WRAP))
    if (heightDp > 0) box.minimumHeight = dp(heightDp)
    return box
}
