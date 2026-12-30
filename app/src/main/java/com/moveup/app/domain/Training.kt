package com.moveup.app.domain

import com.moveup.app.data.Exercise
import com.moveup.app.data.MuscleGroup
import com.moveup.app.data.SetRow
import com.moveup.app.data.Workout
import com.moveup.app.data.WorkoutSet
import com.moveup.app.util.formatWeight
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

/** Toutes les données d'entraînement, chargées en mémoire (quelques milliers de séries au plus). */
data class TrainingData(
    val exercises: List<Exercise>,
    val workouts: List<Workout>,
    val rows: List<SetRow>,
) {
    val exercisesById: Map<Long, Exercise> = exercises.associateBy { it.id }
    val setsByWorkout: Map<Long, List<WorkoutSet>> = rows.map { it.set }.groupBy { it.workoutId }
        .mapValues { (_, v) -> v.sortedBy { it.position } }

    /** Séances qui contiennent au moins une série. */
    val doneWorkouts: List<Workout> = workouts.filter { setsByWorkout.containsKey(it.id) }
}

/** Un exercice tel qu'il a été fait pendant une séance. */
data class ExerciseSession(
    val workoutId: Long,
    val date: LocalDate,
    val sets: List<WorkoutSet>,
    val bestWeight: Double,
    val bestE1rm: Double,
    val volume: Double,
    /** Nouvelle meilleure charge pour cet exercice. */
    val isRecord: Boolean,
) {
    val summary: String get() = Training.summarize(sets)
}

/** Progression d'un exercice sur toutes les séances. */
data class ExerciseProgress(
    val exercise: Exercise,
    /** Du plus ancien au plus récent. */
    val sessions: List<ExerciseSession>,
) {
    val first: ExerciseSession get() = sessions.first()
    val last: ExerciseSession get() = sessions.last()
    val bestWeight: ExerciseSession get() = sessions.maxBy { it.bestWeight }
    val bestE1rm: ExerciseSession get() = sessions.maxBy { it.bestE1rm }
    val bestVolume: ExerciseSession get() = sessions.maxBy { it.volume }
    /** Gain de charge maximale entre la première et la dernière séance. */
    val totalGain: Double get() = last.bestWeight - first.bestWeight

    /** Gain sur une période : charge de la dernière séance − celle de la dernière séance avant [since]. */
    fun gainSince(since: LocalDate): Double? {
        val before = sessions.lastOrNull { it.date.isBefore(since) } ?: return null
        return last.bestWeight - before.bestWeight
    }
}

data class PersonalRecord(val exercise: Exercise, val date: LocalDate, val weight: Double, val previous: Double, val workoutId: Long)

data class WeekCount(val weekStart: LocalDate, val workouts: Int, val volume: Double)

data class MuscleShare(val muscle: MuscleGroup, val sets: Int, val share: Float)

data class WorkoutSummary(
    val workout: Workout,
    val exercises: List<Pair<Exercise, List<WorkoutSet>>>,
    val setCount: Int,
    val volume: Double,
    val records: Int,
)

object Training {

    /** 1RM estimé (formule d'Epley) : charge qu'on pourrait soulever une seule fois. */
    fun e1rm(weightKg: Double, reps: Int): Double = if (reps <= 1) weightKg else weightKg * (1 + reps / 30.0)

    fun volume(sets: List<WorkoutSet>): Double = sets.sumOf { it.reps * it.weightKg }

    /** Résumé lisible des séries, en regroupant les séries identiques : "3×10 · 50 kg, 1×8 · 55 kg". */
    fun summarize(sets: List<WorkoutSet>): String {
        if (sets.isEmpty()) return ""
        val groups = mutableListOf<Triple<Int, Int, Double>>() // (nombre, reps, charge)
        for (s in sets) {
            val last = groups.lastOrNull()
            if (last != null && last.second == s.reps && last.third == s.weightKg) {
                groups[groups.lastIndex] = Triple(last.first + 1, last.second, last.third)
            } else groups += Triple(1, s.reps, s.weightKg)
        }
        return groups.joinToString(", ") { (n, reps, kg) ->
            "${n}×$reps" + if (kg > 0) " · ${formatWeight(kg)}" else ""
        }
    }

    /** Ordre chronologique des séances (date, puis ordre de création). */
    private val chrono = compareBy<Pair<LocalDate, Long>>({ it.first }, { it.second })

    /** Historique d'un exercice, de la plus ancienne à la plus récente séance. */
    fun history(exerciseId: Long, rows: List<SetRow>): List<ExerciseSession> {
        val byWorkout = rows.filter { it.set.exerciseId == exerciseId }.groupBy { it.set.workoutId }
        var best = Double.NEGATIVE_INFINITY
        return byWorkout.entries
            .sortedWith(compareBy<Map.Entry<Long, List<SetRow>>>({ it.value.first().date }, { it.key }))
            .map { (workoutId, list) ->
                val sets = list.map { it.set }.sortedBy { it.position }
                val maxW = sets.maxOf { it.weightKg }
                val record = best != Double.NEGATIVE_INFINITY && maxW > best
                if (maxW > best) best = maxW
                ExerciseSession(
                    workoutId = workoutId,
                    date = list.first().date,
                    sets = sets,
                    bestWeight = maxW,
                    bestE1rm = sets.maxOf { e1rm(it.weightKg, it.reps) },
                    volume = volume(sets),
                    isRecord = record,
                )
            }
    }

