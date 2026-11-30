package com.mrmd.homeworkout

import kotlin.math.roundToInt

class Step(val ex: Exercise, val amount: Int) {
    /** Estimated working seconds for this step. */
    val seconds: Int get() = if (ex.type == ExType.TIME) amount else amount * 3

    val amountText: String
        get() = if (ex.type == ExType.TIME) fmtTime(amount) else "x$amount"
}

class Workout(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val steps: List<Step>,
    val color: Int,
    val subtitleEn: String = "",
    val subtitleAr: String = ""
) {
    val title: String get() = tr(titleEn, titleAr)
    val subtitle: String get() = tr(subtitleEn, subtitleAr)

    fun estimatedSeconds(restSec: Int): Int =
        steps.sumOf { it.seconds } + restSec * (steps.size - 1).coerceAtLeast(0)

    fun estimatedMinutes(restSec: Int): Int = ((estimatedSeconds(restSec) + 59) / 60).coerceAtLeast(1)

    fun estimatedKcal(weightKg: Float): Int =
        steps.sumOf { it.ex.met * weightKg * it.seconds / 3600.0 }.roundToInt()
}

enum class Category(
    val en: String,
    val ar: String,
    val color: Int,
    val icon: String,
    val pool: List<String>
) {
    FULL_BODY(
        "Full Body", "الجسم كاملًا", 0xFFFF5A1F.toInt(), "burpees",
        listOf("jumping_jacks", "squats", "knee_pushups", "lunges", "plank", "mountain_climbers", "pushups", "burpees", "squat_jumps", "toe_touch")
    ),
    ABS(
        "Abs", "البطن", 0xFF7B61FF.toInt(), "crunches",
        listOf("jumping_jacks", "crunches", "plank", "leg_raises", "bicycle_crunches", "russian_twist", "flutter_kicks", "mountain_climbers", "reverse_crunch", "cobra")
    ),
    CHEST(
        "Chest", "الصدر", 0xFF2F80ED.toInt(), "pushups",
        listOf("arm_circles", "knee_pushups", "pushups", "wide_pushups", "shoulder_taps", "diamond_pushups", "mountain_climbers", "burpees", "plank", "cobra")
    ),
    ARMS(
        "Arms & Shoulders", "الذراعان والأكتاف", 0xFF00A6A6.toInt(), "arm_circles",
        listOf("arm_circles", "knee_pushups", "shoulder_taps", "pushups", "diamond_pushups", "plank", "wide_pushups", "burpees", "mountain_climbers", "side_bend")
    ),
    LEGS(
        "Legs", "الساقان", 0xFF22B573.toInt(), "lunges",
        listOf("jumping_jacks", "squats", "lunges", "calf_raises", "wall_sit", "sumo_squat", "side_leg_lift", "squat_jumps", "skaters", "quad_stretch")
    ),
    GLUTES(
        "Glutes", "الأرداف", 0xFFE84393.toInt(), "glute_bridge",
        listOf("jumping_jacks", "glute_bridge", "squats", "donkey_kicks", "side_leg_lift", "lunges", "sumo_squat", "wall_sit", "squat_jumps", "child_pose")
    ),
    HIIT(
        "Fat Burn HIIT", "حرق الدهون HIIT", 0xFFFF3B5C.toInt(), "high_knees",
        listOf("jumping_jacks", "high_knees", "butt_kicks", "mountain_climbers", "skaters", "jump_rope", "squat_jumps", "burpees", "plank", "toe_touch")
    ),
    STRETCH(
        "Stretching", "الإطالة", 0xFF4AA3DF.toInt(), "side_bend",
        listOf("arm_circles", "side_bend", "toe_touch", "quad_stretch", "cobra", "child_pose")
    );

    val title: String get() = tr(en, ar)
}

object Levels {
    fun name(level: Int): String = when (level) {
        1 -> tr("Intermediate", "متوسط")
        2 -> tr("Advanced", "متقدم")
        else -> tr("Beginner", "مبتدئ")
    }

    fun nameEn(level: Int): String = when (level) {
        1 -> "Intermediate"; 2 -> "Advanced"; else -> "Beginner"
    }

    fun nameAr(level: Int): String = when (level) {
        1 -> "متوسط"; 2 -> "متقدم"; else -> "مبتدئ"
    }

    fun factor(level: Int): Double = when (level) {
        1 -> 1.35; 2 -> 1.7; else -> 1.0
    }
}

/** A 30-day program shown as a day grid. */
interface Program {
    val id: String
    val title: String
    val desc: String
    val color: Int
    val iconEx: Exercise
    val usesLevel: Boolean
    fun isRestDay(day: Int): Boolean
    fun workoutFor(day: Int, level: Int): Workout
}

