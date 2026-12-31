package com.moveup.app.domain

import com.moveup.app.data.Exercise
import com.moveup.app.data.Presets
import com.moveup.app.data.Workout
import java.net.URLDecoder
import java.net.URLEncoder
import java.time.LocalDate

/** Un exercice d'une séance perso : séries, fourchette de répétitions et repos. */
data class RoutineItem(
    val exerciseId: Long,
    val sets: Int = 3,
    val repMin: Int = 8,
    val repMax: Int = 12,
    val restSec: Int = 90,
) {
    val targetText: String get() = if (repMin == repMax) "$sets × $repMin" else "$sets × $repMin-$repMax"
}

/** Séance programmée par l'utilisateur (« Pecs / Dos », « Jambes »…). */
data class Routine(val id: Long, val name: String, val items: List<RoutineItem>)

object Routines {
    val RESTS = listOf(45, 60, 90, 120, 150, 180, 240)

    // ---------- Sauvegarde (une ligne par séance) ----------
    // id|nom encodé|idExo:séries:repMin:repMax:repos;idExo:…
    fun serialize(routines: List<Routine>): String = routines.joinToString("\n") { r ->
        listOf(
            r.id.toString(),
            URLEncoder.encode(r.name, "UTF-8"),
            r.items.joinToString(";") { "${it.exerciseId}:${it.sets}:${it.repMin}:${it.repMax}:${it.restSec}" },
        ).joinToString("|")
    }

    fun parse(text: String): List<Routine> = text.lineSequence().mapNotNull { line ->
        val parts = line.split("|")
        if (parts.size < 2) return@mapNotNull null
        val id = parts[0].toLongOrNull() ?: return@mapNotNull null
        val name = runCatching { URLDecoder.decode(parts[1], "UTF-8") }.getOrDefault(parts[1])
        val items = parts.getOrNull(2).orEmpty().split(";").filter { it.isNotBlank() }.mapNotNull { item ->
            val n = item.split(":").map { it.toLongOrNull() }
            if (n.size < 5 || n.any { it == null }) null
            else RoutineItem(n[0]!!, n[1]!!.toInt(), n[2]!!.toInt(), n[3]!!.toInt(), n[4]!!.toInt())
        }
        Routine(id, name, items)
    }.toList()

    /** Ajoute ou remplace la séance (id 0 = nouvelle). */
    fun upsert(routines: List<Routine>, routine: Routine): List<Routine> =
        if (routine.id == 0L) routines + routine.copy(id = (routines.maxOfOrNull { it.id } ?: 0L) + 1)
        else routines.map { if (it.id == routine.id) routine else it }

    // ---------- Conseils ----------
    /** Muscle principal d'un exercice (pour le bonhomme et les messages du coach). */
    fun muscleOf(e: Exercise): TargetMuscle {
        val key = e.presetKey?.let { Presets.aliases[it] ?: it }
        return Coach.musclesOf(e).minWithOrNull(
            compareBy<TargetMuscle> { m -> m.presets.indexOf(key).let { if (it < 0) 99 else it } }
                .thenBy { Coach.SESSION_ORDER.indexOf(it) }
        ) ?: TargetMuscle.entries.first()
    }

    /** Réglages proposés quand on ajoute un exercice : ceux du coach (prise de masse). */
    fun defaultItem(e: Exercise): RoutineItem {
        val m = muscleOf(e)
        val compound = Presets.isCompound(e.presetKey)
        val range = Coach.repRange(m, compound)
        return RoutineItem(e.id, if (compound) 4 else 3, range.first, range.last, Coach.restFor(m, compound))
    }

    /** Range comme le coach : polyarticulaires d'abord, puis par ordre logique des muscles. */
    fun sortLikeCoach(items: List<RoutineItem>, data: TrainingData): List<RoutineItem> =
        items.sortedWith(
            compareBy<RoutineItem> { item -> if (Presets.isCompound(data.exercisesById[item.exerciseId]?.presetKey)) 0 else 1 }
                .thenBy { item -> data.exercisesById[item.exerciseId]?.let { Coach.SESSION_ORDER.indexOf(muscleOf(it)) } ?: 99 }
        )

    /** Exercices de la séance avec le conseil de charge (historique hors séance en cours). */
    fun session(routine: Routine, data: TrainingData, current: Workout? = null): List<PlannedExercise> {
        val rows = data.rows.filter { it.set.workoutId != current?.id }
        return routine.items.mapNotNull { item ->
            val e = data.exercisesById[item.exerciseId] ?: return@mapNotNull null
            Coach.suggest(
                muscleOf(e), e, Training.history(e.id, rows).lastOrNull(), item.sets,
                reps = minOf(item.repMin, item.repMax)..maxOf(item.repMin, item.repMax), restSec = item.restSec,
            )
        }
    }

    fun estimateMinutes(routine: Routine, data: TrainingData): Int =
        Coach.estimateMinutes(session(routine, data))

    /** Dernière fois où la séance a été faite : une séance qui contient au moins la moitié de ses exercices. */
    fun lastDone(routine: Routine, data: TrainingData, excludeWorkoutId: Long? = null): LocalDate? {
        val ids = routine.items.map { it.exerciseId }.toSet()
        if (ids.isEmpty()) return null
        return data.rows.filter { it.set.workoutId != excludeWorkoutId && it.set.exerciseId in ids }
            .groupBy { it.set.workoutId }
            .filterValues { rows -> rows.map { it.set.exerciseId }.distinct().size * 2 >= ids.size }
            .maxOfOrNull { (_, rows) -> rows.first().date }
    }

    /** Prochaine séance conseillée : celle faite il y a le plus longtemps (ou jamais), dans l'ordre de la liste. */
    fun next(routines: List<Routine>, data: TrainingData): Routine? =
        routines.filter { it.items.isNotEmpty() }
            .minWithOrNull(compareBy<Routine> { lastDone(it, data) ?: LocalDate.MIN }.thenBy { routines.indexOf(it) })
}
