package com.mrmd.homeworkout

import kotlin.math.roundToInt

/**
 * Nutrition data: foods, meal cards and the calorie calculator.
 * All values are estimates from common nutrition tables.
 * To change a card, edit the CARDS list below (food id, base amount, scalable or fixed).
 */

/** "Do I have it?" groups. Foods with no group (salad, oil, tea...) are pantry basics, always available. */
enum class Have(val en: String, val ar: String, val emoji: String) {
    EGGS("Eggs", "بيض", "🥚"), BREAD("Whole wheat bread", "خبز القمح الكامل", "🍞"), MSEMEN("Msemen", "مسمن", "🫓"),
    HARCHA("Harcha", "حرشة", "🫓"), BAGHRIR("Baghrir", "بغرير", "🥞"), RICE("Rice", "أرز", "🍚"),
    POTATO("Potatoes", "بطاطا", "🥔"), CHICKEN("Chicken", "دجاج", "🍗"), MEAT("Meat / kefta", "لحم / كفتة", "🥩"),
    FISH("Sardines", "سردين", "🐟"), TUNA("Tuna", "تونة", "🐟"), LENTILS("Lentils", "عدس", "🥣"),
    CHICKPEAS("Chickpeas", "حمص", "🫘"), BISSARA("Bissara", "بيصارة", "🥣"), HARIRA("Harira", "حريرة", "🍲"),
    COUSCOUS("Couscous", "كسكس", "🍲"), PASTA("Pasta", "معكرونة", "🍝"), OATS("Oats", "شوفان", "🥣"),
    MILK("Milk", "حليب", "🥛"), LBEN("Lben", "لبن", "🥛"), YOGURT("Yogurt", "ياغورت", "🥛"),
    CHEESE("Cheese", "جبن", "🧀"), DATES("Dates", "تمر", "🌴"), FRUIT("Fruits", "فواكه", "🍌"),
    NUTS("Nuts / peanut butter", "لوز / زبدة الفول السوداني", "🥜"), AVOCADO("Avocado", "أفوكادو", "🥑");

    val label: String get() = tr(en, ar)
}

class Food(
    val id: String,
    val en: String,
    val ar: String,
    /** null = grams; otherwise the unit name */
    val unitEn: String?,
    val unitAr: String?,
    /** per unit, or per 100 g for gram foods */
    val kcal: Double, val protein: Double, val carbs: Double, val fat: Double,
    val step: Double, val min: Double, val max: Double,
    val have: Have?,
    val emoji: String
) {
    val name: String get() = tr(en, ar)
    val grams: Boolean get() = unitEn == null
    private fun per(a: Double) = if (grams) a / 100.0 else a
    fun kcalFor(a: Double) = kcal * per(a)
    fun proteinFor(a: Double) = protein * per(a)
    fun carbsFor(a: Double) = carbs * per(a)
    fun fatFor(a: Double) = fat * per(a)

    fun amountText(a: Double): String {
        if (grams) return tr("${a.roundToInt()} g $en", "${a.roundToInt()} غ $ar")
        if (unitEn.isNullOrEmpty() || unitEn == "×") return "${frac(a)} " + tr(en, ar)
        return "${frac(a)} " + tr("$unitEn $en", "$unitAr $ar")
    }

    companion object {
        fun frac(x: Double): String {
            val w = x.toInt()
            val r = ((x - w) * 4).roundToInt()
            val f = when (r) { 1 -> "¼"; 2 -> "½"; 3 -> "¾"; else -> "" }
            return when {
                w == 0 && f.isNotEmpty() -> f
                f.isEmpty() -> w.toString()
                else -> "$w$f"
            }
        }
    }
}

class Portion(val food: Food, val amount: Double) {
    val kcal get() = food.kcalFor(amount)
    val text get() = food.amountText(amount)
}

class MealItem(val food: String, val amount: Double, val scalable: Boolean)

