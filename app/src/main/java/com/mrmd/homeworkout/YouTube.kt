package com.mrmd.homeworkout

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import java.net.HttpURLConnection
import java.net.URL

/**
 * Videos from the Mr MD عربي YouTube channel.
 * To add or change a video: edit the list below (key = section, then the video id from the link
 * https://www.youtube.com/watch?v=VIDEO_ID). A section without a video shows no button.
 */
object YouTube {
    class Video(val id: String, val titleEn: String, val titleAr: String) {
        val title: String get() = tr(titleEn, titleAr)
    }

    private val videos: Map<String, Video> = mapOf(
        // body sections
        "cat:CHEST" to Video("7lb7xhOfvMQ", "Small chest? These 3 exercises will change its shape", "صدر نحيف؟ هذه الـ3 تمارين تغيّر شكله بالكامل"),
        "cat:ARMS" to Video("VW9W5GfY5So", "Bigger arms at home: 4 moves, no equipment", "تمارين تضخيم الذراع في المنزل: 4 حركات بدون أجهزة"),
        "cat:LEGS" to Video("OVFa3-z8DdU", "The 4 exercises you need for stronger legs (at home)", "التمارين الأربعة التي تحتاجها لإبراز عضلات الأرجل (من المنزل)"),
        "cat:ABS" to Video("9-AcPvHjdok", "7 home exercises to lose belly fat (no equipment)", "7 تمارين منزلية للتخلص من دهون البطن (بدون معدات)"),
        "cat:FULL_BODY" to Video("IAHHip9LTrE", "6 exercises that build muscle faster than weights", "6 تمارين تبني عضلات أسرع من رفع الأوزان"),
        // challenges, skills, calisthenics
        "sc_plank" to Video("TtswS9A-V0U", "What happens if you hold a plank 1 minute every day?", "ماذا يحدث لجسمك إذا ثبّتّ بلانك دقيقة كل يوم؟ (أسبوع بأسبوع)"),
        "skill:planche" to Video("_jNhDqppjpw", "I'll prove you can learn the planche as a beginner!", "سأثبت لك أنك تستطيع تعلم البلانش حتى لو كنت مبتدئًا!"),
        "cali" to Video("PpOH-34GXcs", "The only 3 exercises that built my V-shape (at home)", "التمارين الثلاثة الوحيدة التي ساعدتني في نحت جسمي على شكل حرف V (في المنزل)")
    )

    /** The video for a workout id (cat:ABS:1, sc:sc_plank:3, cali:..., skill:planche:2). */
    fun forWorkout(workoutId: String): Video? {
        val p = workoutId.split(":")
        val key = when (p.getOrNull(0)) {
            "cat" -> "cat:" + p.getOrElse(1) { "" }
            "sc" -> p.getOrElse(1) { "" }
            "cali" -> "cali"
            "skill" -> "skill:" + p.getOrElse(1) { "" }
            else -> return null
        }
        return videos[key]
    }

    fun forSkill(skillId: String): Video? = videos["skill:$skillId"]

    fun open(context: Context, v: Video) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=" + v.id)))
        } catch (e: Exception) {
            // no app can open the link
        }
    }

    private val cache = HashMap<String, Bitmap>()
    private val main = Handler(Looper.getMainLooper())

    private fun loadThumb(id: String, into: ImageView) {
        cache[id]?.let { into.setImageBitmap(it); return }
        Thread {
            try {
                val c = URL("https://i.ytimg.com/vi/$id/hqdefault.jpg").openConnection() as HttpURLConnection
                c.connectTimeout = 8000
                c.readTimeout = 8000
                val bmp = c.inputStream.use { BitmapFactory.decodeStream(it) }
                c.disconnect()
                if (bmp != null) main.post {
                    cache[id] = bmp
                    into.setImageBitmap(bmp)
                }
            } catch (e: Exception) {
                // offline: the card stays without picture
            }
        }.start()
    }

    /** "Watch on YouTube" card with the video picture. */
    fun card(a: BaseActivity, v: Video): View {
        val c = a.hbox()
        c.background = ripple(rounded(C.CARD, a.dp(16).toFloat()))
        c.pad(a, 10)
        val box = FrameLayout(a)
        box.background = rounded(0xFF000000.toInt(), a.dp(10).toFloat())
        box.clipToOutline = true
        val img = ImageView(a)
        img.scaleType = ImageView.ScaleType.CENTER_CROP
        box.addView(img, flp(MATCH, MATCH))
        val play = a.tv("▶", 16f, C.WHITE, true, Gravity.CENTER)
        play.background = rounded(0xFFFF0033.toInt(), a.dp(8).toFloat())
        box.addView(play, flp(a.dp(36), a.dp(26), Gravity.CENTER))
        c.addView(box, lp(a.dp(112), a.dp(63)))
        val t = a.vbox()
        t.addView(a.tv(tr("Watch on YouTube", "شاهد الشرح على يوتيوب"), 12f, 0xFFFF4D6A.toInt(), true))
        val title = a.tv(v.title, 14f, C.TEXT, true)
        title.maxLines = 2
        title.ellipsize = android.text.TextUtils.TruncateAt.END
        t.addView(title, lp().margins(a, 0, 2, 0, 0))
        t.addView(a.tv("Mr MD عربي", 12f, C.SUB), lp().margins(a, 0, 2, 0, 0))
        c.addView(t, lp(0, WRAP, 1f).margins(a, 12, 0, 0, 0))
        c.onClick { open(a, v) }
        loadThumb(v.id, img)
        return c
    }
}
