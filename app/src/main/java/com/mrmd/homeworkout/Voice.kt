package com.mrmd.homeworkout

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaMetadataRetriever
import android.media.SoundPool
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * The voice coach.
 * Plays the recorded clips from app/src/main/res/raw:
 *   v_*  coach sentences (Arabic)      n_*  numbers (Arabic)
 *   d_*  adhkar (Arabic)               dm_* Sport & Dhikr sentences (Arabic)
 *   name_<exercise id>  exercise names (English)
 * A missing clip is replaced by the phone's voice.
 * Rules: a dhikr is never cut; long adhkar are used only when there is time (holds and rest).
 */
class Voice(private val context: Context, private val prefs: Prefs) {

    class Dhikr(val file: String, val text: String)

    companion object {
        const val COUNT_VOLUME_UNDER_DHIKR = 0.3f
        private const val GAP_MS = 180L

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
    private val durations = ConcurrentHashMap<String, Long>()
    private var tts: TextToSpeech? = null
    private var ttsEn: TextToSpeech? = null
    private var ttsReady = false
    private var ttsArabic = false
    private var ttsEnReady = false
    private val handler = Handler(Looper.getMainLooper())
    private var dhikrIndex = 0
    /** The main voice is talking until this time (elapsedRealtime). */
    private var busyUntil = 0L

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
        tts = TextToSpeech(context) { status ->
            val t = tts
            if (status == TextToSpeech.SUCCESS && t != null) {
                val r = t.setLanguage(if (Lang.ar) Locale.forLanguageTag("ar") else Locale.US)
                ttsReady = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
                ttsArabic = Lang.ar && ttsReady
            }
        }
        ttsEn = TextToSpeech(context) { status ->
            val t = ttsEn
            if (status == TextToSpeech.SUCCESS && t != null) {
                val r = t.setLanguage(Locale.US)
                ttsEnReady = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
            }
        }
    }

    private fun load(name: String) {
        if (ids.containsKey(name)) return
        val res = context.resources.getIdentifier(name, "raw", context.packageName)
        if (res == 0) return
        ids[name] = pool.load(context, res, 1)
        Thread {
            var ms = 1500L
            val mmr = MediaMetadataRetriever()
            try {
                val afd = context.resources.openRawResourceFd(res)
                mmr.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                ms = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: ms
            } catch (e: Exception) {
                // keep the estimate
            } finally {
                try { mmr.release() } catch (e: Exception) { }
            }
            durations[name] = ms
        }.start()
    }

    /** Preload the exercise-name clips of a workout. */
    fun preloadNames(exercises: List<Exercise>) {
        for (e in exercises) load("name_" + e.id)
    }

    private fun now() = SystemClock.elapsedRealtime()

    private fun hasClip(name: String): Boolean {
        val id = ids[name] ?: return false
        return ready.contains(id)
    }

    private fun duration(name: String): Long = durations[name] ?: 1500L

    /** Plays a clip; returns its length in ms, or -1 if the clip is missing. */
    private fun clip(name: String, volume: Float = 1f): Long {
        val id = ids[name] ?: return -1
        if (!ready.contains(id)) return -1
        pool.play(id, volume, volume, 1, 0, 1f)
        return duration(name)
    }

    private fun speakTts(t: TextToSpeech?, ok: Boolean, text: String): Long {
        if (!ok || t == null) return 0
        t.speak(text, TextToSpeech.QUEUE_ADD, null, "mrmd" + now())
        return 400L + text.length * 75L
    }

    /** Main voice: recorded Arabic clip (Arabic app) or phone voice. Returns the length in ms. */
    private fun say(clipName: String, en: String, ar: String): Long {
        if (!prefs.voice) return 0
        val ms = if (Lang.ar) clip(clipName) else -1
        val len = if (ms >= 0) ms else speakTts(tts, ttsReady, if (Lang.ar) ar else en)
        busyUntil = now() + len
        return len
    }

    /** Exercise names are always said in English. */
    private fun sayName(ex: Exercise): Long {
        if (!prefs.voice) return 0
        val ms = clip("name_" + ex.id)
        val len = if (ms >= 0) ms else speakTts(ttsEn, ttsEnReady, ex.en)
        busyUntil = now() + len
        return len
    }

    /** Runs the parts one after the other, starting when the voice is free (nothing is cut). */
    private fun sequence(vararg parts: () -> Long) {
        if (!prefs.voice) return
        val wait = (busyUntil - now()).coerceAtLeast(0L)
        fun run(i: Int) {
            if (i >= parts.size) return
            val len = parts[i]()
            if (i + 1 < parts.size) handler.postDelayed({ run(i + 1) }, len + GAP_MS)
        }
        if (wait > 0) handler.postDelayed({ run(0) }, wait + GAP_MS) else run(0)
    }

