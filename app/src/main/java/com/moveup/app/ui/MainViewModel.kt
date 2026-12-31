package com.moveup.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.moveup.app.MoveUpApp
import com.moveup.app.data.Exercise
import com.moveup.app.data.Goal
import com.moveup.app.data.MuscleGroup
import com.moveup.app.data.Settings
import com.moveup.app.data.ThemeMode
import com.moveup.app.domain.Routine
import com.moveup.app.domain.Routines
import com.moveup.app.domain.TargetMuscle
import com.moveup.app.domain.TrainingData
import com.moveup.app.i18n.AppLanguage
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class MainViewModel(app: MoveUpApp) : ViewModel() {
    private val repo = app.training
    private val settingsRepo = app.settings

    val settings: StateFlow<Settings?> = settingsRepo.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Exercices, séances et séries ; null pendant le premier chargement. */
    val data: StateFlow<TrainingData?> = combine(repo.exercises, repo.workouts, repo.setRows) { e, w, r ->
        TrainingData(e, w, r)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val goals: StateFlow<List<Goal>?> = repo.goals
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // ---------- Séances ----------
    /** Crée une séance datée d'aujourd'hui et renvoie son identifiant. */
    fun startWorkout(onCreated: (Long) -> Unit) = viewModelScope.launch {
        onCreated(repo.startWorkout())
    }

    suspend fun getWorkout(id: Long) = repo.getWorkout(id)
    fun setWorkoutDate(id: Long, date: LocalDate) = viewModelScope.launch { repo.setDate(id, date) }
    fun setWorkoutNote(id: Long, note: String) = viewModelScope.launch { repo.setNote(id, note) }
    fun deleteWorkout(id: Long) = viewModelScope.launch { repo.deleteWorkout(id) }
    fun discardIfEmpty(id: Long) = viewModelScope.launch { repo.discardIfEmpty(id) }

    fun addSets(workoutId: Long, exerciseId: Long, count: Int, reps: Int, weightKg: Double) =
        viewModelScope.launch { repo.addSets(workoutId, exerciseId, count, reps, weightKg) }

    fun updateSet(id: Long, reps: Int, weightKg: Double) = viewModelScope.launch { repo.updateSet(id, reps, weightKg) }
    fun deleteSet(id: Long) = viewModelScope.launch { repo.deleteSet(id) }
    fun removeExercise(workoutId: Long, exerciseId: Long) = viewModelScope.launch { repo.removeExercise(workoutId, exerciseId) }

    // ---------- Exercices ----------
    fun createExercise(name: String, muscle: MuscleGroup, onCreated: (Long) -> Unit = {}) = viewModelScope.launch {
        onCreated(repo.createExercise(name.trim(), muscle))
    }

    fun updateExercise(exercise: Exercise) = viewModelScope.launch { repo.updateExercise(exercise) }
    fun deleteExercise(id: Long) = viewModelScope.launch { repo.deleteExercise(id) }

    // ---------- Objectifs ----------
    suspend fun getGoal(id: Long) = repo.getGoal(id)
    fun saveGoal(goal: Goal) = viewModelScope.launch { repo.saveGoal(goal) }
    fun deleteGoal(id: Long) = viewModelScope.launch { repo.deleteGoal(id) }

    // ---------- Réglages ----------
    fun setTheme(mode: ThemeMode) = viewModelScope.launch { settingsRepo.setTheme(mode) }
    fun setLanguage(language: AppLanguage) = viewModelScope.launch { settingsRepo.setLanguage(language) }

    // ---------- Séances perso ----------
    fun saveRoutine(routine: Routine) = viewModelScope.launch {
        val current = Routines.parse(settingsRepo.current().routines)
        settingsRepo.setRoutines(Routines.serialize(Routines.upsert(current, routine)))
    }

    fun deleteRoutine(id: Long) = viewModelScope.launch {
        val current = Routines.parse(settingsRepo.current().routines)
        settingsRepo.setRoutines(Routines.serialize(current.filter { it.id != id }))
    }

    // ---------- Coach ----------
    fun setCoach(muscles: Set<TargetMuscle>, days: Int, minutes: Int) =
        viewModelScope.launch { settingsRepo.setCoach(TargetMuscle.serialize(muscles), days.coerceIn(1, 6), minutes.coerceIn(30, 150)) }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { MainViewModel(this[APPLICATION_KEY] as MoveUpApp) }
        }
    }
}