    /** Exercices pratiqués, du plus récemment travaillé au plus ancien. */
    fun progress(data: TrainingData): List<ExerciseProgress> =
        data.rows.groupBy { it.set.exerciseId }.keys
            .mapNotNull { id -> data.exercisesById[id]?.let { ExerciseProgress(it, history(id, data.rows)) } }
            .filter { it.sessions.isNotEmpty() }
            .sortedWith(compareByDescending<ExerciseProgress> { it.last.date }.thenByDescending { it.last.workoutId })

    /** Records personnels (nouvelle charge maximale), du plus récent au plus ancien. */
    fun records(data: TrainingData): List<PersonalRecord> =
        progress(data).flatMap { p ->
            var best = Double.NEGATIVE_INFINITY
            p.sessions.mapNotNull { s ->
                val previous = best
                if (s.bestWeight > best) best = s.bestWeight
                if (s.isRecord) PersonalRecord(p.exercise, s.date, s.bestWeight, previous, s.workoutId) else null
            }
        }.sortedByDescending { it.date }

    /**
     * Meilleure charge de chaque exercice AVANT une séance (séances antérieures uniquement),
     * pour signaler les records pendant la saisie.
     */
    fun bestBefore(data: TrainingData, workout: Workout): Map<Long, Double> {
        val key = workout.date to workout.id
        return data.rows
            .filter { chrono.compare(it.date to it.set.workoutId, key) < 0 }
            .groupBy { it.set.exerciseId }
            .mapValues { (_, v) -> v.maxOf { it.set.weightKg } }
    }

    /** Dernière fois qu'un exercice a été fait avant cette séance (pour pré-remplir la saisie). */
    fun lastTimeBefore(data: TrainingData, exerciseId: Long, workout: Workout?): ExerciseSession? {
        val all = history(exerciseId, data.rows)
        if (workout == null) return all.lastOrNull()
        val key = workout.date to workout.id
        return all.lastOrNull { chrono.compare(it.date to it.workoutId, key) < 0 }
    }

    fun summary(data: TrainingData, workout: Workout, records: Set<Pair<Long, Long>> = emptySet()): WorkoutSummary {
        val sets = data.setsByWorkout[workout.id].orEmpty()
        val exercises = sets.groupBy { it.exerciseId }.entries
            .sortedBy { (_, v) -> v.minOf { it.position } }
            .mapNotNull { (id, v) -> data.exercisesById[id]?.let { it to v } }
        return WorkoutSummary(
            workout = workout,
            exercises = exercises,
            setCount = sets.size,
            volume = volume(sets),
            records = exercises.count { (e, _) -> (workout.id to e.id) in records },
        )
    }

    /** Couples (séance, exercice) où un record a été battu. */
    fun recordKeys(data: TrainingData): Set<Pair<Long, Long>> =
        records(data).map { it.workoutId to it.exercise.id }.toSet()

    fun weekStart(date: LocalDate): LocalDate = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    /** Séances et volume par semaine, sur les [weeks] dernières semaines (la plus ancienne en premier). */
    fun weekly(data: TrainingData, today: LocalDate = LocalDate.now(), weeks: Int = 12): List<WeekCount> {
        val current = weekStart(today)
        val byWeek = data.doneWorkouts.groupBy { weekStart(it.date) }
        return (weeks - 1 downTo 0).map { back ->
            val start = current.minusWeeks(back.toLong())
            val list = byWeek[start].orEmpty()
            WeekCount(start, list.size, list.sumOf { volume(data.setsByWorkout[it.id].orEmpty()) })
        }
    }

    fun workoutsBetween(data: TrainingData, from: LocalDate, to: LocalDate): List<Workout> =
        data.doneWorkouts.filter { !it.date.isBefore(from) && !it.date.isAfter(to) }

    fun workoutsThisWeek(data: TrainingData, today: LocalDate = LocalDate.now()) =
        workoutsBetween(data, weekStart(today), weekStart(today).plusDays(6)).size

    fun workoutsThisMonth(data: TrainingData, today: LocalDate = LocalDate.now()): List<Workout> {
        val m = YearMonth.from(today)
        return workoutsBetween(data, m.atDay(1), m.atEndOfMonth())
    }

    /** Semaines consécutives avec au moins [perWeek] séance(s), en comptant la semaine en cours si elle est déjà validée. */
    fun streakWeeks(data: TrainingData, today: LocalDate = LocalDate.now(), perWeek: Int = 1): Int {
        val counts = data.doneWorkouts.groupingBy { weekStart(it.date) }.eachCount()
        var week = weekStart(today)
        if ((counts[week] ?: 0) < perWeek) week = week.minusWeeks(1)
        var streak = 0
        while ((counts[week] ?: 0) >= perWeek) {
            streak++
            week = week.minusWeeks(1)
        }
        return streak
    }

    /** Répartition des séries par groupe musculaire depuis [since]. */
    fun muscles(data: TrainingData, since: LocalDate): List<MuscleShare> {
        val recent = data.rows.filter { !it.date.isBefore(since) }
        val total = recent.size.coerceAtLeast(1)
        return recent.groupBy { data.exercisesById[it.set.exerciseId]?.muscle ?: MuscleGroup.OTHER }
            .map { (m, v) -> MuscleShare(m, v.size, v.size.toFloat() / total) }
            .sortedByDescending { it.sets }
    }

    fun daysBetween(a: LocalDate, b: LocalDate) = ChronoUnit.DAYS.between(a, b)
}