class Plan(
    override val id: String,
    val titleEn: String,
    val titleAr: String,
    val descEn: String,
    val descAr: String,
    override val color: Int,
    val rotation: List<Category>
) : Program {
    override val title: String get() = tr(titleEn, titleAr)
    override val desc: String get() = tr(descEn, descAr)
    override val iconEx: Exercise get() = Exercises.get(categoryFor(1).icon)
    override val usesLevel: Boolean get() = true

    override fun isRestDay(day: Int): Boolean = day % 4 == 0

    override fun workoutFor(day: Int, level: Int): Workout = Workouts.planDayWorkout(this, day, level)

    fun categoryFor(day: Int): Category {
        val trainingIndex = day - day / 4 - 1
        return rotation[((trainingIndex % rotation.size) + rotation.size) % rotation.size]
    }
}

/** Famous social-media 30-day challenges: one exercise, growing every day. */
class SocialChallenge(
    override val id: String,
    val titleEn: String,
    val titleAr: String,
    val descEn: String,
    val descAr: String,
    override val color: Int,
    val exerciseId: String,
    /** 30 values, 0 = rest day */
    val days: IntArray,
    val maxPerSet: Int
) : Program {
    override val title: String get() = tr(titleEn, titleAr)
    override val desc: String get() = tr(descEn, descAr)
    override val iconEx: Exercise get() = Exercises.get(exerciseId)
    override val usesLevel: Boolean get() = false

    override fun isRestDay(day: Int): Boolean = days.getOrElse(day - 1) { 0 } == 0

    fun total(day: Int): Int = days.getOrElse(day - 1) { 0 }

    override fun workoutFor(day: Int, level: Int): Workout {
        val ex = Exercises.get(exerciseId)
        val total = total(day).coerceAtLeast(1)
        val sets = (total + maxPerSet - 1) / maxPerSet
        val base = total / sets
        val extra = total % sets
        val steps = (0 until sets).map { Step(ex, base + if (it < extra) 1 else 0) }
        val amount = if (ex.type == ExType.TIME) fmtTime(total) else "$total"
        return Workout(
            "sc:$id:$day", "$titleEn - Day $day", "$titleAr - اليوم $day",
            steps, color, "Total: $amount", "المجموع: $amount"
        )
    }
}

object Workouts {
    val plans: List<Plan> = listOf(
        Plan(
            "full", "30-Day Full Body", "تحدي الجسم كاملًا 30 يومًا",
            "Build strength and tone your whole body.", "قوِّ جسمك كله وشدّ عضلاتك.",
            0xFFFF5A1F.toInt(),
            listOf(Category.FULL_BODY, Category.ABS, Category.LEGS, Category.CHEST, Category.GLUTES, Category.ARMS)
        ),
        Plan(
            "lose", "30-Day Weight Loss", "تحدي خسارة الوزن 30 يومًا",
            "Burn calories with HIIT and full body sessions.", "احرق السعرات بتمارين HIIT وتمارين الجسم كاملًا.",
            0xFFFF3B5C.toInt(),
            listOf(Category.HIIT, Category.FULL_BODY, Category.ABS, Category.HIIT, Category.LEGS)
        ),
        Plan(
            "abs", "30-Day Flat Belly", "تحدي البطن المسطح 30 يومًا",
            "Strengthen your core and burn belly fat.", "قوِّ عضلات البطن واحرق دهون البطن.",
            0xFF7B61FF.toInt(),
            listOf(Category.ABS, Category.HIIT, Category.ABS, Category.GLUTES)
        )
    )

    fun plan(id: String): Plan = plans.firstOrNull { it.id == id } ?: plans[0]

    val social: List<SocialChallenge> = listOf(
        SocialChallenge(
            "sc_plank", "30-Day Plank Challenge", "تحدي البلانك 30 يومًا",
            "From 20 seconds to 4 minutes.", "من 20 ثانية إلى 4 دقائق.", 0xFF7B61FF.toInt(), "plank",
            intArrayOf(20, 20, 30, 30, 40, 45, 0, 45, 50, 60, 60, 70, 75, 0, 80, 90, 90, 100, 110, 120, 0, 130, 140, 150, 160, 170, 180, 0, 200, 240),
            120
        ),
        SocialChallenge(
            "sc_pushup", "30-Day Push-up Challenge", "تحدي الضغط 30 يومًا",
            "From 5 to 50 push-ups.", "من 5 إلى 50 ضغطة.", 0xFF2F80ED.toInt(), "pushups",
            intArrayOf(5, 6, 8, 10, 12, 14, 0, 15, 16, 18, 20, 22, 24, 0, 25, 26, 28, 30, 32, 34, 0, 35, 36, 38, 40, 42, 45, 0, 48, 50),
            15
        ),
        SocialChallenge(
            "sc_squat", "30-Day Squat Challenge", "تحدي السكوات 30 يومًا",
            "From 20 to 200 squats.", "من 20 إلى 200 قرفصاء.", 0xFF22B573.toInt(), "squats",
            intArrayOf(20, 25, 30, 35, 40, 45, 0, 50, 55, 60, 65, 70, 75, 0, 80, 85, 90, 95, 100, 105, 0, 110, 115, 120, 130, 140, 150, 0, 170, 200),
            30
        ),
        SocialChallenge(
            "sc_abs", "30-Day Abs Challenge", "تحدي البطن 30 يومًا",
            "From 10 to 150 crunches.", "من 10 إلى 150 كرنش.", 0xFFFF3B5C.toInt(), "crunches",
            intArrayOf(10, 15, 20, 25, 30, 35, 0, 40, 45, 50, 55, 60, 65, 0, 70, 75, 80, 85, 90, 95, 0, 100, 105, 110, 115, 120, 125, 0, 135, 150),
            25
        )
    )