    /** Time left until the voice is quiet. */
    fun remainingMs(): Long = (busyUntil - now()).coerceAtLeast(0L)

    // ---------------- events ----------------

    fun getReady(ex: Exercise, firstOfWorkout: Boolean) {
        if (dhikrMode && firstOfWorkout) {
            sequence({ say("dm_start", "In the name of Allah", "بسم الله") }, { sayName(ex) })
        } else {
            sequence({ say("v_get_ready", "Get ready", "استعد") }, { sayName(ex) })
        }
    }

    fun start(isLast: Boolean) {
        if (dhikrMode || now() < busyUntil) return
        if (isLast) say("v_last_exercise", "Last exercise", "آخر تمرين")
        else say("v_start", "Go", "انطلق")
    }

    fun rest(next: Exercise) {
        if (dhikrMode) {
            sequence({ say("dm_rest", "Rest", "اللهم أعنّي على ذكرك وشكرك وحسن عبادتك") }, { sayName(next) })
        } else {
            sequence({ say("v_rest", "Rest", "استراحة") }, { say("v_next", "Next", "التمرين التالي") }, { sayName(next) })
        }
    }

    /** During a rest in Sport & Dhikr mode: a dhikr if there is enough time left before the next exercise. */
    fun restFiller(secondsLeft: Int) {
        if (!dhikrMode || !prefs.voice || now() < busyUntil + 600) return
        val room = secondsLeft * 1000L - 3500L
        if (room <= 0) return
        playDhikr(room)
    }

    fun half() { if (!dhikrMode && now() >= busyUntil) say("v_half", "Half way", "نصف الوقت") }

    fun tenSeconds() { if (!dhikrMode && now() >= busyUntil) say("v_ten_seconds", "Ten seconds left", "بقيت عشر ثوانٍ") }

    fun keepGoing() { if (!dhikrMode && now() >= busyUntil) say("v_keep_going", "Keep going, you are doing great", "استمر، أنت رائع") }

    fun countdown(n: Int) {
        if (dhikrMode) return
        number(n, 1f)
    }

    private fun number(n: Int, volume: Float) {
        if (!prefs.voice || n < 1) return
        if (Lang.ar && n <= 30 && clip("n_$n", volume) >= 0) return
        if (volume >= 0.99f) speakTts(tts, ttsReady, if (Lang.ar && n <= 30) NUMBERS_AR[n] else n.toString())
    }

    /** Picks the next dhikr not longer than [maxMs] and plays it. Returns true if one was said. */
    private fun playDhikr(maxMs: Long): Boolean {
        val choice = prefs.dhikrChoice
        val candidates: List<Dhikr> = if (choice in DHIKR.indices) listOf(DHIKR[choice]) else DHIKR
        for (k in candidates.indices) {
            val d = candidates[(dhikrIndex + k) % candidates.size]
            val len = if (hasClip(d.file)) duration(d.file) else 400L + d.text.length * 75L
            if (len > maxMs) continue
            val ms = clip(d.file)
            val played = if (ms >= 0) ms else if (ttsArabic) speakTts(tts, true, d.text) else -1L
            if (played < 0) return false
            dhikrIndex = (dhikrIndex + k + 1) % candidates.size
            busyUntil = now() + played
            dhikrCount++
            return true
        }
        return false
    }

    /**
     * One movement done.
     * Normal: say the count. Sport & Dhikr: a dhikr that fits in [windowMs] (or up to 3 s during holds),
     * never cutting the previous one, with the count said quietly underneath.
     */
    fun beat(n: Int, counted: Boolean, windowMs: Long, hold: Boolean) {
        if (!prefs.voice) return
        if (dhikrMode) {
            if (now() >= busyUntil) {
                val maxMs = if (hold) 3300L else (windowMs - 120L).coerceAtLeast(700L)
                playDhikr(maxMs)
            }
            if (counted) handler.postDelayed({ number(n, COUNT_VOLUME_UNDER_DHIKR) }, 80)
        } else if (counted) {
            number(n, 1f)
        }
    }

    fun finished() {
        if (dhikrMode) sequence({ say("dm_end", "Workout complete", "الحمد لله الذي بنعمته تتم الصالحات") })
        else sequence({ say("v_well_done", "Well done! Workout complete", "أحسنت! أكملت التمرين") })
    }

    fun stop() {
        handler.removeCallbacksAndMessages(null)
        tts?.stop()
        ttsEn?.stop()
        pool.autoPause()
        busyUntil = 0L
    }

    fun release() {
        stop()
        tts?.shutdown()
        ttsEn?.shutdown()
        pool.release()
    }
}
