package com.moveup.app.domain

import com.moveup.app.data.Exercise
import com.moveup.app.data.MuscleGroup
import com.moveup.app.data.Workout
import com.moveup.app.i18n.tr
import com.moveup.app.util.formatShort
import com.moveup.app.util.formatWeight
import java.time.LocalDate

/** Zones dessinées sur la silhouette. */
enum class BodyRegion { CHEST, DELTS, ABS, BICEPS, QUADS, BACK, TRICEPS, GLUTES, HAMSTRINGS, CALVES }

/**
 * Muscle ciblé par le coach. `key` est stocké dans les préférences : ne jamais le renommer.
 * [group] : 0 = poussée, 1 = tirage, 2 = jambes, 3 = gainage (sert à répartir les séances).
 */
enum class TargetMuscle(
    val key: String,
    private val fr: String,
    private val en: String,
    /** « les pectoraux », pour les phrases du coach. */
    private val frThe: String,
    val front: Boolean,
    val regions: List<BodyRegion>,
    val big: Boolean,
    val group: Int,
    /** Exercices prédéfinis, du plus complet au plus ciblé. */
    val presets: List<String>,
    /** Groupes des exercices personnalisés rattachés à ce muscle. */
    val fallback: Set<MuscleGroup>,
    /** Répétitions visées par série. */
    val reps: Int,
    /** Repos entre deux séries (secondes). */
    val restSec: Int,
) {
    CHEST("chest", "Pectoraux", "Chest", "les pectoraux", true, listOf(BodyRegion.CHEST), true, 0,
        listOf("bench_press", "incline_press", "dumbbell_press", "chest_press", "pec_deck", "cable_fly", "dips"),
        setOf(MuscleGroup.CHEST), 10, 120),
    SHOULDERS("shoulders", "Épaules", "Shoulders", "les épaules", true, listOf(BodyRegion.DELTS), false, 0,
        listOf("overhead_press", "shoulder_press_machine", "lateral_raise", "rear_delt_fly", "face_pull"),
        setOf(MuscleGroup.SHOULDERS), 12, 90),
    TRICEPS("triceps", "Triceps", "Triceps", "les triceps", false, listOf(BodyRegion.TRICEPS), false, 0,
        listOf("triceps_pushdown", "skull_crusher"),
        setOf(MuscleGroup.ARMS), 12, 75),
    BACK("back", "Dos", "Back", "le dos", false, listOf(BodyRegion.BACK), true, 1,
        listOf("lat_pulldown", "seated_row", "pull_up", "barbell_row", "dumbbell_row", "deadlift"),
        setOf(MuscleGroup.BACK), 10, 120),
    BICEPS("biceps", "Biceps", "Biceps", "les biceps", true, listOf(BodyRegion.BICEPS), false, 1,
        listOf("dumbbell_curl", "barbell_curl", "hammer_curl"),
        setOf(MuscleGroup.ARMS), 12, 75),
    QUADS("quads", "Quadriceps", "Quads", "les quadriceps", true, listOf(BodyRegion.QUADS), true, 2,
        listOf("squat", "leg_press", "leg_extension", "lunges"),
        setOf(MuscleGroup.LEGS), 10, 120),
    HAMSTRINGS("hamstrings", "Ischios et fessiers", "Hamstrings & glutes", "les ischios et les fessiers", false,
        listOf(BodyRegion.HAMSTRINGS, BodyRegion.GLUTES), false, 2,
        listOf("leg_curl", "romanian_deadlift", "hip_thrust"),
        setOf(MuscleGroup.LEGS), 10, 90),
    CALVES("calves", "Mollets", "Calves", "les mollets", false, listOf(BodyRegion.CALVES), false, 2,
        listOf("calf_raise"),
        emptySet(), 15, 60),
    ABS("abs", "Abdos", "Abs", "les abdos", true, listOf(BodyRegion.ABS), false, 3,
        listOf("crunch", "cable_crunch", "leg_raise"),
        setOf(MuscleGroup.CORE), 15, 60);

    val label: String get() = tr(fr, en)
    val labelThe: String get() = tr(frThe, en.lowercase())

    companion object {
        fun fromKey(key: String) = entries.firstOrNull { it.key == key }

        /** "chest,back" → {CHEST, BACK} */
        fun parse(keys: String): Set<TargetMuscle> = keys.split(',').mapNotNull { fromKey(it.trim()) }.toSet()

        fun serialize(muscles: Set<TargetMuscle>): String = entries.filter { it in muscles }.joinToString(",") { it.key }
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

    /** "3 × 10 · 52,5 kg" */
    val targetText: String get() =
        "$sets × $reps" + when {
            weightKg == null -> ""
            weightKg > 0 -> " · ${formatWeight(weightKg)}"
            else -> tr(" · poids du corps", " · bodyweight")
        }

    /** Explication de la charge conseillée. */
    val adviceText: String get() {
        val l = last
        return when {
            advice == Advice.FIRST || l == null -> tr(
                "Première fois : choisis une charge que tu peux soulever $reps fois proprement.",
                "First time: pick a weight you can lift $reps times with good form.",
            )
            advice == Advice.INCREASE -> tr(
                "Le ${l.date.formatShort()} : ${l.summary}, tout réussi → on monte à ${formatWeight(weightKg ?: 0.0)} 💪",
                "On ${l.date.formatShort()}: ${l.summary}, all done → let's go up to ${formatWeight(weightKg ?: 0.0)} 💪",
            )
            advice == Advice.BODYWEIGHT -> tr(
                "Le ${l.date.formatShort()} : ${l.summary}. Vise $reps répétitions par série.",
                "On ${l.date.formatShort()}: ${l.summary}. Aim for $reps reps per set.",
            )
            else -> tr(
                "Le ${l.date.formatShort()} : ${l.summary}. On garde ${formatWeight(weightKg ?: 0.0)} et on vise $reps répétitions.",
                "On ${l.date.formatShort()}: ${l.summary}. Keep ${formatWeight(weightKg ?: 0.0)} and aim for $reps reps.",
            )
        }
    }
}

object Coach {

    /**
     * Répartit les muscles choisis sur [perWeek] séances : poussée (pectoraux, épaules, triceps),
     * tirage (dos, biceps) et jambes, en alternance ; les abdos vont sur les séances les plus légères.
     */
    fun plan(muscles: Set<TargetMuscle>, perWeek: Int): List<CoachDay> {
        if (muscles.isEmpty() || perWeek <= 0) return emptyList()
        val ordered = TargetMuscle.entries.filter { it in muscles }
        if (perWeek == 1) return listOf(CoachDay(0, ordered))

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
        return days.mapIndexed { i, m -> CoachDay(i, TargetMuscle.entries.filter { it in m }) }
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
        val doneCount = rows.groupBy { it.set.exerciseId }.mapValues { (_, v) -> v.map { it.set.workoutId }.distinct().size }
        val used = mutableSetOf<Long>()
        val extra = if (day.muscles.size <= 2) 1 else 0
        return day.muscles.flatMap { muscle ->
            val n = (if (muscle.big) 2 else 1) + extra
            val candidates = data.exercises
                .filter { it.id !in used && muscle in musclesOf(it) }
                .sortedWith(
                    compareByDescending<Exercise> { doneCount[it.id] ?: 0 }
                        .thenBy { e -> muscle.presets.indexOf(e.presetKey).let { if (it < 0) 99 else it } }
                        .thenBy { it.id }
                )
                .take(n)
            used += candidates.map { it.id }
            candidates.map { e ->
                val history = Training.history(e.id, rows)
                suggest(muscle, e, history.lastOrNull())
            }
        }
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

    /** Phrase du coach avant chaque exercice. */
    fun intro(index: Int, total: Int, p: PlannedExercise): String = when {
        index == 0 -> tr(
            "On commence par ${p.muscle.labelThe} avec ${p.exercise.displayName.lowercase()}.",
            "Let's start with ${p.muscle.labelThe}: ${p.exercise.displayName.lowercase()}.",
        )
        index == total - 1 -> tr(
            "Dernier exercice, ${p.muscle.labelThe} : ${p.exercise.displayName.lowercase()}. On finit fort !",
            "Last exercise, ${p.muscle.labelThe}: ${p.exercise.displayName.lowercase()}. Finish strong!",
        )
        else -> tr(
            "Ensuite, ${p.muscle.labelThe} : ${p.exercise.displayName.lowercase()}.",
            "Next, ${p.muscle.labelThe}: ${p.exercise.displayName.lowercase()}.",
        )
    }
}