enum class MealType(val en: String, val ar: String, val share: Double, val ramadan: Boolean) {
    BREAKFAST("Breakfast", "الفطور", 0.25, false),
    LUNCH("Lunch", "الغداء", 0.35, false),
    DINNER("Dinner", "العشاء", 0.28, false),
    SNACK("Snacks", "وجبة خفيفة", 0.12, false),
    IFTAR("Iftar", "الإفطار", 0.45, true),
    SUHOOR("Suhoor", "السحور", 0.40, true),
    RAMADAN_SNACK("After Taraweeh", "بعد التراويح", 0.15, true);

    val title: String get() = tr(en, ar)

    companion object {
        fun forMode(ramadan: Boolean): List<MealType> = values().filter { it.ramadan == ramadan }
    }
}

class MealCard(val id: String, val en: String, val ar: String, val type: MealType, val items: List<MealItem>) {
    val name: String get() = tr(en, ar)
    val haves: Set<Have> get() = items.mapNotNull { Nutrition.food(it.food).have }.toSet()
}

class NutritionTargets(val kcal: Int, val protein: Int, val carbs: Int, val fat: Int)

object Nutrition {
    private fun f(
        id: String, en: String, ar: String, unitEn: String?, unitAr: String?,
        kcal: Double, p: Double, c: Double, fat: Double,
        step: Double, min: Double, max: Double, have: Have?, emoji: String
    ) = Food(id, en, ar, unitEn, unitAr, kcal, p, c, fat, step, min, max, have, emoji)