    fun program(id: String): Program = plans.firstOrNull { it.id == id } ?: social.firstOrNull { it.id == id } ?: plans[0]

    private fun scaled(ex: Exercise, factor: Double): Int {
        val raw = ex.base * factor
        return if (ex.type == ExType.TIME) {
            ((raw / 5.0).roundToInt() * 5).coerceAtLeast(10)
        } else {
            raw.roundToInt().coerceAtLeast(4)
        }
    }

    fun categoryWorkout(cat: Category, level: Int, extraFactor: Double = 1.0): Workout {
        val ids: List<String> = if (cat == Category.STRETCH) {
            cat.pool
        } else {
            val count = when (level) { 1 -> 7; 2 -> 9; else -> 5 }
            cat.pool.take(count) + cat.pool.last()
        }
        val factor = if (cat == Category.STRETCH) 1.0 else Levels.factor(level) * extraFactor
        val steps = ids.map { val e = Exercises.get(it); Step(e, scaled(e, factor)) }
        return if (cat == Category.STRETCH) {
            Workout("cat:${cat.name}:0", cat.en, cat.ar, steps, cat.color, "All levels", "لكل المستويات")
        } else {
            Workout(
                "cat:${cat.name}:$level",
                "${cat.en} - ${Levels.nameEn(level)}",
                "${cat.ar} - ${Levels.nameAr(level)}",
                steps, cat.color, Levels.nameEn(level), Levels.nameAr(level)
            )
        }
    }

    fun planDayWorkout(plan: Plan, day: Int, level: Int): Workout {
        val cat = plan.categoryFor(day)
        val extra = 1.0 + (day - 1) / 29.0 * 0.4
        val base = categoryWorkout(cat, level, extra)
        return Workout(
            "plan:${plan.id}:$day:$level",
            "${plan.titleEn} - Day $day",
            "${plan.titleAr} - اليوم $day",
            base.steps, plan.color, cat.en, cat.ar
        )
    }

    private fun quick(id: String, en: String, ar: String, color: Int, sEn: String, sAr: String, vararg items: Pair<String, Int>): Workout =
        Workout("quick:$id", en, ar, items.map { Step(Exercises.get(it.first), it.second) }, color, sEn, sAr)

    val quickWorkouts: List<Workout> by lazy {
        listOf(
            quick(
                "morning", "Morning Warm-up", "تسخين الصباح", 0xFFFFB020.toInt(), "Wake up your body", "أيقظ جسمك",
                "jumping_jacks" to 30, "arm_circles" to 30, "squats" to 10, "side_bend" to 30, "high_knees" to 20, "toe_touch" to 30
            ),
            quick(
                "seven", "7-Minute Workout", "تمرين 7 دقائق", 0xFFFF3B5C.toInt(), "Fast and effective", "سريع وفعّال",
                "jumping_jacks" to 30, "wall_sit" to 30, "pushups" to 10, "crunches" to 15, "squats" to 15,
                "plank" to 30, "high_knees" to 30, "lunges" to 12, "shoulder_taps" to 12
            ),
            quick(
                "sleep", "Bedtime Stretch", "إطالة قبل النوم", 0xFF4AA3DF.toInt(), "Relax and sleep better", "استرخِ ونم أفضل",
                "side_bend" to 40, "toe_touch" to 40, "quad_stretch" to 40, "cobra" to 40, "child_pose" to 45
            )
        )
    }

    /** Rebuilds a workout from its id (ids are passed between screens). */
    fun byId(id: String): Workout {
        val parts = id.split(":")
        try {
            when (parts[0]) {
                "cat" -> {
                    val cat = Category.valueOf(parts[1])
                    return categoryWorkout(cat, parts.getOrNull(2)?.toIntOrNull() ?: 0)
                }
                "plan" -> {
                    val plan = plan(parts[1])
                    val day = parts[2].toInt()
                    val level = parts.getOrNull(3)?.toIntOrNull() ?: 0
                    return planDayWorkout(plan, day, level)
                }
                "quick" -> return quickWorkouts.firstOrNull { it.id == id } ?: quickWorkouts[0]
                "sc" -> return program(parts[1]).workoutFor(parts[2].toInt(), 0)
                "skill" -> return Skills.stageWorkout(Skills.get(parts[1]), parts[2].toInt())
                "cali" -> return Skills.workouts.firstOrNull { it.id == id } ?: Skills.workouts[0]
            }
        } catch (e: Exception) {
            // fall through
        }
        return categoryWorkout(Category.FULL_BODY, 0)
    }
}
