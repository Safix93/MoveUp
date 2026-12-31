package com.moveup.app.domain

import com.moveup.app.data.Exercise
import com.moveup.app.data.MuscleGroup
import com.moveup.app.data.Presets
import com.moveup.app.data.Workout
import com.moveup.app.i18n.tr
import com.moveup.app.util.formatShort
import com.moveup.app.util.formatWeight
import java.time.LocalDate

/** Zones dessinées sur la silhouette (une par muscle). */
enum class BodyRegion {
    CHEST_UPPER, CHEST, SERRATUS, FRONT_DELTS, SIDE_DELTS, TRICEPS, LATS, TERES_MAJOR, TRAPS, MID_TRAPS, RHOMBOIDS, ROTATOR_CUFF, REAR_DELTS, BICEPS, FOREARMS, LOWER_BACK, QUADS, HAMSTRINGS, GLUTES, GLUTE_MED, ADDUCTORS, HIP_FLEXORS, CALVES, SOLEUS, TIBIALIS, ABS, OBLIQUES,
}

/**
 * Muscle ciblé par le coach. `key` est stocké dans les préférences : ne jamais le renommer.
 * [group] : 0 = poussée, 1 = tirage, 2 = jambes, 3 = gainage (sert à répartir les séances).
 * [presets] : exercices, du plus complet au plus ciblé.
 */