    val foods: List<Food> = listOf(
        f("bread", "whole wheat bread", "خبز القمح الكامل", "loaf", "خبزة", 620.0, 25.0, 105.0, 8.0, 0.25, 0.25, 2.0, Have.BREAD, "🍞"),
        f("msemen", "whole wheat msemen", "مسمن القمح الكامل", "", "", 320.0, 7.0, 40.0, 14.0, 0.25, 0.25, 0.5, Have.MSEMEN, "🫓"),
        f("harcha", "semolina harcha", "حرشة السميد", "", "", 280.0, 6.0, 38.0, 11.0, 0.25, 0.25, 0.5, Have.HARCHA, "🫓"),
        f("baghrir", "baghrir", "بغرير", "", "", 130.0, 4.0, 26.0, 1.0, 0.5, 0.5, 1.0, Have.BAGHRIR, "🥞"),
        f("egg", "eggs", "بيض", "×", "×", 72.0, 6.3, 0.4, 4.8, 1.0, 1.0, 4.0, Have.EGGS, "🥚"),
        f("rice", "cooked rice", "أرز مطبوخ", null, null, 130.0, 2.7, 28.0, 0.3, 25.0, 50.0, 400.0, Have.RICE, "🍚"),
        f("potato", "boiled potato", "بطاطا مسلوقة", "medium", "حبة متوسطة", 130.0, 2.8, 30.0, 0.2, 0.5, 0.5, 4.0, Have.POTATO, "🥔"),
        f("chicken", "cooked chicken breast", "صدر دجاج مطبوخ", null, null, 165.0, 31.0, 0.0, 3.6, 25.0, 75.0, 300.0, Have.CHICKEN, "🍗"),
        f("beef", "lean beef", "لحم بقري قليل الدهن", null, null, 217.0, 26.0, 0.0, 12.0, 25.0, 75.0, 250.0, Have.MEAT, "🥩"),
        f("kefta", "grilled kefta", "كفتة مشوية", null, null, 230.0, 20.0, 2.0, 16.0, 25.0, 75.0, 250.0, Have.MEAT, "🍢"),
        f("sardine", "grilled sardines", "سردين مشوي", null, null, 208.0, 25.0, 0.0, 11.0, 25.0, 75.0, 250.0, Have.FISH, "🐟"),
        f("tuna", "tuna in water", "تونة بالماء", null, null, 116.0, 26.0, 0.0, 1.0, 20.0, 60.0, 200.0, Have.TUNA, "🐟"),
        f("lentils", "cooked lentils", "عدس مطبوخ", null, null, 116.0, 9.0, 20.0, 0.4, 25.0, 100.0, 400.0, Have.LENTILS, "🥣"),
        f("chickpea", "cooked chickpeas", "حمص مطبوخ", null, null, 164.0, 8.9, 27.0, 2.6, 25.0, 75.0, 300.0, Have.CHICKPEAS, "🫘"),
        f("bissara", "bissara", "بيصارة", "bowl", "صحن", 200.0, 12.0, 30.0, 5.0, 0.5, 0.5, 2.0, Have.BISSARA, "🥣"),
        f("harira", "harira", "حريرة", "bowl", "صحن", 220.0, 11.0, 32.0, 5.0, 0.5, 0.5, 2.0, Have.HARIRA, "🍲"),
        f("couscous", "whole wheat couscous", "كسكس القمح الكامل", null, null, 112.0, 3.8, 23.0, 0.2, 25.0, 100.0, 450.0, Have.COUSCOUS, "🍲"),
        f("pasta", "whole wheat pasta", "معكرونة القمح الكامل", null, null, 124.0, 5.3, 26.5, 0.5, 25.0, 100.0, 400.0, Have.PASTA, "🍝"),
        f("tajine", "vegetable tajine", "طاجين خضر", "bowl", "صحن", 150.0, 4.0, 20.0, 6.0, 0.5, 0.5, 2.0, null, "🥘"),
        f("soup", "vegetable soup", "شربة خضر", "bowl", "صحن", 90.0, 3.0, 15.0, 2.0, 0.5, 0.5, 3.0, null, "🍲"),
        f("salad", "Moroccan salad", "سلطة مغربية", "bowl", "صحن", 40.0, 1.5, 7.0, 0.5, 0.5, 0.5, 2.0, null, "🥗"),
        f("oil", "olive oil", "زيت الزيتون", "tbsp", "ملعقة كبيرة", 119.0, 0.0, 0.0, 13.5, 0.5, 0.5, 1.0, null, "🫒"),
        f("olives", "olives (10)", "زيتون (10 حبات)", "×", "×", 45.0, 0.3, 1.0, 4.5, 1.0, 1.0, 2.0, null, "🫒"),
        f("avocado", "avocado", "أفوكادو", "", "", 320.0, 4.0, 18.0, 30.0, 0.5, 0.5, 1.0, Have.AVOCADO, "🥑"),
        f("yogurt", "yogurt", "ياغورت", "cup", "علبة", 75.0, 4.5, 6.0, 3.5, 1.0, 1.0, 3.0, Have.YOGURT, "🥛"),
        f("milk", "milk (250 ml)", "حليب (250 مل)", "glass", "كأس", 120.0, 8.0, 12.0, 4.5, 0.5, 0.5, 2.0, Have.MILK, "🥛"),
        f("lben", "lben (250 ml)", "لبن (250 مل)", "glass", "كأس", 100.0, 8.0, 12.0, 2.0, 0.5, 0.5, 2.0, Have.LBEN, "🥛"),
        f("jben", "fresh cheese (jben)", "جبن طري (جبن بلدي)", null, null, 150.0, 10.0, 3.0, 11.0, 25.0, 25.0, 100.0, Have.CHEESE, "🧀"),
        f("cheese", "cheese triangles", "جبنة مثلثات", "×", "×", 42.0, 1.9, 1.0, 3.4, 1.0, 1.0, 2.0, Have.CHEESE, "🧀"),
        f("oats", "oats", "شوفان", null, null, 375.0, 13.0, 67.0, 6.5, 10.0, 20.0, 100.0, Have.OATS, "🥣"),
        f("dates", "dates", "تمر", "×", "×", 28.0, 0.2, 7.5, 0.0, 1.0, 1.0, 7.0, Have.DATES, "🌴"),
        f("banana", "banana", "موزة", "×", "×", 105.0, 1.3, 27.0, 0.4, 1.0, 1.0, 2.0, Have.FRUIT, "🍌"),
        f("apple", "apple", "تفاحة", "×", "×", 95.0, 0.5, 25.0, 0.3, 1.0, 1.0, 2.0, Have.FRUIT, "🍎"),
        f("orange", "orange", "برتقالة", "×", "×", 62.0, 1.2, 15.0, 0.2, 1.0, 1.0, 2.0, Have.FRUIT, "🍊"),
        f("almonds", "almonds (10)", "لوز (10 حبات)", "×", "×", 70.0, 2.5, 2.6, 6.0, 1.0, 1.0, 3.0, Have.NUTS, "🌰"),
        f("pbutter", "peanut butter", "زبدة الفول السوداني", "tbsp", "ملعقة كبيرة", 94.0, 4.0, 3.0, 8.0, 1.0, 1.0, 2.0, Have.NUTS, "🥜"),
        f("honey", "honey", "عسل", "tsp", "ملعقة صغيرة", 21.0, 0.0, 5.8, 0.0, 1.0, 1.0, 2.0, null, "🍯"),
        f("atay", "mint tea, no sugar", "أتاي بدون سكر", "glass", "كأس", 2.0, 0.0, 0.5, 0.0, 1.0, 1.0, 2.0, null, "🍵"),
        f("atay1", "mint tea, 1 sugar cube", "أتاي بقطعة سكر", "glass", "كأس", 18.0, 0.0, 4.5, 0.0, 1.0, 1.0, 2.0, null, "🍵"),
        f("nousnous", "coffee with milk", "قهوة نص نص", "cup", "كأس", 60.0, 3.0, 5.0, 3.0, 1.0, 1.0, 1.0, null, "☕")
    )

