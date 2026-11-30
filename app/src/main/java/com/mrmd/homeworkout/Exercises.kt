package com.mrmd.homeworkout

enum class ExType { TIME, REPS }

/** Equipment needed (shown only as a small note at the start of a workout). */
enum class Equip(val en: String, val ar: String) {
    NONE("", ""),
    BAR("You need a pull-up bar for this exercise.", "تحتاج عمود عقلة لهذا التمرين."),
    LOW_BAR("You need a low bar or a sturdy table for this exercise.", "تحتاج عمودًا منخفضًا أو طاولة ثابتة لهذا التمرين."),
    DIP("You need parallel bars or two sturdy chairs for this exercise.", "تحتاج متوازيًا أو كرسيين ثابتين لهذا التمرين."),
    CHAIR("You need a sturdy chair or bench for this exercise.", "تحتاج كرسيًا أو مقعدًا ثابتًا لهذا التمرين."),
    POLE("You need a vertical pole or wall bars for this exercise.", "تحتاج عمودًا عموديًا ثابتًا أو سلّم حائط لهذا التمرين."),
    WALL("You need a free wall for this exercise.", "تحتاج حائطًا فارغًا لهذا التمرين.");

    val note: String get() = tr(en, ar)
}

class Exercise(
    val id: String,
    val en: String,
    val ar: String,
    val descEn: String,
    val descAr: String,
    val type: ExType,
    val base: Int,
    val met: Double,
    val poseA: FloatArray,
    val poseB: FloatArray,
    /** animation cycle in milliseconds (one direction) */
    val cycleMs: Long = 700L
) {
    /** A static hold (plank, stretches...): no rep counting. */
    var hold: Boolean = false
    var equip: Equip = Equip.NONE

    val name: String get() = tr(en, ar)
    val desc: String get() = tr(descEn, descAr)
}

object Exercises {
    private fun t(
        id: String, en: String, ar: String, dEn: String, dAr: String,
        base: Int, met: Double, a: FloatArray, b: FloatArray, cycle: Long = 700L
    ) = Exercise(id, en, ar, dEn, dAr, ExType.TIME, base, met, a, b, cycle)

    private fun r(
        id: String, en: String, ar: String, dEn: String, dAr: String,
        base: Int, met: Double, a: FloatArray, b: FloatArray, cycle: Long = 900L
    ) = Exercise(id, en, ar, dEn, dAr, ExType.REPS, base, met, a, b, cycle)

