package com.moveup.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moveup.app.data.Exercise
import com.moveup.app.domain.Coach
import com.moveup.app.domain.Routine
import com.moveup.app.domain.RoutineItem
import com.moveup.app.domain.Routines
import com.moveup.app.domain.TrainingData
import com.moveup.app.i18n.tr
import com.moveup.app.ui.MainViewModel
import com.moveup.app.ui.components.EmptyState
import com.moveup.app.ui.components.ExercisePickerDialog
import com.moveup.app.ui.components.MuscleRed
import com.moveup.app.ui.components.PanelCard
import com.moveup.app.util.formatShort

/** Onglet « Mes séances » du coach : les séances programmées par l'utilisateur. */
@Composable
fun MyRoutinesContent(vm: MainViewModel, onEdit: (Long) -> Unit, onStart: (Long) -> Unit) {
    val settingsState by vm.settings.collectAsStateWithLifecycle()
    val dataState by vm.data.collectAsStateWithLifecycle()
    val settings = settingsState ?: return
    val data = dataState ?: return
    val routines = remember(settings.routines) { Routines.parse(settings.routines) }
    val next = remember(routines, data) { Routines.next(routines, data) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Text(
                tr(
                    "Programme tes propres séances : tes exercices, dans ton ordre, avec tes séries, tes répétitions et ton repos. Le coach te guide pendant la séance et te conseille la charge.",
                    "Program your own workouts: your exercises, in your order, with your sets, reps and rest. The coach guides you during the workout and suggests a weight.",
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (routines.isEmpty()) {
            item {
                EmptyState(
                    "📝",
                    tr("Aucune séance perso", "No custom workout yet"),
                    tr("Crée ta première séance, par exemple « Pecs / Triceps » ou « Jambes ».", "Create your first one, e.g. \"Chest / Triceps\" or \"Legs\"."),
                )
            }
        }
        items(routines, key = { it.id }) { r ->
            RoutineCard(r, data, isNext = r.id == next?.id, onEdit = { onEdit(r.id) }, onStart = { onStart(r.id) })
        }
        item {
            Button(onClick = { onEdit(0L) }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Icon(Icons.Filled.Add, null)
                Spacer(Modifier.width(8.dp))
                Text(tr("Créer une séance", "Create a workout"))
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun RoutineCard(r: Routine, data: TrainingData, isNext: Boolean, onEdit: () -> Unit, onStart: () -> Unit) {
    val planned = remember(r, data) { Routines.session(r, data) }
    val last = remember(r, data) { Routines.lastDone(r, data) }
    PanelCard(onClick = onEdit) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(r.name, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f, fill = false))
            if (isNext) {
                Spacer(Modifier.width(8.dp))
                Box(Modifier.clip(RoundedCornerShape(50)).background(MuscleRed.copy(alpha = 0.12f)).padding(horizontal = 8.dp, vertical = 2.dp)) {
                    Text(tr("Prochaine", "Next"), color = MuscleRed, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        Text(
            if (planned.isEmpty()) tr("Aucun exercice", "No exercise")
            else tr(
                "${planned.size} exercices · ${planned.sumOf { it.sets }} séries · ≈ ${durationLabel(Coach.estimateMinutes(planned))}",
                "${planned.size} exercises · ${planned.sumOf { it.sets }} sets · ≈ ${durationLabel(Coach.estimateMinutes(planned))}",
            ),
            style = MaterialTheme.typography.labelLarge,
            color = MuscleRed,
        )
        Text(
            last?.let { tr("Dernière fois : ${it.formatShort()}", "Last time: ${it.formatShort()}") } ?: tr("Jamais faite", "Never done"),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (planned.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text(
                planned.joinToString(" → ") { it.exercise.displayName },
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) { Text(tr("Modifier", "Edit")) }
            Button(onClick = onStart, enabled = planned.isNotEmpty(), modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.PlayArrow, null)
                Spacer(Modifier.width(6.dp))
                Text(tr("Lancer", "Start"))
            }
        }
    }
}

/** Création / modification d'une séance perso. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RoutineEditorScreen(vm: MainViewModel, routineId: Long, onBack: () -> Unit) {
    val settingsState by vm.settings.collectAsStateWithLifecycle()
    val dataState by vm.data.collectAsStateWithLifecycle()
    // Brouillon sauvegardé (survit à la rotation de l'écran)
    var draftText by rememberSaveable { mutableStateOf<String?>(null) }
    var picking by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    LaunchedEffect(settingsState) {
        val s = settingsState ?: return@LaunchedEffect
        if (draftText == null) {
            val existing = Routines.parse(s.routines).firstOrNull { it.id == routineId }
            draftText = Routines.serialize(listOf(existing ?: Routine(0, "", emptyList())))
        }
    }
    val draft = draftText?.let { Routines.parse(it).firstOrNull() }
    fun update(r: Routine) { draftText = Routines.serialize(listOf(r)) }
    val isNew = routineId == 0L

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(if (isNew) tr("Nouvelle séance", "New workout") else tr("Modifier la séance", "Edit workout")) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Retour", "Back")) } },
            actions = {
                if (!isNew) IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Outlined.Delete, tr("Supprimer", "Delete")) }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            windowInsets = WindowInsets(0, 0, 0, 0),
        )
        val data = dataState
        if (draft == null || data == null) return@Column
        val items = draft.items.filter { data.exercisesById[it.exerciseId] != null }
        val planned = Routines.session(draft, data)

        fun setItem(i: Int, item: RoutineItem) = update(draft.copy(items = items.toMutableList().also { it[i] = item }))
        fun move(i: Int, to: Int) = update(draft.copy(items = items.toMutableList().also { it.add(to, it.removeAt(i)) }))
        fun add(e: Exercise) = update(draft.copy(items = items + Routines.defaultItem(e)))

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f).widthIn(max = 720.dp).align(Alignment.CenterHorizontally),
        ) {
            item {
                OutlinedTextField(
                    value = draft.name,
                    onValueChange = { update(draft.copy(name = it.take(40))) },
                    label = { Text(tr("Nom de la séance", "Workout name")) },
                    placeholder = { Text(tr("Ex. : Pecs / Triceps", "E.g. Chest / Triceps")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (items.isNotEmpty()) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            tr(
                                "${items.size} exercices · ${planned.sumOf { it.sets }} séries · ≈ ${durationLabel(Coach.estimateMinutes(planned))}",
                                "${items.size} exercises · ${planned.sumOf { it.sets }} sets · ≈ ${durationLabel(Coach.estimateMinutes(planned))}",
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = MuscleRed,
                            modifier = Modifier.weight(1f),
                        )
                        if (items.size > 1) {
                            TextButton(onClick = { update(draft.copy(items = Routines.sortLikeCoach(items, data))) }) {
                                Text(tr("Ordre du coach", "Coach's order"))
                            }
                        }
                    }
                }
            }
            itemsIndexed(items, key = { i, it -> "${it.exerciseId}-$i" }) { i, item ->
                val e = data.exercisesById.getValue(item.exerciseId)
                PanelCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${i + 1}. ${e.displayName}", style = MaterialTheme.typography.titleMedium)
                            Text(Routines.muscleOf(e).label, style = MaterialTheme.typography.labelMedium, color = MuscleRed)
                        }
                        IconButton(onClick = { move(i, i - 1) }, enabled = i > 0) { Icon(Icons.Filled.KeyboardArrowUp, tr("Monter", "Move up")) }
                        IconButton(onClick = { move(i, i + 1) }, enabled = i < items.lastIndex) { Icon(Icons.Filled.KeyboardArrowDown, tr("Descendre", "Move down")) }
                        IconButton(onClick = { update(draft.copy(items = items.filterIndexed { n, _ -> n != i })) }) {
                            Icon(Icons.Outlined.Delete, tr("Retirer", "Remove"))
                        }
                    }
                    StepRow(tr("Séries", "Sets"), "${item.sets}",
                        onMinus = { setItem(i, item.copy(sets = (item.sets - 1).coerceAtLeast(1))) },
                        onPlus = { setItem(i, item.copy(sets = (item.sets + 1).coerceAtMost(10))) })
                    StepRow(tr("Répétitions (min)", "Reps (min)"), "${item.repMin}",
                        onMinus = { setItem(i, item.copy(repMin = (item.repMin - 1).coerceAtLeast(1))) },
                        onPlus = { val v = (item.repMin + 1).coerceAtMost(50); setItem(i, item.copy(repMin = v, repMax = maxOf(item.repMax, v))) })
                    StepRow(tr("Répétitions (max)", "Reps (max)"), "${item.repMax}",
                        onMinus = { val v = (item.repMax - 1).coerceAtLeast(1); setItem(i, item.copy(repMax = v, repMin = minOf(item.repMin, v))) },
                        onPlus = { setItem(i, item.copy(repMax = (item.repMax + 1).coerceAtMost(50))) })
                    Text(tr("Repos entre les séries", "Rest between sets"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Routines.RESTS.forEach { sec ->
                            FilterChip(selected = item.restSec == sec, onClick = { setItem(i, item.copy(restSec = sec)) }, label = { Text(restLabel(sec)) })
                        }
                    }
                }
            }
            item {
                OutlinedButton(onClick = { picking = true }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Icon(Icons.Filled.Add, null)
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Ajouter un exercice", "Add an exercise"))
                }
            }
            if (items.isEmpty()) {
                item {
                    Text(
                        tr(
                            "Ajoute tes exercices dans l'ordre où tu veux les faire. Les séries, répétitions et repos sont préremplis comme le coach (prise de masse) : change-les comme tu veux.",
                            "Add your exercises in the order you want to do them. Sets, reps and rest are prefilled like the coach (muscle gain): change them as you like.",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        val canSave = draft.name.isNotBlank() && items.isNotEmpty()
        Column(Modifier.fillMaxWidth().padding(16.dp).widthIn(max = 720.dp).align(Alignment.CenterHorizontally)) {
            if (!canSave) {
                Text(
                    if (draft.name.isBlank()) tr("Donne un nom à ta séance", "Give your workout a name")
                    else tr("Ajoute au moins un exercice", "Add at least one exercise"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
            }
            Button(
                enabled = canSave,
                onClick = { vm.saveRoutine(draft.copy(name = draft.name.trim(), items = items)); onBack() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) { Text(tr("Enregistrer", "Save"), fontWeight = FontWeight.SemiBold) }
        }

        if (picking) {
            ExercisePickerDialog(
                exercises = data.exercises,
                recentIds = emptyList(),
                onPick = { picking = false; add(it) },
                onCreate = { name, muscle ->
                    picking = false
                    vm.createExercise(name, muscle) { id -> add(Exercise(id = id, name = name.trim(), presetKey = null, muscle = muscle)) }
                },
                onDismiss = { picking = false },
            )
        }
        if (confirmDelete) {
            AlertDialog(
                onDismissRequest = { confirmDelete = false },
                title = { Text(tr("Supprimer « ${draft.name} » ?", "Delete \"${draft.name}\"?")) },
                text = { Text(tr("Tes séries déjà faites restent dans ton historique.", "Sets you already did stay in your history.")) },
                confirmButton = {
                    TextButton(onClick = { confirmDelete = false; vm.deleteRoutine(routineId); onBack() }) {
                        Text(tr("Supprimer", "Delete"), color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(tr("Annuler", "Cancel")) } },
            )
        }
    }
}

@Composable
private fun StepRow(label: String, value: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        IconButton(onClick = onMinus) { Icon(Icons.Filled.Remove, "−") }
        Text(value, style = MaterialTheme.typography.titleMedium, modifier = Modifier.widthIn(min = 32.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        IconButton(onClick = onPlus) { Icon(Icons.Filled.Add, "+") }
    }
}