    private val foodMap = foods.associateBy { it.id }
    fun food(id: String): Food = foodMap[id] ?: foods[0]

    private fun i(food: String, amount: Number, scalable: Boolean = false) = MealItem(food, amount.toDouble(), scalable)
    private fun card(id: String, en: String, ar: String, type: MealType, vararg items: MealItem) = MealCard(id, en, ar, type, items.toList())

    val cards: List<MealCard> = listOf(
        // ---------- breakfast ----------
        card("b1", "Eggs & bread", "بيض وخبز", MealType.BREAKFAST, i("egg", 2, true), i("bread", 0.5, true), i("salad", 1), i("atay", 1)),
        card("b2", "Msemen & eggs", "مسمن بالبيض", MealType.BREAKFAST, i("msemen", 0.25), i("egg", 2, true), i("jben", 50, true), i("orange", 1), i("atay", 1)),
        card("b3", "Oats with milk", "شوفان بالحليب", MealType.BREAKFAST, i("oats", 50, true), i("milk", 1), i("banana", 1), i("honey", 1), i("almonds", 1, true)),
        card("b4", "Harcha & lben", "حرشة ولبن", MealType.BREAKFAST, i("harcha", 0.25), i("lben", 1), i("egg", 2, true), i("olives", 1)),
        card("b5", "Bissara", "بيصارة", MealType.BREAKFAST, i("bissara", 1, true), i("oil", 0.5), i("bread", 0.25, true)),
        card("b6", "Baghrir with honey", "بغرير بالعسل", MealType.BREAKFAST, i("baghrir", 1), i("honey", 1), i("lben", 1), i("egg", 2, true)),
        card("b7", "Yogurt & fruit", "ياغورت وفواكه", MealType.BREAKFAST, i("yogurt", 2, true), i("banana", 1), i("oats", 30, true), i("almonds", 1)),
        card("b8", "Peanut butter toast", "خبز بزبدة الفول السوداني", MealType.BREAKFAST, i("bread", 0.5, true), i("pbutter", 1), i("banana", 1), i("nousnous", 1)),
        // ---------- lunch ----------
        card("l1", "Rice & chicken", "أرز ودجاج", MealType.LUNCH, i("rice", 200, true), i("chicken", 150, true), i("salad", 1), i("oil", 0.5)),
        card("l2", "Couscous with chicken", "كسكس بالدجاج", MealType.LUNCH, i("couscous", 250, true), i("chicken", 120, true), i("tajine", 1), i("lben", 1)),
        card("l3", "Vegetable tajine with meat", "طاجين خضر باللحم", MealType.LUNCH, i("tajine", 1), i("beef", 120, true), i("bread", 0.5, true)),
        card("l4", "Lentils", "عدس", MealType.LUNCH, i("lentils", 250, true), i("bread", 0.25, true), i("salad", 1), i("oil", 0.5), i("yogurt", 1)),
        card("l5", "Sardines & potatoes", "سردين وبطاطا", MealType.LUNCH, i("sardine", 150, true), i("potato", 2, true), i("salad", 1)),
        card("l6", "Potatoes, eggs & rice", "بطاطا وبيض وأرز", MealType.LUNCH, i("potato", 1), i("egg", 3, true), i("rice", 200, true), i("salad", 1)),
        card("l7", "Pasta with tuna", "معكرونة بالتونة", MealType.LUNCH, i("pasta", 250, true), i("tuna", 100, true), i("oil", 0.5), i("salad", 1), i("apple", 1)),
        card("l8", "Kefta & chickpeas", "كفتة وحمص", MealType.LUNCH, i("kefta", 120, true), i("chickpea", 150, true), i("salad", 1), i("bread", 0.25, true)),
        // ---------- dinner ----------
        card("d1", "Harira", "حريرة", MealType.DINNER, i("harira", 1, true), i("dates", 3), i("egg", 1), i("bread", 0.25, true)),
        card("d2", "Omelette & salad", "أومليت وسلطة", MealType.DINNER, i("egg", 3, true), i("bread", 0.5, true), i("salad", 1), i("jben", 50)),
        card("d3", "Tuna salad", "سلطة التونة", MealType.DINNER, i("tuna", 120, true), i("potato", 1), i("salad", 1), i("oil", 0.5), i("bread", 0.25, true)),
        card("d4", "Chicken with vegetables", "دجاج بالخضر", MealType.DINNER, i("chicken", 150, true), i("tajine", 1), i("bread", 0.25, true)),
        card("d5", "Soup & cheese", "شربة وجبن", MealType.DINNER, i("soup", 2, true), i("bread", 0.5, true), i("cheese", 2), i("yogurt", 1)),
        card("d6", "Lben & eggs", "لبن وبيض", MealType.DINNER, i("lben", 1), i("egg", 2, true), i("bread", 0.5, true), i("olives", 1)),
        card("d7", "Light bissara", "بيصارة خفيفة", MealType.DINNER, i("bissara", 1, true), i("oil", 0.5), i("bread", 0.25, true), i("olives", 1)),
        card("d8", "Avocado & eggs", "أفوكادو وبيض", MealType.DINNER, i("avocado", 0.5), i("egg", 2, true), i("bread", 0.5, true)),
        // ---------- snacks ----------
        card("s1", "Banana & almonds", "موز ولوز", MealType.SNACK, i("banana", 1), i("almonds", 2, true)),
        card("s2", "Yogurt & dates", "ياغورت وتمر", MealType.SNACK, i("yogurt", 1, true), i("dates", 3, true), i("almonds", 1)),
        card("s3", "Apple & peanut butter", "تفاح بزبدة الفول السوداني", MealType.SNACK, i("apple", 1), i("pbutter", 1, true)),
        card("s4", "Lben & oats", "لبن وشوفان", MealType.SNACK, i("lben", 1, true), i("oats", 30, true)),
        card("s5", "Orange, cheese & bread", "برتقال وجبن وخبز", MealType.SNACK, i("orange", 1), i("jben", 50, true), i("bread", 0.25, true)),
        card("s6", "Tea & ¼ msemen", "أتاي وربع مسمن", MealType.SNACK, i("msemen", 0.25), i("atay1", 1), i("almonds", 1, true)),
        // ---------- Ramadan ----------
        card("r1", "Harira iftar", "إفطار الحريرة", MealType.IFTAR, i("dates", 3), i("harira", 1, true), i("egg", 1), i("msemen", 0.25), i("milk", 1)),
        card("r2", "Chicken iftar", "إفطار بالدجاج", MealType.IFTAR, i("dates", 3), i("milk", 1), i("soup", 1), i("chicken", 120, true), i("bread", 0.25, true), i("salad", 1)),
        card("r3", "Baghrir iftar", "إفطار بالبغرير", MealType.IFTAR, i("dates", 3), i("harira", 1, true), i("baghrir", 1), i("honey", 1), i("egg", 1)),
        card("u1", "Oats suhoor", "سحور الشوفان", MealType.SUHOOR, i("oats", 60, true), i("milk", 1), i("banana", 1), i("dates", 2), i("almonds", 1)),
        card("u2", "Eggs suhoor", "سحور البيض", MealType.SUHOOR, i("egg", 2, true), i("bread", 0.5, true), i("jben", 50), i("yogurt", 1), i("salad", 1)),
        card("u3", "Lben suhoor", "سحور اللبن", MealType.SUHOOR, i("lben", 1), i("bread", 0.5, true), i("olives", 1), i("egg", 2, true), i("dates", 2))
    )

