package com.moveup.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material3.FilledTonalButton
import androidx.compose.runtime.rememberCoroutineScope
import com.moveup.app.ui.components.Body3D
import com.moveup.app.ui.components.rememberBodyRotation
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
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
fun CoachScreen(
    vm: MainViewModel,
    columns: Int,
    onStartSession: (dayIndex: Int) -> Unit,
    onEditRoutine: (Long) -> Unit,
    onStartRoutine: (Long) -> Unit,
) {
    var mine by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
            Text(tr("Coach", "Coach"), style = MaterialTheme.typography.headlineMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !mine, onClick = { mine = false }, label = { Text(tr("Programme du coach", "Coach's plan")) })
                FilterChip(selected = mine, onClick = { mine = true }, label = { Text(tr("Mes séances", "My workouts")) })
            }
        }
        if (mine) MyRoutinesContent(vm, onEditRoutine, onStartRoutine)
        else CoachPlanContent(vm, columns, onStartSession)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CoachPlanContent(vm: MainViewModel, columns: Int, onStartSession: (dayIndex: Int) -> Unit) {
    val settingsState by vm.settings.collectAsStateWithLifecycle()
    val dataState by vm.data.collectAsStateWithLifecycle()
    val settings = settingsState ?: return
    val data = dataState ?: return

    val saved = remember(settings.coachMuscles) { TargetMuscle.parse(settings.coachMuscles) }
    var editing by rememberSaveable { mutableStateOf(false) }
    // Sélection en cours (modifiable avant d'enregistrer)
    var selectedKeys by rememberSaveable(settings.coachMuscles) { mutableStateOf(settings.coachMuscles) }
    var days by rememberSaveable(settings.coachDays) { mutableStateOf(settings.coachDays) }
    var minutes by rememberSaveable(settings.coachMinutes) { mutableStateOf(settings.coachMinutes) }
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
            item(span = { full }) {
                MusclePicker(selected, preview, data) { m ->
                    // Part de la sélection actuelle (et non d'une copie) : chaque muscle touché s'ajoute aux autres
                    val current = TargetMuscle.parse(selectedKeys)
                    selectedKeys = TargetMuscle.serialize(if (m in current) current - m else current + m)
                }
            }
            item(span = { full }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle(
                        if (selected.isEmpty()) tr("Aucun muscle choisi", "No muscle selected")
                        else tr("Muscles choisis (${selected.size})", "Selected muscles (${selected.size})")
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TargetMuscle.entries.filter { it in selected }.forEach { m ->
                            FilterChip(
                                selected = true,
                                onClick = { selectedKeys = TargetMuscle.serialize(selected - m) },
                                label = { Text(m.label) },
                                trailingIcon = { Icon(Icons.Filled.Close, tr("Retirer", "Remove"), Modifier.size(16.dp)) },
                            )
                        }
                    }
                    Text(tr("Ou par famille :", "Or by family:"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TargetMuscle.entries.groupBy { it.group }.forEach { (group, muscles) ->
                            val allIn = muscles.all { it in selected }
                            FilterChip(
                                selected = allIn,
                                onClick = { selectedKeys = TargetMuscle.serialize(if (allIn) selected - muscles.toSet() else selected + muscles) },
                                label = { Text(TargetMuscle.groupLabel(group)) },
                            )
                        }
                    }
                }
            }
            item(span = { full }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle(tr("Combien de séances par semaine ?", "How many workouts per week?"))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (1..6).forEach { n -> FilterChip(selected = days == n, onClick = { days = n }, label = { Text("$n") }) }
                    }
                    SectionTitle(tr("Combien de temps dure une séance ?", "How long is a workout?"))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Coach.DURATIONS.forEach { n -> FilterChip(selected = minutes == n, onClick = { minutes = n }, label = { Text(durationLabel(n)) }) }
                    }
                    Text(
                        tr("Le coach adapte le nombre de séries pour que la séance tienne dans ce temps (échauffement compris).",
                            "The coach adapts the number of sets so the workout fits in that time (warm-up included)."),
                        style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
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
                            selectedKeys = settings.coachMuscles; days = settings.coachDays; minutes = settings.coachMinutes; editing = false
                        }, modifier = Modifier.weight(1f).height(52.dp)) { Text(tr("Annuler", "Cancel")) }
                    }
                    Button(
                        enabled = selected.isNotEmpty(),
                        onClick = { vm.setCoach(selected, days, minutes); editing = false },
                        modifier = Modifier.weight(1f).height(52.dp),
                    ) { Text(if (saved.isEmpty()) tr("Créer mon programme", "Create my plan") else tr("Enregistrer", "Save")) }
                }
            }
        } else {
            val plan = Coach.plan(saved, settings.coachDays)
            val next = Coach.nextDay(plan, data)
            val doneThisWeek = Training.workoutsThisWeek(data)

            if (next != null) {
                item(span = { full }) { NextSessionCard(next, plan, data, doneThisWeek, settings.coachDays, settings.coachMinutes) { onStartSession(next.index) } }
            }
            item(span = { full }) { WeeklyVolumeCard(saved, plan, data, settings.coachMinutes) }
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

/** Bonhomme interactif : toucher un muscle l'ajoute ou le retire, glisser le fait tourner. */
@Composable
private fun MusclePicker(selected: Set<TargetMuscle>, preview: List<CoachDay>, data: TrainingData, onToggle: (TargetMuscle) -> Unit) {
    val rotation = rememberBodyRotation()
    val scope = rememberCoroutineScope()
    var focusKey by rememberSaveable { mutableStateOf<String?>(null) }
    val focused = focusKey?.let { TargetMuscle.fromKey(it) }
    PanelCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (rotation.showsBack) tr("Vue de dos", "Back view") else tr("Vue de face", "Front view"),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            FilledTonalButton(onClick = { scope.launch { rotation.turn() } }) {
                Icon(Icons.Outlined.Autorenew, null)
                Spacer(Modifier.width(6.dp))
                Text(tr("Tourner", "Turn"))
            }
        }
        Body3D(
            rotation = rotation,
            selected = selected.map { it.region }.toSet(),
            focused = focused?.region,
            base = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
            onTap = { region ->
                val m = TargetMuscle.of(region)
                focusKey = m.key
                onToggle(m)
            },
            modifier = Modifier.fillMaxWidth().height(420.dp),
        )
        Text(
            tr("Touche un muscle pour l'ajouter ou le retirer · glisse pour tourner le bonhomme", "Tap a muscle to add or remove it · swipe to turn the body"),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        focused?.let { m -> MuscleDetail(m, m in selected, Coach.timesPerWeek(preview, m), Coach.actualPerWeek(data, m), data) { onToggle(m) } }
    }
}

