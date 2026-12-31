package com.moveup.app

import com.moveup.app.data.Exercise
import com.moveup.app.data.MuscleGroup
import com.moveup.app.data.SetRow
import com.moveup.app.data.Workout
import com.moveup.app.data.WorkoutSet
import com.moveup.app.domain.Advice
import com.moveup.app.domain.Routine
import com.moveup.app.domain.RoutineItem
import com.moveup.app.domain.Routines
import com.moveup.app.domain.TargetMuscle
import com.moveup.app.domain.TrainingData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RoutinesTest {
    private val bench = Exercise(id = 1, name = "DC", presetKey = "bench_press", muscle = MuscleGroup.CHEST)
    private val curl = Exercise(id = 2, name = "Curl", presetKey = "dumbbell_curl", muscle = MuscleGroup.ARMS)
    private val squat = Exercise(id = 3, name = "Squat", presetKey = "squat", muscle = MuscleGroup.LEGS)
    private val mine = Exercise(id = 4, name = "Mon exo", presetKey = null, muscle = MuscleGroup.CHEST)
    private val all = listOf(bench, curl, squat, mine)
    private val today = LocalDate.of(2026, 12, 31)

    private fun data(vararg sets: Triple<LocalDate, Exercise, Pair<Int, Double>>): TrainingData {
        val workouts = sets.map { it.first }.distinct().mapIndexed { i, d -> Workout(id = i + 1L, date = d) }
        val rows = sets.mapIndexed { i, (date, ex, rw) ->
            val w = workouts.first { it.date.isEqual(date) }
            SetRow(WorkoutSet(id = i + 1L, workoutId = w.id, exerciseId = ex.id, position = i, reps = rw.first, weightKg = rw.second), date)
        }
        return TrainingData(all, workouts, rows)
    }

    @Test fun savesAndReadsBack() {
        val list = listOf(
            Routine(1, "Pecs | Bras : lundi; 100%", listOf(RoutineItem(1, 4, 6, 10, 180), RoutineItem(2, 3, 12, 12, 60))),
            Routine(2, "Jambes", emptyList()),
        )
        assertEquals(list, Routines.parse(Routines.serialize(list)))
        assertEquals(emptyList<Routine>(), Routines.parse(""))
    }

    @Test fun newRoutineGetsANewId() {
        val list = Routines.upsert(listOf(Routine(3, "A", emptyList())), Routine(0, "B", emptyList()))
        assertEquals(listOf(3L, 4L), list.map { it.id })
        val renamed = Routines.upsert(list, Routine(3, "A2", emptyList()))
        assertEquals(listOf("A2", "B"), renamed.map { it.name })
    }

    @Test fun usesMyRepsAndRestAndAdvisesWeight() {
        val d = data(
            Triple(today.minusDays(3), bench, 12 to 60.0),
            Triple(today.minusDays(3), bench, 12 to 60.0),
        )
        val r = Routine(1, "Pecs", listOf(RoutineItem(1, 5, 8, 12, 120), RoutineItem(4, 3, 10, 10, 60)))
        val s = Routines.session(r, d)
        assertEquals(2, s.size)
        assertEquals(5, s[0].sets)
        assertEquals(8, s[0].repMin); assertEquals(12, s[0].repMax); assertEquals(120, s[0].restSec)
        assertEquals(Advice.INCREASE, s[0].advice) // 12 reps = haut de MA fourchette
        assertEquals(62.5, s[0].weightKg!!, 0.0)
        assertNull(s[1].weightKg) // jamais fait
        assertEquals(TargetMuscle.CHEST, s[1].muscle) // exercice perso : muscle d'après sa famille
    }

    @Test fun defaultsComeFromTheCoach() {
        val b = Routines.defaultItem(bench)
        assertEquals(4, b.sets); assertEquals(6, b.repMin); assertEquals(10, b.repMax)
        val c = Routines.defaultItem(curl)
        assertEquals(3, c.sets); assertTrue(c.repMin >= 10)
    }

    @Test fun sortsCompoundsFirst() {
        val d = data()
        val items = listOf(RoutineItem(2), RoutineItem(3), RoutineItem(1))
        assertEquals(listOf(1L, 3L, 2L), Routines.sortLikeCoach(items, d).map { it.exerciseId })
    }

    @Test fun nextIsTheLeastRecentlyDone() {
        val upper = Routine(1, "Haut", listOf(RoutineItem(1), RoutineItem(2)))
        val legs = Routine(2, "Jambes", listOf(RoutineItem(3)))
        // Rien de fait : la première de la liste
        assertEquals(upper, Routines.next(listOf(upper, legs), data()))
        val d = data(
            Triple(today.minusDays(1), bench, 10 to 60.0),
            Triple(today.minusDays(4), squat, 10 to 80.0),
        )
        assertEquals(today.minusDays(1), Routines.lastDone(upper, d))
        assertEquals(legs, Routines.next(listOf(upper, legs), d))
        assertNull(Routines.next(listOf(Routine(5, "Vide", emptyList())), d))
    }
}
