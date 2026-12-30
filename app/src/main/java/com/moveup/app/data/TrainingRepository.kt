package com.moveup.app.data

import java.time.LocalDate

class TrainingRepository(private val dao: TrainingDao) {
    val exercises = dao.observeExercises()
    val workouts = dao.observeWorkouts()
    val setRows = dao.observeSetRows()
    val goals = dao.observeGoals()

    // ---------- Séances ----------
    suspend fun startWorkout(date: LocalDate = LocalDate.now()): Long = dao.insertWorkout(Workout(date = date))
    suspend fun getWorkout(id: Long) = dao.getWorkout(id)
    suspend fun setDate(workoutId: Long, date: LocalDate) = dao.setWorkoutDate(workoutId, date)
    suspend fun setNote(workoutId: Long, note: String) = dao.setWorkoutNote(workoutId, note)
    suspend fun deleteWorkout(workoutId: Long) = dao.deleteWorkout(workoutId)

    /** Supprime la séance si aucune série n'a été enregistrée (séance commencée puis abandonnée). */
    suspend fun discardIfEmpty(workoutId: Long) {
        if (dao.countSets(workoutId) == 0) dao.deleteWorkout(workoutId)
    }

    /** Ajoute [count] séries identiques : 3 séries de 10 à 50 kg. */
    suspend fun addSets(workoutId: Long, exerciseId: Long, count: Int, reps: Int, weightKg: Double) {
        val start = dao.maxPosition(workoutId)
        dao.insertSets((1..count).map { i ->
            WorkoutSet(workoutId = workoutId, exerciseId = exerciseId, position = start + i, reps = reps, weightKg = weightKg)
        })
    }

    suspend fun updateSet(id: Long, reps: Int, weightKg: Double) = dao.updateSet(id, reps, weightKg)
    suspend fun deleteSet(id: Long) = dao.deleteSet(id)
    suspend fun removeExercise(workoutId: Long, exerciseId: Long) = dao.deleteExerciseFromWorkout(workoutId, exerciseId)

    // ---------- Exercices ----------
    suspend fun createExercise(name: String, muscle: MuscleGroup): Long =
        dao.insertExercise(Exercise(name = name, muscle = muscle))

    suspend fun updateExercise(exercise: Exercise) = dao.updateExercise(exercise)
    suspend fun deleteExercise(id: Long) = dao.deleteExercise(id)

    // ---------- Objectifs ----------
    suspend fun getGoal(id: Long) = dao.getGoal(id)
    suspend fun saveGoal(goal: Goal) { if (goal.id == 0L) dao.insertGoal(goal) else dao.updateGoal(goal) }
    suspend fun deleteGoal(id: Long) = dao.deleteGoal(id)
}
