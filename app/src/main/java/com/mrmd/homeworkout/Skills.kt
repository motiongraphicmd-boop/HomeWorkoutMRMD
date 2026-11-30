package com.mrmd.homeworkout

/** One step on the road to a calisthenics skill. */
class SkillStage(
    val number: Int,
    val ex: Exercise,
    val sets: Int
) {
    val goalText: String
        get() = if (ex.type == ExType.TIME) tr("$sets × ${ex.base} sec", "$sets × ${ex.base} ثانية")
        else tr("$sets × ${ex.base} reps", "$sets × ${ex.base} تكرار")
}

class Skill(
    val id: String,
    val en: String,
    val ar: String,
    val descEn: String,
    val descAr: String,
    val color: Int,
    val stages: List<SkillStage>
) {
    val title: String get() = tr(en, ar)
    val desc: String get() = tr(descEn, descAr)
}

/** Calisthenics skills learned step by step (shown as a map). */
object Skills {
    private class S(
        val type: ExType, val amount: Int, val sets: Int,
        val en: String, val ar: String, val dEn: String, val dAr: String,
        val equip: Equip? = null
    )

    private fun t(sec: Int, sets: Int, en: String, ar: String, dEn: String, dAr: String, equip: Equip? = null) =
        S(ExType.TIME, sec, sets, en, ar, dEn, dAr, equip)

    private fun r(reps: Int, sets: Int, en: String, ar: String, dEn: String, dAr: String, equip: Equip? = null) =
        S(ExType.REPS, reps, sets, en, ar, dEn, dAr, equip)

    private fun p(vararg v: Number): FloatArray = FloatArray(v.size) { v[it].toFloat() }

    private fun skill(
        id: String, en: String, ar: String, dEn: String, dAr: String, color: Int,
        equip: Equip, met: Double, a: FloatArray, b: FloatArray, cycle: Long, vararg stages: S
    ): Skill {
        val list = stages.mapIndexed { i, s ->
            val n = i + 1
            val e = Exercise(
                "sk_${id}_$n", s.en, s.ar, s.dEn, s.dAr, s.type, s.amount, met, a, b,
                if (s.type == ExType.TIME) cycle * 2 else cycle
            )
            e.hold = s.type == ExType.TIME
            e.equip = s.equip ?: equip
            SkillStage(n, e, s.sets)
        }
        return Skill(id, en, ar, dEn, dAr, color, list)
    }

