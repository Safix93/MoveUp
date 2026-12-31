package com.moveup.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import com.moveup.app.domain.Training
import com.moveup.app.ui.components.ExercisePickerDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moveup.app.data.WorkoutSet
import com.moveup.app.domain.Coach
import com.moveup.app.domain.PlannedExercise
import com.moveup.app.domain.Routines
import com.moveup.app.domain.TargetMuscle
import com.moveup.app.i18n.tr
import com.moveup.app.ui.MainViewModel
import com.moveup.app.ui.components.BodyFigure
import com.moveup.app.ui.components.MuscleRed
import com.moveup.app.ui.components.PanelCard
import com.moveup.app.ui.components.ProgressBar
import com.moveup.app.ui.components.SetsDialog
import com.moveup.app.ui.theme.Success
import com.moveup.app.util.formatWeight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Séance guidée par le coach : un exercice à la fois, séries à valider et minuteur de repos. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoachSessionScreen(
    vm: MainViewModel,
    workoutId: Long,
    dayIndex: Int,
    snackbar: SnackbarHostState,
    /** Séance perso à suivre (0 = séance du coach). */
    routineId: Long = 0L,
    onBack: () -> Unit,
    onFinish: (Long) -> Unit,
) {
    val settingsState by vm.settings.collectAsStateWithLifecycle()
    val dataState by vm.data.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var index by rememberSaveable { mutableIntStateOf(0) }
    var restEnd by rememberSaveable { mutableLongStateOf(0L) }
    var dialog by remember { mutableStateOf<SetDialogRequest?>(null) }
    // Exercices remplacés pendant la séance : "index:idExercice;index:idExercice"
    var swaps by rememberSaveable { mutableStateOf("") }
    var choosingSwap by remember { mutableStateOf(false) }
    var fullPicker by remember { mutableStateOf(false) }

    fun leave() {
        vm.discardIfEmpty(workoutId)
        onBack()
    }
    BackHandler { leave() }

    val settings = settingsState
    val data = dataState
    val workout = data?.workouts?.firstOrNull { it.id == workoutId }
    val routine = if (routineId > 0) settings?.let { Routines.parse(it.routines) }?.firstOrNull { it.id == routineId } else null
    val plan = if (routineId > 0) emptyList() else settings?.let { Coach.plan(TargetMuscle.parse(it.coachMuscles), it.coachDays) }.orEmpty()
    val day = plan.getOrNull(dayIndex) ?: plan.firstOrNull()

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(routine?.name ?: day?.let { "${it.title} · ${it.musclesText}" } ?: tr("Coach", "Coach"), maxLines = 1) },
            navigationIcon = { IconButton(onClick = { leave() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Retour", "Back")) } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            windowInsets = WindowInsets(0, 0, 0, 0),
        )
        if (data == null || workout == null || (day == null && routine == null)) return@Column

        // Programme figé au début de la séance (les séries du jour ne changent pas les conseils)
        val proposed: List<PlannedExercise> = remember(day, routine, workout.id) {
            if (routine != null) Routines.session(routine, data, workout)
            else Coach.session(day!!, plan, data, workout, settings?.coachMinutes ?: 90)
        }
        if (proposed.isEmpty()) return@Column
        // Remplace les exercices changés par l'utilisateur (le conseil de charge suit le nouvel exercice)
        val swapMap = parseSwaps(swaps)
        val exercises = proposed.mapIndexed { n, planned ->
            swapMap[n]?.let { id -> data.exercisesById[id] }?.let { e ->
                val history = Training.history(e.id, data.rows.filter { it.set.workoutId != workout.id })
                if (routine != null) Coach.suggest(planned.muscle, e, history.lastOrNull(), planned.sets, planned.repMin..planned.repMax, planned.restSec)
                else Coach.suggest(planned.muscle, e, history.lastOrNull(), planned.sets)
            } ?: planned
        }
        fun swapTo(exerciseId: Long) {
            swaps = serializeSwaps(swapMap + (index.coerceIn(0, exercises.lastIndex) to exerciseId))
            restEnd = 0L
        }
        val i = index.coerceIn(0, exercises.lastIndex)
        val p = exercises[i]
        val allSets = data.setsByWorkout[workout.id].orEmpty()
        val logged = allSets.filter { it.exerciseId == p.exercise.id }
        val doneExercises = exercises.count { e -> allSets.count { it.exerciseId == e.exercise.id } >= e.sets }

        // Pré-remplissage de la saisie : ce que TU as fait (série précédente ou dernière séance), pas le conseil du coach
        fun myWeight(): Double = logged.lastOrNull()?.weightKg ?: p.last?.bestWeight ?: 0.0
        fun myReps(): Int = logged.lastOrNull()?.reps ?: p.reps
        fun log(reps: Int, kg: Double) {
            vm.addSets(workout.id, p.exercise.id, 1, reps, kg)
            if (logged.size + 1 < p.sets) restEnd = System.currentTimeMillis() + p.restSec * 1000L
            else restEnd = 0L
        }

        Column(
            Modifier.align(Alignment.CenterHorizontally).widthIn(max = 640.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Progression dans la séance
            Text(
                tr("Exercice ${i + 1} / ${exercises.size}", "Exercise ${i + 1} / ${exercises.size}"),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ProgressBar((doneExercises.toFloat() / exercises.size), height = 8)

            // Message du coach
            Row(verticalAlignment = Alignment.Top) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                    Text("🧑‍🏫")
                }
                Spacer(Modifier.width(10.dp))
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), shape = MaterialTheme.shapes.medium) {
                    Text(
                        Coach.intro(i, exercises.size, p),
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }

            // Exercice et objectif
            PanelCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BodyFigure(
                        p.muscle.front, setOf(p.muscle.region),
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                        Modifier.size(width = 48.dp, height = 96.dp),
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(Coach.stepLabel(i, exercises.size) + " · " + p.muscle.label, style = MaterialTheme.typography.labelLarge, color = MuscleRed)
                        Text(p.exercise.displayName, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(4.dp))
                        Text(p.targetText, style = MaterialTheme.typography.headlineMedium)
                    }
                }
                TextButton(onClick = { choosingSwap = true }) {
                    Text(tr("🔄 Changer d'exercice", "🔄 Change exercise"))
                }
                Spacer(Modifier.height(10.dp))
                // Conseil du coach : c'est toi qui choisis la charge que tu notes
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), shape = MaterialTheme.shapes.medium) {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Text("💡 " + p.tipText, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        p.reasonText?.let {
                            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "🎯 " + Coach.effortTip + " · " + tr("repos ${restLabel(p.restSec)}", "rest ${restLabel(p.restSec)}"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        )
                    }
                }
            }

            // Minuteur de repos
            RestTimer(restEnd) { restEnd = 0L }

            // Séries
            PanelCard {
                val rows = maxOf(p.sets, logged.size)
                for (n in 0 until rows) {
                    if (n > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    val done = logged.getOrNull(n)
                    when {
                        done != null -> DoneSetRow(n, done) { dialog = SetDialogRequest(done) }
                        n == logged.size -> ActiveSetRow(
                            n, p,
                            previous = logged.lastOrNull(),
                            onRepeat = { logged.lastOrNull()?.let { log(it.reps, it.weightKg) } },
                            onEnter = { dialog = SetDialogRequest(null) },
                        )
                        else -> PendingSetRow(n, p)
                    }
                }
                if (logged.size >= p.sets) {
                    TextButton(onClick = { dialog = SetDialogRequest(null) }) {
                        Icon(Icons.Filled.Add, null)
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Série en plus", "Extra set"))
                    }
                }
            }

            // Navigation entre exercices
            val last = i == exercises.lastIndex
            exercises.getOrNull(i + 1)?.let {
                Text(
                    tr("Ensuite : ${it.exercise.displayName} (${it.muscle.label})", "Next up: ${it.exercise.displayName} (${it.muscle.label})"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (i > 0) {
                    OutlinedButton(onClick = { index = i - 1; restEnd = 0L }, modifier = Modifier.weight(1f).height(52.dp)) {
                        Text(tr("Précédent", "Previous"))
                    }
                }
                Button(
                    onClick = {
                        restEnd = 0L
                        if (!last) index = i + 1
                        else if (allSets.isEmpty()) leave()
                        else {
                            onFinish(workout.id)
                            scope.launch { snackbar.showSnackbar(tr("Séance terminée, bravo ! 💪", "Workout done, well done! 💪")) }
                        }
                    },
                    modifier = Modifier.weight(1f).height(52.dp),
                ) {
                    Text(
                        when {
                            last -> tr("Terminer la séance", "Finish workout")
                            logged.size < p.sets -> tr("Passer", "Skip")
                            else -> tr("Exercice suivant", "Next exercise")
                        },
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        if (choosingSwap) {
            val alternatives = data.exercises
                .filter { it.id != p.exercise.id && p.muscle in Coach.musclesOf(it) }
                .sortedBy { e -> p.muscle.presets.indexOf(e.presetKey).let { if (it < 0) 99 else it } }
            AlertDialog(
                onDismissRequest = { choosingSwap = false },
                title = { Text(tr("Remplacer ${p.exercise.displayName}", "Replace ${p.exercise.displayName}")) },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        Text(
                            tr("Autres exercices pour ${p.muscle.labelThe} :", "Other exercises for ${p.muscle.labelThe}:"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        alternatives.forEach { e ->
                            Text(
                                e.displayName,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.fillMaxWidth().clickable { choosingSwap = false; swapTo(e.id) }.padding(vertical = 12.dp),
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                        TextButton(onClick = { choosingSwap = false; fullPicker = true }) {
                            Text(tr("Autre exercice…", "Another exercise…"))
                        }
                    }
                },
                confirmButton = {},
                dismissButton = { TextButton(onClick = { choosingSwap = false }) { Text(tr("Annuler", "Cancel")) } },
            )
        }

        if (fullPicker) {
            ExercisePickerDialog(
                exercises = data.exercises,
                recentIds = emptyList(),
                onPick = { fullPicker = false; swapTo(it.id) },
                onCreate = { name, muscle -> fullPicker = false; vm.createExercise(name, muscle) { id -> swapTo(id) } },
                onDismiss = { fullPicker = false },
            )
        }

        dialog?.let { req ->
            val editing = req.set
            SetsDialog(
                title = p.exercise.displayName,
                subtitle = if (editing != null) tr("Modifier la série", "Edit set")
                else tr("Note ce que tu as fait. ", "Enter what you did. ") + (p.tipShort?.let { tr("Conseil : $it", "Tip: $it") } ?: ""),
                initialCount = 1,
                initialReps = editing?.reps ?: myReps(),
                initialWeight = editing?.weightKg ?: myWeight(),
                showCount = false,
                onDismiss = { dialog = null },
                onConfirm = { _, reps, kg ->
                    dialog = null
                    if (editing != null) vm.updateSet(editing.id, reps, kg) else log(reps, kg)
                },
                onDelete = if (editing != null) {
                    { dialog = null; vm.deleteSet(editing.id); Unit }
                } else null,
            )
        }
    }
}

/** "0:12;3:40" → {0 → 12, 3 → 40} */
private fun parseSwaps(text: String): Map<Int, Long> =
    text.split(';').mapNotNull { part ->
        val (i, id) = part.split(':').takeIf { it.size == 2 } ?: return@mapNotNull null
        val n = i.toIntOrNull() ?: return@mapNotNull null
        val e = id.toLongOrNull() ?: return@mapNotNull null
        n to e
    }.toMap()

private fun serializeSwaps(map: Map<Int, Long>): String = map.entries.joinToString(";") { "${it.key}:${it.value}" }

/** Demande d'ouverture du dialogue : [set] = série à modifier, null = nouvelle série. */
private data class SetDialogRequest(val set: WorkoutSet?)

@Composable
private fun DoneSetRow(n: Int, set: WorkoutSet, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Check, null, tint = Success)
        Spacer(Modifier.width(10.dp))
        Text(tr("Série ${n + 1}", "Set ${n + 1}"), Modifier.weight(1f))
        Text(
            "${set.reps} × " + if (set.weightKg > 0) formatWeight(set.weightKg) else tr("poids du corps", "bodyweight"),
            style = MaterialTheme.typography.titleMedium,
            color = Success,
        )
    }
}

@Composable
private fun ActiveSetRow(n: Int, p: PlannedExercise, previous: WorkoutSet?, onRepeat: () -> Unit, onEnter: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Série ${n + 1}", "Set ${n + 1}"), Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            Text(tr("${p.reps} répétitions visées", "${p.reps} reps target"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (previous != null) {
                OutlinedButton(onClick = onRepeat, modifier = Modifier.weight(1f)) {
                    Text(
                        tr("Pareil : ", "Same: ") + "${previous.reps} × " + if (previous.weightKg > 0) formatWeight(previous.weightKg) else tr("PDC", "BW"),
                        maxLines = 1,
                    )
                }
            }
            Button(onClick = onEnter, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Check, null)
                Spacer(Modifier.width(6.dp))
                Text(tr("Noter ma série", "Log my set"), maxLines = 1)
            }
        }
    }
}

