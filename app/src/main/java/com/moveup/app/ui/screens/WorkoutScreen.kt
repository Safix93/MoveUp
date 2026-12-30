package com.moveup.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moveup.app.data.Exercise
import com.moveup.app.data.Workout
import com.moveup.app.data.WorkoutSet
import com.moveup.app.domain.ExerciseSession
import com.moveup.app.domain.Training
import com.moveup.app.i18n.tr
import com.moveup.app.ui.components.EmptyState
import com.moveup.app.ui.components.ExercisePickerDialog
import com.moveup.app.ui.components.MuscleBadge
import com.moveup.app.ui.components.PanelCard
import com.moveup.app.ui.components.SetsDialog
import com.moveup.app.ui.MainViewModel
import com.moveup.app.ui.theme.Gold
import com.moveup.app.util.formatShort
import com.moveup.app.util.formatVolume
import com.moveup.app.util.formatWeekday
import com.moveup.app.util.formatWeight
import com.moveup.app.util.plural
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Saisie d'une séance : exercices, séries (répétitions × charge), date et note. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(
    vm: MainViewModel,
    workoutId: Long,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onOpenExercise: (Long) -> Unit,
) {
    val dataState by vm.data.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var picking by remember { mutableStateOf(false) }
    var addFor by remember { mutableStateOf<Exercise?>(null) }
    var editing by remember { mutableStateOf<WorkoutSet?>(null) }
    var showDate by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var autoOpened by rememberSaveable { mutableStateOf(false) }
    var deleted by remember { mutableStateOf(false) }

    // Note : chargée une fois, enregistrée en quittant l'écran
    var note by rememberSaveable { mutableStateOf<String?>(null) }
    val workout = dataState?.workouts?.firstOrNull { it.id == workoutId }
    LaunchedEffect(workout?.id) { if (note == null && workout != null) note = workout.note }
    val latestNote by rememberUpdatedState(note)
    val latestDeleted by rememberUpdatedState(deleted)
    DisposableEffect(Unit) {
        onDispose {
            val n = latestNote
            if (!latestDeleted && n != null) vm.setWorkoutNote(workoutId, n.trim())
        }
    }

    fun leave() {
        vm.discardIfEmpty(workoutId)
        onBack()
    }
    BackHandler { leave() }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(workout?.date?.formatWeekday() ?: tr("Séance", "Workout"), maxLines = 1) },
            navigationIcon = { IconButton(onClick = { leave() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Retour", "Back")) } },
            actions = {
                IconButton(onClick = { showDate = true }) { Icon(Icons.Outlined.CalendarMonth, tr("Changer la date", "Change date")) }
                IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Outlined.Delete, tr("Supprimer la séance", "Delete workout")) }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            windowInsets = WindowInsets(0, 0, 0, 0),
        )

        val data = dataState ?: return@Column
        val w = workout ?: return@Column
        val sets = data.setsByWorkout[w.id].orEmpty()
        val blocks = remember(sets) {
            sets.groupBy { it.exerciseId }.entries.sortedBy { (_, v) -> v.minOf { it.position } }
                .mapNotNull { (id, v) -> data.exercisesById[id]?.let { it to v } }
        }
        val bestBefore = remember(data, w) { Training.bestBefore(data, w) }

        // Nouvelle séance : propose directement de choisir un exercice
        LaunchedEffect(Unit) {
            if (!autoOpened && sets.isEmpty()) picking = true
            autoOpened = true
        }

        LazyColumn(
            Modifier.align(Alignment.CenterHorizontally).widthIn(max = 720.dp).fillMaxWidth().imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (sets.isNotEmpty()) {
                item {
                    val n = blocks.size
                    Text(
                        tr(
                            "$n ${plural(n, "exercice", "exercices")} · ${sets.size} ${plural(sets.size, "série", "séries")} · ${formatVolume(Training.volume(sets))}",
                            "$n ${plural(n, "exercise", "exercises")} · ${sets.size} sets · ${formatVolume(Training.volume(sets))}",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                item {
                    EmptyState(
                        "🏋️", tr("Séance vide", "Empty workout"),
                        tr("Ajoutez un exercice, puis vos séries : par exemple 3 × 10 à 50 kg.", "Add an exercise, then your sets: for example 3 × 10 at 50 kg."),
                    )
                }
            }

            items(blocks, key = { it.first.id }) { (exercise, exSets) ->
                ExerciseBlock(
                    exercise = exercise,
                    sets = exSets,
                    lastTime = remember(data, w, exercise.id) { Training.lastTimeBefore(data, exercise.id, w) },
                    bestBefore = bestBefore[exercise.id],
                    onOpen = { onOpenExercise(exercise.id) },
                    onEditSet = { editing = it },
                    onRepeatLast = {
                        val l = exSets.last()
                        vm.addSets(w.id, exercise.id, 1, l.reps, l.weightKg)
                    },
                    onAddSets = { addFor = exercise },
                    onRemove = {
                        vm.removeExercise(w.id, exercise.id)
                        scope.launch { snackbar.showSnackbar(tr("${exercise.displayName} retiré de la séance", "${exercise.displayName} removed from the workout")) }
                    },
                )
            }

            item {
                Button(onClick = { picking = true }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = MaterialTheme.shapes.medium) {
                    Icon(Icons.Filled.Add, null)
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Ajouter un exercice", "Add an exercise"))
                }
            }

            item {
                OutlinedTextField(
                    value = note.orEmpty(),
                    onValueChange = { if (it.length <= 300) note = it },
                    label = { Text(tr("Note (facultatif)", "Note (optional)")) },
                    placeholder = { Text(tr("Ex : bonne forme, épaule un peu raide", "E.g. felt strong, shoulder a bit stiff")) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item { Spacer(Modifier.height(24.dp)) }
        }

        if (picking) {
            val recent = remember(data) {
                data.rows.sortedWith(compareByDescending<com.moveup.app.data.SetRow> { it.date }.thenByDescending { it.set.workoutId })
                    .map { it.set.exerciseId }.distinct().take(6)
            }
            ExercisePickerDialog(
                exercises = data.exercises,
                recentIds = recent,
                onPick = { picking = false; addFor = it },
                onCreate = { name, muscle ->
                    picking = false
                    vm.createExercise(name, muscle) { id -> addFor = Exercise(id = id, name = name, muscle = muscle) }
                },
                onDismiss = { picking = false },
            )
        }

        addFor?.let { exercise ->
            val last = Training.lastTimeBefore(data, exercise.id, w)
            val inWorkout = sets.filter { it.exerciseId == exercise.id }
            val ref = inWorkout.lastOrNull()
            SetsDialog(
                title = exercise.displayName,
                subtitle = lastTimeText(last),
                initialCount = if (ref != null) 1 else last?.sets?.size ?: 3,
                initialReps = ref?.reps ?: last?.sets?.first()?.reps ?: 10,
                initialWeight = ref?.weightKg ?: last?.bestWeight ?: 0.0,
                showCount = true,
                onDismiss = { addFor = null },
                onConfirm = { count, reps, kg ->
                    addFor = null
                    vm.addSets(w.id, exercise.id, count, reps, kg)
                    val prev = bestBefore[exercise.id]
                    if (prev != null && kg > prev) {
                        scope.launch { snackbar.showSnackbar(tr("🏆 Nouveau record : ${formatWeight(kg)} !", "🏆 New record: ${formatWeight(kg)}!")) }
                    }
                },
            )
        }

        editing?.let { s ->
            val exercise = data.exercisesById[s.exerciseId]
            SetsDialog(
                title = exercise?.displayName ?: tr("Série", "Set"),
                subtitle = tr("Modifier la série", "Edit set"),
                initialCount = 1,
                initialReps = s.reps,
                initialWeight = s.weightKg,
                showCount = false,
                onDismiss = { editing = null },
                onConfirm = { _, reps, kg -> editing = null; vm.updateSet(s.id, reps, kg) },
                onDelete = { editing = null; vm.deleteSet(s.id) },
            )
        }

        if (showDate) {
            DateDialog(w, onDismiss = { showDate = false }) { date ->
                showDate = false
                vm.setWorkoutDate(w.id, date)
            }
        }

        if (confirmDelete) {
            AlertDialog(
                onDismissRequest = { confirmDelete = false },
                title = { Text(tr("Supprimer la séance ?", "Delete this workout?")) },
                text = { Text(tr("La séance et toutes ses séries seront supprimées.", "The workout and all its sets will be deleted.")) },
                confirmButton = {
                    TextButton(onClick = {
                        confirmDelete = false
                        deleted = true
                        vm.deleteWorkout(w.id)
                        onBack()
                        scope.launch { snackbar.showSnackbar(tr("Séance supprimée", "Workout deleted")) }
                    }) { Text(tr("Supprimer", "Delete"), color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(tr("Annuler", "Cancel")) } },
            )
        }
    }
}

private fun lastTimeText(last: ExerciseSession?): String =
    if (last == null) tr("Première fois sur cet exercice", "First time on this exercise")
    else tr("Dernière fois (${last.date.formatShort()}) : ${last.summary}", "Last time (${last.date.formatShort()}): ${last.summary}")

@Composable
private fun ExerciseBlock(
    exercise: Exercise,
    sets: List<WorkoutSet>,
    lastTime: ExerciseSession?,
    bestBefore: Double?,
    onOpen: () -> Unit,
    onEditSet: (WorkoutSet) -> Unit,
    onRepeatLast: () -> Unit,
    onAddSets: () -> Unit,
    onRemove: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    PanelCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MuscleBadge(exercise.muscle, 40)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f).clickable(onClick = onOpen)) {
                Text(exercise.displayName, style = MaterialTheme.typography.titleMedium)
                Text(lastTimeText(lastTime), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            androidx.compose.foundation.layout.Box {
                IconButton(onClick = { menu = true }) { Icon(Icons.Outlined.MoreVert, tr("Options", "Options")) }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(
                        text = { Text(tr("Voir la progression", "See progress")) },
                        onClick = { menu = false; onOpen() },
                    )
                    DropdownMenuItem(
                        text = { Text(tr("Retirer de la séance", "Remove from workout"), color = MaterialTheme.colorScheme.error) },
                        onClick = { menu = false; onRemove() },
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        sets.forEachIndexed { i, s ->
            if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            val record = bestBefore != null && s.weightKg > bestBefore
            Row(
                Modifier.fillMaxWidth().clickable { onEditSet(s) }.padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(tr("Série ${i + 1}", "Set ${i + 1}"), Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(tr("${s.reps} reps", "${s.reps} reps"), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                Text(
                    if (s.weightKg > 0) formatWeight(s.weightKg) else tr("Poids du corps", "Bodyweight"),
                    Modifier.weight(1.2f),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (record) Gold else MaterialTheme.colorScheme.onSurface,
                )
                Text(if (record) "🏆" else "", Modifier.width(24.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onRepeatLast, modifier = Modifier.weight(1f)) {
                Icon(Icons.Outlined.ContentCopy, null)
                Spacer(Modifier.width(6.dp))
                Text(tr("Même série", "Same set"), maxLines = 1)
            }
            Button(onClick = onAddSets, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Add, null)
                Spacer(Modifier.width(6.dp))
                Text(tr("Séries", "Sets"), maxLines = 1)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateDialog(workout: Workout, onDismiss: () -> Unit, onPick: (LocalDate) -> Unit) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = workout.date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val picked = state.selectedDateMillis?.let { Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() }
                if (picked != null && !picked.isAfter(LocalDate.now())) onPick(picked) else onDismiss()
            }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Annuler", "Cancel")) } },
    ) { DatePicker(state) }
}