    // ---------- poses (same 11-joint format as Poses) ----------
    private val PLANCHE_A = p(75, 60, 67, 62, 50, 60, 66, 71, 65, 80, 64, 71, 63, 80, 58, 67, 46, 70, 57, 67, 45, 70)
    private val PLANCHE_B = p(75, 60, 67, 62, 42, 63, 66, 71, 65, 80, 64, 71, 63, 80, 28, 64, 14, 65, 27, 64, 13, 65)
    private val LSIT_A = p(44, 49, 40, 58, 42, 74, 40, 70, 40, 82, 41, 70, 41, 82, 54, 66, 60, 74, 53, 66, 59, 74)
    private val LSIT_B = p(44, 49, 40, 58, 42, 74, 40, 70, 40, 82, 41, 70, 41, 82, 58, 74, 74, 74, 57, 74, 73, 74)
    private val HS_A = p(50, 76, 50, 68, 50, 40, 45, 77, 42, 86, 55, 77, 58, 86, 48, 24, 48, 8, 52, 24, 52, 8)
    private val HS_B = p(50, 76, 50, 68, 50, 40, 45, 77, 42, 86, 55, 77, 58, 86, 45, 25, 40, 10, 55, 25, 60, 10)
    private val HSPU_A = p(50, 74, 50, 66, 50, 38, 45, 76, 42, 86, 55, 76, 58, 86, 49, 22, 49, 6, 51, 22, 51, 6)
    private val HSPU_B = p(50, 84, 50, 77, 50, 50, 38, 78, 42, 86, 62, 78, 58, 86, 49, 33, 49, 16, 51, 33, 51, 16)
    private val PISTOL_A = p(50, 14, 50, 24, 50, 52, 58, 36, 68, 38, 57, 37, 67, 39, 52, 70, 50, 88, 60, 66, 68, 74)
    private val PISTOL_B = p(60, 43, 56, 52, 46, 78, 64, 50, 76, 50, 63, 51, 75, 51, 60, 72, 54, 88, 64, 79, 82, 79)
    private val OAP_A = p(80, 55, 72, 58, 46, 69, 72, 69, 72, 80, 62, 58, 55, 62, 32, 74, 18, 80, 31, 74, 17, 80)
    private val OAP_B = p(80, 69, 72, 72, 46, 76, 63, 72, 72, 80, 62, 70, 55, 74, 32, 78, 18, 80, 31, 78, 17, 80)
    private val PULL_A = p(50, 29, 50, 38, 50, 64, 42, 24, 40, 12, 58, 24, 60, 12, 47, 78, 47, 90, 53, 78, 53, 90)
    private val PULL_B = p(50, 8, 50, 20, 50, 48, 34, 22, 40, 12, 66, 22, 60, 12, 47, 62, 47, 74, 53, 62, 53, 74)
    private val DIP_A = p(52, 20, 50, 30, 48, 58, 51, 40, 52, 50, 49, 40, 50, 50, 50, 74, 38, 78, 49, 74, 37, 78)
    private val DIP_B = p(55, 35, 52, 44, 46, 70, 40, 44, 52, 50, 38, 44, 50, 50, 48, 86, 36, 90, 47, 86, 35, 90)
    private val MU_A = p(50, 46, 50, 55, 50, 78, 42, 42, 40, 30, 58, 42, 60, 30, 48, 88, 48, 98, 52, 88, 52, 98)
    private val MU_B = p(50, 3, 50, 12, 50, 40, 43, 21, 40, 30, 57, 21, 60, 30, 48, 52, 48, 64, 52, 52, 52, 64)
    private val FL_A = p(68, 44, 60, 44, 40, 44, 60, 32, 60, 20, 61, 32, 61, 20, 48, 34, 38, 30, 49, 35, 39, 31)
    private val FL_B = p(68, 44, 60, 44, 34, 44, 60, 32, 60, 20, 61, 32, 61, 20, 20, 44, 6, 44, 20, 45, 6, 45)
    private val BL_A = p(68, 48, 60, 44, 40, 46, 58, 32, 60, 20, 59, 32, 61, 20, 46, 54, 38, 58, 47, 55, 39, 59)
    private val BL_B = p(68, 48, 60, 44, 34, 46, 58, 32, 60, 20, 59, 32, 61, 20, 20, 46, 6, 46, 20, 47, 6, 47)
    private val FLAG_A = p(32, 29, 30, 38, 52, 42, 24, 34, 20, 30, 24, 46, 20, 54, 60, 32, 52, 26, 61, 34, 53, 28)
    private val FLAG_B = p(32, 29, 30, 38, 56, 40, 24, 34, 20, 30, 24, 46, 20, 54, 72, 40, 88, 40, 72, 42, 88, 42)