@Composable
private fun PendingSetRow(n: Int, p: PlannedExercise) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(tr("Série ${n + 1}", "Set ${n + 1}"), Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(tr("${p.reps} répétitions", "${p.reps} reps"), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Compte à rebours du repos entre deux séries. */
@Composable
private fun RestTimer(endMillis: Long, onSkip: () -> Unit) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(endMillis) {
        while (endMillis > 0 && System.currentTimeMillis() < endMillis) {
            now = System.currentTimeMillis()
            delay(250)
        }
        now = System.currentTimeMillis()
    }
    val left = ((endMillis - now) / 1000).coerceAtLeast(0)
    AnimatedVisibility(endMillis > 0) {
        Card(colors = CardDefaults.cardColors(containerColor = if (left > 0) MaterialTheme.colorScheme.surfaceVariant else Success.copy(alpha = 0.15f))) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Timer, null)
                Spacer(Modifier.width(10.dp))
                Text(
                    if (left > 0) tr("Repos : %d:%02d".format(left / 60, left % 60), "Rest: %d:%02d".format(left / 60, left % 60))
                    else tr("C'est reparti ! 💪", "Back to it! 💪"),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onSkip) { Text(if (left > 0) tr("Passer", "Skip") else "OK") }
            }
        }
    }
}

/** « 1 min 30 », « 3 min ». */
internal fun restLabel(sec: Int): String =
    if (sec % 60 == 0) "${sec / 60} min" else "${sec / 60} min ${(sec % 60).toString().padStart(2, '0')}"
