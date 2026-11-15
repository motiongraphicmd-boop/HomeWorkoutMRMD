package com.mrmd.homeworkout

import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

/** The workout player: ready countdown, exercise timer / reps, rest between exercises. */
class PlayerActivity : BaseActivity(), TextToSpeech.OnInitListener {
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

    private val handler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var tone: ToneGenerator? = null

    // views
    private lateinit var root: LinearLayout
    private lateinit var segBar: LinearLayout
    private lateinit var counterText: TextView
    private lateinit var phaseLabel: TextView
    private lateinit var figure: StickFigureView
    private lateinit var ring: RingView
    private lateinit var nameText: TextView
    private lateinit var bigText: TextView
    private lateinit var nextText: TextView
    private lateinit var mainBtn: TextView
    private lateinit var prevBtn: TextView
    private lateinit var nextBtn: TextView
    private lateinit var extraBtn: TextView

    private val ticker = object : Runnable {
        override fun run() {
            tick()
            if (!finished) handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        workout = Workouts.byId(intent.getStringExtra("id") ?: "")
        planId = intent.getStringExtra("plan")
        planDay = intent.getIntExtra("day", 0)
        buildUi()
        if (prefs.voice) tts = TextToSpeech(this, this)
        if (prefs.sound) {
            try {
                tone = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
            } catch (e: Exception) {
                tone = null
            }
        }
        startReady()
        handler.postDelayed(ticker, 1000L)
        AdsManager.ensureInit(this)
    }

    override fun onInit(status: Int) {
        val t = tts ?: return
        if (status == TextToSpeech.SUCCESS) {
            val loc = if (Lang.ar) Locale.forLanguageTag("ar") else Locale.US
            val r = t.setLanguage(loc)
            ttsReady = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
            if (ttsReady && phase == Phase.READY) speak(tr("Get ready. ", "استعد. ") + currentStep().ex.name)
        }
    }

    private fun speak(text: String) {
        if (!ttsReady || !prefs.voice) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "mrmd")
    }

    private fun beep(long: Boolean = false) {
        if (!prefs.sound) return
        try {
            tone?.startTone(if (long) ToneGenerator.TONE_PROP_BEEP2 else ToneGenerator.TONE_PROP_BEEP, if (long) 400 else 150)
        } catch (e: Exception) {
            // ignore
        }
    }

    private fun currentStep(): Step = workout.steps[index.coerceIn(0, workout.steps.size - 1)]

    // ---------------- UI ----------------

    private fun buildUi() {
        root = vbox()
        root.setBackgroundColor(C.WHITE)

        val top = hbox()
        top.pad(this, 16, 10)
        val close = tv("✕", 22f, C.TEXT, true, Gravity.CENTER)
        close.onClick { askQuit() }
        top.addView(close, lp(dp(40), dp(40)))
        counterText = tv("", 15f, C.SUB, true, Gravity.CENTER)
        top.addView(counterText, lp(0, WRAP, 1f))
        val sound = tv(if (prefs.voice) "🔊" else "🔇", 20f, C.TEXT, false, Gravity.CENTER)
        sound.onClick {
            prefs.voice = !prefs.voice
            sound.text = if (prefs.voice) "🔊" else "🔇"
            if (prefs.voice && tts == null) tts = TextToSpeech(this, this)
        }
        top.addView(sound, lp(dp(40), dp(40)))
        root.addView(top)

        segBar = hbox()
        root.addView(segBar, lp(MATCH, dp(6)).margins(this, 16, 0, 16, 0))

        phaseLabel = tv("", 15f, C.PRIMARY, true, Gravity.CENTER)
        root.addView(phaseLabel, lp().margins(this, 16, 14, 16, 0))

        val stage = FrameLayout(this)
        ring = RingView(this)
        stage.addView(ring, flp(MATCH, MATCH))
        figure = StickFigureView(this)
        figure.setPadding(dp(36), dp(36), dp(36), dp(36))
        stage.addView(figure, flp(MATCH, MATCH))
        root.addView(stage, lp(MATCH, 0, 1f).margins(this, 24, 8, 24, 8))

        nameText = tv("", 24f, C.TEXT, true, Gravity.CENTER)
        nameText.onClick { WorkoutDetailActivity.showExercise(this, currentStep().ex, C.PRIMARY) }
        root.addView(nameText, lp().margins(this, 16, 0, 16, 0))
        val how = tv(tr("How to do it? ⓘ", "طريقة الأداء ⓘ"), 13f, C.BLUE, false, Gravity.CENTER)
        how.onClick { WorkoutDetailActivity.showExercise(this, currentStep().ex, C.PRIMARY) }
        root.addView(how, lp().margins(this, 16, 4, 16, 0))

        bigText = tv("", 56f, C.TEXT, true, Gravity.CENTER)
        root.addView(bigText, lp().margins(this, 16, 4, 16, 0))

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
        window.statusBarColor = C.WHITE
    }

    private var figureEx: Exercise? = null

    private fun setFigure(ex: Exercise) {
        if (figureEx !== ex) {
            figureEx = ex
            figure.setExercise(ex)
        }
    }

    private fun updateSegments() {
        segBar.removeAllViews()
        for (i in workout.steps.indices) {
            val v = View(this)
            val color = when {
                completed[i] -> C.PRIMARY
                i == index -> withAlpha(C.PRIMARY, 110)
                else -> C.LINE
            }
            v.background = rounded(color, dp(3).toFloat())
            segBar.addView(v, lp(0, MATCH, 1f).margins(this, 2, 0, 2, 0))
        }
    }