    val all: List<Exercise> = listOf(
        t(
            "jumping_jacks", "Jumping Jacks", "القفز مع فتح اليدين والقدمين",
            "Stand with feet together and arms at your sides. Jump while spreading your legs and raising your arms over your head, then jump back. Keep a steady rhythm.",
            "قف والقدمان متلاصقتان والذراعان بجانبك. اقفز مع فتح القدمين ورفع الذراعين فوق الرأس، ثم ارجع لوضع البداية. حافظ على إيقاع ثابت.",
            30, 8.0, Poses.STAND_FRONT, Poses.JACK_B, 450
        ),
        r(
            "squats", "Squats", "القرفصاء (سكوات)",
            "Stand with feet shoulder-width apart. Push your hips back and bend your knees as if sitting on a chair, keeping your back straight and knees behind your toes. Push through your heels to stand up.",
            "قف والقدمان بعرض الكتفين. ادفع الوركين للخلف واثنِ الركبتين كأنك تجلس على كرسي، مع إبقاء الظهر مستقيمًا والركبتين خلف أصابع القدم. اضغط بالكعبين للعودة للوقوف.",
            12, 5.0, Poses.SQUAT_A, Poses.SQUAT_B
        ),
        r(
            "pushups", "Push-ups", "تمرين الضغط",
            "Start in a high plank with hands under your shoulders. Lower your chest toward the floor keeping your body in a straight line, then push back up.",
            "ابدأ بوضعية البلانك العالي واليدان تحت الكتفين. أنزل صدرك نحو الأرض مع إبقاء الجسم مستقيمًا، ثم ادفع للأعلى.",
            10, 8.0, Poses.PUSH_A, Poses.PUSH_B
        ),
        r(
            "knee_pushups", "Knee Push-ups", "الضغط على الركبتين",
            "An easier push-up. Rest on your knees with hands under your shoulders. Lower your chest to the floor and push back up, keeping your back straight.",
            "نسخة أسهل من الضغط. ارتكز على ركبتيك واليدان تحت الكتفين. أنزل صدرك نحو الأرض ثم ادفع للأعلى مع إبقاء الظهر مستقيمًا.",
            10, 5.5, Poses.KNEE_PUSH_A, Poses.KNEE_PUSH_B
        ),
        r(
            "wide_pushups", "Wide Push-ups", "الضغط بفتحة واسعة",
            "Like a push-up but with hands wider than your shoulders. This targets the chest more. Lower slowly and push back up.",
            "مثل تمرين الضغط لكن اليدان أوسع من الكتفين، وهذا يركّز أكثر على الصدر. انزل ببطء ثم ادفع للأعلى.",
            10, 8.0, Poses.WIDE_PUSH_A, Poses.WIDE_PUSH_B
        ),
        r(
            "diamond_pushups", "Diamond Push-ups", "الضغط الماسي",
            "Place your hands close together under your chest, forming a diamond with your thumbs and index fingers. Lower your chest to your hands and push up. Great for triceps.",
            "ضع يديك متقاربتين تحت صدرك بحيث يشكل الإبهامان والسبابتان شكل ماسة. أنزل صدرك نحو يديك ثم ادفع للأعلى. ممتاز لعضلة الترايسبس.",
            8, 8.0, Poses.PUSH_A, Poses.PUSH_B
        ),
        t(
            "plank", "Plank", "البلانك",
            "Rest on your forearms and toes. Keep your body in a straight line from head to heels. Tighten your abs and glutes and breathe normally.",
            "ارتكز على ساعديك وأصابع قدميك. اجعل جسمك خطًا مستقيمًا من الرأس إلى الكعبين. شدّ البطن والأرداف وتنفّس بشكل طبيعي.",
            30, 4.0, Poses.PLANK_A, Poses.PLANK_B, 1500
        ),
        r(
            "shoulder_taps", "Plank Shoulder Taps", "البلانك مع لمس الكتف",
            "From a high plank, lift one hand and tap the opposite shoulder, then switch. Keep your hips still and your core tight.",
            "من وضعية البلانك العالي، ارفع يدًا والمس الكتف المقابل ثم بدّل. حافظ على ثبات الوركين وشدّ البطن.",
            16, 5.0, Poses.PUSH_A, Poses.TAP_B, 600
        ),
        r(
            "crunches", "Crunches", "تمرين البطن (كرنش)",
            "Lie on your back with knees bent and hands behind your head. Lift your shoulders off the floor using your abs, then lower slowly. Don't pull your neck.",
            "استلقِ على ظهرك مع ثني الركبتين واليدان خلف الرأس. ارفع كتفيك عن الأرض باستعمال عضلات البطن ثم انزل ببطء. لا تسحب رقبتك.",
            15, 4.0, Poses.CRUNCH_A, Poses.CRUNCH_B
        ),
        r(
            "bicycle_crunches", "Bicycle Crunches", "كرنش الدراجة",
            "Lie on your back, hands behind your head. Bring one knee toward your chest while extending the other leg, as if pedaling, and rotate your torso toward the bent knee.",
            "استلقِ على ظهرك واليدان خلف الرأس. قرّب ركبة نحو صدرك مع مدّ الساق الأخرى كأنك تقود دراجة، ولُفّ جذعك نحو الركبة المثنية.",
            16, 5.0, Poses.BICYCLE_A, Poses.swapLimbs(Poses.BICYCLE_A), 600
        ),
        r(
            "leg_raises", "Leg Raises", "رفع الساقين",
            "Lie on your back with legs straight. Raise your legs until they are vertical, then lower them slowly without touching the floor.",
            "استلقِ على ظهرك والساقان مستقيمتان. ارفع ساقيك حتى تصبحا عموديتين، ثم أنزلهما ببطء دون لمس الأرض.",
            12, 4.0, Poses.LEG_RAISE_A, Poses.LEG_RAISE_B, 1000
        ),
        r(
            "reverse_crunch", "Reverse Crunches", "الكرنش العكسي",
            "Lie on your back with knees bent. Pull your knees toward your chest, lifting your hips slightly off the floor, then lower back with control.",
            "استلقِ على ظهرك مع ثني الركبتين. اسحب ركبتيك نحو صدرك مع رفع الوركين قليلًا عن الأرض، ثم انزل بتحكّم.",
            12, 4.0, Poses.REV_CRUNCH_A, Poses.REV_CRUNCH_B
        ),
        t(
            "flutter_kicks", "Flutter Kicks", "رفرفة الساقين",
            "Lie on your back with legs straight and slightly raised. Kick your legs up and down in small, quick movements. Keep your lower back pressed to the floor.",
            "استلقِ على ظهرك والساقان مستقيمتان ومرفوعتان قليلًا. حرّك الساقين للأعلى والأسفل بحركات صغيرة وسريعة، مع إلصاق أسفل الظهر بالأرض.",
            30, 4.5, Poses.FLUTTER_A, Poses.swapLimbs(Poses.FLUTTER_A), 300
        ),
        r(
            "russian_twist", "Russian Twist", "اللف الروسي",
            "Sit with knees bent and lean back slightly. Twist your torso from side to side, bringing your hands next to your hips each time.",
            "اجلس مع ثني الركبتين وامِل للخلف قليلًا. لُفّ جذعك من جهة لأخرى مع تقريب يديك بجانب الورك في كل مرة.",
            20, 4.5, Poses.TWIST_A, Poses.TWIST_B, 600
        ),
        t(
            "mountain_climbers", "Mountain Climbers", "متسلق الجبل",
            "Start in a high plank. Drive one knee toward your chest, then quickly switch legs, like running in place. Keep your hips low.",
            "ابدأ بوضعية البلانك العالي. اسحب ركبة نحو صدرك ثم بدّل الساقين بسرعة كأنك تجري في مكانك. أبقِ الوركين منخفضين.",
            30, 8.0, Poses.CLIMBER_A, Poses.swapLimbs(Poses.CLIMBER_A), 350
        ),
        r(
            "burpees", "Burpees", "البيربي",
            "From standing, squat down, place your hands on the floor and jump your feet back into a plank. Jump your feet back in and jump up with arms overhead.",
            "من الوقوف، انزل للقرفصاء وضع يديك على الأرض واقفز بقدميك للخلف لوضعية البلانك. ثم أرجع قدميك واقفز للأعلى مع رفع الذراعين.",
            8, 10.0, Poses.JUMP_UP, Poses.PUSH_A, 1100
        ),
        t(
            "high_knees", "High Knees", "رفع الركبتين عاليًا",
            "Run in place, bringing your knees up to hip height as fast as you can. Pump your arms and land softly on the balls of your feet.",
            "اجرِ في مكانك مع رفع الركبتين لمستوى الورك بأقصى سرعة. حرّك ذراعيك وانزل بخفة على مقدمة القدم.",
            30, 8.0, Poses.HIGH_KNEE_A, Poses.mirror(Poses.HIGH_KNEE_A), 300
        ),
        t(
            "butt_kicks", "Butt Kicks", "الجري مع ضرب الكعب للخلف",
            "Run in place, kicking your heels up toward your glutes. Stay light on your feet and keep your chest up.",
            "اجرِ في مكانك مع رفع الكعبين للخلف نحو الأرداف. حافظ على خفة الحركة والصدر مرفوع.",
            30, 8.0, Poses.BUTT_KICK_A, Poses.swapLimbs(Poses.BUTT_KICK_A), 300
        ),
        t(
            "skaters", "Skater Jumps", "قفزات المتزلج",
            "Jump sideways from one foot to the other, landing softly and swinging your arms, like a speed skater.",
            "اقفز جانبيًا من قدم إلى الأخرى مع الهبوط بخفة وتحريك الذراعين، مثل المتزلج على الجليد.",
            30, 7.0, Poses.SKATER_A, Poses.mirror(Poses.SKATER_A), 550
        ),
        t(
            "jump_rope", "Imaginary Jump Rope", "نط الحبل بدون حبل",
            "Jump lightly on the balls of your feet while rotating your wrists as if turning a jump rope.",
            "اقفز بخفة على مقدمة القدمين مع تدوير المعصمين كأنك تدير حبل القفز.",
            30, 10.0, Poses.ROPE_A, Poses.ROPE_B, 300
        ),
        r(
            "lunges", "Lunges", "الطعنات (لانجز)",
            "Step forward with one leg and lower your hips until both knees are bent about 90 degrees. Push back to standing and switch legs.",
            "تقدّم بساق للأمام وأنزل الوركين حتى تنثني الركبتان بزاوية 90 درجة تقريبًا. ادفع للعودة للوقوف ثم بدّل الساق.",
            12, 5.0, Poses.STAND_SIDE, Poses.LUNGE_B
        ),
        r(
            "squat_jumps", "Jump Squats", "القرفصاء مع القفز",
            "Do a squat, then jump up explosively. Land softly with bent knees and go straight into the next squat.",
            "انزل للقرفصاء ثم اقفز للأعلى بقوة. اهبط بخفة مع ثني الركبتين وانتقل مباشرة للقرفصاء التالية.",
            10, 9.0, Poses.SQUAT_B, Poses.SQUAT_JUMP_B, 600
        ),
        r(
            "sumo_squat", "Sumo Squats", "سكوات السومو",
            "Stand with feet wide and toes pointing out. Lower your hips straight down keeping your chest up, then stand back up squeezing your glutes.",
            "قف والقدمان متباعدتان وأصابعهما للخارج. أنزل الوركين للأسفل مع إبقاء الصدر مرفوعًا، ثم قف مع شدّ الأرداف.",
            12, 5.0, Poses.SUMO_A, Poses.SUMO_B
        ),
        r(
            "calf_raises", "Calf Raises", "رفع الكعبين",
            "Stand straight and rise up onto your toes as high as you can, hold for a second, then lower your heels slowly.",
            "قف مستقيمًا وارتفع على أصابع قدميك لأعلى ما تستطيع، اثبت ثانية ثم أنزل الكعبين ببطء.",
            20, 3.0, Poses.STAND_SIDE, Poses.CALF_B, 600
        ),
        t(
            "wall_sit", "Wall Sit", "الجلوس على الحائط",
            "Lean your back against a wall and slide down until your knees are bent at 90 degrees, as if sitting on an invisible chair. Hold.",
            "أسند ظهرك إلى الحائط وانزل حتى تنثني ركبتاك بزاوية 90 درجة كأنك تجلس على كرسي غير مرئي، واثبت.",
            30, 4.0, Poses.WALL_SIT_A, Poses.WALL_SIT_B, 1500
        ),
        r(
            "glute_bridge", "Glute Bridge", "جسر الأرداف",
            "Lie on your back with knees bent and feet flat. Lift your hips until your body forms a straight line from shoulders to knees, squeeze your glutes, then lower.",
            "استلقِ على ظهرك مع ثني الركبتين والقدمان على الأرض. ارفع الوركين حتى يصبح الجسم خطًا مستقيمًا من الكتفين للركبتين، اشدد الأرداف ثم انزل.",
            15, 3.5, Poses.BRIDGE_A, Poses.BRIDGE_B
        ),
        r(
            "donkey_kicks", "Donkey Kicks", "الركلة الخلفية (دونكي كيك)",
            "On all fours, keep your knee bent and kick one leg up toward the ceiling, squeezing your glute. Lower and repeat, then switch sides.",
            "على اليدين والركبتين، ارفع ساقًا للأعلى نحو السقف مع إبقاء الركبة مثنية وشدّ الأرداف. أنزلها وكرّر ثم بدّل الجهة.",
            12, 3.5, Poses.DONKEY_B, Poses.DONKEY_A
        ),
        r(
            "side_leg_lift", "Side-Lying Leg Lift", "رفع الساق جانبيًا",
            "Lie on your side with legs straight. Lift your top leg as high as you can, then lower slowly. Switch sides halfway.",
            "استلقِ على جنبك والساقان مستقيمتان. ارفع الساق العلوية لأعلى ما تستطيع ثم أنزلها ببطء. بدّل الجهة في المنتصف.",
            12, 3.0, Poses.SIDE_LIFT_A, Poses.SIDE_LIFT_B
        ),
        r(
            "superman", "Superman", "تمرين سوبرمان",
            "Lie face down with arms extended forward. Lift your arms, chest and legs off the floor at the same time, hold for a moment, then lower.",
            "استلقِ على بطنك والذراعان ممدودتان للأمام. ارفع الذراعين والصدر والساقين عن الأرض في نفس الوقت، اثبت لحظة ثم انزل.",
            12, 3.5, Poses.SUPERMAN_A, Poses.SUPERMAN_B, 1000
        ),
        t(
            "arm_circles", "Arm Circles", "تدوير الذراعين",
            "Stand with arms extended to the sides at shoulder height. Make small circles forward, then backward halfway through.",
            "قف والذراعان ممدودتان للجانبين بمستوى الكتفين. قم بدوائر صغيرة للأمام، ثم للخلف في منتصف الوقت.",
            30, 3.0, Poses.ARM_CIRCLE_A, Poses.ARM_CIRCLE_B, 350
        ),
        t(
            "side_bend", "Standing Side Stretch", "إطالة جانبية واقفًا",
            "Stand tall, raise one arm overhead and lean to the opposite side. Feel the stretch along your side, then switch.",
            "قف مستقيمًا، ارفع ذراعًا فوق رأسك وامِل للجهة المقابلة. اشعر بالإطالة في جانبك ثم بدّل.",
            30, 2.5, Poses.SIDE_BEND_A, Poses.mirror(Poses.SIDE_BEND_A), 1600
        ),
        t(
            "toe_touch", "Forward Fold", "لمس أصابع القدمين",
            "Stand with feet together and slowly bend forward from your hips, reaching toward your toes. Relax your neck and breathe deeply.",
            "قف والقدمان متلاصقتان وانحنِ ببطء للأمام من الوركين محاولًا لمس أصابع قدميك. أرخِ رقبتك وتنفّس بعمق.",
            30, 2.3, Poses.STAND_SIDE, Poses.FOLD_B, 1800
        ),
        t(
            "quad_stretch", "Quad Stretch", "إطالة الفخذ الأمامي",
            "Stand on one leg, hold your other foot behind you and pull your heel toward your glutes. Keep your knees together. Switch halfway.",
            "قف على ساق واحدة، أمسك قدمك الأخرى خلفك واسحب الكعب نحو الأرداف مع إبقاء الركبتين متقاربتين. بدّل في المنتصف.",
            30, 2.3, Poses.QUAD_A, Poses.QUAD_B, 1500
        ),
        t(
            "cobra", "Cobra Stretch", "إطالة الكوبرا",
            "Lie face down with hands under your shoulders. Push your chest up while keeping your hips on the floor. Relax and breathe.",
            "استلقِ على بطنك واليدان تحت الكتفين. ادفع صدرك للأعلى مع إبقاء الوركين على الأرض. استرخِ وتنفّس.",
            30, 2.3, Poses.COBRA_A, Poses.COBRA_B, 1800
        ),
        t(
            "child_pose", "Child's Pose", "وضعية الطفل",
            "Kneel, sit back on your heels and stretch your arms forward on the floor, resting your forehead down. Breathe slowly and relax.",
            "اجثُ على ركبتيك، اجلس على كعبيك ومدّ ذراعيك للأمام على الأرض مع إراحة جبهتك. تنفّس ببطء واسترخِ.",
            30, 2.0, Poses.CHILD_A, Poses.CHILD_B, 1800
        )
    )

    private val holdIds = setOf("plank", "wall_sit", "side_bend", "toe_touch", "quad_stretch", "cobra", "child_pose")

    private val map: Map<String, Exercise> by lazy { all.associateBy { it.id } }

    init {
        for (e in all) {
            if (e.id in holdIds) e.hold = true
            if (e.id == "wall_sit") e.equip = Equip.WALL
        }
    }

    fun get(id: String): Exercise = map[id] ?: Skills.exercise(id) ?: all[0]
}