enum class TargetMuscle(
    val key: String,
    private val fr: String,
    private val en: String,
    /** « les pectoraux », pour les phrases du coach. */
    private val frThe: String,
    val front: Boolean,
    val region: BodyRegion,
    val big: Boolean,
    val group: Int,
    val presets: List<String>,
    /** Groupes des exercices personnalisés rattachés à ce muscle. */
    val fallback: Set<MuscleGroup>,
    /** Répétitions visées par série. */
    val reps: Int,
    /** Repos entre deux séries (secondes). */
    val restSec: Int,
) {
    CHEST_UPPER("chest_upper", "Pectoraux (haut)", "Upper chest", "le haut des pectoraux", true, BodyRegion.CHEST_UPPER, false, 0,
        listOf("incline_press", "dumbbell_press", "cable_fly"),
        setOf(MuscleGroup.CHEST), 10, 90),
    CHEST("chest", "Pectoraux (milieu et bas)", "Mid & lower chest", "les pectoraux", true, BodyRegion.CHEST, true, 0,
        listOf("bench_press", "pec_deck", "dumbbell_press", "decline_press", "cable_fly", "dips"),
        setOf(MuscleGroup.CHEST), 10, 120),
    SERRATUS("serratus", "Dentelé antérieur", "Serratus anterior", "le dentelé", true, BodyRegion.SERRATUS, false, 0,
        listOf("straight_arm_pulldown", "dumbbell_pullover"),
        emptySet(), 12, 60),
    FRONT_DELTS("front_delts", "Épaules (avant)", "Front delts", "l'avant des épaules", true, BodyRegion.FRONT_DELTS, false, 0,
        listOf("overhead_press", "front_raise"),
        setOf(MuscleGroup.SHOULDERS), 10, 90),
    SIDE_DELTS("side_delts", "Épaules (côté)", "Side delts", "le côté des épaules", true, BodyRegion.SIDE_DELTS, false, 0,
        listOf("lateral_raise", "upright_row"),
        setOf(MuscleGroup.SHOULDERS), 12, 75),
    TRICEPS("triceps", "Triceps", "Triceps", "les triceps", false, BodyRegion.TRICEPS, false, 0,
        listOf("triceps_pushdown", "dips", "overhead_triceps", "close_grip_bench", "skull_crusher"),
        setOf(MuscleGroup.ARMS), 12, 75),
    LATS("lats", "Grand dorsal", "Lats", "le grand dorsal", false, BodyRegion.LATS, true, 1,
        listOf("lat_pulldown", "seated_row", "pull_up", "barbell_row", "dumbbell_row", "straight_arm_pulldown"),
        setOf(MuscleGroup.BACK), 10, 120),
    TERES_MAJOR("teres_major", "Grand rond", "Teres major", "le grand rond", false, BodyRegion.TERES_MAJOR, false, 1,
        listOf("lat_pulldown", "seated_row", "dumbbell_row"),
        emptySet(), 12, 75),
    TRAPS("traps", "Trapèzes (supérieur)", "Upper traps", "le haut des trapèzes", false, BodyRegion.TRAPS, false, 1,
        listOf("shrug", "upright_row"),
        emptySet(), 12, 75),
    MID_TRAPS("mid_traps", "Trapèzes (moyen et inférieur)", "Middle & lower traps", "le milieu des trapèzes", false, BodyRegion.MID_TRAPS, false, 1,
        listOf("face_pull", "prone_y_raise", "seated_row"),
        emptySet(), 12, 75),
    RHOMBOIDS("rhomboids", "Rhomboïdes", "Rhomboids", "les rhomboïdes", false, BodyRegion.RHOMBOIDS, false, 1,
        listOf("seated_row", "barbell_row", "dumbbell_row"),
        setOf(MuscleGroup.BACK), 12, 90),
    ROTATOR_CUFF("rotator_cuff", "Infra-épineux et petit rond", "Infraspinatus & teres minor", "l'infra-épineux et le petit rond", false, BodyRegion.ROTATOR_CUFF, false, 1,
        listOf("external_rotation", "face_pull"),
        emptySet(), 15, 60),
    REAR_DELTS("rear_delts", "Épaules (arrière)", "Rear delts", "l'arrière des épaules", false, BodyRegion.REAR_DELTS, false, 1,
        listOf("rear_delt_fly", "face_pull"),
        emptySet(), 15, 60),
    BICEPS("biceps", "Biceps", "Biceps", "les biceps", true, BodyRegion.BICEPS, false, 1,
        listOf("dumbbell_curl", "barbell_curl", "preacher_curl", "hammer_curl"),
        setOf(MuscleGroup.ARMS), 12, 75),
    FOREARMS("forearms", "Avant-bras", "Forearms", "les avant-bras", true, BodyRegion.FOREARMS, false, 1,
        listOf("wrist_curl", "reverse_curl", "hammer_curl"),
        emptySet(), 15, 60),
    LOWER_BACK("lower_back", "Lombaires", "Lower back", "les lombaires", false, BodyRegion.LOWER_BACK, false, 1,
        listOf("back_extension", "deadlift", "romanian_deadlift"),
        emptySet(), 12, 90),
    QUADS("quads", "Quadriceps", "Quads", "les quadriceps", true, BodyRegion.QUADS, true, 2,
        listOf("squat", "leg_extension", "leg_press", "bulgarian_split_squat", "lunges"),
        setOf(MuscleGroup.LEGS), 10, 120),
    HAMSTRINGS("hamstrings", "Ischio-jambiers", "Hamstrings", "les ischio-jambiers", false, BodyRegion.HAMSTRINGS, false, 2,
        listOf("leg_curl", "romanian_deadlift"),
        setOf(MuscleGroup.LEGS), 10, 90),
    GLUTES("glutes", "Grand fessier", "Gluteus maximus", "les fessiers", false, BodyRegion.GLUTES, false, 2,
        listOf("hip_thrust", "glute_kickback", "bulgarian_split_squat"),
        emptySet(), 10, 90),
    GLUTE_MED("glute_med", "Moyen fessier (abducteurs)", "Gluteus medius (abductors)", "le moyen fessier", false, BodyRegion.GLUTE_MED, false, 2,
        listOf("abductor_machine"),
        emptySet(), 15, 60),
    ADDUCTORS("adductors", "Adducteurs", "Adductors", "les adducteurs", true, BodyRegion.ADDUCTORS, false, 2,
        listOf("adductor_machine"),
        emptySet(), 15, 60),
    HIP_FLEXORS("hip_flexors", "Fléchisseurs de hanche (psoas)", "Hip flexors", "les fléchisseurs de hanche", true, BodyRegion.HIP_FLEXORS, false, 2,
        listOf("knee_raise", "leg_raise"),
        emptySet(), 12, 60),
    CALVES("calves", "Mollets (jumeaux)", "Calves (gastrocnemius)", "les mollets", false, BodyRegion.CALVES, false, 2,
        listOf("calf_raise"),
        emptySet(), 15, 60),
    SOLEUS("soleus", "Soléaire", "Soleus", "le soléaire", false, BodyRegion.SOLEUS, false, 2,
        listOf("seated_calf_raise"),
        emptySet(), 15, 60),
    TIBIALIS("tibialis", "Jambier antérieur (tibias)", "Tibialis anterior", "le jambier antérieur", true, BodyRegion.TIBIALIS, false, 2,
        listOf("tibialis_raise"),
        emptySet(), 20, 45),
    ABS("abs", "Abdos (grand droit)", "Abs (rectus abdominis)", "les abdos", true, BodyRegion.ABS, false, 3,
        listOf("crunch", "leg_raise"),
        setOf(MuscleGroup.CORE), 15, 60),
    OBLIQUES("obliques", "Obliques", "Obliques", "les obliques", true, BodyRegion.OBLIQUES, false, 3,
        listOf("russian_twist"),
        setOf(MuscleGroup.CORE), 15, 60);

    val label: String get() = tr(fr, en)
    val labelThe: String get() = tr(frThe, en.lowercase())

    companion object {
        fun fromKey(key: String) = entries.firstOrNull { it.key == key }

        fun of(region: BodyRegion): TargetMuscle = entries.first { it.region == region }

        /** "chest,back" → {CHEST, BACK} */
        fun parse(keys: String): Set<TargetMuscle> = keys.split(',').mapNotNull { fromKey(it.trim()) }.toSet()

        fun serialize(muscles: Set<TargetMuscle>): String = entries.filter { it in muscles }.joinToString(",") { it.key }

        /** Nom des familles de muscles (pour regrouper les cartes). */
        fun groupLabel(group: Int): String = when (group) {
            0 -> tr("Pectoraux, épaules et triceps", "Chest, shoulders and triceps")
            1 -> tr("Dos, biceps et avant-bras", "Back, biceps and forearms")
            2 -> tr("Jambes et fessiers", "Legs and glutes")
            else -> tr("Abdos", "Core")
        }
    }
}

