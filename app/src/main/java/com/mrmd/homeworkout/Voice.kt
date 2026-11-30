package com.mrmd.homeworkout

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * The voice coach.
 * Plays the recorded clips from app/src/main/res/raw (v_*, n_*, d_*, dm_*, name_*).
 * If a clip is missing, the phone's text-to-speech says the same thing instead.
 * Recorded clips are Arabic: in English the phone voice is used (except the adhkar, always Arabic).
 */
class Voice(private val context: Context, private val prefs: Prefs) : TextToSpeech.OnInitListener {

    class Dhikr(val file: String, val text: String)

    companion object {
        const val COUNT_VOLUME_UNDER_DHIKR = 0.3f

        val DHIKR = listOf(
            Dhikr("d_subhanallah", "سبحان الله"),
            Dhikr("d_alhamdulillah", "الحمد لله"),
            Dhikr("d_la_ilaha_illallah", "لا إله إلا الله"),
            Dhikr("d_allahu_akbar", "الله أكبر"),
            Dhikr("d_astaghfirullah", "أستغفر الله"),
            Dhikr("d_subhanallah_wabihamdih", "سبحان الله وبحمده"),
            Dhikr("d_subhanallah_alazim", "سبحان الله العظيم"),
            Dhikr("d_la_hawla", "لا حول ولا قوة إلا بالله"),
            Dhikr("d_salat_nabi", "اللهم صلِّ وسلم على نبينا محمد")
        )

        private val NUMBERS_AR = listOf(
            "", "واحد", "اثنان", "ثلاثة", "أربعة", "خمسة", "ستة", "سبعة", "ثمانية", "تسعة", "عشرة",
            "أحد عشر", "اثنا عشر", "ثلاثة عشر", "أربعة عشر", "خمسة عشر", "ستة عشر", "سبعة عشر", "ثمانية عشر", "تسعة عشر", "عشرون",
            "واحد وعشرون", "اثنان وعشرون", "ثلاثة وعشرون", "أربعة وعشرون", "خمسة وعشرون", "ستة وعشرون", "سبعة وعشرون", "ثمانية وعشرون", "تسعة وعشرون", "ثلاثون"
        )
    }

    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        ).build()
    private val ids = HashMap<String, Int>()
    private val ready = HashSet<Int>()
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var ttsArabic = false
    private val handler = Handler(Looper.getMainLooper())
    private var dhikrIndex = 0

    /** Number of adhkar said during this workout. */
    var dhikrCount = 0
        private set

    val dhikrMode: Boolean get() = prefs.voiceMode == 1

    init {
        pool.setOnLoadCompleteListener { _, sampleId, status -> if (status == 0) ready.add(sampleId) }
        val names = ArrayList<String>()
        names.addAll(listOf("v_get_ready", "v_start", "v_rest", "v_next", "v_half", "v_ten_seconds", "v_last_exercise", "v_keep_going", "v_well_done"))
        for (i in 1..30) names.add("n_$i")
        for (d in DHIKR) names.add(d.file)
        names.addAll(listOf("dm_start", "dm_rest", "dm_end"))
        for (n in names) load(n)
        tts = TextToSpeech(context, this)
    }

    private fun load(name: String) {
        if (ids.containsKey(name)) return
        val res = context.resources.getIdentifier(name, "raw", context.packageName)
        if (res != 0) ids[name] = pool.load(context, res, 1)
    }

    /** Preload the exercise-name clips of a workout. */
    fun preloadNames(exercises: List<Exercise>) {
        for (e in exercises) load("name_" + e.id)
    }

    override fun onInit(status: Int) {
        val t = tts ?: return
        if (status != TextToSpeech.SUCCESS) return
        val loc = if (Lang.ar) Locale.forLanguageTag("ar") else Locale.US
        val r = t.setLanguage(loc)
        ttsReady = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
        ttsArabic = Lang.ar && ttsReady
    }

    private fun clip(name: String, volume: Float): Boolean {
        val id = ids[name] ?: return false
        if (!ready.contains(id)) return false
        pool.play(id, volume, volume, 1, 0, 1f)
        return true
    }

    private fun speakTts(text: String) {
        if (!ttsReady) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "mrmd")
    }

    /** Recorded clip (Arabic UI) or phone voice. */
    private fun say(clipName: String, en: String, ar: String, volume: Float = 1f) {
        if (!prefs.voice) return
        if (Lang.ar && clip(clipName, volume)) return
        speakTts(if (Lang.ar) ar else en)
    }

    private fun later(ms: Long, action: () -> Unit) {
        handler.postDelayed(action, ms)
    }

    // ---------------- events ----------------

    fun exerciseName(ex: Exercise) {
        if (!prefs.voice) return
        if (Lang.ar && clip("name_" + ex.id, 1f)) return
        speakTts(ex.name)
    }

    fun getReady(ex: Exercise, firstOfWorkout: Boolean) {
        if (dhikrMode && firstOfWorkout) {
            say("dm_start", "In the name of Allah", "بسم الله")
            later(1400) { exerciseName(ex) }
        } else {
            say("v_get_ready", "Get ready", "استعد")
            later(1100) { exerciseName(ex) }
        }
    }

    fun start(isLast: Boolean) {
        if (dhikrMode) return
        if (isLast) say("v_last_exercise", "Last exercise", "آخر تمرين")
        else say("v_start", "Go", "انطلق")
    }

    fun rest(next: Exercise) {
        if (dhikrMode) {
            say("dm_rest", "Rest", "اللهم أعنّي على ذكرك وشكرك وحسن عبادتك")
            later(4200) { exerciseName(next) }
        } else {
            say("v_rest", "Rest", "استراحة")
            later(1200) { say("v_next", "Next", "التمرين التالي") }
            later(2400) { exerciseName(next) }
        }
    }

    fun half() { if (!dhikrMode) say("v_half", "Half way", "نصف الوقت") }

    fun tenSeconds() { if (!dhikrMode) say("v_ten_seconds", "Ten seconds left", "بقيت عشر ثوانٍ") }

    fun keepGoing() { if (!dhikrMode) say("v_keep_going", "Keep going, you are doing great", "استمر، أنت رائع") }

    fun countdown(n: Int) {
        if (dhikrMode) return
        number(n, 1f)
    }

    private fun number(n: Int, volume: Float) {
        if (!prefs.voice || n < 1) return
        if (Lang.ar && n <= 30 && clip("n_$n", volume)) return
        if (volume >= 0.99f) speakTts(if (Lang.ar && n <= 30) NUMBERS_AR[n] else n.toString())
    }

    /** One movement done: count it (normal) or say a dhikr with a quiet count (Sport & Dhikr). */
    fun beat(n: Int, counted: Boolean) {
        if (!prefs.voice) return
        if (dhikrMode) {
            val choice = prefs.dhikrChoice
            val d = if (choice in DHIKR.indices) DHIKR[choice] else DHIKR[dhikrIndex++ % DHIKR.size]
            if (!clip(d.file, 1f)) {
                if (ttsArabic) speakTts(d.text)
            }
            dhikrCount++
            if (counted) handler.postDelayed({ number(n, COUNT_VOLUME_UNDER_DHIKR) }, 80)
        } else if (counted) {
            number(n, 1f)
        }
    }

    fun finished() {
        if (dhikrMode) say("dm_end", "Workout complete", "الحمد لله الذي بنعمته تتم الصالحات")
        else say("v_well_done", "Well done! Workout complete", "أحسنت! أكملت التمرين")
    }

    fun stop() {
        handler.removeCallbacksAndMessages(null)
        tts?.stop()
    }

    fun release() {
        stop()
        tts?.shutdown()
        pool.release()
    }
}