    private fun render() {
        val step = currentStep()
        counterText.text = tr("Exercise ${index + 1}/${workout.steps.size}", "التمرين ${index + 1}/${workout.steps.size}")
        updateSegments()
        when (phase) {
            Phase.READY -> {
                root.setBackgroundColor(C.WHITE)
                phaseLabel.text = tr("GET READY", "استعد")
                phaseLabel.setTextColor(C.PRIMARY)
                setFigure(step.ex)
                figure.figureColor = C.PRIMARY
                ring.ringColor = C.PRIMARY
                ring.progress = remaining / phaseTotal.toFloat()
                nameText.text = step.ex.name
                bigText.text = remaining.toString()
                nextText.text = step.amountText
                mainBtn.text = tr("Start now", "ابدأ الآن")
                extraBtn.visibility = View.GONE
            }
            Phase.WORK -> {
                root.setBackgroundColor(C.WHITE)
                phaseLabel.text = if (paused) tr("PAUSED", "متوقف مؤقتًا") else tr("GO!", "انطلق!")
                phaseLabel.setTextColor(if (paused) C.SUB else C.PRIMARY)
                setFigure(step.ex)
                figure.figureColor = C.PRIMARY
                ring.ringColor = C.PRIMARY
                nameText.text = step.ex.name
                if (step.ex.type == ExType.TIME) {
                    bigText.text = fmtTime(remaining)
                    ring.progress = remaining / phaseTotal.toFloat()
                    mainBtn.text = if (paused) tr("Resume", "استئناف") else tr("Pause", "إيقاف مؤقت")
                } else {
                    bigText.text = "x${step.amount}"
                    ring.progress = 1f
                    mainBtn.text = tr("Done ✓", "تم ✓")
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
                figure.figureColor = C.BLUE
                ring.ringColor = C.BLUE
                ring.progress = remaining / phaseTotal.toFloat()
                nameText.text = tr("Next: ", "التالي: ") + step.ex.name
                bigText.text = fmtTime(remaining)
                nextText.text = step.amountText + "  ·  " + tr("Exercise ${index + 1}/${workout.steps.size}", "التمرين ${index + 1}/${workout.steps.size}")
                mainBtn.text = tr("Skip", "تخطي")
                extraBtn.visibility = View.VISIBLE
                extraBtn.text = "+20s"
            }
        }
        figure.paused = paused
        prevBtn.alpha = if (index > 0) 1f else 0.3f
    }

    // ---------------- Logic ----------------

    private fun startReady() {
        phase = Phase.READY
        remaining = prefs.readySec
        phaseTotal = remaining.coerceAtLeast(1)
        render()
    }

    private fun startWork() {
        phase = Phase.WORK
        paused = false
        workElapsed = 0
        val step = currentStep()
        remaining = if (step.ex.type == ExType.TIME) step.amount else 0
        phaseTotal = remaining.coerceAtLeast(1)
        beep(true)
        val amount = if (step.ex.type == ExType.TIME) tr("${step.amount} seconds", "${step.amount} ثانية")
        else tr("${step.amount} times", "${step.amount} مرة")
        speak(step.ex.name + ", " + amount)
        render()
    }

    private fun startRest() {
        phase = Phase.REST
        paused = false
        remaining = prefs.restSec
        phaseTotal = remaining.coerceAtLeast(1)
        speak(tr("Rest. Next: ", "استراحة. التمرين التالي: ") + currentStep().ex.name)
        render()
    }

    private fun tick() {
        if (finished || paused) return
        totalSeconds++
        when (phase) {
            Phase.READY -> {
                remaining--
                if (remaining in 1..3) { beep(); speak(remaining.toString()) }
                if (remaining <= 0) startWork() else render()
            }
            Phase.WORK -> {
                workElapsed++
                if (currentStep().ex.type == ExType.TIME) {
                    remaining--
                    if (remaining in 1..3) beep()
                    if (remaining == (phaseTotal / 2) && phaseTotal >= 20) speak(tr("Half way", "نصف الوقت"))
                    if (remaining <= 0) completeExercise() else render()
                }
            }
            Phase.REST -> {
                remaining--
                if (remaining in 1..3) { beep(); speak(remaining.toString()) }
                if (remaining <= 0) startWork() else render()
            }
        }
    }

    private fun completeExercise() {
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

    private fun mainAction() {
        when (phase) {
            Phase.READY -> startWork()
            Phase.WORK -> {
                if (currentStep().ex.type == ExType.TIME) {
                    paused = !paused
                    render()
                } else {
                    completeExercise()
                }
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
            Phase.WORK -> {
                paused = !paused
                render()
            }
            else -> {}
        }
    }

    private fun skip() {
        if (phase == Phase.WORK) {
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
        paused = true
        render()
        dialog()
            .setTitle(tr("Quit workout?", "إنهاء التمرين؟"))
            .setMessage(tr("Your progress in this workout will be lost.", "سيضيع تقدّمك في هذا التمرين."))
            .setPositiveButton(tr("Quit", "إنهاء")) { _, _ -> finish() }
            .setNegativeButton(tr("Continue", "متابعة")) { _, _ ->
                paused = wasPaused
                render()
            }
            .setOnCancelListener {
                paused = wasPaused
                render()
            }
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
        speak(tr("Congratulations! Workout complete.", "مبروك! أكملت التمرين."))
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
        AdsManager.showInterstitial(this) {
            startActivity(i)
            finish()
        }
    }

    override fun onPause() {
        super.onPause()
        if (!finished && phase == Phase.WORK && currentStep().ex.type == ExType.TIME && !paused) {
            paused = true
            render()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        tts?.stop()
        tts?.shutdown()
        tone?.release()
        super.onDestroy()
    }
}