/** Une séance type du programme : « Séance A : pectoraux, épaules, triceps ». */
data class CoachDay(val index: Int, val muscles: List<TargetMuscle>) {
    val letter: String get() = ('A' + index).toString()
    val title: String get() = tr("Séance $letter", "Workout $letter")
    val musclesText: String get() = muscles.joinToString(", ") { it.label }
}

enum class Advice { FIRST, INCREASE, KEEP, BODYWEIGHT }

/**
 * Un exercice proposé par le coach : séries, fourchette de répétitions et conseil de charge.
 * La charge, c'est l'utilisateur qui la saisit ; [weightKg] n'est qu'un conseil.
 */
data class PlannedExercise(
    val muscle: TargetMuscle,
    val exercise: Exercise,
    val sets: Int,
    val repMin: Int,
    val repMax: Int,
    /** Répétitions visées aujourd'hui (double progression : +1 rep, puis +charge). */
    val reps: Int,
    /** Charge conseillée ; null la première fois. */
    val weightKg: Double?,
    val last: ExerciseSession?,
    val advice: Advice,
    val restSec: Int,
) {
    /** "4 × 8-12" */
    val targetText: String get() = "$sets × $repMin-$repMax"

    /** Conseil : « Pour cet exercice, essaie 52,5 kg et vise 8 reps. » */
    val tipText: String get() = when {
        weightKg == null -> tr(
            "Première fois : prends une charge pour faire $repMin à $repMax répétitions.",
            "First time: pick a weight for $repMin to $repMax reps.",
        )
        weightKg <= 0 -> tr("Au poids du corps : vise $reps répétitions par série.", "Bodyweight: aim for $reps reps per set.")
        advice == Advice.INCREASE -> tr(
            "Pour cet exercice, essaie ${formatWeight(weightKg)} et vise $reps répétitions.",
            "For this exercise, try ${formatWeight(weightKg)} and aim for $reps reps.",
        )
        else -> tr(
            "Pour cet exercice, garde ${formatWeight(weightKg)} et vise $reps répétitions par série.",
            "For this exercise, keep ${formatWeight(weightKg)} and aim for $reps reps per set.",
        )
    }

    /** Version courte pour les listes : « essaie 52,5 kg ». */
    val tipShort: String? get() = weightKg?.takeIf { it > 0 }?.let { tr("essaie ${formatWeight(it)}", "try ${formatWeight(it)}") }

    /** Pourquoi ce conseil (d'après la dernière fois), ou null la première fois. */
    val reasonText: String? get() {
        val l = last ?: return null
        return when (advice) {
            Advice.INCREASE -> tr(
                "Le ${l.date.formatShort()} : ${l.summary}. Haut de la fourchette atteint : on monte la charge 💪",
                "On ${l.date.formatShort()}: ${l.summary}. Top of the range reached: time to add weight 💪",
            )
            Advice.KEEP -> tr(
                "Le ${l.date.formatShort()} : ${l.summary}. Ajoute une répétition avant de monter la charge.",
                "On ${l.date.formatShort()}: ${l.summary}. Add a rep before adding weight.",
            )
            Advice.BODYWEIGHT -> tr("Le ${l.date.formatShort()} : ${l.summary}.", "On ${l.date.formatShort()}: ${l.summary}.")
            Advice.FIRST -> null
        }
    }
}

