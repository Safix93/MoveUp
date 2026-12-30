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

/** Un exercice proposé par le coach, avec la charge conseillée. */
data class PlannedExercise(
    val muscle: TargetMuscle,
    val exercise: Exercise,
    val sets: Int,
    val reps: Int,
    /** null : première fois, l'utilisateur choisit sa charge. */
    val weightKg: Double?,
    val last: ExerciseSession?,
    val advice: Advice,
) {
    val restSec: Int get() = muscle.restSec

    /** Objectif de répétitions : "3 × 10". La charge, c'est l'utilisateur qui la choisit. */
    val targetText: String get() = "$sets × $reps"

    /** Conseil de charge : « Pour cet exercice, essaie 52,5 kg. » (juste un conseil). */
    val tipText: String get() = when {
        weightKg == null -> tr(
            "Première fois : prends une charge que tu peux soulever $reps fois proprement.",
            "First time: pick a weight you can lift $reps times with good form.",
        )
        weightKg <= 0 -> tr("Au poids du corps : essaie $reps répétitions par série.", "Bodyweight: try $reps reps per set.")
        else -> tr("Pour cet exercice, essaie ${formatWeight(weightKg)}.", "For this exercise, try ${formatWeight(weightKg)}.")
    }

    /** Version courte pour les listes : « essaie 52,5 kg ». */
    val tipShort: String? get() = weightKg?.takeIf { it > 0 }?.let { tr("essaie ${formatWeight(it)}", "try ${formatWeight(it)}") }

    /** Pourquoi ce conseil (d'après la dernière fois), ou null la première fois. */
    val reasonText: String? get() {
        val l = last ?: return null
        return when (advice) {
            Advice.INCREASE -> tr(
                "Le ${l.date.formatShort()} : ${l.summary}, tout réussi. Tu peux monter un peu 💪",
                "On ${l.date.formatShort()}: ${l.summary}, all done. You can go up a little 💪",
            )
            Advice.KEEP -> tr(
                "Le ${l.date.formatShort()} : ${l.summary}. Même charge, vise $reps répétitions.",
                "On ${l.date.formatShort()}: ${l.summary}. Same weight, aim for $reps reps.",
            )
            Advice.BODYWEIGHT -> tr("Le ${l.date.formatShort()} : ${l.summary}.", "On ${l.date.formatShort()}: ${l.summary}.")
            Advice.FIRST -> null
        }
    }
}

object Coach {
    /** Au-delà, la séance serait trop longue : les autres muscles passent à la séance suivante. */
    const val MAX_MUSCLES_PER_SESSION = 8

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

    private fun inSessionOrder(muscles: Collection<TargetMuscle>): List<TargetMuscle> =
        muscles.sortedBy { SESSION_ORDER.indexOf(it) }

    /**
     * Répartit les muscles choisis sur [perWeek] séances : poussée (pectoraux, épaules, triceps),
     * tirage (dos, biceps) et jambes, en alternance ; les abdos vont sur les séances les plus légères.
     */
    fun plan(muscles: Set<TargetMuscle>, perWeek: Int): List<CoachDay> {
        if (muscles.isEmpty() || perWeek <= 0) return emptyList()
        val ordered = TargetMuscle.entries.filter { it in muscles }
        if (perWeek == 1) return listOf(CoachDay(0, inSessionOrder(ordered)))

        val blocks = ordered.filter { it.group != 3 }.groupBy { it.group }.toSortedMap().values.toList()
        val core = ordered.filter { it.group == 3 }
        val days = List(perWeek) { mutableListOf<TargetMuscle>() }
        when {
            blocks.isEmpty() -> days.forEach { it += core }
            blocks.size <= perWeek -> days.forEachIndexed { d, day -> day += blocks[d % blocks.size] }
            else -> blocks.forEachIndexed { i, b -> days[i % perWeek] += b }
        }
        if (blocks.isNotEmpty() && core.isNotEmpty()) {
            // Gainage : 1 fois par semaine, 2 fois à partir de 4 séances
            val lightest = days.indices.sortedWith(compareBy({ days[it].size }, { it }))
            lightest.take(if (perWeek >= 4) 2 else 1).forEach { days[it] += core }
        }
        return days.mapIndexed { i, m -> CoachDay(i, inSessionOrder(m.toSet())) }
    }

