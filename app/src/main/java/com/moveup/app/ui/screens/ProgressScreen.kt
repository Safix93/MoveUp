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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moveup.app.domain.ExerciseProgress
import com.moveup.app.domain.Training
import com.moveup.app.i18n.I18n
import com.moveup.app.i18n.tr
import com.moveup.app.ui.MainViewModel
import com.moveup.app.ui.components.BarChart
import com.moveup.app.ui.components.DeltaChip
import com.moveup.app.ui.components.DonutChart
import com.moveup.app.ui.components.EmptyState
import com.moveup.app.ui.components.MuscleBadge
import com.moveup.app.ui.components.PanelCard
import com.moveup.app.ui.components.SectionTitle
import com.moveup.app.ui.components.Slice
import com.moveup.app.ui.components.StatCard
import com.moveup.app.ui.theme.Info
import com.moveup.app.ui.theme.Orange600
import com.moveup.app.ui.theme.Success
import com.moveup.app.util.formatDay
import com.moveup.app.util.formatShort
import com.moveup.app.util.formatVolume
import com.moveup.app.util.plural
import java.time.LocalDate

/** Statistiques générales et progression de chaque exercice. */
@Composable
fun ProgressScreen(vm: MainViewModel, columns: Int, onOpenExercise: (Long) -> Unit, onManageExercises: () -> Unit) {
    val dataState by vm.data.collectAsStateWithLifecycle()
    val data = dataState ?: return
    val today = LocalDate.now()
    val full = GridItemSpan(columns * 3)
    val lang = I18n.lang

    val progress = remember(data) { Training.progress(data) }
    val weekly = remember(data) { Training.weekly(data, today, 12) }
    val muscles = remember(data, lang) { Training.muscles(data, today.minusDays(30)) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns * 3),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { full }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Progrès", "Progress"), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                TextButton(onClick = onManageExercises) { Text(tr("Exercices", "Exercises")) }
            }
        }

        if (data.doneWorkouts.isEmpty()) {
            item(span = { full }) {
                EmptyState(
                    "📈", tr("Pas encore de données", "No data yet"),
                    tr("Enregistrez quelques séances : vos courbes de progression apparaîtront ici.", "Log a few workouts: your progress charts will appear here."),
                )
            }
            return@LazyVerticalGrid
        }

        val totals = listOf(
            Triple(tr("Séances", "Workouts"), Icons.Outlined.FitnessCenter, Success) to data.doneWorkouts.size.toString(),
            Triple(tr("Séries", "Sets"), Icons.Outlined.Repeat, Info) to data.rows.size.toString(),
            Triple(tr("Volume total", "Total volume"), Icons.Outlined.Scale, Orange600) to formatVolume(data.rows.sumOf { it.set.reps * it.set.weightKg }),
        )
        items(totals, span = { GridItemSpan(columns) }) { (meta, value) -> StatCard(meta.second, meta.third, meta.first, value) }

        item(span = { GridItemSpan(3) }) {
            PanelCard {
                SectionTitle(tr("Séances par semaine", "Workouts per week"))
                BarChart(
                    values = weekly.map { it.workouts.toDouble() },
                    labels = weekly.mapIndexed { i, w -> if (i % 3 == 2 || i == weekly.lastIndex) w.weekStart.formatShort() else "" },
                ) { i ->
                    val w = weekly[i]
                    Text(
                        tr("Semaine du ${w.weekStart.formatShort()}", "Week of ${w.weekStart.formatShort()}"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        tr(
                            "${w.workouts} ${plural(w.workouts, "séance", "séances")} · ${formatVolume(w.volume)}",
                            "${w.workouts} ${plural(w.workouts, "workout", "workouts")} · ${formatVolume(w.volume)}",
                        ),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            }
        }

        item(span = { GridItemSpan(3) }) {
            PanelCard {
                SectionTitle(tr("Muscles travaillés (30 jours)", "Muscles worked (30 days)"))
                if (muscles.isEmpty()) {
                    Text(tr("Aucune séance ces 30 derniers jours.", "No workouts in the last 30 days."), color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    val total = muscles.sumOf { it.sets }
                    DonutChart(
                        slices = muscles.map {
                            Slice("${it.muscle.emoji} ${it.muscle.label}", it.sets.toFloat(), it.muscle.color, tr("${it.sets} séries", "${it.sets} sets"))
                        },
                        centerLabel = tr("Séries", "Sets"),
                        centerValue = total.toString(),
                    )
                }
            }
        }

        item(span = { full }) { SectionTitle(tr("Mes exercices", "My exercises")) }
        items(progress, key = { it.exercise.id }, span = { GridItemSpan(3) }) { p ->
            ExerciseProgressCard(p) { onOpenExercise(p.exercise.id) }
        }
        item(span = { full }) { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun ExerciseProgressCard(p: ExerciseProgress, onClick: () -> Unit) {
    PanelCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MuscleBadge(p.exercise.muscle, 40)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(p.exercise.displayName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${p.last.date.formatDay()} · ${p.last.summary}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (p.sessions.size > 1) {
                Spacer(Modifier.width(8.dp))
                DeltaChip(p.totalGain)
            }
        }
    }
}
