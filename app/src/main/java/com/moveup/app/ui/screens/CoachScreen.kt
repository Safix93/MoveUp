package com.moveup.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moveup.app.domain.Coach
import com.moveup.app.domain.CoachDay
import com.moveup.app.domain.PlannedExercise
import com.moveup.app.domain.TargetMuscle
import com.moveup.app.domain.Training
import com.moveup.app.domain.TrainingData
import com.moveup.app.i18n.tr
import com.moveup.app.ui.MainViewModel
import com.moveup.app.ui.components.BodyFigure
import com.moveup.app.ui.components.MuscleRed
import com.moveup.app.ui.components.PanelCard
import com.moveup.app.ui.components.SectionTitle
import com.moveup.app.ui.theme.Orange500
import com.moveup.app.ui.theme.Orange600
import com.moveup.app.ui.theme.Rose700
import com.moveup.app.util.formatNumber
import com.moveup.app.util.plural

/**
 * Coach : choix des muscles (cartes avec silhouette), nombre de séances par semaine,
 * programme de la semaine et aperçu de la prochaine séance.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoachScreen(vm: MainViewModel, columns: Int, onStartSession: (dayIndex: Int) -> Unit) {
    val settingsState by vm.settings.collectAsStateWithLifecycle()
    val dataState by vm.data.collectAsStateWithLifecycle()
    val settings = settingsState ?: return
    val data = dataState ?: return

    val saved = remember(settings.coachMuscles) { TargetMuscle.parse(settings.coachMuscles) }
    var editing by rememberSaveable { mutableStateOf(false) }
    // Sélection en cours (modifiable avant d'enregistrer)
    var selectedKeys by rememberSaveable(settings.coachMuscles) { mutableStateOf(settings.coachMuscles) }
    var days by rememberSaveable(settings.coachDays) { mutableStateOf(settings.coachDays) }
    val selected = TargetMuscle.parse(selectedKeys)
    val setup = editing || saved.isEmpty()

    val gridColumns = if (columns > 1) 4 else 2
    val full = GridItemSpan(gridColumns)

    LazyVerticalGrid(
        columns = GridCells.Fixed(gridColumns),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { full }) {
            Column {
                Text(tr("Coach", "Coach"), style = MaterialTheme.typography.headlineMedium)
                Text(
                    if (setup) tr("Quels muscles veux-tu travailler ? Touche les cartes.", "Which muscles do you want to train? Tap the cards.")
                    else tr("Ton programme de la semaine", "Your weekly plan"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (setup) {
            val preview = Coach.plan(selected, days)
            TargetMuscle.entries.groupBy { it.group }.forEach { (group, muscles) ->
                item(span = { full }, key = "g$group") {
                    val allIn = muscles.all { it in selected }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                        Text(TargetMuscle.groupLabel(group), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        FilterChip(
                            selected = allIn,
                            onClick = { selectedKeys = TargetMuscle.serialize(if (allIn) selected - muscles.toSet() else selected + muscles) },
                            label = { Text(tr("Tout", "All")) },
                        )
                    }
                }
                items(muscles, key = { it.key }) { m ->
                    MuscleCard(
                        muscle = m,
                        selected = m in selected,
                        planned = Coach.timesPerWeek(preview, m),
                        actual = Coach.actualPerWeek(data, m),
                    ) {
                        val next = if (m in selected) selected - m else selected + m
                        selectedKeys = TargetMuscle.serialize(next)
                    }
                }
            }
            item(span = { full }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle(tr("Combien de séances par semaine ?", "How many workouts per week?"))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (1..6).forEach { n -> FilterChip(selected = days == n, onClick = { days = n }, label = { Text("$n") }) }
                    }
                }
            }
            if (selected.isNotEmpty()) {
                item(span = { full }) { SectionTitle(tr("Aperçu du programme", "Plan preview")) }
                items(preview, key = { "p${it.index}" }, span = { GridItemSpan(if (columns > 1) 2 else gridColumns) }) { day -> DayCard(day, null) }
            }
            item(span = { full }) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (saved.isNotEmpty()) {
                        OutlinedButton(onClick = {
                            selectedKeys = settings.coachMuscles; days = settings.coachDays; editing = false
                        }, modifier = Modifier.weight(1f).height(52.dp)) { Text(tr("Annuler", "Cancel")) }
                    }
                    Button(
                        enabled = selected.isNotEmpty(),
                        onClick = { vm.setCoach(selected, days); editing = false },
                        modifier = Modifier.weight(1f).height(52.dp),
                    ) { Text(if (saved.isEmpty()) tr("Créer mon programme", "Create my plan") else tr("Enregistrer", "Save")) }
                }
            }
        } else {
            val plan = Coach.plan(saved, settings.coachDays)
            val next = Coach.nextDay(plan, data)
            val doneThisWeek = Training.workoutsThisWeek(data)

            if (next != null) {
                item(span = { full }) { NextSessionCard(next, data, doneThisWeek, settings.coachDays) { onStartSession(next.index) } }
            }
            item(span = { full }) { SectionTitle(tr("Programme : ${plan.size} ${plural(plan.size, "séance", "séances")} par semaine", "Plan: ${plan.size} ${plural(plan.size, "workout", "workouts")} a week")) }
            items(plan, key = { "d${it.index}" }, span = { GridItemSpan(if (columns > 1) 2 else gridColumns) }) { day ->
                DayCard(day, if (day.index == next?.index) tr("Prochaine", "Next") else null, onStart = { onStartSession(day.index) })
            }
            item(span = { full }) {
                TextButton(onClick = { editing = true }) { Text(tr("Modifier mes muscles et mes séances", "Change my muscles and workouts")) }
            }
        }
        item(span = { full }) { Spacer(Modifier.height(72.dp)) }
    }
}

/** Carte d'un muscle : silhouette avec le muscle en rouge, fréquence prévue et réelle. */
@Composable
private fun MuscleCard(muscle: TargetMuscle, selected: Boolean, planned: Int, actual: Double, onClick: () -> Unit) {
    val border by animateColorAsState(if (selected) MuscleRed else MaterialTheme.colorScheme.outline, label = "border")
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = if (selected) MuscleRed.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (selected) 2.dp else 1.dp, border),
    ) {
        Box(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                BodyFigure(
                    front = muscle.front,
                    highlight = setOf(muscle.region),
                    base = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                    accent = if (selected) MuscleRed else MuscleRed.copy(alpha = 0.55f),
                    modifier = Modifier.height(120.dp).fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Text(muscle.label, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                Text(
                    when {
                        selected && planned > 0 -> tr("$planned× par semaine", "$planned× a week")
                        actual > 0 -> tr("Actuellement ${formatNumber(actual, 1)}× / sem.", "Currently ${formatNumber(actual, 1)}× / week")
                        else -> tr("Pas encore travaillé", "Not trained yet")
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) MuscleRed else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                )
            }
            if (selected) {
                Icon(Icons.Filled.CheckCircle, null, tint = MuscleRed, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(22.dp))
            }
        }
    }
}