object Coach {
    /** Repère d'intensité pour la prise de masse. */
    val effortTip: String get() = tr(
        "Chaque série doit être dure : arrête-toi à 1 ou 2 répétitions de l'échec.",
        "Every set should be hard: stop 1 or 2 reps short of failure.",
    )

    /** Durées de séance proposées (minutes). */
    val DURATIONS = listOf(45, 60, 75, 90, 105, 120)

    /** Échauffement compté dans la durée de séance (minutes). */
    private const val WARM_UP_MIN = 10

    /** Durée d'une série (effort), hors repos (secondes). */
    private const val SET_SEC = 45

    /**
     * Ordre logique dans une séance : d'abord les gros muscles et les exercices polyarticulaires
     * (pectoraux, dos, jambes), puis les épaules, puis les bras et les petits muscles,
     * les lombaires (pour ne pas les fatiguer avant les squats) et les abdos à la fin.
     */
    val SESSION_ORDER: List<TargetMuscle> = listOf(
        TargetMuscle.CHEST, TargetMuscle.CHEST_UPPER, TargetMuscle.LATS, TargetMuscle.RHOMBOIDS,
        TargetMuscle.QUADS, TargetMuscle.GLUTES, TargetMuscle.HAMSTRINGS,
        TargetMuscle.FRONT_DELTS, TargetMuscle.TERES_MAJOR, TargetMuscle.MID_TRAPS,
        TargetMuscle.SIDE_DELTS, TargetMuscle.REAR_DELTS, TargetMuscle.TRAPS, TargetMuscle.SERRATUS,
        TargetMuscle.TRICEPS, TargetMuscle.BICEPS, TargetMuscle.FOREARMS, TargetMuscle.ROTATOR_CUFF,
        TargetMuscle.GLUTE_MED, TargetMuscle.ADDUCTORS, TargetMuscle.CALVES, TargetMuscle.SOLEUS, TargetMuscle.TIBIALIS,
        TargetMuscle.LOWER_BACK, TargetMuscle.HIP_FLEXORS, TargetMuscle.ABS, TargetMuscle.OBLIQUES,
    )

    internal fun inSessionOrder(muscles: Collection<TargetMuscle>): List<TargetMuscle> =
        muscles.distinct().sortedBy { SESSION_ORDER.indexOf(it) }

    /**
     * Séries difficiles visées par semaine pour la prise de masse :
     * gros muscles ~16, muscles moyens 10-12, petits muscles 6-10
     * (les muscles déjà sollicités par les gros exercices en demandent moins).
     */
    fun weeklySets(m: TargetMuscle): Int = when (m) {
        TargetMuscle.CHEST, TargetMuscle.LATS, TargetMuscle.QUADS -> 16
        TargetMuscle.CHEST_UPPER, TargetMuscle.SIDE_DELTS, TargetMuscle.TRICEPS, TargetMuscle.BICEPS,
        TargetMuscle.RHOMBOIDS, TargetMuscle.HAMSTRINGS, TargetMuscle.GLUTES -> 12
        TargetMuscle.REAR_DELTS, TargetMuscle.MID_TRAPS, TargetMuscle.TRAPS, TargetMuscle.CALVES, TargetMuscle.ABS -> 10
        TargetMuscle.FRONT_DELTS, TargetMuscle.TERES_MAJOR, TargetMuscle.FOREARMS, TargetMuscle.GLUTE_MED,
        TargetMuscle.ADDUCTORS, TargetMuscle.SOLEUS, TargetMuscle.OBLIQUES -> 8
        TargetMuscle.ROTATOR_CUFF, TargetMuscle.SERRATUS, TargetMuscle.LOWER_BACK, TargetMuscle.TIBIALIS, TargetMuscle.HIP_FLEXORS -> 6
    }

