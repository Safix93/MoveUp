package com.moveup.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.EmojiPeople
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.moveup.app.i18n.tr
import com.moveup.app.ui.screens.CoachScreen
import com.moveup.app.ui.screens.CoachSessionScreen
import com.moveup.app.ui.screens.RoutineEditorScreen
import com.moveup.app.ui.screens.ExerciseDetailScreen
import com.moveup.app.ui.screens.ExercisesScreen
import com.moveup.app.ui.screens.GoalEditorScreen
import com.moveup.app.ui.screens.GoalsScreen
import com.moveup.app.ui.screens.HomeScreen
import com.moveup.app.ui.screens.ProgressScreen
import com.moveup.app.ui.screens.SettingsScreen
import com.moveup.app.ui.screens.WorkoutScreen
import com.moveup.app.ui.screens.WorkoutsScreen

private enum class Tab(val route: String, private val fr: String, private val en: String, val icon: ImageVector) {
    HOME("home", "Accueil", "Home", Icons.Outlined.Home),
    COACH("coach", "Coach", "Coach", Icons.Outlined.EmojiPeople),
    WORKOUTS("workouts", "Séances", "Workouts", Icons.Outlined.FitnessCenter),
    PROGRESS("progress", "Progrès", "Progress", Icons.AutoMirrored.Outlined.TrendingUp),
    GOALS("goals", "Objectifs", "Goals", Icons.Outlined.Flag);

    val label: String get() = tr(fr, en)
}

private const val WORKOUT = "workout/{id}"
private const val EXERCISE = "exercise/{id}"
private const val EXERCISES = "exercises"
private const val GOAL_EDIT = "goal-edit/{id}" // id = 0 : nouvel objectif
private const val SETTINGS = "settings"
private const val COACH_SESSION = "coach-session/{id}/{day}"
private const val ROUTINE_SESSION = "routine-session/{id}/{routine}"
private const val ROUTINE_EDIT = "routine-edit/{id}"

