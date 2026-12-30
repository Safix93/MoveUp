package com.moveup.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moveup.app.data.Exercise
import com.moveup.app.data.MuscleGroup
import com.moveup.app.i18n.tr
import com.moveup.app.ui.MainViewModel
import com.moveup.app.ui.components.ExerciseNameDialog
import java.text.Normalizer

private fun String.norm(): String = Normalizer.normalize(lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")

/** Bibliothèque d'exercices : exercices prédéfinis et personnalisés. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExercisesScreen(vm: MainViewModel, onBack: () -> Unit, onOpen: (Long) -> Unit) {
    val dataState by vm.data.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var creating by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf<Exercise?>(null) }
    var deleting by remember { mutableStateOf<Exercise?>(null) }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(tr("Exercices", "Exercises")) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Retour", "Back")) } },
            actions = { IconButton(onClick = { creating = true }) { Icon(Icons.Filled.Add, tr("Créer un exercice", "Create an exercise")) } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            windowInsets = WindowInsets(0, 0, 0, 0),
        )
        val data = dataState ?: return@Column
        val counts = remember(data) { data.rows.groupingBy { it.set.exerciseId }.eachCount() }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(tr("Rechercher un exercice", "Search an exercise")) },
            leadingIcon = { Icon(Icons.Outlined.Search, null) },
            singleLine = true,
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier.align(Alignment.CenterHorizontally).widthIn(max = 720.dp).fillMaxWidth().padding(horizontal = 16.dp),
        )

        val needle = query.trim().norm()
        LazyColumn(
            Modifier.align(Alignment.CenterHorizontally).widthIn(max = 720.dp).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 32.dp),
        ) {
            MuscleGroup.entries.forEach { m ->
                val list = data.exercises
                    .filter { it.muscle == m && (needle.isEmpty() || it.displayName.norm().contains(needle)) }
                    .sortedBy { it.displayName.norm() }
                if (list.isNotEmpty()) {
                    item(key = "h${m.key}") {
                        Text(
                            "${m.emoji} ${m.label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp),
                        )
                    }
                    items(list, key = { it.id }) { e ->
                        Row(
                            Modifier.fillMaxWidth().clickable { onOpen(e.id) }.padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(e.displayName, style = MaterialTheme.typography.bodyLarge)
                                val n = counts[e.id] ?: 0
                                Text(
                                    (e.equipment?.let { "${it.label} · " } ?: tr("Personnalisé · ", "Custom · ")) +
                                        if (n == 0) tr("jamais fait", "never done") else tr("$n séries", "$n sets"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (e.isCustom) {
                                IconButton(onClick = { renaming = e }) { Icon(Icons.Outlined.Edit, tr("Modifier", "Edit")) }
                                IconButton(onClick = { deleting = e }) { Icon(Icons.Outlined.Delete, tr("Supprimer", "Delete")) }
                            } else Spacer(Modifier.width(8.dp))
                        }
                    }
                }
            }
        }
    }

    if (creating) {
        ExerciseNameDialog(
            title = tr("Nouvel exercice", "New exercise"),
            initialName = query.trim(),
            initialMuscle = MuscleGroup.CHEST,
            onDismiss = { creating = false },
            onConfirm = { name, m -> creating = false; vm.createExercise(name, m) },
        )
    }
    renaming?.let { e ->
        ExerciseNameDialog(
            title = tr("Modifier l'exercice", "Edit exercise"),
            initialName = e.name,
            initialMuscle = e.muscle,
            onDismiss = { renaming = null },
            onConfirm = { name, m -> renaming = null; vm.updateExercise(e.copy(name = name, muscle = m)) },
        )
    }
    deleting?.let { e ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(tr("Supprimer « ${e.displayName} » ?", "Delete “${e.displayName}”?")) },
            text = { Text(tr("Toutes les séries de cet exercice et ses objectifs seront supprimés.", "All sets of this exercise and its goals will be deleted.")) },
            confirmButton = {
                TextButton(onClick = { deleting = null; vm.deleteExercise(e.id) }) {
                    Text(tr("Supprimer", "Delete"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(tr("Annuler", "Cancel")) } },
        )
    }
}
