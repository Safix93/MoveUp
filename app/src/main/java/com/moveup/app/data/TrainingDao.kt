package com.moveup.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
abstract class TrainingDao {
    // ---------- Exercices ----------
    @Query("SELECT * FROM exercises ORDER BY id ASC")
    abstract fun observeExercises(): Flow<List<Exercise>>

    @Insert
    abstract suspend fun insertExercise(exercise: Exercise): Long

    @Update
    abstract suspend fun updateExercise(exercise: Exercise)

    @Query("DELETE FROM workout_sets WHERE exercise_id = :exerciseId")
    protected abstract suspend fun deleteSetsOfExercise(exerciseId: Long)

    @Query("DELETE FROM goals WHERE exercise_id = :exerciseId")
    protected abstract suspend fun deleteGoalsOfExercise(exerciseId: Long)

    @Query("DELETE FROM exercises WHERE id = :exerciseId")
    protected abstract suspend fun deleteExerciseRow(exerciseId: Long)

    /** Supprime l'exercice, ses séries et ses objectifs. */
    @Transaction
    open suspend fun deleteExercise(exerciseId: Long) {
        deleteSetsOfExercise(exerciseId)
        deleteGoalsOfExercise(exerciseId)
        deleteExerciseRow(exerciseId)
    }

    // ---------- Séances ----------
    @Query("SELECT * FROM workouts ORDER BY date DESC, id DESC")
    abstract fun observeWorkouts(): Flow<List<Workout>>

    @Query("SELECT * FROM workouts WHERE id = :id")
    abstract suspend fun getWorkout(id: Long): Workout?

    @Insert
    abstract suspend fun insertWorkout(workout: Workout): Long

    @Query("UPDATE workouts SET date = :date WHERE id = :id")
    abstract suspend fun setWorkoutDate(id: Long, date: LocalDate)

    @Query("UPDATE workouts SET note = :note WHERE id = :id")
    abstract suspend fun setWorkoutNote(id: Long, note: String)

    @Query("DELETE FROM workout_sets WHERE workout_id = :workoutId")
    protected abstract suspend fun deleteSetsOfWorkout(workoutId: Long)

    @Query("DELETE FROM workouts WHERE id = :workoutId")
    protected abstract suspend fun deleteWorkoutRow(workoutId: Long)

    /** Supprime la séance et toutes ses séries. */
    @Transaction
    open suspend fun deleteWorkout(workoutId: Long) {
        deleteSetsOfWorkout(workoutId)
        deleteWorkoutRow(workoutId)
    }

    // ---------- Séries ----------
    @Query("SELECT workout_sets.*, workouts.date AS date FROM workout_sets INNER JOIN workouts ON workouts.id = workout_sets.workout_id")
    abstract fun observeSetRows(): Flow<List<SetRow>>

    @Query("SELECT COALESCE(MAX(position), 0) FROM workout_sets WHERE workout_id = :workoutId")
    abstract suspend fun maxPosition(workoutId: Long): Int

    @Query("SELECT COUNT(*) FROM workout_sets WHERE workout_id = :workoutId")
    abstract suspend fun countSets(workoutId: Long): Int

    @Insert
    abstract suspend fun insertSets(sets: List<WorkoutSet>)

    @Query("UPDATE workout_sets SET reps = :reps, weight_kg = :weightKg WHERE id = :id")
    abstract suspend fun updateSet(id: Long, reps: Int, weightKg: Double)

    @Query("DELETE FROM workout_sets WHERE id = :id")
    abstract suspend fun deleteSet(id: Long)

    @Query("DELETE FROM workout_sets WHERE workout_id = :workoutId AND exercise_id = :exerciseId")
    abstract suspend fun deleteExerciseFromWorkout(workoutId: Long, exerciseId: Long)

    // ---------- Objectifs ----------
    @Query("SELECT * FROM goals ORDER BY created_at ASC")
    abstract fun observeGoals(): Flow<List<Goal>>

    @Query("SELECT * FROM goals WHERE id = :id")
    abstract suspend fun getGoal(id: Long): Goal?

    @Insert
    abstract suspend fun insertGoal(goal: Goal): Long

    @Update
    abstract suspend fun updateGoal(goal: Goal)

    @Query("DELETE FROM goals WHERE id = :id")
    abstract suspend fun deleteGoal(id: Long)
}