    val all: List<Skill> by lazy {
        listOf(
            skill(
                "planche", "Planche", "البلانش",
                "Hold your whole body horizontal above the floor on straight arms.",
                "ثبّت جسمك كاملًا أفقيًا فوق الأرض على ذراعين مستقيمتين.",
                0xFFFF5A1F.toInt(), Equip.NONE, 6.0, PLANCHE_A, PLANCHE_B, 1400,
                t(20, 3, "Planche Lean", "الميل للأمام (Planche Lean)",
                    "In a push-up position with fingers pointing back, lean your shoulders forward past your hands and hold with straight arms.",
                    "من وضعية الضغط وأصابعك للخلف، مِل بكتفيك للأمام أمام يديك واثبت والذراعان مستقيمتان."),
                t(20, 3, "Frog Stand", "وقفة الضفدع (Frog Stand)",
                    "Squat down, put your hands on the floor, rest your knees on your elbows and lean forward until your feet lift off.",
                    "انزل للقرفصاء، ضع يديك على الأرض، أسند ركبتيك على مرفقيك ومِل للأمام حتى ترتفع قدماك."),
                t(10, 3, "Tuck Planche", "بلانش مضموم (Tuck Planche)",
                    "Lift your body on straight arms with knees tucked to your chest and hips at shoulder height.",
                    "ارفع جسمك على ذراعين مستقيمتين مع ضم الركبتين إلى الصدر والوركان بمستوى الكتفين."),
                t(10, 3, "Advanced Tuck Planche", "بلانش مضموم متقدم",
                    "Like the tuck planche but with a flat back and knees further away from your chest.",
                    "مثل البلانش المضموم لكن بظهر مستقيم والركبتان أبعد عن الصدر."),
                t(8, 3, "Straddle Planche", "بلانش بفتح الساقين (Straddle)",
                    "Extend your legs straight and wide apart while keeping the body horizontal.",
                    "مدّ ساقيك مستقيمتين ومفتوحتين مع إبقاء الجسم أفقيًا."),
                t(6, 3, "Half Lay Planche", "بلانش نصف ممدود (Half Lay)",
                    "Legs together, knees bent at about 90 degrees, body horizontal on straight arms.",
                    "الساقان متلاصقتان والركبتان مثنيتان بحوالي 90 درجة، والجسم أفقي على ذراعين مستقيمتين."),
                t(5, 3, "Full Planche", "البلانش الكامل",
                    "Your whole body straight and horizontal, legs together, supported only by your straight arms.",
                    "جسمك كله مستقيم وأفقي والساقان متلاصقتان، مرتكزًا فقط على ذراعيك المستقيمتين.")
            ),
            skill(
                "l_sit", "L-Sit", "الجلوس على شكل L",
                "Support your body on your hands with legs straight in front of you.",
                "ارفع جسمك على يديك مع مدّ الساقين أمامك على شكل حرف L.",
                0xFF7B61FF.toInt(), Equip.NONE, 4.5, LSIT_A, LSIT_B, 1400,
                t(20, 3, "Foot-Supported L-Sit", "L-Sit مع دعم القدمين",
                    "Sit with hands beside your hips, push down to lift your hips while your heels stay on the floor.",
                    "اجلس واليدان بجانب الوركين، اضغط للأسفل لرفع الوركين مع بقاء الكعبين على الأرض."),
                t(15, 3, "One-Leg Tuck", "رفع ركبة واحدة",
                    "Lift your hips and raise one bent knee toward your chest, then switch.",
                    "ارفع وركيك وارفع ركبة واحدة مثنية نحو صدرك، ثم بدّل."),
                t(15, 3, "Tuck L-Sit", "L-Sit مضموم (Tuck)",
                    "Lift your hips and both bent knees off the floor and hold.",
                    "ارفع وركيك وركبتيك المثنيتين معًا عن الأرض واثبت."),
                t(10, 3, "One-Leg L-Sit", "L-Sit بساق واحدة ممدودة",
                    "From the tuck, extend one leg straight forward, keep the other bent. Switch each set.",
                    "من الوضعية المضمومة مدّ ساقًا للأمام وأبقِ الأخرى مثنية. بدّل في كل مجموعة."),
                t(10, 3, "L-Sit 10 seconds", "L-Sit كامل 10 ثوانٍ",
                    "Both legs straight and together, parallel to the floor. Push your shoulders down.",
                    "الساقان مستقيمتان ومتلاصقتان وموازيتان للأرض. ادفع كتفيك للأسفل."),
                t(30, 2, "L-Sit 30 seconds", "L-Sit كامل 30 ثانية",
                    "Hold the full L-sit for 30 seconds with straight legs and pointed toes.",
                    "اثبت في L-Sit كامل لمدة 30 ثانية مع ساقين مستقيمتين وأصابع ممدودة.")
            ),
            skill(
                "handstand", "Handstand", "الوقوف على اليدين",
                "Balance upside down on your hands.", "توازن ورأسك للأسفل على يديك.",
                0xFF2F80ED.toInt(), Equip.WALL, 5.0, HS_A, HS_B, 1600,
                t(30, 3, "Wall Pike Hold", "وضعية الحرف V على الحائط",
                    "Hands on the floor, walk your feet up the wall until your hips are above your shoulders.",
                    "يداك على الأرض، اصعد بقدميك على الحائط حتى يصبح الوركان فوق الكتفين."),
                t(30, 3, "Chest-to-Wall Handstand", "الوقوف على اليدين ووجهك للحائط",
                    "Walk your feet up the wall until your body is vertical with your chest facing the wall.",
                    "اصعد بقدميك على الحائط حتى يصبح جسمك عموديًا وصدرك مقابل الحائط."),
                t(60, 2, "Wall Handstand 60s", "الوقوف على اليدين دقيقة",
                    "Hold the chest-to-wall handstand for a full minute with a tight body.",
                    "اثبت في الوقوف على اليدين بجانب الحائط دقيقة كاملة مع شدّ الجسم."),
                r(10, 3, "Kick-Up Practice", "تمرين الركلة للصعود",
                    "Practice kicking up to a handstand against the wall softly, with control.",
                    "تدرّب على الركل للصعود للوقوف على اليدين على الحائط بلطف وتحكّم."),
                r(10, 3, "Wall Shoulder Taps", "لمس الكتف على الحائط",
                    "In a chest-to-wall handstand, lift one hand to tap your shoulder, then the other.",
                    "في وضعية الوقوف على اليدين، ارفع يدًا والمس كتفك ثم الأخرى."),
                t(10, 5, "Freestanding 10s", "وقوف حر 10 ثوانٍ",
                    "Kick up away from the wall and balance on your own using your fingers.",
                    "اصعد بعيدًا عن الحائط وتوازن وحدك باستعمال أصابعك.", Equip.NONE),
                t(30, 3, "Freestanding 30s", "وقوف حر 30 ثانية",
                    "Hold a freestanding handstand for 30 seconds.",
                    "اثبت في الوقوف الحر على اليدين 30 ثانية.", Equip.NONE)
            ),
            skill(
                "pistol", "Pistol Squat", "القرفصاء على ساق واحدة",
                "A full squat on one leg with the other leg straight in front.",
                "قرفصاء كاملة على ساق واحدة مع مدّ الساق الأخرى للأمام.",
                0xFF22B573.toInt(), Equip.NONE, 5.5, PISTOL_A, PISTOL_B, 1100,
                r(10, 3, "Split Squats", "القرفصاء المنقسمة",
                    "One foot forward, one back. Lower your back knee toward the floor and stand up. Each leg.",
                    "قدم للأمام وقدم للخلف. أنزل الركبة الخلفية نحو الأرض ثم قف. لكل ساق."),
                r(8, 3, "Assisted Pistol", "قرفصاء ساق واحدة بمساعدة",
                    "Hold a door frame or table and squat on one leg, using your hands for help.",
                    "أمسك إطار باب أو طاولة وانزل على ساق واحدة مستعينًا بيديك."),
                r(8, 3, "Box Pistol", "قرفصاء ساق واحدة على كرسي",
                    "Sit down to a chair on one leg with the other leg straight, then stand up.",
                    "اجلس على كرسي بساق واحدة والأخرى ممدودة ثم قف.", Equip.CHAIR),
                r(5, 3, "Negative Pistol", "النزول البطيء على ساق واحدة",
                    "Lower yourself on one leg as slowly as possible, then stand up with help.",
                    "انزل على ساق واحدة ببطء شديد، ثم قف بمساعدة."),
                r(3, 3, "Full Pistol Squat", "القرفصاء الكاملة على ساق واحدة",
                    "Squat all the way down on one leg and stand up without help.",
                    "انزل حتى الأسفل على ساق واحدة وقف بدون مساعدة."),
                r(8, 3, "8 Pistols Each Leg", "8 تكرارات لكل ساق",
                    "Do 8 controlled pistol squats on each leg.",
                    "قم بـ 8 قرفصاءات بتحكّم على كل ساق.")
            ),
            skill(
                "hspu", "Handstand Push-up", "الضغط مقلوبًا",
                "A push-up upside down in a handstand.", "تمرين ضغط وأنت واقف على يديك.",
                0xFF00A6A6.toInt(), Equip.NONE, 7.0, HSPU_A, HSPU_B, 1100,
                r(10, 3, "Pike Push-ups", "ضغط الحرف V (Pike)",
                    "Hips high like an upside-down V, bend your elbows to bring your head toward the floor.",
                    "الوركان مرتفعان مثل حرف V مقلوب، اثنِ مرفقيك لتقريب رأسك من الأرض."),
                r(8, 3, "Elevated Pike Push-ups", "ضغط V والقدمان مرتفعتان",
                    "Same as pike push-ups with your feet on a chair.",
                    "مثل ضغط V لكن قدماك على كرسي.", Equip.CHAIR),
                t(30, 3, "Wall Handstand Hold", "الثبات مقلوبًا على الحائط",
                    "Hold a handstand against the wall with straight arms.",
                    "اثبت واقفًا على يديك على الحائط والذراعان مستقيمتان.", Equip.WALL),
                r(5, 3, "Negative Wall HSPU", "النزول البطيء مقلوبًا",
                    "In a wall handstand, lower your head to the floor as slowly as possible.",
                    "في الوقوف على اليدين على الحائط، أنزل رأسك نحو الأرض ببطء شديد.", Equip.WALL),
                r(5, 3, "Wall Handstand Push-up", "الضغط مقلوبًا على الحائط",
                    "Lower your head to the floor and press back up against the wall.",
                    "أنزل رأسك نحو الأرض ثم ادفع للأعلى وأنت على الحائط.", Equip.WALL),
                r(3, 3, "Freestanding HSPU", "الضغط مقلوبًا بدون حائط",
                    "Do a handstand push-up balancing on your own.",
                    "قم بالضغط مقلوبًا وأنت متوازن وحدك.")
            ),
            skill(
                "one_arm_pushup", "One-Arm Push-up", "الضغط بيد واحدة",
                "A full push-up using only one arm.", "تمرين ضغط كامل بيد واحدة فقط.",
                0xFFE84393.toInt(), Equip.NONE, 7.0, OAP_A, OAP_B, 1000,
                r(15, 3, "Wide Push-ups", "الضغط الواسع",
                    "Push-ups with hands wider than shoulders to build strength.",
                    "تمرين ضغط واليدان أوسع من الكتفين لبناء القوة."),
                r(8, 3, "Incline Archer Push-ups", "الضغط القوسي المرتفع",
                    "Hands on a table, lower toward one hand while the other arm stays straight.",
                    "يداك على طاولة، انزل نحو يد واحدة بينما تبقى الذراع الأخرى مستقيمة.", Equip.CHAIR),
                r(6, 3, "Archer Push-ups", "الضغط القوسي (Archer)",
                    "On the floor, lower toward one hand while the other arm stays straight to the side.",
                    "على الأرض، انزل نحو يد واحدة بينما تبقى الأخرى ممدودة للجانب."),
                r(5, 3, "Incline One-Arm Push-up", "الضغط بيد واحدة مرتفعًا",
                    "One hand on a table, feet wide, the other hand behind your back.",
                    "يد واحدة على طاولة، القدمان متباعدتان، واليد الأخرى خلف ظهرك.", Equip.CHAIR),
                r(4, 3, "Negative One-Arm Push-up", "النزول البطيء بيد واحدة",
                    "On the floor, lower slowly on one arm, then come back up on both.",
                    "على الأرض، انزل ببطء على يد واحدة ثم اصعد باليدين."),
                r(3, 3, "One-Arm Push-up", "الضغط بيد واحدة",
                    "Feet wide, one hand behind your back, lower and push up on one arm.",
                    "القدمان متباعدتان ويد خلف ظهرك، انزل واصعد بيد واحدة.")
            ),
            skill(
                "pull_up", "Pull-up", "العقلة (Pull-up)",
                "Pull your chin over the bar from a full hang.", "اسحب ذقنك فوق العمود من التعلّق الكامل.",
                0xFF2F80ED.toInt(), Equip.BAR, 6.0, PULL_A, PULL_B, 1100,
                t(30, 3, "Dead Hang", "التعلّق الحر",
                    "Hang from the bar with straight arms and relaxed shoulders.",
                    "تعلّق بالعمود بذراعين مستقيمتين وكتفين مرتخيين."),
                r(10, 3, "Scapula Pulls", "سحب لوحي الكتف",
                    "Hanging with straight arms, pull your shoulders down and back to lift slightly.",
                    "وأنت متعلّق بذراعين مستقيمتين، اسحب كتفيك للأسفل والخلف لترتفع قليلًا."),
                r(10, 3, "Australian Rows", "السحب الأسترالي",
                    "Under a low bar or table, body straight, pull your chest to the bar.",
                    "تحت عمود منخفض أو طاولة والجسم مستقيم، اسحب صدرك نحو العمود.", Equip.LOW_BAR),
                r(5, 3, "Negative Pull-ups", "العقلة السلبية (النزول البطيء)",
                    "Jump to the top position and lower yourself as slowly as possible.",
                    "اقفز لوضعية الأعلى وانزل ببطء شديد."),
                r(6, 3, "Jumping Pull-ups", "العقلة مع القفز",
                    "Use a small jump to help you pull your chin over the bar.",
                    "استعن بقفزة صغيرة لتسحب ذقنك فوق العمود."),
                r(1, 3, "First Pull-up", "أول عقلة كاملة",
                    "From a dead hang, pull your chin over the bar without jumping.",
                    "من التعلّق الحر اسحب ذقنك فوق العمود بدون قفز."),
                r(10, 3, "10 Pull-ups", "10 عقلات",
                    "Do 10 strict pull-ups in a row.", "قم بـ 10 عقلات كاملة متتالية.")
            ),
            skill(
                "dips", "Dips", "المتوازي (Dips)",
                "Lower and push your body up between two bars.", "أنزل جسمك وارفعه بين عمودين.",
                0xFF00A6A6.toInt(), Equip.DIP, 6.0, DIP_A, DIP_B, 1000,
                r(12, 3, "Bench Dips", "الدبس على كرسي",
                    "Hands on a chair behind you, bend your elbows to lower your hips and push up.",
                    "يداك على كرسي خلفك، اثنِ مرفقيك لإنزال الوركين ثم ادفع للأعلى.", Equip.CHAIR),
                t(30, 3, "Support Hold", "الثبات أعلى المتوازي",
                    "Hold yourself at the top with straight arms and shoulders down.",
                    "اثبت في الأعلى بذراعين مستقيمتين وكتفين للأسفل."),
                r(5, 3, "Negative Dips", "النزول البطيء",
                    "From the top, lower yourself slowly until your shoulders are at elbow level.",
                    "من الأعلى انزل ببطء حتى يصل كتفاك لمستوى المرفقين."),
                r(1, 3, "First Dip", "أول دبس كامل",
                    "Lower down and push yourself back to the top.", "انزل ثم ادفع نفسك للأعلى."),
                r(10, 3, "10 Dips", "10 تكرارات", "Do 10 full dips in a row.", "قم بـ 10 تكرارات كاملة متتالية."),
                r(20, 3, "20 Dips", "20 تكرارًا", "Do 20 full dips in a row.", "قم بـ 20 تكرارًا كاملًا متتاليًا.")
            ),
            skill(
                "muscle_up", "Muscle-up", "المسل أب (Muscle-up)",
                "Pull yourself from below the bar to above it in one move.",
                "اسحب نفسك من تحت العمود إلى فوقه في حركة واحدة.",
                0xFFFF3B5C.toInt(), Equip.BAR, 8.0, MU_A, MU_B, 1300,
                r(10, 3, "10 Pull-ups", "10 عقلات", "Build the base: 10 strict pull-ups.", "ابنِ الأساس: 10 عقلات كاملة."),
                r(5, 3, "Chest-to-Bar Pull-ups", "عقلة حتى الصدر",
                    "Pull explosively until your chest touches the bar.", "اسحب بقوة حتى يلمس صدرك العمود."),
                r(8, 3, "Straight Bar Dips", "الدبس فوق العمود",
                    "Support yourself above the bar and do dips on it.", "ارتكز فوق العمود وقم بالدبس عليه."),
                r(5, 3, "Jumping Muscle-up", "المسل أب مع القفز",
                    "Use a jump to get over the bar and finish with a dip.", "استعن بقفزة لتصعد فوق العمود وأنهِ بالدبس."),
                r(3, 3, "Negative Muscle-up", "المسل أب السلبي",
                    "From the top, lower yourself slowly through the transition to a hang.",
                    "من الأعلى انزل ببطء عبر مرحلة الانتقال حتى التعلّق."),
                r(3, 3, "Kipping Muscle-up", "المسل أب بالتأرجح",
                    "Use a small swing of your legs to help you over the bar.", "استعمل تأرجحًا صغيرًا للساقين لمساعدتك على الصعود."),
                r(1, 3, "Strict Muscle-up", "المسل أب الكامل",
                    "From a still hang, pull over the bar without swinging.", "من التعلّق الثابت اصعد فوق العمود بدون تأرجح.")
            ),
            skill(
                "front_lever", "Front Lever", "الفرونت ليفر",
                "Hang from a bar with your body horizontal, facing up.", "تعلّق بالعمود وجسمك أفقي ووجهك للأعلى.",
                0xFF7B61FF.toInt(), Equip.BAR, 6.0, FL_A, FL_B, 1400,
                t(30, 3, "Hollow Body Hold", "وضعية الجسم المجوّف",
                    "Lying on your back, lift shoulders and legs off the floor and press your lower back down.",
                    "استلقِ على ظهرك وارفع كتفيك وساقيك عن الأرض مع إلصاق أسفل ظهرك بالأرض.", Equip.NONE),
                t(30, 3, "Active Hang", "التعلّق النشط",
                    "Hang with straight arms and pull your shoulders down away from your ears.",
                    "تعلّق بذراعين مستقيمتين واسحب كتفيك للأسفل بعيدًا عن أذنيك."),
                t(10, 3, "Tuck Front Lever", "فرونت ليفر مضموم",
                    "Hang, tuck your knees to your chest and lift your body until your back is horizontal.",
                    "تعلّق، اضمم ركبتيك لصدرك وارفع جسمك حتى يصبح ظهرك أفقيًا."),
                t(10, 3, "Advanced Tuck Front Lever", "فرونت ليفر مضموم متقدم",
                    "Like the tuck but with a flat back and hips open to 90 degrees.", "مثل المضموم لكن بظهر مستقيم والوركان مفتوحان 90 درجة."),
                t(8, 3, "One-Leg Front Lever", "فرونت ليفر بساق واحدة",
                    "Extend one leg straight while the other stays tucked.", "مدّ ساقًا واحدة وأبقِ الأخرى مضمومة."),
                t(6, 3, "Straddle Front Lever", "فرونت ليفر بفتح الساقين",
                    "Both legs straight and wide apart, body horizontal.", "الساقان مستقيمتان ومفتوحتان والجسم أفقي."),
                t(5, 3, "Full Front Lever", "الفرونت ليفر الكامل",
                    "Your whole body straight and horizontal under the bar, legs together.", "جسمك كله مستقيم وأفقي تحت العمود والساقان متلاصقتان.")
            ),
            skill(
                "back_lever", "Back Lever", "الباك ليفر",
                "Hang from a bar with your body horizontal, facing down.", "تعلّق بالعمود وجسمك أفقي ووجهك للأسفل.",
                0xFFFFB020.toInt(), Equip.BAR, 6.0, BL_A, BL_B, 1400,
                r(3, 3, "Skin the Cat", "حركة القلب (Skin the Cat)",
                    "Hang, tuck your knees and rotate backward through your arms slowly, then return.",
                    "تعلّق، اضمم ركبتيك ودُر للخلف بين ذراعيك ببطء ثم ارجع."),
                t(15, 3, "German Hang", "التعلّق الألماني",
                    "Rotate back through your arms and hold at the bottom with shoulders stretched.",
                    "دُر للخلف بين ذراعيك واثبت في الأسفل مع إطالة الكتفين."),
                t(10, 3, "Tuck Back Lever", "باك ليفر مضموم",
                    "From the german hang, lift to a horizontal back with knees tucked.", "من التعلّق الألماني ارتفع حتى يصبح ظهرك أفقيًا والركبتان مضمومتان."),
                t(10, 3, "Advanced Tuck Back Lever", "باك ليفر مضموم متقدم",
                    "Flat back, hips open to 90 degrees.", "ظهر مستقيم والوركان مفتوحان 90 درجة."),
                t(8, 3, "Straddle Back Lever", "باك ليفر بفتح الساقين",
                    "Legs straight and wide apart, body horizontal and facing down.", "الساقان مستقيمتان ومفتوحتان والجسم أفقي ووجهك للأسفل."),
                t(5, 3, "Full Back Lever", "الباك ليفر الكامل",
                    "Your whole body straight and horizontal, legs together, facing down.", "جسمك كله مستقيم وأفقي والساقان متلاصقتان ووجهك للأسفل.")
            ),
            skill(
                "human_flag", "Human Flag", "العلم البشري",
                "Hold your body horizontal to the side while gripping a vertical pole.",
                "ثبّت جسمك أفقيًا للجانب وأنت ممسك بعمود عمودي.",
                0xFFE84393.toInt(), Equip.POLE, 7.0, FLAG_A, FLAG_B, 1400,
                t(30, 3, "Side Plank", "البلانك الجانبي",
                    "On one forearm with your body straight to the side. Each side.", "على ساعد واحد وجسمك مستقيم للجانب. لكل جهة.", Equip.NONE),
                t(15, 3, "Vertical Flag", "العلم العمودي",
                    "Grip the pole, top arm pulls and bottom arm pushes, lift your feet with your body vertical.",
                    "أمسك العمود، الذراع العليا تسحب والسفلى تدفع، وارفع قدميك وجسمك عمودي."),
                t(10, 3, "Tuck Flag", "علم مضموم",
                    "From the vertical flag, tuck your knees and bring your hips to the side.", "من العلم العمودي اضمم ركبتيك وحرّك الوركين للجانب."),
                t(8, 3, "One-Leg Flag", "علم بساق واحدة",
                    "Extend one leg straight while the other stays tucked.", "مدّ ساقًا واحدة وأبقِ الأخرى مضمومة."),
                t(6, 3, "Straddle Flag", "علم بفتح الساقين",
                    "Both legs straight and wide apart, body close to horizontal.", "الساقان مستقيمتان ومفتوحتان والجسم قريب من الأفقي."),
                t(5, 3, "Full Human Flag", "العلم البشري الكامل",
                    "Your body straight and horizontal, legs together, like a flag on a pole.", "جسمك مستقيم وأفقي والساقان متلاصقتان مثل علم على عمود.")
            )
        )
    }