/** Détail du muscle touché : fréquence et exercices. */
@Composable
private fun MuscleDetail(m: TargetMuscle, selected: Boolean, planned: Int, actual: Double, data: TrainingData, onToggle: () -> Unit) {
    val exercises = remember(data.exercises, m) {
        data.exercises.filter { m in Coach.musclesOf(it) }
            .sortedBy { e -> m.presets.indexOf(e.presetKey).let { if (it < 0) 99 else it } }
            .take(5)
    }
    Spacer(Modifier.height(12.dp))
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Spacer(Modifier.height(12.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(12.dp).clip(CircleShape).background(if (selected) MuscleRed else MaterialTheme.colorScheme.outline))
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(m.label, style = MaterialTheme.typography.titleLarge)
            Text(TargetMuscle.groupLabel(m.group), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    Spacer(Modifier.height(6.dp))
    Text(
        when {
            selected && planned > 0 -> tr("Au programme : $planned× par semaine", "In your plan: $planned× a week")
            selected -> tr("Au programme", "In your plan")
            actual > 0 -> tr("Pas au programme · actuellement ${formatNumber(actual, 1)}× par semaine", "Not in your plan · currently ${formatNumber(actual, 1)}× a week")
            else -> tr("Pas au programme · jamais travaillé", "Not in your plan · never trained")
        },
        color = if (selected) MuscleRed else MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
    )
    if (exercises.isNotEmpty()) {
        Spacer(Modifier.height(8.dp))
        Text(tr("Exercices", "Exercises"), style = MaterialTheme.typography.labelLarge)
        exercises.forEach { e ->
            Text("• ${e.displayName}", Modifier.padding(vertical = 3.dp), style = MaterialTheme.typography.bodyMedium)
        }
    }
    Spacer(Modifier.height(8.dp))
    if (selected) {
        OutlinedButton(onClick = onToggle, modifier = Modifier.fillMaxWidth()) { Text(tr("Retirer du programme", "Remove from plan")) }
    } else {
        Button(onClick = onToggle, modifier = Modifier.fillMaxWidth()) { Text(tr("Ajouter au programme", "Add to plan")) }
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
private fun NextSessionCard(day: CoachDay, plan: List<CoachDay>, data: TrainingData, doneThisWeek: Int, perWeek: Int, minutes: Int, onStart: () -> Unit) {
    val exercises: List<PlannedExercise> = remember(data, day, plan, minutes) { Coach.session(day, plan, data, null, minutes) }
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
            if (exercises.isNotEmpty()) {
                val totalSets = exercises.sumOf { it.sets }
                Text(
                    tr("⏱ ≈ ${durationLabel(Coach.estimateMinutes(exercises))} · $totalSets séries", "⏱ ≈ ${durationLabel(Coach.estimateMinutes(exercises))} · $totalSets sets"),
                    color = Color.White, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 4.dp),
                )
            }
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
                                Text(
                                    Coach.stepLabel(i, exercises.size) + " · " + p.muscle.label,
                                    color = Color.White.copy(alpha = 0.75f),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(p.targetText, color = Color.White, style = MaterialTheme.typography.labelLarge)
                                p.tipShort?.let { Text(it, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium) }
                            }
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

/** « 1 h 30 », « 45 min ». */
internal fun durationLabel(minutes: Int): String = when {
    minutes < 60 -> "$minutes min"
    minutes % 60 == 0 -> "${minutes / 60} h"
    else -> "${minutes / 60} h ${(minutes % 60).toString().padStart(2, '0')}"
}

/** Séries faites cette semaine pour chaque muscle, comparées à l'objectif. */
@Composable
private fun WeeklyVolumeCard(muscles: Set<TargetMuscle>, plan: List<CoachDay>, data: TrainingData, minutes: Int) {
    val targets = remember(muscles, plan, minutes) { Coach.weeklyTargets(muscles, plan.size.coerceAtLeast(1), minutes) }
    val done = remember(data, muscles) { muscles.associateWith { Coach.weeklySetsDone(data, it) } }
    PanelCard {
        Text(tr("Volume de la semaine", "This week's volume"), style = MaterialTheme.typography.titleMedium)
        Text(
            tr("Séries effectives par muscle (lundi → dimanche). C'est le volume qui fait grossir le muscle.",
                "Working sets per muscle (Monday → Sunday). Volume is what builds muscle."),
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        TargetMuscle.entries.filter { it in muscles }.forEach { m ->
            val target = targets[m] ?: Coach.weeklySets(m)
            val n = done[m] ?: 0
            Column(Modifier.padding(vertical = 5.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(m.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Text(
                        "$n / $target" + if (n >= target) " ✓" else "",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (n >= target) MuscleRed else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (n.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    color = MuscleRed,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("💡 " + Coach.effortTip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