    /** Fourchette de répétitions : lourd sur les polyarticulaires, plus de répétitions sur les petits muscles. */
    internal fun repRange(m: TargetMuscle, compound: Boolean): IntRange = when {
        compound -> 6..10
        m.restSec <= 60 -> 12..20
        else -> 10..15
    }

    internal fun restFor(m: TargetMuscle, compound: Boolean): Int = when {
        compound && m.big -> 180
        compound -> 150
        m.restSec <= 60 -> 60
        else -> 90
    }

    /**
     * Répartition sur la semaine (groupes : 0 poussée, 1 tirage, 2 jambes ; les abdos vont avec les jambes) :
     * 1 à 3 séances : corps entier · 4 : haut / bas ×2 · 5 : haut / bas + poussée / tirage / jambes ·
     * 6 : poussée / tirage / jambes ×2. Chaque muscle est ainsi travaillé au moins 2 fois par semaine dès 2 séances.
     */
    private fun templates(perWeek: Int): List<Set<Int>> = when (perWeek) {
        1, 2, 3 -> List(perWeek) { setOf(0, 1, 2) }
        4 -> listOf(setOf(0, 1), setOf(2), setOf(0, 1), setOf(2))
        5 -> listOf(setOf(0, 1), setOf(2), setOf(0), setOf(1), setOf(2))
        else -> listOf(setOf(0), setOf(1), setOf(2), setOf(0), setOf(1), setOf(2))
    }

    fun plan(muscles: Set<TargetMuscle>, perWeek: Int): List<CoachDay> {
        if (muscles.isEmpty() || perWeek <= 0) return emptyList()
        val main = muscles.filter { it.group != 3 }
        val core = muscles.filter { it.group == 3 }
        var days: List<MutableList<TargetMuscle>> = templates(perWeek)
            .map { groups -> main.filter { it.group in groups }.toMutableList() }
            .filter { it.isNotEmpty() }
        if (days.isEmpty()) days = List(minOf(perWeek, 2)) { mutableListOf() }
        // Moins de séances que prévu (ex. aucun muscle des jambes) : on répète les séances existantes
        if (days.size < perWeek && main.isNotEmpty()) days = List(perWeek) { i -> days[i % days.size].toMutableList() }
        if (core.isNotEmpty()) {
            val withLegs = days.indices.filter { i -> days[i].any { it.group == 2 } }
            val targets = withLegs.ifEmpty { days.indices.sortedWith(compareBy({ days[it].size }, { it })).take(2) }
            targets.forEach { days[it] += core }
        }
        return days.mapIndexed { i, m -> CoachDay(i, inSessionOrder(m)) }
    }

    /** Combien de fois par semaine un muscle est travaillé dans le programme. */
    fun timesPerWeek(plan: List<CoachDay>, muscle: TargetMuscle): Int = plan.count { muscle in it.muscles }

    /** Muscles travaillés par un exercice. */
    fun musclesOf(exercise: Exercise): List<TargetMuscle> {
        val key = exercise.presetKey?.let { Presets.aliases[it] ?: it }
        return if (key != null) TargetMuscle.entries.filter { key in it.presets }
        else TargetMuscle.entries.filter { exercise.muscle in it.fallback }
    }

    /** Dernière date où le muscle a été travaillé (hors séance [excludeWorkoutId]). */
    fun lastTrained(data: TrainingData, muscle: TargetMuscle, excludeWorkoutId: Long? = null): LocalDate? =
        data.rows.filter { it.set.workoutId != excludeWorkoutId }
            .filter { r -> data.exercisesById[r.set.exerciseId]?.let { muscle in musclesOf(it) } == true }
            .maxOfOrNull { it.date }

    /** Fréquence réelle sur les 4 dernières semaines (séances par semaine). */
    fun actualPerWeek(data: TrainingData, muscle: TargetMuscle, today: LocalDate = LocalDate.now()): Double {
        val since = today.minusDays(27)
        val workouts = data.rows
            .filter { !it.date.isBefore(since) && !it.date.isAfter(today) }
            .filter { r -> data.exercisesById[r.set.exerciseId]?.let { muscle in musclesOf(it) } == true }
            .map { it.set.workoutId }.distinct().size
        return workouts / 4.0
    }

