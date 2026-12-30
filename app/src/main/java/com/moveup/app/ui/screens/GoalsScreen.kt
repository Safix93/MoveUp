package com.moveup.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moveup.app.domain.GoalStatus
import com.moveup.app.domain.Goals
import com.moveup.app.i18n.tr
import com.moveup.app.ui.MainViewModel
import com.moveup.app.ui.components.EmojiBadge
import com.moveup.app.ui.components.EmptyState
import com.moveup.app.ui.components.PanelCard
import com.moveup.app.ui.components.ProgressBar
import com.moveup.app.ui.theme.Danger
import com.moveup.app.ui.theme.Success

/** Objectifs : charge à atteindre sur un exercice, ou nombre de séances par semaine. */
@Composable
fun GoalsScreen(vm: MainViewModel, columns: Int, onOpen: (Long) -> Unit, onCreate: () -> Unit) {
    val dataState by vm.data.collectAsStateWithLifecycle()
    val goalsState by vm.goals.collectAsStateWithLifecycle()
    val data = dataState ?: return
    val goals = goalsState ?: return
    val statuses = goals.map { Goals.status(it, data) }
    val full = GridItemSpan(columns)

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { full }) {
            Column {
                Text(tr("Objectifs", "Goals"), style = MaterialTheme.typography.headlineMedium)
                if (statuses.isNotEmpty()) {
                    val done = statuses.count { it.reached }
                    Text(
                        tr("$done / ${statuses.size} atteint(s)", "$done / ${statuses.size} reached"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        if (statuses.isEmpty()) {
            item(span = { full }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    EmptyState(
                        "🎯", tr("Aucun objectif", "No goals yet"),
                        tr(
                            "Fixez une charge à atteindre (ex : 80 kg au développé couché) ou un nombre de séances par semaine.",
                            "Set a weight to reach (e.g. 80 kg on bench press) or a number of workouts per week.",
                        ),
                    )
                    Button(onClick = onCreate) { Text(tr("Créer mon premier objectif", "Create my first goal")) }
                }
            }
        }
        items(statuses, key = { it.goal.id }) { s -> GoalCard(s) { onOpen(s.goal.id) } }
        item(span = { full }) { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun GoalCard(s: GoalStatus, onClick: () -> Unit) {
    val color = when {
        s.reached -> Success
        s.overdue -> Danger
        else -> MaterialTheme.colorScheme.primary
    }
    PanelCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EmojiBadge(s.emoji, color)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(s.title, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                Text(s.currentText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("${(s.progress * 100).toInt()} %", style = MaterialTheme.typography.titleLarge, color = color)
        }
        Spacer(Modifier.height(14.dp))
        ProgressBar(s.progress, color = color)
        Spacer(Modifier.height(10.dp))
        Text(s.hint, style = MaterialTheme.typography.bodyMedium, color = if (s.overdue) Danger else MaterialTheme.colorScheme.onSurface)
    }
}
