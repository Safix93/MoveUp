package com.moveup.app

import com.moveup.app.data.Exercise
import com.moveup.app.data.Goal
import com.moveup.app.data.GoalType
import com.moveup.app.data.MuscleGroup
import com.moveup.app.data.SetRow
import com.moveup.app.data.Workout
import com.moveup.app.data.WorkoutSet
import com.moveup.app.domain.Goals
import com.moveup.app.domain.Training
import com.moveup.app.domain.TrainingData
import com.moveup.app.util.parseWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TrainingTest {
    private val bench = Exercise(id = 1, name = "Développé couché", presetKey = "bench_press", muscle = MuscleGroup.CHEST)
    private val squat = Exercise(id = 2, name = "Squat", presetKey = "squat", muscle = MuscleGroup.LEGS)
    private val today = LocalDate.of(2026, 12, 30) // mercredi

    /** Construit des données : (date, exercice, séries [reps to kg]). */
    private fun data(vararg sessions: Triple<LocalDate, Exercise, List<Pair<Int, Double>>>): TrainingData {
        val workouts = mutableListOf<Workout>()
        val rows = mutableListOf<SetRow>()
        var setId = 1L
        sessions.forEachIndexed { i, (date, ex, sets) ->
            val w = workouts.firstOrNull { it.date == date } ?: Workout(id = i + 1L, date = date).also { workouts += it }
            sets.forEachIndexed { pos, (reps, kg) ->
                rows += SetRow(WorkoutSet(id = setId++, workoutId = w.id, exerciseId = ex.id, position = rows.size + pos + 1, reps = reps, weightKg = kg), date)
            }
        }
        return TrainingData(listOf(bench, squat), workouts, rows)
    }

    private fun sets(n: Int, reps: Int, kg: Double) = List(n) { reps to kg }

    @Test fun parsesWeights() {
        assertEquals(50.0, parseWeight("50")!!, 0.0)
        assertEquals(52.5, parseWeight("52,5")!!, 0.0)
        assertEquals(52.5, parseWeight("52.5")!!, 0.0)
        assertNull(parseWeight("abc"))
        assertNull(parseWeight("-5"))
        assertNull(parseWeight("1.255"))
        assertNull(parseWeight("2000"))
    }

    @Test fun estimatesOneRepMax() {
        assertEquals(100.0, Training.e1rm(100.0, 1), 0.001)
        assertEquals(66.667, Training.e1rm(50.0, 10), 0.001)
    }

    @Test fun summarizesIdenticalSets() {
        val s = data(Triple(today, bench, sets(3, 10, 50.0) + listOf(8 to 55.0)))
        assertEquals("3×10 · 50 kg, 1×8 · 55 kg", Training.summarize(s.rows.map { it.set }))
    }

    @Test fun bodyweightSetsHaveNoWeight() {
        val s = data(Triple(today, bench, sets(3, 12, 0.0)))
        assertEquals("3×12", Training.summarize(s.rows.map { it.set }))
    }

    @Test fun historyTracksProgressAndRecords() {
        val d = data(
            Triple(today.minusWeeks(2), bench, sets(3, 10, 50.0)),
            Triple(today.minusWeeks(1), bench, sets(3, 10, 50.0)),
            Triple(today, bench, sets(3, 10, 55.0)),
        )
        val h = Training.history(bench.id, d.rows)
        assertEquals(3, h.size)
        assertFalse(h[0].isRecord) // première fois : pas un record
        assertFalse(h[1].isRecord) // même charge
        assertTrue(h[2].isRecord)
        assertEquals(1500.0, h[0].volume, 0.0)

        val p = Training.progress(d).single()
        assertEquals(5.0, p.totalGain, 0.0)
        assertEquals(5.0, p.gainSince(today.minusDays(10))!!, 0.0)

        val records = Training.records(d)
        assertEquals(1, records.size)
        assertEquals(55.0, records[0].weight, 0.0)
        assertEquals(50.0, records[0].previous, 0.0)
    }

    @Test fun bestBeforeIgnoresCurrentAndLaterWorkouts() {
        val d = data(
            Triple(today.minusWeeks(1), bench, sets(3, 10, 50.0)),
            Triple(today, bench, sets(3, 10, 60.0)),
        )
        val current = d.workouts.first { it.date == today }
        assertEquals(50.0, Training.bestBefore(d, current)[bench.id]!!, 0.0)
        assertEquals(50.0, Training.lastTimeBefore(d, bench.id, current)!!.bestWeight, 0.0)
    }

    @Test fun countsWeeksAndStreak() {
        val d = data(
            Triple(today, bench, sets(1, 10, 50.0)),
            Triple(today.minusDays(1), squat, sets(1, 10, 80.0)),
            Triple(today.minusWeeks(1), bench, sets(1, 10, 50.0)),
            Triple(today.minusWeeks(3), bench, sets(1, 10, 50.0)),
        )
        assertEquals(2, Training.workoutsThisWeek(d, today))
        assertEquals(2, Training.streakWeeks(d, today))
        val weekly = Training.weekly(d, today, 4)
        assertEquals(listOf(1, 0, 1, 2), weekly.map { it.workouts })
    }

    @Test fun weightGoalProgress() {
        val d = data(Triple(today, bench, sets(3, 10, 55.0)))
        val goal = Goal(id = 1, type = GoalType.WEIGHT, exerciseId = bench.id, targetKg = 60.0, startKg = 50.0, deadline = today.plusWeeks(5))
        val s = Goals.status(goal, d, today)
        assertEquals(0.5f, s.progress, 0.001f)
        assertFalse(s.reached)
        assertEquals(5.0, s.remaining, 0.0)
        assertEquals(1.0, s.perWeekKg!!, 0.001)
    }

    @Test fun frequencyGoalProgress() {
        val d = data(
            Triple(today, bench, sets(1, 10, 50.0)),
            Triple(today.minusDays(1), squat, sets(1, 10, 80.0)),
        )
        val goal = Goal(id = 2, type = GoalType.FREQUENCY, perWeek = 3)
        val s = Goals.status(goal, d, today)
        assertEquals(2.0, s.current, 0.0)
        assertEquals(1.0, s.remaining, 0.0)
        assertFalse(s.reached)
    }
}
