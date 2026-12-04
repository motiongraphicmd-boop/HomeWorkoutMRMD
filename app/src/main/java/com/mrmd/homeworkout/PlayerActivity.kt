package com.mrmd.homeworkout

import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/** The workout player: ready countdown, exercise timer / reps, rest, voice coach (normal or Sport & Dhikr). */
class PlayerActivity : BaseActivity() {
    private enum class Phase { READY, WORK, REST }

    private lateinit var workout: Workout
    private var planId: String? = null
    private var planDay = 0

    private var index = 0
    private var phase = Phase.READY
    private var remaining = 0
    private var phaseTotal = 1
    private var workElapsed = 0
    private var paused = false
    private var finished = false
    private var totalSeconds = 0
    private val workSeconds = IntArray(64)
    private val completed = BooleanArray(64)
    private var beats = 0
    private var firstReady = true

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var voice: Voice
    private var tone: ToneGenerator? = null

    // views
    private lateinit var root: LinearLayout
    private lateinit var segBar: LinearLayout
    private lateinit var counterText: TextView
    private lateinit var modeBtn: TextView
    private lateinit var phaseLabel: TextView
    private lateinit var figure: ExerciseVisual
    private lateinit var ring: RingView
    private lateinit var nameText: TextView
    private lateinit var noteText: TextView
    private lateinit var bigText: TextView
    private lateinit var nextText: TextView
    private lateinit var mainBtn: TextView
    private lateinit var prevBtn: TextView
    private lateinit var nextBtn: TextView
    private lateinit var extraBtn: TextView
    private var figureEx: Exercise? = null

    private val ticker = object : Runnable {
        override fun run() {
            tick()
            if (!finished) handler.postDelayed(this, 1000L)
        }
    }