    /** Séries faites cette semaine (lundi → aujourd'hui) pour un muscle. */
    fun weeklySetsDone(data: TrainingData, muscle: TargetMuscle, today: LocalDate = LocalDate.now()): Int {
        val start = Training.weekStart(today)
        return data.rows.count { r ->
            !r.date.isBefore(start) && !r.date.isAfter(today) &&
                data.exercisesById[r.set.exerciseId]?.let { muscle in musclesOf(it) } == true
        }
    }

    /**
     * Prochaine séance : celle dont les muscles se reposent depuis le plus longtemps
     * (on regarde le muscle de la séance travaillé le plus récemment).
     */
    fun nextDay(plan: List<CoachDay>, data: TrainingData, excludeWorkoutId: Long? = null): CoachDay? =
        plan.minWithOrNull(
            compareBy<CoachDay> { day -> day.muscles.mapNotNull { lastTrained(data, it, excludeWorkoutId) }.maxOrNull() ?: LocalDate.MIN }
                .thenBy { it.index }
        )

    /** Durée estimée d'une séance (minutes), échauffement compris. */
    fun estimateMinutes(exercises: List<PlannedExercise>): Int =
        WARM_UP_MIN + exercises.sumOf { it.sets * (SET_SEC + it.restSec) } / 60

    /** Séries possibles dans une séance de [minutes] (≈ 2 min 50 par série, repos compris). */
    fun setsPerSession(minutes: Int): Int = ((minutes - WARM_UP_MIN).coerceAtLeast(15) * 60) / 170

    /**
     * Objectif de séries par semaine pour chaque muscle choisi, ramené au temps disponible :
     * si tout ne tient pas dans [perWeek] séances de [minutes], tout est réduit dans la même proportion
     * (minimum 4 séries). Une marge de 20 % tient compte des exercices qui travaillent plusieurs muscles.
     */
    fun weeklyTargets(muscles: Set<TargetMuscle>, perWeek: Int, minutes: Int): Map<TargetMuscle, Int> {
        val raw = muscles.associateWith { weeklySets(it) }
        val capacity = perWeek * setsPerSession(minutes) * 1.2
        val total = raw.values.sum()
        if (total <= capacity) return raw
        val ratio = capacity / total
        return raw.mapValues { (_, n) -> Math.round(n * ratio).toInt().coerceAtLeast(4) }
    }

    /** Exercices de la séance, dans l'ordre, avec la charge conseillée (historique hors séance en cours). */
    fun session(day: CoachDay, plan: List<CoachDay>, data: TrainingData, current: Workout? = null, minutes: Int = 90): List<PlannedExercise> {
        val rows = data.rows.filter { it.set.workoutId != current?.id }
        val doneCount = rows.groupBy { it.set.exerciseId }.mapValues { (_, v) -> v.map { it.set.workoutId }.distinct().size }
        val targets = weeklyTargets(plan.flatMap { it.muscles }.toSet(), plan.size.coerceAtLeast(1), minutes)
        // 1) Séries voulues aujourd'hui pour chaque muscle (objectif de la semaine ÷ nombre de passages)
        val wanted = day.muscles.associateWith { m ->
            val times = timesPerWeek(plan, m).coerceAtLeast(1)
            (((targets[m] ?: weeklySets(m)) + times - 1) / times).coerceIn(2, 12)
        }
        // 2) Ramené à ce qui tient dans la séance (au moins 2 séries par muscle choisi)
        val capacity = setsPerSession(minutes)
        val sum = wanted.values.sum()
        val today = if (sum <= capacity) wanted else wanted.mapValues { (_, n) ->
            Math.round(n * capacity.toDouble() / sum).toInt().coerceAtLeast(2)
        }
        val used = mutableSetOf<Long>()
        val result = mutableListOf<PlannedExercise>()

        for (muscle in day.muscles) {
            val total = today.getValue(muscle)
            // 3 à 4 séries par exercice : 1 exercice jusqu'à 5 séries, 2 jusqu'à 9, sinon 3
            val n = when {
                total <= 5 -> 1
                total <= 9 -> 2
                else -> 3
            }
            val candidates = data.exercises
                .filter { it.id !in used && muscle in musclesOf(it) }
                .sortedWith(
                    compareByDescending<Exercise> { doneCount[it.id] ?: 0 }
                        .thenBy { e -> muscle.presets.indexOf(Presets.aliases[e.presetKey] ?: e.presetKey).let { if (it < 0) 99 else it } }
                        .thenBy { it.id }
                )
                .take(n)
                // Dans un même muscle : le gros exercice avant l'isolation, quel que soit l'historique
                .sortedBy { e -> muscle.presets.indexOf(e.presetKey).let { if (it < 0) 99 else it } }
            used += candidates.map { it.id }
            candidates.forEachIndexed { i, e ->
                val sets = (total / candidates.size + if (i < total % candidates.size) 1 else 0).coerceIn(2, 5)
                result += suggest(muscle, e, Training.history(e.id, rows).lastOrNull(), sets)
            }
        }

        // La séance doit tenir dans le temps choisi : on réduit les séries (minimum 2),
        // puis on retire les derniers exercices d'isolation si besoin.
        val available = (minutes - WARM_UP_MIN).coerceAtLeast(15) * 60
        fun seconds(list: List<PlannedExercise>) = list.sumOf { it.sets * (SET_SEC + it.restSec) }
        var list: List<PlannedExercise> = result
        if (seconds(list) > available) {
            val ratio = available.toDouble() / seconds(list)
            list = list.map { it.copy(sets = Math.round(it.sets * ratio).toInt().coerceAtLeast(2)) }
        }
        while (seconds(list) > available && list.size > 1) {
            val drop = list.indexOfLast { !Presets.isCompound(it.exercise.presetKey) }.takeIf { it >= 0 } ?: list.lastIndex
            list = list.filterIndexed { i, _ -> i != drop }
        }
        // Tous les exercices polyarticulaires d'abord, puis les isolations (ordre des muscles conservé)
        return list.sortedBy { if (Presets.isCompound(it.exercise.presetKey)) 0 else 1 }
    }

