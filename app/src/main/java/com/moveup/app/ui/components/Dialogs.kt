package com.moveup.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.moveup.app.data.Exercise
import com.moveup.app.data.MuscleGroup
import com.moveup.app.i18n.tr
import com.moveup.app.util.formatNumber
import com.moveup.app.util.parseWeight
import com.moveup.app.util.weightToInput
import java.text.Normalizer

private fun String.normalized(): String =
    Normalizer.normalize(lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")

/**
 * Choix d'un exercice (plein écran) : recherche, filtre par muscle, exercices récents
 * et création d'un exercice personnalisé.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExercisePickerDialog(
    exercises: List<Exercise>,
    recentIds: List<Long>,
    onPick: (Exercise) -> Unit,
    onCreate: (String, MuscleGroup) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var muscle by remember { mutableStateOf<MuscleGroup?>(null) }
    var machinesOnly by remember { mutableStateOf(false) }
    var creating by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().imePadding()) {
                Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) { Icon(Icons.Outlined.Close, tr("Fermer", "Close")) }
                    Text(tr("Choisir un exercice", "Choose an exercise"), style = MaterialTheme.typography.titleLarge)
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(tr("Rechercher (ex : développé, squat…)", "Search (e.g. bench, squat…)")) },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.extraLarge,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                )
                FlowRow(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = machinesOnly,
                        onClick = { machinesOnly = !machinesOnly },
                        label = { Text(tr("🏋️ Machines de la salle", "🏋️ Gym machines")) },
                    )
                    FilterChip(selected = muscle == null, onClick = { muscle = null }, label = { Text(tr("Tous", "All")) })
                    MuscleGroup.entries.forEach { m ->
                        FilterChip(selected = muscle == m, onClick = { muscle = if (muscle == m) null else m }, label = { Text("${m.emoji} ${m.label}") })
                    }
                }

                val needle = query.trim().normalized()
                val filtered = exercises.filter {
                    (muscle == null || it.muscle == muscle) &&
                        (!machinesOnly || it.equipment?.isMachine == true) &&
                        (needle.isEmpty() || it.displayName.normalized().contains(needle))
                }
                val recent = if (needle.isEmpty() && muscle == null) recentIds.mapNotNull { id -> exercises.firstOrNull { it.id == id } } else emptyList()

                LazyColumn(Modifier.fillMaxWidth().weight(1f), contentPadding = PaddingValues(bottom = 24.dp)) {
                    if (query.isNotBlank() && filtered.none { it.displayName.normalized() == needle }) {
                        item {
                            PickerRow("➕", tr("Créer « ${query.trim()} »", "Create “${query.trim()}”"), tr("Nouvel exercice personnalisé", "New custom exercise")) {
                                creating = query.trim()
                            }
                        }
                    }
                    if (recent.isNotEmpty()) {
                        item { GroupHeader(tr("Récents", "Recent")) }
                        items(recent, key = { "r${it.id}" }) { e ->
                            PickerRow(e.muscle.emoji, e.displayName, e.equipment?.label ?: e.muscle.label) { onPick(e) }
                        }
                    }
                    MuscleGroup.entries.forEach { m ->
                        val list = filtered.filter { it.muscle == m }.sortedBy { it.displayName.normalized() }
                        if (list.isNotEmpty()) {
                            item(key = "h${m.key}") { GroupHeader("${m.emoji} ${m.label}") }
                            items(list, key = { it.id }) { e ->
                                PickerRow(null, e.displayName, e.equipment?.label ?: tr("Personnalisé", "Custom")) { onPick(e) }
                            }
                        }
                    }
                    if (query.isBlank()) {
                        item {
                            TextButton(onClick = { creating = "" }, modifier = Modifier.padding(16.dp)) {
                                Icon(Icons.Filled.Add, null)
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Créer un exercice", "Create an exercise"))
                            }
                        }
                    }
                }
            }
        }
    }

    creating?.let { initial ->
        ExerciseNameDialog(
            title = tr("Nouvel exercice", "New exercise"),
            initialName = initial,
            initialMuscle = muscle ?: MuscleGroup.CHEST,
            onDismiss = { creating = null },
            onConfirm = { name, m -> creating = null; onCreate(name, m) },
        )
    }
}

@Composable
private fun GroupHeader(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
    )
}

@Composable
private fun PickerRow(emoji: String?, title: String, subtitle: String?, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (emoji != null) {
            Text(emoji, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

/** Création ou renommage d'un exercice personnalisé. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseNameDialog(
    title: String,
    initialName: String,
    initialMuscle: MuscleGroup,
    onDismiss: () -> Unit,
    onConfirm: (String, MuscleGroup) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var muscle by remember { mutableStateOf(initialMuscle) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 40) name = it },
                    label = { Text(tr("Nom de l'exercice", "Exercise name")) },
                    placeholder = { Text(tr("Ex : Presse à mollets", "E.g. Seated calf raise")) },
                    singleLine = true,
                )
                Text(tr("Muscle travaillé", "Muscle group"), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MuscleGroup.entries.forEach { m ->
                        FilterChip(selected = muscle == m, onClick = { muscle = m }, label = { Text("${m.emoji} ${m.label}") })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = { onConfirm(name.trim(), muscle) }) { Text(tr("Enregistrer", "Save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Annuler", "Cancel")) } },
    )
}

/**
 * Saisie de séries : « 3 séries × 10 répétitions à 50 kg ».
 * Avec [showCount] = false, sert à modifier une seule série ([onDelete] permet de la supprimer).
 */
@Composable
fun SetsDialog(
    title: String,
    subtitle: String?,
    initialCount: Int,
    initialReps: Int,
    initialWeight: Double,
    showCount: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (count: Int, reps: Int, weightKg: Double) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    var count by remember { mutableStateOf(initialCount.coerceIn(1, 20)) }
    var reps by remember { mutableStateOf(if (initialReps > 0) initialReps.toString() else "") }
    var weight by remember { mutableStateOf(weightToInput(initialWeight)) }
    val repsValue = reps.toIntOrNull()
    val weightValue = if (weight.isBlank()) 0.0 else parseWeight(weight)
    val repsError = repsValue == null || repsValue !in 1..200
    val weightError = weightValue == null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                subtitle?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                if (showCount) {
                    Stepper(
                        label = tr("Séries", "Sets"),
                        value = count.toString(),
                        onMinus = { count = (count - 1).coerceAtLeast(1) },
                        onPlus = { count = (count + 1).coerceAtMost(20) },
                    )
                }
                Stepper(
                    label = tr("Répétitions", "Reps"),
                    value = reps,
                    onValueChange = { new -> if (new.length <= 3 && new.all { it.isDigit() }) reps = new },
                    keyboard = KeyboardType.Number,
                    isError = reps.isNotEmpty() && repsError,
                    onMinus = { reps = ((repsValue ?: 1) - 1).coerceAtLeast(1).toString() },
                    onPlus = { reps = ((repsValue ?: 0) + 1).coerceAtMost(200).toString() },
                )
                Stepper(
                    label = tr("Charge (kg)", "Weight (kg)"),
                    value = weight,
                    onValueChange = { new -> if (new.length <= 6 && new.all { it.isDigit() || it == ',' || it == '.' }) weight = new },
                    keyboard = KeyboardType.Decimal,
                    isError = weightError,
                    onMinus = { weight = weightToInput(((weightValue ?: 0.0) - 2.5).coerceAtLeast(0.0)) },
                    onPlus = { weight = weightToInput(((weightValue ?: 0.0) + 2.5).coerceAtMost(1000.0)) },
                )
                Text(
                    tr("Charge à 0 = poids du corps. Les boutons − / + changent la charge de 2,5 kg.", "Weight 0 = bodyweight. The − / + buttons change the weight by 2.5 kg."),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(enabled = !repsError && !weightError, onClick = { onConfirm(count, repsValue!!, weightValue!!) }) {
                Text(if (showCount) tr("Ajouter", "Add") else tr("Enregistrer", "Save"))
            }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text(tr("Supprimer", "Delete"), color = MaterialTheme.colorScheme.error) }
                }
                TextButton(onClick = onDismiss) { Text(tr("Annuler", "Cancel")) }
            }
        },
    )
}

@Composable
private fun Stepper(
    label: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    onValueChange: ((String) -> Unit)? = null,
    keyboard: KeyboardType = KeyboardType.Number,
    isError: Boolean = false,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        FilledTonalIconButton(onClick = onMinus) { Icon(Icons.Filled.Remove, null) }
        Spacer(Modifier.width(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = { onValueChange?.invoke(it) },
            readOnly = onValueChange == null,
            label = { Text(label) },
            singleLine = true,
            isError = isError,
            keyboardOptions = KeyboardOptions(keyboardType = keyboard),
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        FilledTonalIconButton(onClick = onPlus) { Icon(Icons.Filled.Add, null) }
    }
}

/** Texte « 3 × 10 à 50 kg » pour un aperçu rapide. */
fun setsPreview(count: Int, reps: Int, weightKg: Double): String =
    "$count×$reps" + if (weightKg > 0) " · ${formatNumber(weightKg)} kg" else ""