@Composable
fun MoveUpRoot(vm: MainViewModel) {
    val nav = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route

    // Tablette / paysage large : rail latéral + contenu sur 2 colonnes
    val isWide = LocalConfiguration.current.screenWidthDp >= 600
    val columns = if (isWide) 2 else 1
    val showChrome = route == null || Tab.entries.any { it.route == route }

    fun go(tab: Tab) = nav.navigateTab(tab.route)
    fun newWorkout() = vm.startWorkout { id -> nav.navigate("workout/$id") }
    fun startCoach(day: Int) = vm.startWorkout { id -> nav.navigate("coach-session/$id/$day") }
    fun startRoutine(routine: Long) = vm.startWorkout { id -> nav.navigate("routine-session/$id/$routine") }

    Row(Modifier.fillMaxSize()) {
        if (isWide && showChrome) {
            NavigationRail(
                header = {
                    ExtendedFloatingActionButton(
                        onClick = { newWorkout() },
                        icon = { Icon(Icons.Filled.Add, null) },
                        text = { Text(tr("Séance", "Workout")) },
                    )
                },
            ) {
                Tab.entries.forEach { tab ->
                    NavigationRailItem(
                        selected = route == tab.route,
                        onClick = { go(tab) },
                        icon = { Icon(tab.icon, null) },
                        label = { Text(tab.label) },
                    )
                }
                NavigationRailItem(
                    selected = false,
                    onClick = { nav.navigate(SETTINGS) },
                    icon = { Icon(Icons.Outlined.Settings, null) },
                    label = { Text(tr("Réglages", "Settings")) },
                )
            }
        }

        Scaffold(
            modifier = Modifier.weight(1f),
            snackbarHost = { SnackbarHost(snackbar) },
            containerColor = MaterialTheme.colorScheme.background,
            floatingActionButton = {
                // « + Séance » sur l'accueil et les séances, « + Objectif » sur les objectifs
                val fab = when (route) {
                    Tab.HOME.route, Tab.WORKOUTS.route -> if (isWide) null else tr("Séance", "Workout")
                    Tab.GOALS.route -> tr("Objectif", "Goal")
                    else -> null
                }
                AnimatedVisibility(fab != null, enter = scaleIn() + fadeIn(), exit = scaleOut() + fadeOut()) {
                    ExtendedFloatingActionButton(
                        onClick = { if (route == Tab.GOALS.route) nav.navigate("goal-edit/0") else newWorkout() },
                        icon = { Icon(Icons.Filled.Add, null) },
                        text = { Text(fab ?: "") },
                    )
                }
            },
            bottomBar = {
                AnimatedVisibility(
                    visible = !isWide && showChrome,
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut(),
                ) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        Tab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = route == tab.route,
                                onClick = { go(tab) },
                                icon = { Icon(tab.icon, null) },
                                label = { Text(tab.label, maxLines = 1) },
                            )
                        }
                    }
                }
            },
        ) { padding ->
            NavHost(
                navController = nav,
                startDestination = Tab.HOME.route,
                modifier = Modifier.padding(padding),
                enterTransition = { fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 24 } },
                exitTransition = { fadeOut(tween(160)) },
                popEnterTransition = { fadeIn(tween(220)) },
                popExitTransition = { fadeOut(tween(160)) },
            ) {
                composable(Tab.HOME.route) {
                    HomeScreen(
                        vm, columns,
                        onStart = { newWorkout() },
                        onCoach = { go(Tab.COACH) },
                        onStartCoach = { startCoach(it) },
                        onSettings = { nav.navigate(SETTINGS) },
                        onOpenWorkout = { nav.navigate("workout/$it") },
                        onOpenExercise = { nav.navigate("exercise/$it") },
                        onSeeAll = { go(Tab.WORKOUTS) },
                    )
                }
                composable(Tab.COACH.route) {
                    CoachScreen(
                        vm, columns,
                        onStartSession = { startCoach(it) },
                        onEditRoutine = { nav.navigate("routine-edit/$it") },
                        onStartRoutine = { startRoutine(it) },
                    )
                }
                composable(Tab.WORKOUTS.route) {
                    WorkoutsScreen(vm, columns, onOpen = { nav.navigate("workout/$it") })
                }
                composable(Tab.PROGRESS.route) {
                    ProgressScreen(
                        vm, columns,
                        onOpenExercise = { nav.navigate("exercise/$it") },
                        onManageExercises = { nav.navigate(EXERCISES) },
                    )
                }
                composable(Tab.GOALS.route) {
                    GoalsScreen(vm, columns, onOpen = { nav.navigate("goal-edit/$it") }, onCreate = { nav.navigate("goal-edit/0") })
                }
                composable(SETTINGS) {
                    SettingsScreen(vm, onBack = { nav.popBackStack() }, onManageExercises = { nav.navigate(EXERCISES) })
                }
                composable(
                    COACH_SESSION,
                    arguments = listOf(navArgument("id") { type = NavType.LongType }, navArgument("day") { type = NavType.IntType }),
                ) { entry ->
                    val id = entry.arguments?.getLong("id") ?: return@composable
                    val day = entry.arguments?.getInt("day") ?: 0
                    CoachSessionScreen(
                        vm, id, day, snackbar,
                        onBack = { nav.popBackStack() },
                        onFinish = { workoutId ->
                            nav.navigate("workout/$workoutId") { popUpTo(COACH_SESSION) { inclusive = true } }
                        },
                    )
                }
                composable(
                    ROUTINE_SESSION,
                    arguments = listOf(navArgument("id") { type = NavType.LongType }, navArgument("routine") { type = NavType.LongType }),
                ) { entry ->
                    val id = entry.arguments?.getLong("id") ?: return@composable
                    val routine = entry.arguments?.getLong("routine") ?: 0L
                    CoachSessionScreen(
                        vm, id, 0, snackbar, routineId = routine,
                        onBack = { nav.popBackStack() },
                        onFinish = { workoutId ->
                            nav.navigate("workout/$workoutId") { popUpTo(ROUTINE_SESSION) { inclusive = true } }
                        },
                    )
                }
                composable(ROUTINE_EDIT, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    val id = entry.arguments?.getLong("id") ?: 0L
                    RoutineEditorScreen(vm, id, onBack = { nav.popBackStack() })
                }
                composable(WORKOUT, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    val id = entry.arguments?.getLong("id") ?: return@composable
                    WorkoutScreen(
                        vm, id, snackbar,
                        onBack = { nav.popBackStack() },
                        onOpenExercise = { nav.navigate("exercise/$it") },
                    )
                }
                composable(EXERCISE, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    val id = entry.arguments?.getLong("id") ?: return@composable
                    ExerciseDetailScreen(vm, id, onBack = { nav.popBackStack() }, onOpenWorkout = { nav.navigate("workout/$it") })
                }
                composable(EXERCISES) {
                    ExercisesScreen(vm, onBack = { nav.popBackStack() }, onOpen = { nav.navigate("exercise/$it") })
                }
                composable(GOAL_EDIT, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    val id = entry.arguments?.getLong("id") ?: 0L
                    GoalEditorScreen(vm, goalId = id.takeIf { it != 0L }) { nav.popBackStack() }
                }
            }
        }
    }
}

private fun NavHostController.navigateTab(route: String) = navigate(route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}
