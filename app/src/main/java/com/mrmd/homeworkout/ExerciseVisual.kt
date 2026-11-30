package com.mrmd.homeworkout

import android.content.Context
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.VideoView

/**
 * Shows the MD character video of an exercise if it exists
 * (file app/src/main/res/raw/ex_<exercise id>.mp4), otherwise the animated stick figure.
 */
class ExerciseVisual(context: Context) : FrameLayout(context) {
    val figure = StickFigureView(context)
    private var video: VideoView? = null
    private var current: Exercise? = null
    private var hasVideo = false

    /** Length of one loop of the current video in ms (0 if no video). */
    var videoDurationMs: Int = 0
        private set
    var onVideoReady: ((Int) -> Unit)? = null
    private val darkBg = rounded(0xFF000000.toInt(), context.resources.displayMetrics.density * 20f)

    fun hasVideo(): Boolean = hasVideo

    /** Restart the video from the beginning (to sync with counting). */
    fun restart() {
        val vv = video ?: return
        if (!hasVideo) return
        vv.seekTo(0)
        if (!paused) vv.start()
    }

    var paused: Boolean = false
        set(v) {
            field = v
            figure.paused = v
            val vv = video ?: return
            if (!hasVideo) return
            if (v) vv.pause() else vv.start()
        }

    init {
        addView(figure, LayoutParams(MATCH, MATCH))
    }

    fun setColor(color: Int) {
        figure.figureColor = color
    }

    fun setFigurePadding(px: Int) {
        figure.setPadding(px, px, px, px)
    }

    fun setExercise(ex: Exercise) {
        if (current === ex) return
        current = ex
        figure.setExercise(ex)
        val resId = videoRes(context, ex)
        if (resId == 0) {
            showFigure()
            return
        }
        val vv = video ?: createVideo()
        hasVideo = true
        videoDurationMs = 0
        background = darkBg
        vv.visibility = View.VISIBLE
        figure.visibility = View.INVISIBLE
        vv.setVideoURI(Uri.parse("android.resource://" + context.packageName + "/" + resId))
        if (!paused) vv.start()
    }

    private fun showFigure() {
        hasVideo = false
        videoDurationMs = 0
        background = null
        video?.stopPlayback()
        video?.visibility = View.GONE
        figure.visibility = View.VISIBLE
    }

    private fun createVideo(): VideoView {
        val vv = VideoView(context)
        if (Build.VERSION.SDK_INT >= 26) {
            // do not stop the user's music
            vv.setAudioFocusRequest(AudioManager.AUDIOFOCUS_NONE)
        }
        vv.setOnPreparedListener { mp ->
            mp.isLooping = true
            mp.setVolume(0f, 0f)
            videoDurationMs = mp.duration
            onVideoReady?.invoke(mp.duration)
            if (!paused) vv.start()
        }
        vv.setOnErrorListener { _, _, _ ->
            showFigure()
            true
        }
        addView(vv, LayoutParams(WRAP, WRAP, Gravity.CENTER))
        video = vv
        return vv
    }

    fun release() {
        video?.stopPlayback()
    }

    companion object {
        fun videoRes(context: Context, ex: Exercise): Int =
            context.resources.getIdentifier("ex_" + ex.id, "raw", context.packageName)
    }
}
