package com.moveup.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moveup.app.data.GoalType
import com.moveup.app.domain.Coach
import com.moveup.app.domain.TargetMuscle
import com.moveup.app.domain.Training
import com.moveup.app.i18n.tr
import com.moveup.app.ui.MainViewModel
import com.moveup.app.ui.components.BodyFigure
import com.moveup.app.ui.components.EmptyState
import com.moveup.app.ui.components.MuscleBadge
import com.moveup.app.ui.components.PanelCard
import com.moveup.app.ui.components.ProgressBar
import com.moveup.app.ui.components.SectionTitle
import com.moveup.app.ui.components.StatCard
import com.moveup.app.ui.theme.Gold
import com.moveup.app.ui.theme.Info
import com.moveup.app.ui.theme.Orange500
import com.moveup.app.ui.theme.Orange600
import com.moveup.app.ui.theme.Rose700
import com.moveup.app.ui.theme.Success
import com.moveup.app.util.formatDay
import com.moveup.app.util.formatShort
import com.moveup.app.util.formatVolume
import com.moveup.app.util.formatWeekday
import com.moveup.app.util.formatWeight
import com.moveup.app.util.formatWeightDelta
import com.moveup.app.util.plural
import java.time.LocalDate

@Composable
fun HomeScreen(
    vm: MainViewModel,
    columns: Int,
    onStart: () -> Unit,
    onCoach: () -> Unit,
    onStartCoach: (Int) -> Unit,
    onSettings: () -> Unit,
    onOpenWorkout: (Long) -> Unit,
    onOpenExercise: (Long) -> Unit,
    onSeeAll: () -> Unit,
) {
    val dataState by vm.data.collectAsStateWithLifecycle()
    val goals by vm.goals.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val data = dataState ?: return
    val coachMuscles = TargetMuscle.parse(settings?.coachMuscles.orEmpty())
    val coachPlan = Coach.plan(coachMuscles, settings?.coachDays ?: 3)
    val coachNext = remember(data, coachPlan) { Coach.nextDay(coachPlan, data) }
    val today = LocalDate.now()
    val full = GridItemSpan(columns * 2)

    val week = remember(data) { Training.weekly(data, today, 1).first() }
    val month = remember(data) { Training.workoutsThisMonth(data, today) }
    val records = remember(data) { Training.records(data) }
    val recentRecords = records.filter { !it.date.isBefore(today.minusDays(30)) }
    val streak = remember(data) { Training.streakWeeks(data, today) }
    val weeklyGoal = goals?.firstOrNull { it.type == GoalType.FREQUENCY }?.perWeek
        ?: coachPlan.size.takeIf { it > 0 }
    val last = data.doneWorkouts.firstOrNull()
    val lastSummary = remember(data, last) { last?.let { Training.summary(data, it, Training.recordKeys(data)) } }

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns * 2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { full }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Salut 💪", "Hey 💪"), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(today.formatWeekday(), style = MaterialTheme.typography.headlineMedium)
                }
                IconButton(onClick = onSettings) { Icon(Icons.Outlined.Settings, tr("Réglages", "Settings")) }
            }
        }

        // Carte principale : la semaine en cours
        item(span = { full }) {
            Card(shape = MaterialTheme.shapes.extraLarge, colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Orange500, Orange600, Rose700)))
                        .padding(24.dp)
                ) {
                    Text(tr("Cette semaine", "This week"), color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(4.dp))
                    val n = week.workouts
                    Text(
                        tr("$n ${plural(n, "séance", "séances")}", "$n ${plural(n, "workout", "workouts")}") +
                            (weeklyGoal?.let { " / $it" } ?: ""),
                        color = Color.White,
                        style = MaterialTheme.typography.displaySmall,
                    )
                    if (weeklyGoal != null) {
                        Spacer(Modifier.height(12.dp))
                        ProgressBar(n.toFloat() / weeklyGoal.coerceAtLeast(1), color = Color.White, height = 10)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        tr("${formatVolume(week.volume)} soulevés", "${formatVolume(week.volume)} lifted"),
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    if (streak > 0) {
                        Text(
                            tr("🔥 $streak ${plural(streak, "semaine", "semaines")} d'affilée", "🔥 $streak ${plural(streak, "week", "weeks")} in a row"),
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onStart,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Orange600),
                    ) {
                        Icon(Icons.Outlined.FitnessCenter, null)
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Commencer une séance", "Start a workout"))
                    }
                }
            }
        }

        // Coach : prochaine séance, ou invitation à créer son programme
        item(span = { full }) {
            PanelCard(onClick = { if (coachNext != null) onStartCoach(coachNext.index) else onCoach() }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (coachNext != null) {
                        val regions = coachNext.muscles.flatMap { it.regions }.toSet()
                        BodyFigure(true, regions, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f), Modifier.size(width = 30.dp, height = 60.dp))
                        BodyFigure(false, regions, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f), Modifier.size(width = 30.dp, height = 60.dp))
                    } else {
                        Text("🧑‍🏫", style = MaterialTheme.typography.headlineMedium)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (coachNext != null) tr("Coach · ${coachNext.title}", "Coach · ${coachNext.title}") else tr("Ton coach", "Your coach"),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            coachNext?.musclesText ?: tr("Choisis tes muscles : il prépare tes séances et te guide.", "Pick your muscles: it plans your workouts and guides you."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(if (coachNext != null) tr("Go ▶", "Go ▶") else "›", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        val cards = listOf(
            Triple(tr("Séances ce mois-ci", "Workouts this month"), Icons.Outlined.CalendarMonth, Info) to month.size.toString(),
            Triple(tr("Volume ce mois-ci", "Volume this month"), Icons.Outlined.Scale, Orange600) to
                formatVolume(month.sumOf { Training.volume(data.setsByWorkout[it.id].orEmpty()) }),
            Triple(tr("Records (30 jours)", "Records (30 days)"), Icons.Outlined.EmojiEvents, Gold) to recentRecords.size.toString(),
            Triple(tr("Séances au total", "Total workouts"), Icons.Outlined.FitnessCenter, Success) to data.doneWorkouts.size.toString(),
        )
        items(cards, span = { GridItemSpan(1) }) { (meta, value) ->
            StatCard(meta.second, meta.third, meta.first, value)
        }

        if (last == null || lastSummary == null) {
            item(span = { full }) {
                EmptyState(
                    "🏋️", tr("Aucune séance pour l'instant", "No workouts yet"),
                    tr("Touchez « Commencer une séance », choisissez une machine et notez vos séries : 3 × 10 à 50 kg.", "Tap “Start a workout”, pick a machine and log your sets: 3 × 10 at 50 kg."),
                )
            }
        } else {
            item(span = { full }) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle(tr("Dernière séance", "Last workout"), Modifier.weight(1f))
                    TextButton(onClick = onSeeAll) { Text(tr("Tout voir", "See all")) }
                }
            }
            item(span = { full }) {
                PanelCard(onClick = { onOpenWorkout(last.id) }) {
                    Text(last.date.formatDay(), style = MaterialTheme.typography.titleMedium)
                    Text(
                        tr(
                            "${lastSummary.exercises.size} ${plural(lastSummary.exercises.size, "exercice", "exercices")} · ${lastSummary.setCount} ${plural(lastSummary.setCount, "série", "séries")} · ${formatVolume(lastSummary.volume)}",
                            "${lastSummary.exercises.size} ${plural(lastSummary.exercises.size, "exercise", "exercises")} · ${lastSummary.setCount} sets · ${formatVolume(lastSummary.volume)}",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    lastSummary.exercises.forEach { (e, sets) ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                            Text("${e.muscle.emoji}  ${e.displayName}", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            Text(Training.summarize(sets), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        if (recentRecords.isNotEmpty()) {
            item(span = { full }) { SectionTitle(tr("Records récents 🏆", "Recent records 🏆")) }
            item(span = { full }) {
                PanelCard {
                    recentRecords.take(5).forEachIndexed { i, r ->
                        if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(
                            Modifier.fillMaxWidth().clickable { onOpenExercise(r.exercise.id) }.padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MuscleBadge(r.exercise.muscle, 40)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(r.exercise.displayName, style = MaterialTheme.typography.bodyLarge)
                                Text(r.date.formatShort(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(formatWeight(r.weight), style = MaterialTheme.typography.titleMedium)
                                Text(formatWeightDelta(r.weight - r.previous), style = MaterialTheme.typography.labelMedium, color = Success)
                            }
                        }
                    }
                }
            }
        }
        item(span = { full }) { Spacer(Modifier.height(72.dp)) }
    }
}
