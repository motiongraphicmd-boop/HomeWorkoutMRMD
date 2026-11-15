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

class Plan(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val descEn: String,
    val descAr: String,
    val color: Int,
    val rotation: List<Category>
) {
    val title: String get() = tr(titleEn, titleAr)
    val desc: String get() = tr(descEn, descAr)

    fun isRestDay(day: Int): Boolean = day % 4 == 0

    fun categoryFor(day: Int): Category {
        val trainingIndex = day - day / 4 - 1
        return rotation[((trainingIndex % rotation.size) + rotation.size) % rotation.size]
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
            }
        } catch (e: Exception) {
            // fall through
        }
        return categoryWorkout(Category.FULL_BODY, 0)
    }
}