    /**
     * Double progression : tant que le haut de la fourchette n'est pas atteint sur toutes les séries,
     * on garde la charge et on vise +1 répétition ; ensuite on monte la charge (+2,5 kg, ou +1 kg sous 20 kg).
     */
    fun suggest(
        muscle: TargetMuscle, exercise: Exercise, last: ExerciseSession?, sets: Int = 3,
        reps: IntRange? = null, restSec: Int? = null,
    ): PlannedExercise {
        val compound = Presets.isCompound(exercise.presetKey)
        val range = reps ?: repRange(muscle, compound)
        val rest = restSec ?: restFor(muscle, compound)
        fun plan(reps: Int, w: Double?, a: Advice) = PlannedExercise(muscle, exercise, sets, range.first, range.last, reps, w, last, a, rest)
        if (last == null) return plan(range.first, null, Advice.FIRST)
        val top = last.bestWeight
        if (top <= 0) return plan(maxOf(range.first, last.sets.maxOf { it.reps } + 1), 0.0, Advice.BODYWEIGHT)
        val topSets = last.sets.filter { it.weightKg == top }
        val minReps = topSets.minOf { it.reps }
        return if (minReps >= range.last) plan(range.first, top + increment(top), Advice.INCREASE)
        else plan((minReps + 1).coerceIn(range.first, range.last), top, Advice.KEEP)
    }

    fun increment(weightKg: Double): Double = if (weightKg >= 20) 2.5 else 1.0

    /** Phrase du coach avant chaque exercice : « Commence par… », « Puis… », « Termine par… ». */
    fun intro(index: Int, total: Int, p: PlannedExercise): String {
        val ex = p.exercise.displayName.lowercase()
        return when {
            index == 0 -> tr(
                "Commence par ${p.muscle.labelThe} : $ex.",
                "Start with ${p.muscle.labelThe}: $ex.",
            )
            index == total - 1 -> tr(
                "Termine par ${p.muscle.labelThe} : $ex. On finit fort !",
                "Finish with ${p.muscle.labelThe}: $ex. Finish strong!",
            )
            else -> tr(
                "Puis ${p.muscle.labelThe} : $ex.",
                "Then ${p.muscle.labelThe}: $ex.",
            )
        }
    }

    /** Étiquette courte de l'ordre : « Commence par », « Puis », « Termine par ». */
    fun stepLabel(index: Int, total: Int): String = when {
        index == 0 -> tr("Commence par", "Start with")
        index == total - 1 -> tr("Termine par", "Finish with")
        else -> tr("Puis", "Then")
    }
}