    /** Combien de fois par semaine un muscle est travaillé dans le programme. */
    fun timesPerWeek(plan: List<CoachDay>, muscle: TargetMuscle): Int = plan.count { muscle in it.muscles }

    /** Muscles travaillés par un exercice. */
    fun musclesOf(exercise: Exercise): List<TargetMuscle> {
        val key = exercise.presetKey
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

    /**
     * Prochaine séance : celle dont les muscles se reposent depuis le plus longtemps
     * (on regarde le muscle de la séance travaillé le plus récemment).
     */
    fun nextDay(plan: List<CoachDay>, data: TrainingData, excludeWorkoutId: Long? = null): CoachDay? =
        plan.minWithOrNull(
            compareBy<CoachDay> { day -> day.muscles.mapNotNull { lastTrained(data, it, excludeWorkoutId) }.maxOrNull() ?: LocalDate.MIN }
                .thenBy { it.index }
        )

    /** Exercices de la séance, dans l'ordre, avec la charge conseillée (historique hors séance en cours). */
    fun session(day: CoachDay, data: TrainingData, current: Workout? = null): List<PlannedExercise> {
        val rows = data.rows.filter { it.set.workoutId != current?.id }
        val muscles = if (day.muscles.size <= MAX_MUSCLES_PER_SESSION) day.muscles else {
            // Trop de muscles pour une séance : on garde ceux qui se reposent depuis le plus longtemps
            val keep = day.muscles.sortedBy { lastTrained(data, it, current?.id) ?: LocalDate.MIN }.take(MAX_MUSCLES_PER_SESSION).toSet()
            day.muscles.filter { it in keep }
        }.let { inSessionOrder(it) }
        val doneCount = rows.groupBy { it.set.exerciseId }.mapValues { (_, v) -> v.map { it.set.workoutId }.distinct().size }
        val used = mutableSetOf<Long>()
        val extra = if (muscles.size <= 2) 1 else 0
        // Beaucoup de muscles dans la séance : un seul exercice par muscle pour rester raisonnable
        val many = muscles.size >= 6
        return muscles.flatMap { muscle ->
            val n = if (many) 1 else (if (muscle.big) 2 else 1) + extra
            val candidates = data.exercises
                .filter { it.id !in used && muscle in musclesOf(it) }
                .sortedWith(
                    compareByDescending<Exercise> { doneCount[it.id] ?: 0 }
                        .thenBy { e -> muscle.presets.indexOf(e.presetKey).let { if (it < 0) 99 else it } }
                        .thenBy { it.id }
                )
                .take(n)
                // Dans un même muscle : le gros exercice avant l'isolation, quel que soit l'historique
                .sortedBy { e -> muscle.presets.indexOf(e.presetKey).let { if (it < 0) 99 else it } }
            used += candidates.map { it.id }
            candidates.map { e ->
                val history = Training.history(e.id, rows)
                suggest(muscle, e, history.lastOrNull())
            }
        }
            // Tous les exercices polyarticulaires d'abord, puis les isolations (ordre des muscles conservé)
            .sortedBy { if (Presets.isCompound(it.exercise.presetKey)) 0 else 1 }
    }

    /** Surcharge progressive : +2,5 kg (ou +1 kg sous 20 kg) si toutes les séries ont été réussies. */
    fun suggest(muscle: TargetMuscle, exercise: Exercise, last: ExerciseSession?): PlannedExercise {
        val reps = muscle.reps
        if (last == null) return PlannedExercise(muscle, exercise, 3, reps, null, null, Advice.FIRST)
        val top = last.bestWeight
        if (top <= 0) {
            val target = maxOf(reps, last.sets.maxOf { it.reps } + 1)
            return PlannedExercise(muscle, exercise, 3, target, 0.0, last, Advice.BODYWEIGHT)
        }
        val topSets = last.sets.filter { it.weightKg == top }
        return if (topSets.all { it.reps >= reps }) {
            PlannedExercise(muscle, exercise, 3, reps, top + increment(top), last, Advice.INCREASE)
        } else {
            PlannedExercise(muscle, exercise, 3, reps, top, last, Advice.KEEP)
        }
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
