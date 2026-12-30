package com.moveup.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moveup.app.data.Goal
import com.moveup.app.data.GoalType
import com.moveup.app.domain.Goals
import com.moveup.app.i18n.tr
import com.moveup.app.ui.MainViewModel
import com.moveup.app.ui.components.ExercisePickerDialog
import com.moveup.app.ui.components.MuscleBadge
import com.moveup.app.ui.components.PanelCard
import com.moveup.app.util.formatLong
import com.moveup.app.util.formatWeight
import com.moveup.app.util.parseWeight
import com.moveup.app.util.weightToInput
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Création (goalId = null) ou modification d'un objectif. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GoalEditorScreen(vm: MainViewModel, goalId: Long?, onDone: () -> Unit) {
    val dataState by vm.data.collectAsStateWithLifecycle()
    var type by rememberSaveable { mutableStateOf(GoalType.WEIGHT) }
    var exerciseId by rememberSaveable { mutableStateOf<Long?>(null) }
    var target by rememberSaveable { mutableStateOf("") }
    var perWeek by rememberSaveable { mutableStateOf(3) }
    var deadlineEpoch by rememberSaveable { mutableStateOf<Long?>(null) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var loaded by rememberSaveable { mutableStateOf(false) }
    var picking by remember { mutableStateOf(false) }
    var showDate by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var original by remember { mutableStateOf<Goal?>(null) }

    LaunchedEffect(goalId) {
        if (goalId != null) {
            val g = vm.getGoal(goalId)
            original = g
            if (!loaded && g != null) {
                type = g.type; exerciseId = g.exerciseId; perWeek = g.perWeek.coerceIn(1, 7)
                target = if (g.targetKg > 0) weightToInput(g.targetKg) else ""
                deadlineEpoch = g.deadline?.toEpochDay()
            }
            loaded = true
        }
    }

    val today = LocalDate.now()
    val deadline = deadlineEpoch?.let { LocalDate.ofEpochDay(it) }

    Column(Modifier.fillMaxWidth()) {
        TopAppBar(
            title = { Text(if (goalId == null) tr("Nouvel objectif", "New goal") else tr("Modifier l'objectif", "Edit goal")) },
            navigationIcon = { IconButton(onClick = onDone) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Retour", "Back")) } },
            actions = {
                if (goalId != null) IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Outlined.Delete, tr("Supprimer", "Delete")) }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            windowInsets = WindowInsets(0, 0, 0, 0),
        )
        val data = dataState ?: return@Column
        val exercise = exerciseId?.let { data.exercisesById[it] }
        val current = exerciseId?.let { Goals.bestWeight(data, it) } ?: 0.0
        val targetKg = parseWeight(target)

        val exerciseError = if (type == GoalType.WEIGHT && exercise == null) tr("Choisissez un exercice", "Choose an exercise") else null
        val targetError = when {
            type != GoalType.WEIGHT -> null
            target.isBlank() -> tr("Indiquez la charge à atteindre", "Enter the weight to reach")
            targetKg == null || targetKg <= 0 -> tr("Charge invalide (ex : 80 ou 82,5)", "Invalid weight (e.g. 80 or 82.5)")
            else -> null
        }
        val deadlineError = if (deadline != null && !deadline.isAfter(today) && goalId == null) tr("Choisissez une date dans le futur", "Choose a future date") else null
        val valid = exerciseError == null && targetError == null && deadlineError == null

        Column(
            Modifier
                .align(Alignment.CenterHorizontally)
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                val options = listOf(GoalType.WEIGHT to tr("Charge à atteindre", "Weight to reach"), GoalType.FREQUENCY to tr("Séances / semaine", "Workouts / week"))
                options.forEachIndexed { i, (t, label) ->
                    SegmentedButton(
                        selected = type == t,
                        onClick = { type = t },
                        shape = SegmentedButtonDefaults.itemShape(i, options.size),
                    ) { Text(label, maxLines = 1) }
                }
            }

            if (type == GoalType.WEIGHT) {
                Text(tr("Exercice", "Exercise"), style = MaterialTheme.typography.titleMedium)
                PanelCard(onClick = { picking = true }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (exercise != null) {
                            MuscleBadge(exercise.muscle, 40)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(exercise.displayName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    if (current > 0) tr("Meilleure charge actuelle : ${formatWeight(current)}", "Current best: ${formatWeight(current)}")
                                    else tr("Jamais fait pour l'instant", "Not done yet"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            Text(
                                tr("Touchez pour choisir un exercice", "Tap to choose an exercise"),
                                color = if (submitted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = target,
                    onValueChange = { new -> if (new.length <= 6 && new.all { it.isDigit() || it == ',' || it == '.' }) target = new },
                    label = { Text(tr("Charge à atteindre", "Target weight")) },
                    suffix = { Text("kg") },
                    textStyle = MaterialTheme.typography.headlineMedium,
                    singleLine = true,
                    isError = submitted && targetError != null,
                    supportingText = { if (submitted && targetError != null) Text(targetError) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (current > 0) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(2.5, 5.0, 10.0, 20.0).forEach { add ->
                            FilterChip(
                                selected = targetKg == current + add,
                                onClick = { target = weightToInput(current + add) },
                                label = { Text("+${weightToInput(add)} kg") },
                            )
                        }
                    }
                }

                Text(tr("Échéance (facultatif)", "Deadline (optional)"), style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = deadline == null, onClick = { deadlineEpoch = null }, label = { Text(tr("Sans date", "No date")) })
                    listOf(1L to tr("1 mois", "1 month"), 3L to tr("3 mois", "3 months"), 6L to tr("6 mois", "6 months")).forEach { (m, label) ->
                        val d = today.plusMonths(m)
                        FilterChip(selected = deadline == d, onClick = { deadlineEpoch = d.toEpochDay() }, label = { Text(label) })
                    }
                    FilterChip(
                        selected = false,
                        onClick = { showDate = true },
                        label = { Text(tr("Autre date", "Other date")) },
                        leadingIcon = { Icon(Icons.Outlined.CalendarMonth, null) },
                    )
                }
                if (deadline != null) {
                    Text(
                        tr("Avant le ${deadline.formatLong()}", "By ${deadline.formatLong()}"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (deadlineError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Text(tr("Combien de séances par semaine ?", "How many workouts per week?"), style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..7).forEach { n ->
                        FilterChip(selected = perWeek == n, onClick = { perWeek = n }, label = { Text("$n") })
                    }
                }
            }

            // Aperçu en direct
            val preview = buildGoal(original, type, exerciseId, targetKg ?: 0.0, current, perWeek, deadline)
            if (valid) {
                val status = Goals.status(preview, data)
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(tr("Aperçu", "Preview"), style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(4.dp))
                        Text("${status.emoji} ${status.title}", style = MaterialTheme.typography.titleMedium)
                        Text(status.hint, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Button(
                onClick = {
                    submitted = true
                    if (valid) {
                        vm.saveGoal(preview)
                        onDone()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.medium,
            ) { Text(if (goalId == null) tr("Créer l'objectif", "Create goal") else tr("Enregistrer", "Save"), style = MaterialTheme.typography.titleMedium) }
            Spacer(Modifier.height(24.dp))
        }

        if (picking) {
            ExercisePickerDialog(
                exercises = data.exercises,
                recentIds = recentExercises(data),
                onPick = { picking = false; exerciseId = it.id },
                onCreate = { name, muscle -> picking = false; vm.createExercise(name, muscle) { id -> exerciseId = id } },
                onDismiss = { picking = false },
            )
        }
    }

    if (showDate) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = (deadline ?: today.plusMonths(2)).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { deadlineEpoch = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay() }
                    showDate = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text(tr("Annuler", "Cancel")) } },
        ) { DatePicker(state) }
    }

    if (confirmDelete && goalId != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(tr("Supprimer l'objectif ?", "Delete this goal?")) },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; vm.deleteGoal(goalId); onDone() }) {
                    Text(tr("Supprimer", "Delete"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(tr("Annuler", "Cancel")) } },
        )
    }
}

/** Objectif à enregistrer. Le point de départ (startKg) est fixé à la création ou au changement d'exercice. */
private fun buildGoal(
    original: Goal?,
    type: GoalType,
    exerciseId: Long?,
    targetKg: Double,
    currentKg: Double,
    perWeek: Int,
    deadline: LocalDate?,
): Goal {
    val keepStart = original != null && original.type == type && original.exerciseId == exerciseId
    return Goal(
        id = original?.id ?: 0,
        type = type,
        exerciseId = if (type == GoalType.WEIGHT) exerciseId else null,
        targetKg = if (type == GoalType.WEIGHT) targetKg else 0.0,
        startKg = if (keepStart) original!!.startKg else currentKg,
        perWeek = if (type == GoalType.FREQUENCY) perWeek else 0,
        deadline = if (type == GoalType.WEIGHT) deadline else null,
        createdAt = original?.createdAt ?: System.currentTimeMillis(),
    )
}

/** Exercices les plus récemment pratiqués. */
private fun recentExercises(data: com.moveup.app.domain.TrainingData): List<Long> =
    data.rows.sortedByDescending { it.date }.map { it.set.exerciseId }.distinct().take(6)
