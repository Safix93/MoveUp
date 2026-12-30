package com.moveup.app.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moveup.app.domain.ExerciseProgress
import com.moveup.app.domain.ExerciseSession
import com.moveup.app.domain.Training
import com.moveup.app.i18n.tr
import com.moveup.app.ui.MainViewModel
import com.moveup.app.ui.components.DeltaChip
import com.moveup.app.ui.components.EmptyState
import com.moveup.app.ui.components.LineChart
import com.moveup.app.ui.components.MuscleBadge
import com.moveup.app.ui.components.PanelCard
import com.moveup.app.ui.components.SectionTitle
import com.moveup.app.ui.theme.Gold
import com.moveup.app.ui.theme.Success
import com.moveup.app.util.formatDay
import com.moveup.app.util.formatLong
import com.moveup.app.util.formatNumber
import com.moveup.app.util.formatShort
import com.moveup.app.util.formatVolume
import com.moveup.app.util.formatWeight
import com.moveup.app.util.plural
import java.time.LocalDate

/** Progression d'un exercice : courbe, records et historique de chaque séance. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(vm: MainViewModel, exerciseId: Long, onBack: () -> Unit, onOpenWorkout: (Long) -> Unit) {
    val dataState by vm.data.collectAsStateWithLifecycle()
    val data = dataState
    val exercise = data?.exercisesById?.get(exerciseId)
    var metric by rememberSaveable { mutableIntStateOf(0) } // 0 charge max, 1 1RM estimé, 2 volume

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(exercise?.displayName ?: "", maxLines = 1) },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tr("Retour", "Back")) } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            windowInsets = WindowInsets(0, 0, 0, 0),
        )
        if (data == null || exercise == null) return@Column
        val sessions = remember(data, exerciseId) { Training.history(exerciseId, data.rows) }
        if (sessions.isEmpty()) {
            EmptyState(
                exercise.muscle.emoji, tr("Pas encore fait", "Not done yet"),
                tr("Ajoutez cet exercice à une séance pour suivre votre progression.", "Add this exercise to a workout to track your progress."),
            )
            return@Column
        }
        val p = ExerciseProgress(exercise, sessions)

        LazyColumn(
            Modifier.align(Alignment.CenterHorizontally).widthIn(max = 720.dp).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MuscleBadge(exercise.muscle)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(exercise.muscle.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            tr(
                                "${sessions.size} ${plural(sessions.size, "séance", "séances")} depuis le ${p.first.date.formatLong()}",
                                "${sessions.size} ${plural(sessions.size, "workout", "workouts")} since ${p.first.date.formatLong()}",
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            // Courbe de progression
            item {
                PanelCard {
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        val labels = listOf(tr("Charge max", "Top weight"), tr("1RM estimé", "Est. 1RM"), "Volume")
                        labels.forEachIndexed { i, l ->
                            SegmentedButton(
                                selected = metric == i,
                                onClick = { metric = i },
                                shape = SegmentedButtonDefaults.itemShape(i, labels.size),
                            ) { Text(l, maxLines = 1) }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    val values = sessions.map {
                        when (metric) {
                            0 -> it.bestWeight
                            1 -> it.bestE1rm
                            else -> it.volume
                        }
                    }
                    LineChart(values) { i ->
                        val s = sessions[i]
                        Text(s.date.formatDay(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                when (metric) {
                                    0 -> formatWeight(s.bestWeight)
                                    1 -> formatNumber(s.bestE1rm, 1) + " kg"
                                    else -> formatVolume(s.volume)
                                },
                                style = MaterialTheme.typography.headlineMedium,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(s.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (metric == 1) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            tr(
                                "1RM estimé : la charge que vous pourriez soulever une seule fois, calculée à partir de vos séries (formule d'Epley).",
                                "Estimated 1RM: the weight you could lift once, worked out from your sets (Epley formula).",
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Gains
            if (sessions.size > 1) {
                item {
                    PanelCard {
                        SectionTitle(tr("Évolution de la charge", "Weight progress"))
                        GainLine(
                            tr("Depuis le début (${p.first.date.formatShort()})", "Since the start (${p.first.date.formatShort()})"),
                            p.totalGain,
                            if (p.first.bestWeight > 0) p.totalGain / p.first.bestWeight * 100 else null,
                        )
                        val today = LocalDate.now()
                        p.gainSince(today.minusWeeks(2))?.let { GainLine(tr("Sur 2 semaines", "Over 2 weeks"), it, null) }
                        p.gainSince(today.minusMonths(1))?.let { GainLine(tr("Sur 1 mois", "Over 1 month"), it, null) }
                        p.gainSince(today.minusMonths(3))?.let { GainLine(tr("Sur 3 mois", "Over 3 months"), it, null) }
                    }
                }
            }

            // Records
            item {
                PanelCard {
                    SectionTitle(tr("Records 🏆", "Records 🏆"))
                    RecordLine(tr("Charge max", "Top weight"), formatWeight(p.bestWeight.bestWeight), p.bestWeight)
                    RecordLine(tr("1RM estimé", "Estimated 1RM"), formatNumber(p.bestE1rm.bestE1rm, 1) + " kg", p.bestE1rm)
                    RecordLine(tr("Meilleur volume", "Best volume"), formatVolume(p.bestVolume.volume), p.bestVolume)
                }
            }

            item { SectionTitle(tr("Historique", "History")) }
            item {
                PanelCard {
                    sessions.reversed().forEachIndexed { i, s ->
                        if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        HistoryRow(s) { onOpenWorkout(s.workoutId) }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun GainLine(label: String, deltaKg: Double, percent: Double?) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (percent != null && percent != 0.0) {
            Text(
                (if (percent > 0) "+" else "") + formatNumber(percent, 0) + " %  ",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        DeltaChip(deltaKg)
    }
}

@Composable
private fun RecordLine(label: String, value: String, session: ExerciseSession) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text(session.date.formatLong(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(value, style = MaterialTheme.typography.titleMedium, color = Gold)
    }
}

@Composable
private fun HistoryRow(s: ExerciseSession, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(s.date.formatDay(), style = MaterialTheme.typography.bodyLarge)
            Text(s.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                (if (s.isRecord) "🏆 " else "") + formatWeight(s.bestWeight),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (s.isRecord) Success else MaterialTheme.colorScheme.onSurface,
            )
            Text(formatVolume(s.volume), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

