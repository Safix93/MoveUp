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

    @Test fun threeDaysAreFullBodySoEveryMuscleIsTrainedThreeTimes() {
        val plan = Coach.plan(setOf(CHEST, FRONT_DELTS, TRICEPS, LATS, BICEPS, ABS), 3)
        assertEquals(3, plan.size)
        plan.forEach { assertEquals(listOf(CHEST, LATS, FRONT_DELTS, TRICEPS, BICEPS), it.muscles - ABS) }
        assertEquals(3, Coach.timesPerWeek(plan, CHEST))
        assertEquals(2, Coach.timesPerWeek(plan, ABS)) // sans jambes : abdos sur 2 séances
    }

    @Test fun fourDaysAreUpperLowerTwice() {
        val plan = Coach.plan(setOf(CHEST, LATS, QUADS, TargetMuscle.HAMSTRINGS, ABS), 4)
        assertEquals(listOf(listOf(CHEST, LATS), listOf(QUADS, TargetMuscle.HAMSTRINGS, ABS), listOf(CHEST, LATS), listOf(QUADS, TargetMuscle.HAMSTRINGS, ABS)), plan.map { it.muscles })
        TargetMuscle.entries.filter { it in setOf(CHEST, LATS, QUADS) }.forEach { assertEquals(2, Coach.timesPerWeek(plan, it)) }
    }

    @Test fun everyMuscleIsTrainedAtLeastTwiceFromTwoDays() {
        val muscles = TargetMuscle.entries.toSet()
        for (n in 2..6) {
            val plan = Coach.plan(muscles, n)
            assertEquals(n, plan.size)
            muscles.forEach { assertTrue("$n jours : ${it.key} moins de 2×", Coach.timesPerWeek(plan, it) >= 2) }
        }
    }

    @Test fun oneDayIsFullBody() {
        val plan = Coach.plan(setOf(CHEST, LATS, QUADS), 1)
        assertEquals(listOf(listOf(CHEST, LATS, QUADS)), plan.map { it.muscles })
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
        val plan = Coach.plan(setOf(CHEST, TRICEPS, LATS), 1)
        val chest = Coach.session(plan[0], plan, withFly).filter { it.muscle == CHEST }.map { it.exercise.presetKey }
        assertEquals("bench_press", chest.first())
        assertEquals("pec_deck", chest.last())
    }

    private val catalog = com.moveup.app.data.Presets.all.mapIndexed { i, p -> Exercise(id = i + 1L, name = p.fr, presetKey = p.key, muscle = p.muscle) }

    @Test fun allCompoundsBeforeIsolations() {
        val data = TrainingData(catalog, emptyList(), emptyList())
        val plan = Coach.plan(setOf(CHEST, TargetMuscle.CHEST_UPPER, FRONT_DELTS, TargetMuscle.SIDE_DELTS, TRICEPS, QUADS, TargetMuscle.HAMSTRINGS, TargetMuscle.CALVES), 2)
        plan.forEach { day ->
            val keys = Coach.session(day, plan, data).map { it.exercise.presetKey }
            val firstIso = keys.indexOfFirst { !com.moveup.app.data.Presets.isCompound(it) }
            assertTrue(keys.toString(), firstIso < 0 || keys.drop(firstIso).none { com.moveup.app.data.Presets.isCompound(it) })
            assertEquals("bench_press", keys.first())
            assertEquals(keys.size, keys.toSet().size) // jamais deux fois le même exercice
        }
    }

    @Test fun sessionFitsTheChosenDurationAndUsesHypertrophyRanges() {
        val data = TrainingData(catalog, emptyList(), emptyList())
        val muscles = TargetMuscle.entries.toSet()
        for (days in 2..6) for (minutes in Coach.DURATIONS) {
            val plan = Coach.plan(muscles, days)
            plan.forEach { day ->
                val s = Coach.session(day, plan, data, null, minutes)
                assertTrue("$days j / $minutes min : ${Coach.estimateMinutes(s)} min", Coach.estimateMinutes(s) <= minutes + 2)
                s.forEach { p ->
                    assertTrue(p.sets in 2..5)
                    assertTrue(p.repMin >= 6 && p.repMax <= 20 && p.repMin < p.repMax)
                    assertTrue(p.restSec in 60..180)
                }
            }
        }
    }

    @Test fun moreTimeMeansMoreSets() {
        val data = TrainingData(catalog, emptyList(), emptyList())
        val plan = Coach.plan(TargetMuscle.entries.toSet(), 4)
        val short = Coach.session(plan[0], plan, data, null, 60).sumOf { it.sets }
        val long = Coach.session(plan[0], plan, data, null, 105).sumOf { it.sets }
        assertTrue("$short vs $long", long > short)
        // Avec 1 h 30 en haut / bas sur 4 jours : entre 20 et 30 séries par séance
        val normal = Coach.session(plan[0], plan, data, null, 90).sumOf { it.sets }
        assertTrue("$normal", normal in 20..30)
    }

    @Test fun countsWeeklySets() {
        val d = data(
            Triple(today.minusDays(1), bench, 10 to 50.0),
            Triple(today.minusDays(1), bench, 10 to 50.0),
            Triple(today.minusDays(1), incline, 10 to 20.0),
            Triple(today.minusDays(10), bench, 10 to 50.0),
        )
        assertEquals(3, Coach.weeklySetsDone(d, CHEST, today))
        assertEquals(0, Coach.weeklySetsDone(d, LATS, today))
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

    @Test fun addsARepBeforeAddingWeight() {
        val curlEx = curl
        val d = data(
            Triple(today.minusDays(7), curlEx, 12 to 12.0),
            Triple(today.minusDays(7), curlEx, 11 to 12.0),
        )
        val p = Coach.suggest(BICEPS, curlEx, Training.history(curlEx.id, d.rows).last())
        assertEquals(Advice.KEEP, p.advice)
        assertEquals(12.0, p.weightKg!!, 0.0)
        assertEquals(12, p.reps) // une répétition de plus que la plus faible série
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
        val plan = Coach.plan(setOf(CHEST, TRICEPS, LATS, BICEPS), 6)
        // Poussée faite hier, tirage il y a une semaine → la prochaine séance est le tirage
        val d = data(
            Triple(today.minusDays(1), bench, 10 to 50.0),
            Triple(today.minusDays(7), pulldown, 10 to 40.0),
        )
        val next = Coach.nextDay(plan, d)!!
        assertEquals(listOf(LATS, BICEPS), next.muscles)

        val push = Coach.session(plan[0], plan, d)
        // Polyarticulaires d'abord (développé couché, le plus pratiqué), isolations ensuite
        assertEquals(bench.id, push[0].exercise.id)
        assertEquals(52.5, push[0].weightKg!!, 0.0)
        assertTrue(push.toString(), push.map { it.exercise.id }.containsAll(listOf(incline.id, pushdown.id)))
        assertTrue(Coach.intro(0, push.size, push[0]).isNotBlank())
    }
}
