package com.moveup.app

import com.moveup.app.data.Exercise
import com.moveup.app.data.MuscleGroup
import com.moveup.app.data.SetRow
import com.moveup.app.data.Workout
import com.moveup.app.data.WorkoutSet
import com.moveup.app.domain.Advice
import com.moveup.app.domain.Coach
import com.moveup.app.domain.TargetMuscle
import com.moveup.app.domain.TargetMuscle.ABS
import com.moveup.app.domain.TargetMuscle.LATS
import com.moveup.app.domain.TargetMuscle.BICEPS
import com.moveup.app.domain.TargetMuscle.CHEST
import com.moveup.app.domain.TargetMuscle.QUADS
import com.moveup.app.domain.TargetMuscle.FRONT_DELTS
import com.moveup.app.domain.TargetMuscle.TRICEPS
import com.moveup.app.domain.Training
import com.moveup.app.domain.TrainingData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CoachTest {
    private val bench = Exercise(id = 1, name = "DC", presetKey = "bench_press", muscle = MuscleGroup.CHEST)
    private val incline = Exercise(id = 2, name = "DH", presetKey = "dumbbell_press", muscle = MuscleGroup.CHEST)
    private val pulldown = Exercise(id = 3, name = "TV", presetKey = "lat_pulldown", muscle = MuscleGroup.BACK)
    private val curl = Exercise(id = 4, name = "Curl", presetKey = "dumbbell_curl", muscle = MuscleGroup.ARMS)
    private val pushdown = Exercise(id = 5, name = "Ext", presetKey = "triceps_pushdown", muscle = MuscleGroup.ARMS)
    private val all = listOf(bench, incline, pulldown, curl, pushdown)
    private val today = LocalDate.of(2026, 12, 30)

    private fun data(vararg sets: Triple<LocalDate, Exercise, Pair<Int, Double>>): TrainingData {
        val workouts = sets.map { it.first }.distinct().mapIndexed { i, d -> Workout(id = i + 1L, date = d) }
        val rows = sets.mapIndexed { i, (date, ex, rw) ->
            val w = workouts.first { it.date == date }
            SetRow(WorkoutSet(id = i + 1L, workoutId = w.id, exerciseId = ex.id, position = i, reps = rw.first, weightKg = rw.second), date)
        }
        return TrainingData(all, workouts, rows)
    }

    @Test fun splitsPushPullOverThreeDays() {
        val plan = Coach.plan(setOf(CHEST, FRONT_DELTS, TRICEPS, LATS, BICEPS, ABS), 3)
        assertEquals(3, plan.size)
        assertEquals(listOf(CHEST, FRONT_DELTS, TRICEPS), plan[0].muscles)
        assertEquals(listOf(LATS, BICEPS, ABS), plan[1].muscles) // abdos sur la séance la plus légère
        assertEquals(listOf(CHEST, FRONT_DELTS, TRICEPS), plan[2].muscles)
        assertEquals(2, Coach.timesPerWeek(plan, CHEST))
        assertEquals(1, Coach.timesPerWeek(plan, LATS))
    }

    @Test fun oneDayIsFullBody() {
        val plan = Coach.plan(setOf(CHEST, LATS, QUADS), 1)
        assertEquals(listOf(listOf(CHEST, LATS, QUADS)), plan.map { it.muscles })
    }

    @Test fun moreBlocksThanDaysAreMerged() {
        val plan = Coach.plan(setOf(CHEST, LATS, QUADS), 2)
        assertEquals(listOf(listOf(CHEST, QUADS), listOf(LATS)), plan.map { it.muscles })
    }

    @Test fun everyMuscleHasExercisesAndARegion() {
        val presetKeys = com.moveup.app.data.Presets.all.map { it.key }.toSet()
        TargetMuscle.entries.forEach { m ->
            assertTrue("${m.key} sans exercice", m.presets.isNotEmpty())
            m.presets.forEach { assertTrue("${m.key} : exercice inconnu $it", it in presetKeys) }
        }
        // Chaque zone du bonhomme correspond à un muscle, et les clés sont uniques
        com.moveup.app.domain.BodyRegion.entries.forEach { assertEquals(it, TargetMuscle.of(it).region) }
        assertEquals(TargetMuscle.entries.size, TargetMuscle.entries.map { it.key }.toSet().size)
        assertEquals(com.moveup.app.data.Presets.all.size, presetKeys.size)
        // Anciens exercices de machines : chacun pointe vers un exercice existant
        com.moveup.app.data.Presets.aliases.forEach { (old, new) ->
            assertTrue("$old est encore dans le catalogue", old !in presetKeys)
            assertTrue("$old → $new introuvable", new in presetKeys)
        }
    }

    @Test fun sessionOrderIsLogical() {
        // Tous les muscles ont une place dans l'ordre de séance
        assertEquals(TargetMuscle.entries.toSet(), Coach.SESSION_ORDER.toSet())
        val push = Coach.plan(setOf(TargetMuscle.SERRATUS, TRICEPS, TargetMuscle.SIDE_DELTS, CHEST, TargetMuscle.CHEST_UPPER, FRONT_DELTS), 1)[0]
        assertEquals(
            listOf(CHEST, TargetMuscle.CHEST_UPPER, FRONT_DELTS, TargetMuscle.SIDE_DELTS, TargetMuscle.SERRATUS, TRICEPS),
            push.muscles,
        )
        val full = Coach.plan(setOf(ABS, BICEPS, QUADS, TargetMuscle.LOWER_BACK, LATS, CHEST), 1)[0]
        assertEquals(listOf(CHEST, LATS, QUADS, BICEPS, TargetMuscle.LOWER_BACK, ABS), full.muscles)
    }

    @Test fun compoundComesBeforeIsolationEvenIfIsolationIsMoreFrequent() {
        val fly = Exercise(id = 9, name = "Fly", presetKey = "pec_deck", muscle = MuscleGroup.CHEST)
        val withFly = TrainingData(all + fly, emptyList(), emptyList()).let { base ->
            val w = Workout(id = 1, date = today.minusDays(3))
            val rows = (1..3).map { SetRow(WorkoutSet(id = it.toLong(), workoutId = 1, exerciseId = fly.id, position = it, reps = 12, weightKg = 30.0), w.date) }
            TrainingData(base.exercises, listOf(w), rows)
        }
        val day = Coach.plan(setOf(CHEST, TRICEPS, LATS), 1)[0]
        val chest = Coach.session(day, withFly).filter { it.muscle == CHEST }.map { it.exercise.presetKey }
        assertEquals(listOf("bench_press", "pec_deck"), chest)
    }

    @Test fun allCompoundsBeforeIsolations() {
        val ex = com.moveup.app.data.Presets.all.mapIndexed { i, p -> Exercise(id = i + 1L, name = p.fr, presetKey = p.key, muscle = p.muscle) }
        val data = TrainingData(ex, emptyList(), emptyList())
        val day = Coach.plan(setOf(CHEST, TargetMuscle.CHEST_UPPER, FRONT_DELTS, TargetMuscle.SIDE_DELTS, TRICEPS), 1)[0]
        assertEquals(
            listOf("bench_press", "incline_press", "overhead_press", "pec_deck", "lateral_raise", "triceps_pushdown"),
            Coach.session(day, data).map { it.exercise.presetKey },
        )
        val legs = Coach.plan(setOf(QUADS, TargetMuscle.GLUTES, TargetMuscle.HAMSTRINGS, TargetMuscle.CALVES), 1)[0]
        assertEquals(
            listOf("squat", "hip_thrust", "leg_extension", "leg_curl", "calf_raise"),
            Coach.session(legs, data).map { it.exercise.presetKey },
        )
    }

    @Test fun parsesSavedMuscles() {
        assertEquals(setOf(CHEST, BICEPS), TargetMuscle.parse("biceps,chest,unknown"))
        assertEquals("chest,biceps", TargetMuscle.serialize(setOf(BICEPS, CHEST)))
    }

    @Test fun increasesWeightWhenAllRepsDone() {
        val d = data(
            Triple(today.minusDays(7), bench, 10 to 50.0),
            Triple(today.minusDays(7), bench, 10 to 50.0),
            Triple(today.minusDays(7), bench, 10 to 50.0),
        )
        val p = Coach.suggest(CHEST, bench, Training.history(bench.id, d.rows).last())
        assertEquals(Advice.INCREASE, p.advice)
        assertEquals(52.5, p.weightKg!!, 0.0)
    }

    @Test fun keepsWeightWhenRepsMissed() {
        val d = data(
            Triple(today.minusDays(7), bench, 10 to 50.0),
            Triple(today.minusDays(7), bench, 8 to 50.0),
        )
        val p = Coach.suggest(CHEST, bench, Training.history(bench.id, d.rows).last())
        assertEquals(Advice.KEEP, p.advice)
        assertEquals(50.0, p.weightKg!!, 0.0)
    }

    @Test fun firstTimeHasNoWeight() {
        val p = Coach.suggest(CHEST, bench, null)
        assertEquals(Advice.FIRST, p.advice)
        assertNull(p.weightKg)
    }

    @Test fun sessionPicksExercisesAndNextDayIsTheMostRested() {
        val plan = Coach.plan(setOf(CHEST, TRICEPS, LATS, BICEPS), 2)
        // Poussée faite hier, tirage il y a une semaine → la prochaine séance est le tirage
        val d = data(
            Triple(today.minusDays(1), bench, 10 to 50.0),
            Triple(today.minusDays(7), pulldown, 10 to 40.0),
        )
        val next = Coach.nextDay(plan, d)!!
        assertEquals(listOf(LATS, BICEPS), next.muscles)

        val push = Coach.session(plan[0], d)
        // 2 exercices pectoraux (le plus pratiqué en premier), 1 triceps
        assertEquals(listOf(bench.id, incline.id, pushdown.id), push.map { it.exercise.id })
        assertEquals(52.5, push[0].weightKg!!, 0.0)
        assertTrue(Coach.intro(0, push.size, push[0]).isNotBlank())
    }
}