/** Une séance du programme, avec les deux silhouettes (face et dos). */
@Composable
private fun DayCard(day: CoachDay, badge: String?, onStart: (() -> Unit)? = null) {
    val regions = day.muscles.map { it.region }.toSet()
    PanelCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BodyFigure(true, regions, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f), Modifier.size(width = 36.dp, height = 72.dp))
            BodyFigure(false, regions, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f), Modifier.size(width = 36.dp, height = 72.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(day.title, style = MaterialTheme.typography.titleMedium)
                    if (badge != null) {
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.clip(RoundedCornerShape(50)).background(MuscleRed.copy(alpha = 0.12f)).padding(horizontal = 8.dp, vertical = 2.dp)) {
                            Text(badge, color = MuscleRed, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                Text(day.musclesText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (onStart != null) {
                TextButton(onClick = onStart) { Text(tr("Lancer", "Start")) }
            }
        }
    }
}

/** Prochaine séance : message du coach et liste des exercices prévus. */
@Composable
private fun NextSessionCard(day: CoachDay, data: TrainingData, doneThisWeek: Int, perWeek: Int, onStart: () -> Unit) {
    val exercises: List<PlannedExercise> = remember(data, day) { Coach.session(day, data) }
    Card(shape = MaterialTheme.shapes.extraLarge, colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
        Column(
            Modifier.fillMaxWidth()
                .background(Brush.linearGradient(listOf(Orange500, Orange600, Rose700)))
                .padding(20.dp)
        ) {
            Text(
                tr("Cette semaine : $doneThisWeek / $perWeek", "This week: $doneThisWeek / $perWeek"),
                color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge,
            )
            Text(
                tr("Aujourd'hui : ${day.title.lowercase()}", "Today: ${day.title.lowercase()}"),
                color = Color.White, style = MaterialTheme.typography.headlineMedium,
            )
            Text(day.musclesText, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(12.dp))
            exercises.firstOrNull()?.let {
                Row(verticalAlignment = Alignment.Top) {
                    Box(Modifier.size(32.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) { Text("🧑‍🏫") }
                    Spacer(Modifier.width(10.dp))
                    Text("« ${Coach.intro(0, exercises.size, it)} »", color = Color.White, style = MaterialTheme.typography.bodyLarge)
                }
                Spacer(Modifier.height(12.dp))
            }
            Card(colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.14f)), shape = MaterialTheme.shapes.medium) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    exercises.forEachIndexed { i, p ->
                        if (i > 0) HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("${i + 1}", color = Color.White.copy(alpha = 0.7f), modifier = Modifier.width(22.dp))
                            Column(Modifier.weight(1f)) {
                                Text(p.exercise.displayName, color = Color.White, style = MaterialTheme.typography.bodyLarge)
                                Text(p.muscle.label, color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelMedium)
                            }
                            Text(p.targetText, color = Color.White, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    if (exercises.isEmpty()) {
                        Text(
                            tr("Aucun exercice trouvé pour ces muscles : créez-en un dans Progrès › Exercices.", "No exercise found for these muscles: create one in Progress › Exercises."),
                            color = Color.White, modifier = Modifier.padding(vertical = 8.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onStart,
                enabled = exercises.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Orange600),
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Icon(Icons.Filled.PlayArrow, null)
                Spacer(Modifier.width(8.dp))
                Text(tr("C'est parti !", "Let's go!"), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
