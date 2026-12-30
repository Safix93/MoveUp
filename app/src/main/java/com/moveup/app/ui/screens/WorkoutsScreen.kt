package com.moveup.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moveup.app.domain.Training
import com.moveup.app.domain.WorkoutSummary
import com.moveup.app.i18n.tr
import com.moveup.app.ui.MainViewModel
import com.moveup.app.ui.components.EmptyState
import com.moveup.app.ui.components.PanelCard
import com.moveup.app.util.formatVolume
import com.moveup.app.util.formatWeekday
import com.moveup.app.util.labelLong
import com.moveup.app.util.plural
import java.time.YearMonth

/** Liste des séances, groupées par mois. */
@Composable
fun WorkoutsScreen(vm: MainViewModel, columns: Int, onOpen: (Long) -> Unit) {
    val dataState by vm.data.collectAsStateWithLifecycle()
    val data = dataState ?: return
    val summaries = remember(data) {
        val records = Training.recordKeys(data)
        data.doneWorkouts.map { Training.summary(data, it, records) }
    }
    val groups = summaries.groupBy { YearMonth.from(it.workout.date) }
    val full = GridItemSpan(columns)

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { full }) { Text(tr("Séances", "Workouts"), style = MaterialTheme.typography.headlineMedium) }
        if (summaries.isEmpty()) {
            item(span = { full }) {
                EmptyState("📋", tr("Aucune séance", "No workouts"), tr("Vos séances apparaîtront ici.", "Your workouts will appear here."))
            }
        }
        groups.forEach { (month, list) ->
            item(span = { full }, key = "m$month") {
                Text(
                    "${month.labelLong()} · ${list.size} ${tr(plural(list.size, "séance", "séances"), plural(list.size, "workout", "workouts"))}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            items(list, key = { it.workout.id }) { s -> WorkoutCard(s) { onOpen(s.workout.id) } }
        }
        item(span = { full }) { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun WorkoutCard(s: WorkoutSummary, onClick: () -> Unit) {
    PanelCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(s.workout.date.formatWeekday(), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            if (s.records > 0) Text("🏆 ${s.records}", style = MaterialTheme.typography.labelLarge)
        }
        Text(
            tr(
                "${s.exercises.size} ${plural(s.exercises.size, "exercice", "exercices")} · ${s.setCount} ${plural(s.setCount, "série", "séries")} · ${formatVolume(s.volume)}",
                "${s.exercises.size} ${plural(s.exercises.size, "exercise", "exercises")} · ${s.setCount} sets · ${formatVolume(s.volume)}",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Column {
            s.exercises.take(4).forEach { (e, sets) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                    Text("${e.muscle.emoji}  ${e.displayName}", Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
                    Text(Training.summarize(sets), style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                }
            }
            if (s.exercises.size > 4) {
                Text(
                    tr("+ ${s.exercises.size - 4} autre(s)", "+ ${s.exercises.size - 4} more"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