    private val beatRunnable = object : Runnable {
        override fun run() {
            onBeat()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        workout = Workouts.byId(intent.getStringExtra("id") ?: "")
        planId = intent.getStringExtra("plan")
        planDay = intent.getIntExtra("day", 0)
        voice = Voice(this, prefs)
        voice.preloadNames(workout.steps.map { it.ex })
        buildUi()
        if (prefs.sound) {
            tone = try {
                ToneGenerator(AudioManager.STREAM_MUSIC, 70)
            } catch (e: Exception) {
                null
            }
        }
        // give the sound clips a moment to load before the first announcement
        handler.postDelayed({ if (!finished) startReady() }, 400L)
        handler.postDelayed(ticker, 1400L)
        AdsManager.ensureInit(this)
    }

    private fun beep(long: Boolean = false) {
        if (!prefs.sound) return
        try {
            tone?.startTone(if (long) ToneGenerator.TONE_PROP_BEEP2 else ToneGenerator.TONE_PROP_BEEP, if (long) 350 else 120)
        } catch (e: Exception) {
            // ignore
        }
    }

    private fun currentStep(): Step = workout.steps[index.coerceIn(0, workout.steps.size - 1)]

    // ---------------- UI ----------------

    private fun buildUi() {
        root = vbox()
        root.setBackgroundColor(C.CARD)

        val top = hbox()
        top.pad(this, 16, 10)
        val close = tv("✕", 22f, C.TEXT, true, Gravity.CENTER)
        close.onClick { askQuit() }
        top.addView(close, lp(dp(40), dp(40)))
        counterText = tv("", 15f, C.SUB, true, Gravity.CENTER)
        top.addView(counterText, lp(0, WRAP, 1f))
        modeBtn = tv("", 13f, C.PRIMARY, true, Gravity.CENTER)
        modeBtn.background = ripple(rounded(C.PRIMARY_LIGHT, dp(16).toFloat()))
        modeBtn.pad(this, 10, 6)
        modeBtn.onClick { toggleMode() }
        top.addView(modeBtn, lp(WRAP, WRAP))
        val sound = tv(if (prefs.voice) "🔊" else "🔇", 20f, C.TEXT, false, Gravity.CENTER)
        sound.onClick {
            prefs.voice = !prefs.voice
            sound.text = if (prefs.voice) "🔊" else "🔇"
            if (!prefs.voice) voice.stop()
        }
        top.addView(sound, lp(dp(40), dp(40)))
        root.addView(top)
        updateModeButton()

        segBar = hbox()
        root.addView(segBar, lp(MATCH, dp(6)).margins(this, 16, 0, 16, 0))

        phaseLabel = tv("", 15f, C.PRIMARY, true, Gravity.CENTER)
        root.addView(phaseLabel, lp().margins(this, 16, 12, 16, 0))

        val stage = FrameLayout(this)
        ring = RingView(this)
        stage.addView(ring, flp(MATCH, MATCH))
        figure = ExerciseVisual(this)
        figure.setFigurePadding(dp(36))
        figure.onVideoReady = { if (phase == Phase.WORK) scheduleBeats(true) }
        stage.addView(figure, flp(MATCH, MATCH))
        root.addView(stage, lp(MATCH, 0, 1f).margins(this, 20, 8, 20, 8))

        nameText = tv("", 24f, C.TEXT, true, Gravity.CENTER)
        nameText.onClick { WorkoutDetailActivity.showExercise(this, currentStep().ex, C.PRIMARY) }
        root.addView(nameText, lp().margins(this, 16, 0, 16, 0))
        val how = tv(tr("How to do it? ⓘ", "طريقة الأداء ⓘ"), 13f, C.BLUE, false, Gravity.CENTER)
        how.onClick { WorkoutDetailActivity.showExercise(this, currentStep().ex, C.PRIMARY) }
        root.addView(how, lp().margins(this, 16, 4, 16, 0))
        noteText = tv("", 13f, C.NOTE_TEXT, false, Gravity.CENTER)
        root.addView(noteText, lp().margins(this, 24, 4, 24, 0))

        bigText = tv("", 54f, C.TEXT, true, Gravity.CENTER)
        root.addView(bigText, lp().margins(this, 16, 2, 16, 0))

        nextText = tv("", 14f, C.SUB, false, Gravity.CENTER)
        root.addView(nextText, lp().margins(this, 16, 0, 16, 12))

        val controls = hbox()
        controls.gravity = Gravity.CENTER
        prevBtn = tv("⏮", 26f, C.TEXT, false, Gravity.CENTER)
        prevBtn.onClick { previous() }
        nextBtn = tv("⏭", 26f, C.TEXT, false, Gravity.CENTER)
        nextBtn.onClick { skip() }
        mainBtn = button("") { mainAction() }
        controls.addView(prevBtn, lp(dp(64), dp(56)))
        controls.addView(mainBtn, lp(0, WRAP, 1f).margins(this, 8, 0, 8, 0))
        controls.addView(nextBtn, lp(dp(64), dp(56)))
        root.addView(controls, lp().margins(this, 16, 0, 16, 8))

        extraBtn = outlineButton("") { extraAction() }
        root.addView(extraBtn, lp(WRAP, WRAP).also { it.gravity = Gravity.CENTER_HORIZONTAL }.margins(this, 0, 0, 0, 16))

        setRoot(root)
        window.statusBarColor = C.BG
    }

    private fun updateModeButton() {
        modeBtn.text = if (prefs.voiceMode == 1) tr("📿 Sport & Dhikr", "📿 رياضة وذكر") else tr("🔢 Normal", "🔢 عادي")
    }

    private fun toggleMode() {
        prefs.voiceMode = if (prefs.voiceMode == 1) 0 else 1
        updateModeButton()
        voice.stop()
        Toast.makeText(
            this,
            if (prefs.voiceMode == 1) tr("Sport & Dhikr mode", "وضع رياضة وذكر") else tr("Normal mode", "الوضع العادي"),
            Toast.LENGTH_SHORT
        ).show()
        if (phase == Phase.WORK) scheduleBeats(false)
    }

    private fun setFigure(ex: Exercise) {
        if (figureEx !== ex) {
            figureEx = ex
            figure.setExercise(ex)
        }
    }

    private fun updateSegments() {
        if (segBar.childCount != workout.steps.size) {
            segBar.removeAllViews()
            for (i in workout.steps.indices) segBar.addView(View(this), lp(0, MATCH, 1f).margins(this, 2, 0, 2, 0))
        }
        for (i in workout.steps.indices) {
            val color = when {
                completed[i] -> C.PRIMARY
                i == index -> withAlpha(C.PRIMARY, 110)
                else -> C.LINE
            }
            segBar.getChildAt(i).background = rounded(color, dp(3).toFloat())
        }
    }

    private fun repsTarget(step: Step): Int = if (step.ex.type == ExType.REPS) step.amount else 0

    private fun render() {
        val step = currentStep()
        counterText.text = tr("${index + 1}/${workout.steps.size}", "${index + 1}/${workout.steps.size}")
        updateSegments()
        noteText.visibility = View.GONE
        when (phase) {
            Phase.READY -> {
                root.setBackgroundColor(C.CARD)
                phaseLabel.text = tr("GET READY", "استعد")
                phaseLabel.setTextColor(C.PRIMARY)
                setFigure(step.ex)
                figure.setColor(C.PRIMARY)
                ring.ringColor = C.PRIMARY
                ring.progress = remaining / phaseTotal.toFloat()
                nameText.text = step.ex.name
                bigText.text = remaining.toString()
                nextText.text = step.amountText
                mainBtn.text = tr("Start now", "ابدأ الآن")
                extraBtn.visibility = View.GONE
                if (index == 0) {
                    val notes = workout.equipmentNotes()
                    if (notes.isNotEmpty()) {
                        noteText.text = "ℹ️ " + tr("Note: ", "ملاحظة: ") + notes.joinToString(" ")
                        noteText.visibility = View.VISIBLE
                    }
                }
            }
            Phase.WORK -> {
                root.setBackgroundColor(C.CARD)
                phaseLabel.text = if (paused) tr("PAUSED", "متوقف مؤقتًا") else tr("GO!", "انطلق!")
                phaseLabel.setTextColor(if (paused) C.SUB else C.PRIMARY)
                setFigure(step.ex)
                figure.setColor(C.PRIMARY)
                ring.ringColor = C.PRIMARY
                nameText.text = step.ex.name
                if (step.ex.type == ExType.TIME) {
                    bigText.text = fmtTime(remaining)
                    ring.progress = remaining / phaseTotal.toFloat()
                    mainBtn.text = if (paused) tr("Resume", "استئناف") else tr("Pause", "إيقاف مؤقت")
                } else {
                    val target = repsTarget(step)
                    val shown = beats.coerceAtMost(target)
                    bigText.text = if (shown > 0) "$shown / $target" else "x$target"
                    ring.progress = if (target > 0) shown / target.toFloat() else 1f
                    mainBtn.text = if (beats >= target) tr("Done ✓ Next", "تم ✓ التالي") else tr("Done ✓", "تم ✓")
                }
                nextText.text = if (index + 1 < workout.steps.size)
                    tr("Next: ", "التالي: ") + workout.steps[index + 1].ex.name
                else tr("Last exercise!", "آخر تمرين!")
                extraBtn.visibility = if (step.ex.type == ExType.REPS) View.VISIBLE else View.GONE
                extraBtn.text = if (paused) tr("Resume", "استئناف") else tr("Pause", "إيقاف مؤقت")
            }
            Phase.REST -> {
                root.setBackgroundColor(C.REST_BG)
                phaseLabel.text = tr("REST", "استراحة")
                phaseLabel.setTextColor(C.BLUE)
                setFigure(step.ex)
                figure.setColor(C.BLUE)
                ring.ringColor = C.BLUE
                ring.progress = remaining / phaseTotal.toFloat()
                nameText.text = tr("Next: ", "التالي: ") + step.ex.name
                bigText.text = fmtTime(remaining)
                nextText.text = step.amountText + "  ·  " + "${index + 1}/${workout.steps.size}"
                mainBtn.text = tr("Skip", "تخطي")
                extraBtn.visibility = View.VISIBLE
                extraBtn.text = "+20s"
            }
        }
        figure.paused = paused
        prevBtn.alpha = if (index > 0) 1f else 0.3f
    }

    // ---------------- Beats: one per movement, synced with the video ----------------

    private fun beatIntervalMs(): Long {
        val ex = currentStep().ex
        if (ex.hold) return 4000L
        val video = figure.videoDurationMs
        val ms = if (video > 0) video / 2L else ex.cycleMs * 2
        return ms.coerceIn(800L, 5000L)
    }

    private fun scheduleBeats(resetVideo: Boolean) {
        handler.removeCallbacks(beatRunnable)
        if (phase != Phase.WORK || paused || finished) return
        if (resetVideo) figure.restart()
        val ex = currentStep().ex
        if (ex.hold && !voice.dhikrMode) return
        handler.postDelayed(beatRunnable, beatIntervalMs())
    }

    private fun onBeat() {
        if (phase != Phase.WORK || paused || finished) return
        val step = currentStep()
        if (step.ex.type == ExType.REPS) {
            val target = repsTarget(step)
            if (beats >= target) return
            beats++
            voice.beat(beats, true, beatIntervalMs(), false)
            if (beats == target / 2 && target >= 10) handler.postDelayed({ voice.keepGoing() }, 900)
            render()
            if (beats >= target) {
                handler.postDelayed({ if (phase == Phase.WORK && !paused) beep(true) }, 600)
                return
            }
        } else {
            // timed: no counting during the final countdown
            if (remaining <= 3) return
            beats++
            voice.beat(beats, !step.ex.hold, beatIntervalMs(), step.ex.hold)
        }
        handler.postDelayed(beatRunnable, beatIntervalMs())
    }

    // ---------------- Logic ----------------

    private fun startReady() {
        phase = Phase.READY
        remaining = prefs.readySec
        phaseTotal = remaining.coerceAtLeast(1)
        render()
        voice.getReady(currentStep().ex, firstReady)
        firstReady = false
    }

    private fun startWork() {
        phase = Phase.WORK
        paused = false
        workElapsed = 0
        beats = 0
        val step = currentStep()
        remaining = if (step.ex.type == ExType.TIME) step.amount else 0
        phaseTotal = remaining.coerceAtLeast(1)
        beep(true)
        voice.start(index == workout.steps.size - 1)
        render()
        scheduleBeats(true)
    }

    private fun startRest() {
        handler.removeCallbacks(beatRunnable)
        phase = Phase.REST
        paused = false
        remaining = prefs.restSec
        phaseTotal = remaining.coerceAtLeast(1)
        voice.rest(currentStep().ex)
        render()
    }

    private fun tick() {
        if (finished || paused) return
        totalSeconds++
        when (phase) {
            Phase.READY -> {
                remaining--
                if (remaining in 1..3) { beep(); voice.countdown(remaining) }
                if (remaining <= 0) startWork() else render()
            }
            Phase.WORK -> {
                workElapsed++
                if (currentStep().ex.type == ExType.TIME) {
                    remaining--
                    if (remaining in 1..3) { beep(); voice.countdown(remaining) }
                    if (phaseTotal >= 30 && remaining == 10) voice.tenSeconds()
                    else if (phaseTotal >= 20 && remaining == phaseTotal / 2) voice.half()
                    if (remaining <= 0) completeExercise() else render()
                }
            }
            Phase.REST -> {
                remaining--
                if (remaining in 1..3) { beep(); voice.countdown(remaining) }
                else if (remaining > 3) voice.restFiller(remaining)
                if (remaining <= 0) startWork() else render()
            }
        }
    }

    private fun completeExercise() {
        handler.removeCallbacks(beatRunnable)
        if (index < workSeconds.size) {
            workSeconds[index] = workElapsed
            completed[index] = true
        }
        if (index >= workout.steps.size - 1) {
            finishWorkout()
        } else {
            index++
            startRest()
        }
    }

    private fun setPaused(p: Boolean) {
        paused = p
        if (p) {
            handler.removeCallbacks(beatRunnable)
            voice.stop()
        } else if (phase == Phase.WORK) {
            scheduleBeats(false)
        }
        render()
    }

    private fun mainAction() {
        when (phase) {
            Phase.READY -> startWork()
            Phase.WORK -> {
                if (currentStep().ex.type == ExType.TIME) setPaused(!paused) else completeExercise()
            }
            Phase.REST -> startWork()
        }
    }

    private fun extraAction() {
        when (phase) {
            Phase.REST -> {
                remaining += 20
                phaseTotal += 20
                render()
            }
            Phase.WORK -> setPaused(!paused)
            else -> {}
        }
    }

    private fun skip() {
        if (phase == Phase.WORK) {
            handler.removeCallbacks(beatRunnable)
            if (index < workSeconds.size) workSeconds[index] = workElapsed
            if (index >= workout.steps.size - 1) {
                finishWorkout()
            } else {
                index++
                startRest()
            }
        } else {
            startWork()
        }
    }

    private fun previous() {
        if (index <= 0) return
        index--
        startWork()
    }

    private fun askQuit() {
        val wasPaused = paused
        setPaused(true)
        dialog()
            .setTitle(tr("Quit workout?", "إنهاء التمرين؟"))
            .setMessage(tr("Your progress in this workout will be lost.", "سيضيع تقدّمك في هذا التمرين."))
            .setPositiveButton(tr("Quit", "إنهاء")) { _, _ -> finish() }
            .setNegativeButton(tr("Continue", "متابعة")) { _, _ -> setPaused(wasPaused) }
            .setOnCancelListener { setPaused(wasPaused) }
            .show()
    }

    override fun handleBack(): Boolean {
        askQuit()
        return true
    }

    private fun finishWorkout() {
        if (finished) return
        finished = true
        handler.removeCallbacks(ticker)
        handler.removeCallbacks(beatRunnable)
        voice.finished()
        val weight = prefs.weightKg
        var kcal = 0.0
        var doneCount = 0
        for (i in workout.steps.indices) {
            if (i >= workSeconds.size) break
            val secs = workSeconds[i]
            if (secs > 0) doneCount++
            kcal += workout.steps[i].ex.met * weight * secs / 3600.0
        }
        val duration = totalSeconds.coerceAtLeast(1)
        prefs.addHistory(
            HistoryItem(System.currentTimeMillis(), workout.id, workout.titleEn, workout.titleAr, duration, kcal, doneCount)
        )
        val pid = planId
        if (pid != null && planDay > 0 && prefs.planDone(pid) < planDay) {
            prefs.setPlanDone(pid, planDay)
        }
        val i = Intent(this, ResultActivity::class.java)
        i.putExtra("title_en", workout.titleEn)
        i.putExtra("title_ar", workout.titleAr)
        i.putExtra("duration", duration)
        i.putExtra("kcal", kcal)
        i.putExtra("count", doneCount)
        i.putExtra("color", workout.color)
        i.putExtra("dhikr", voice.dhikrCount)
        // let the final sentence play before the ad
        handler.postDelayed({
            if (isFinishing || isDestroyed) return@postDelayed
            AdsManager.showInterstitial(this) {
                startActivity(i)
                finish()
            }
        }, (voice.remainingMs() + 3000L).coerceIn(2500L, 7000L))
    }

    override fun onPause() {
        super.onPause()
        if (!finished && phase == Phase.WORK && !paused) setPaused(true)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        voice.release()
        tone?.release()
        figure.release()
        super.onDestroy()
    }
}
