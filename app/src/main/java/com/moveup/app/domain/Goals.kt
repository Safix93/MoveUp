package com.moveup.app.domain

import com.moveup.app.data.Exercise
import com.moveup.app.data.Goal
import com.moveup.app.data.GoalType
import com.moveup.app.i18n.tr
import com.moveup.app.util.formatLong
import com.moveup.app.util.formatNumber
import com.moveup.app.util.formatWeight
import com.moveup.app.util.plural
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.ceil

/** Où en est un objectif. */
data class GoalStatus(
    val goal: Goal,
    /** Exercice visé (objectif de charge). */
    val exercise: Exercise?,
    /** 0 → 1. */
    val progress: Float,
    val reached: Boolean,
    val overdue: Boolean,
    /** Valeur actuelle : meilleure charge (kg) ou séances de la semaine. */
    val current: Double,
    /** Charge restante à gagner, ou séances restantes cette semaine. */
    val remaining: Double,
    /** Kg à gagner par semaine pour finir à temps (null sans échéance). */
    val perWeekKg: Double?,
    /** Semaines consécutives où l'objectif de fréquence a été tenu. */
    val streak: Int,
) {
    val title: String get() = when (goal.type) {
        GoalType.WEIGHT -> "${exercise?.displayName ?: "?"} : ${formatWeight(goal.targetKg)}"
        GoalType.FREQUENCY -> tr(
            "${goal.perWeek} ${plural(goal.perWeek, "séance", "séances")} par semaine",
            "${goal.perWeek} ${plural(goal.perWeek, "workout", "workouts")} a week",
        )
    }

    val emoji: String get() = when (goal.type) {
        GoalType.WEIGHT -> exercise?.muscle?.emoji ?: "🏋️"
        GoalType.FREQUENCY -> "📅"
    }

    /** "50 kg / 60 kg" ou "2 / 3 cette semaine". */
    val currentText: String get() = when (goal.type) {
        GoalType.WEIGHT -> "${formatWeight(current)} / ${formatWeight(goal.targetKg)}"
        GoalType.FREQUENCY -> tr("${current.toInt()} / ${goal.perWeek} cette semaine", "${current.toInt()} / ${goal.perWeek} this week")
    }

    /** Phrase de conseil sous la barre de progression. */
    val hint: String get() = when (goal.type) {
        GoalType.WEIGHT -> when {
            reached -> tr("🎉 Objectif atteint, bravo !", "🎉 Goal reached, well done!")
            overdue -> tr(
                "Échéance dépassée : encore ${formatWeight(remaining)} à gagner",
                "Deadline passed: ${formatWeight(remaining)} still to go",
            )
            perWeekKg != null && goal.deadline != null -> tr(
                "Encore ${formatWeight(remaining)} : environ +${formatNumber(perWeekKg, 1)} kg par semaine d'ici le ${goal.deadline.formatLong()}",
                "${formatWeight(remaining)} to go: about +${formatNumber(perWeekKg, 1)} kg a week until ${goal.deadline.formatLong()}",
            )
            else -> tr("Encore ${formatWeight(remaining)} à gagner", "${formatWeight(remaining)} to go")
        }
        GoalType.FREQUENCY -> {
            val streakText = if (streak > 1) tr(" · tenu $streak semaines d'affilée 🔥", " · $streak weeks in a row 🔥") else ""
            if (reached) tr("🎉 Objectif de la semaine atteint", "🎉 This week's goal reached") + streakText
            else {
                val n = remaining.toInt()
                tr(
                    "Encore $n ${plural(n, "séance", "séances")} cette semaine",
                    "$n more ${plural(n, "workout", "workouts")} this week",
                ) + streakText
            }
        }
    }
}

object Goals {

    fun status(goal: Goal, data: TrainingData, today: LocalDate = LocalDate.now()): GoalStatus = when (goal.type) {
        GoalType.WEIGHT -> weight(goal, data, today)
        GoalType.FREQUENCY -> frequency(goal, data, today)
    }

    /** Meilleure charge jamais soulevée sur un exercice (0 si jamais fait). */
    fun bestWeight(data: TrainingData, exerciseId: Long): Double =
        data.rows.filter { it.set.exerciseId == exerciseId }.maxOfOrNull { it.set.weightKg } ?: 0.0

    private fun weight(goal: Goal, data: TrainingData, today: LocalDate): GoalStatus {
        val exercise = goal.exerciseId?.let { data.exercisesById[it] }
        val current = goal.exerciseId?.let { bestWeight(data, it) } ?: 0.0
        val target = goal.targetKg
        val reached = current >= target && target > 0
        val span = target - goal.startKg
        val progress = when {
            reached -> 1f
            span <= 0 -> if (target > 0) (current / target).toFloat() else 0f
            else -> ((current - goal.startKg) / span).toFloat()
        }.coerceIn(0f, 1f)
        val remaining = (target - current).coerceAtLeast(0.0)
        val deadline = goal.deadline
        val overdue = !reached && deadline != null && deadline.isBefore(today)
        val perWeek = if (deadline != null && !reached && !overdue) {
            val weeks = ceil(ChronoUnit.DAYS.between(today, deadline).coerceAtLeast(1) / 7.0).coerceAtLeast(1.0)
            remaining / weeks
        } else null
        return GoalStatus(goal, exercise, progress, reached, overdue, current, remaining, perWeek, 0)
    }

    private fun frequency(goal: Goal, data: TrainingData, today: LocalDate): GoalStatus {
        val target = goal.perWeek.coerceAtLeast(1)
        val done = Training.workoutsThisWeek(data, today)
        val reached = done >= target
        return GoalStatus(
            goal = goal,
            exercise = null,
            progress = (done.toFloat() / target).coerceIn(0f, 1f),
            reached = reached,
            overdue = false,
            current = done.toDouble(),
            remaining = (target - done).coerceAtLeast(0).toDouble(),
            perWeekKg = null,
            streak = Training.streakWeeks(data, today, target),
        )
    }
}