    private val exMap: Map<String, Exercise> by lazy {
        val m = HashMap<String, Exercise>()
        for (s in all) for (st in s.stages) m[st.ex.id] = st.ex
        m
    }

    fun exercise(id: String): Exercise? = if (id.startsWith("sk_")) exMap[id] else null

    fun get(id: String): Skill = all.firstOrNull { it.id == id } ?: all[0]

    /** Practice session for a stage: warm-up, the stage sets, cool-down. */
    fun stageWorkout(skill: Skill, number: Int): Workout {
        val stage = skill.stages[(number - 1).coerceIn(0, skill.stages.size - 1)]
        val steps = ArrayList<Step>()
        steps.add(Step(Exercises.get("arm_circles"), 30))
        steps.add(Step(Exercises.get("jumping_jacks"), 30))
        for (i in 0 until stage.sets) steps.add(Step(stage.ex, stage.ex.base))
        steps.add(Step(Exercises.get(if (skill.id == "pistol") "quad_stretch" else "child_pose"), 30))
        return Workout(
            "skill:${skill.id}:$number",
            "${skill.en} - Stage $number", "${skill.ar} - المرحلة $number",
            steps, skill.color, stage.ex.en, stage.ex.ar
        )
    }

    /** Ready-made calisthenics sessions. */
    val workouts: List<Workout> by lazy {
        fun w(id: String, en: String, ar: String, color: Int, sEn: String, sAr: String, vararg items: Pair<String, Int>) =
            Workout("cali:$id", en, ar, items.map { Step(Exercises.get(it.first), it.second) }, color, sEn, sAr)
        listOf(
            w(
                "beginner", "Calisthenics Beginner", "كاليستنيكس للمبتدئين", 0xFF22B573.toInt(), "Build the basics", "ابنِ الأساسيات",
                "jumping_jacks" to 30, "sk_hspu_1" to 8, "sk_l_sit_1" to 20, "sk_pistol_1" to 10, "sk_planche_1" to 15,
                "pushups" to 10, "sk_front_lever_1" to 20, "sk_handstand_1" to 20, "child_pose" to 30
            ),
            w(
                "intermediate", "Calisthenics Intermediate", "كاليستنيكس متوسط", 0xFF2F80ED.toInt(), "Get stronger", "كن أقوى",
                "jumping_jacks" to 30, "sk_hspu_1" to 12, "sk_l_sit_3" to 15, "sk_pistol_2" to 8, "sk_planche_2" to 20,
                "sk_one_arm_pushup_3" to 6, "sk_front_lever_1" to 30, "sk_handstand_2" to 30, "child_pose" to 30
            ),
            w(
                "advanced", "Calisthenics Advanced", "كاليستنيكس متقدم", 0xFFFF3B5C.toInt(), "For strong athletes", "للرياضيين الأقوياء",
                "jumping_jacks" to 30, "sk_hspu_4" to 5, "sk_l_sit_5" to 10, "sk_pistol_5" to 4, "sk_planche_3" to 10,
                "sk_one_arm_pushup_5" to 4, "sk_handstand_5" to 10, "burpees" to 10, "child_pose" to 30
            ),
            w(
                "bar", "Bar Workout", "تمرين العمود", 0xFF7B61FF.toInt(), "Pull & push", "سحب ودفع",
                "arm_circles" to 30, "sk_pull_up_1" to 30, "sk_pull_up_2" to 10, "sk_pull_up_4" to 5, "sk_dips_2" to 20,
                "sk_dips_3" to 6, "sk_front_lever_2" to 20, "sk_pull_up_4" to 5, "sk_dips_3" to 6, "child_pose" to 30
            )
        )
    }
}

/** Equipment notes for a workout (shown at the start only). */
fun Workout.equipmentNotes(): List<String> =
    steps.map { it.ex.equip }.filter { it != Equip.NONE }.distinct().map { it.note }