    fun cardsFor(type: MealType): List<MealCard> =
        if (type == MealType.RAMADAN_SNACK) cards.filter { it.type == MealType.SNACK }
        else cards.filter { it.type == type }

    fun cardById(id: String): MealCard? = cards.firstOrNull { it.id == id }

    private fun roundTo(x: Double, step: Double) = (x / step).roundToInt() * step

    /** The card's portions scaled so the meal is close to [targetKcal]. Capped foods never go above their limit. */
    fun portions(card: MealCard, targetKcal: Double): List<Portion> {
        var fixed = 0.0
        var scal = 0.0
        for (it in card.items) {
            val k = food(it.food).kcalFor(it.amount)
            if (it.scalable) scal += k else fixed += k
        }
        val factor = if (scal > 0) ((targetKcal - fixed) / scal).coerceIn(0.5, 2.2) else 1.0
        return card.items.map {
            val fd = food(it.food)
            val a = if (it.scalable) roundTo(it.amount * factor, fd.step).coerceIn(fd.min, fd.max) else it.amount
            Portion(fd, a)
        }
    }

    // ---------------- calculator ----------------

    fun targets(prefs: Prefs): NutritionTargets {
        val w = prefs.weightKg.toDouble()
        val h = prefs.heightCm.toDouble()
        val male = prefs.sex != 1
        val bmr = 10 * w + 6.25 * h - 5 * prefs.age + if (male) 5 else -161
        val tdee = bmr * when (prefs.activity) { 1 -> 1.375; 2 -> 1.55; 3 -> 1.725; else -> 1.2 }
        val bmi = Stats.bmi(prefs.weightKg, prefs.heightCm)
        var kcal = when (prefs.goal) {
            0 -> if (bmi < 18.5f) tdee else tdee * 0.8
            1 -> tdee * 1.1
            else -> tdee
        }
        val floor = if (male) 1500.0 else 1200.0
        if (kcal < floor) kcal = floor
        val k = ((kcal / 10).roundToInt() * 10)
        val protein = (w * when (prefs.goal) { 0 -> 1.8; 1 -> 2.0; else -> 1.4 }).roundToInt()
        val fat = (k * 0.27 / 9).roundToInt()
        val carbs = ((k - protein * 4 - fat * 9) / 4.0).roundToInt().coerceAtLeast(0)
        return NutritionTargets(k, protein, carbs, fat)
    }
}
