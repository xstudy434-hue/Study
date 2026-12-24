package com.example.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.ExamsScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.HomeworkScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.TimetableScreen

object StudyXRoutes {
    const val HOME = "home"
    const val TIMETABLE = "timetable"
    const val HOMEWORK = "homework"
    const val NOTES = "notes"
    const val EXAMS = "exams"
    const val REMINDERS = "reminders"
    const val PROFILE = "profile"
}

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topLevelDestinations = listOf(
    TopLevelDestination(StudyXRoutes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    TopLevelDestination(StudyXRoutes.TIMETABLE, "Timetable", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    TopLevelDestination(StudyXRoutes.HOMEWORK, "Tasks", Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle),
    TopLevelDestination(StudyXRoutes.NOTES, "Notes", Icons.Rounded.Description, Icons.Outlined.Description),
    TopLevelDestination(StudyXRoutes.EXAMS, "Exams", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook)
)

@Composable
fun StudyXApp(
    uiState: StudyXUiState,
    viewModel: StudyXViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: StudyXRoutes.HOME
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val navigateTo: (String) -> Unit = { route ->
        if (route in topLevelDestinations.map { it.route }) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        } else {
            navController.navigate(route) { launchSingleTop = true }
        }
    }

    val showChrome = currentRoute in topLevelDestinations.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showChrome && !useRail) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp,
                        shadowElevation = 6.dp
                    ) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars,
                            tonalElevation = 0.dp
                        ) {
                            topLevelDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = StudyXRoutes.HOME,
                    modifier = Modifier.weight(1f),
                    enterTransition = { fadeIn(tween(180)) },
                    exitTransition = { fadeOut(tween(140)) },
                    popEnterTransition = { EnterTransition.None + fadeIn(tween(160)) },
                    popExitTransition = { ExitTransition.None + fadeOut(tween(140)) }
                ) {
                    composable(StudyXRoutes.HOME) {
                        HomeDashboardScreen(
                            uiState = uiState,
                            onNavigateTimetable = { navigateTo(StudyXRoutes.TIMETABLE) },
                            onNavigateHomework = { navigateTo(StudyXRoutes.HOMEWORK) },
                            onNavigateNotes = { navigateTo(StudyXRoutes.NOTES) },
                            onNavigateReminders = { navigateTo(StudyXRoutes.REMINDERS) },
                            onNavigateExams = { navigateTo(StudyXRoutes.EXAMS) },
                            onNavigateProfile = { navigateTo(StudyXRoutes.PROFILE) },
                            onToggleHomework = viewModel::toggleHomework
                        )
                    }
                    composable(StudyXRoutes.TIMETABLE) {
                        TimetableScreen(
                            entries = uiState.timetable,
                            onSave = viewModel::saveTimetable,
                            onDelete = viewModel::deleteTimetable
                        )
                    }
                    composable(StudyXRoutes.HOMEWORK) {
                        HomeworkScreen(
                            tasks = uiState.homework,
                            onSave = viewModel::saveHomework,
                            onToggleCompleted = viewModel::toggleHomework,
                            onDelete = viewModel::deleteHomework
                        )
                    }
                    composable(StudyXRoutes.NOTES) {
                        NotesScreen(
                            notes = uiState.notes,
                            onSave = viewModel::saveNote,
                            onTogglePin = viewModel::toggleNotePinned,
                            onDelete = viewModel::deleteNote
                        )
                    }
                    composable(StudyXRoutes.EXAMS) {
                        ExamsScreen(
                            exams = uiState.exams,
                            onSave = viewModel::saveExam,
                            onDelete = viewModel::deleteExam
                        )
                    }
                    composable(StudyXRoutes.REMINDERS) {
                        RemindersScreen(
                            reminders = uiState.reminders,
                            onBack = { navController.popBackStack() },
                            onSave = viewModel::saveReminder,
                            onToggleCompleted = viewModel::toggleReminder,
                            onDelete = viewModel::deleteReminder
                        )
                    }
                    composable(StudyXRoutes.PROFILE) {
                        ProfileSettingsScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onUpdateProfile = viewModel::updateProfile,
                            onThemeModeChange = viewModel::updateThemeMode,
                            onAccentChange = viewModel::updateAccent,
                            onNotificationsChange = viewModel::updateNotifications,
                            onSoundChange = viewModel::updateSound,
                            onCompactCardsChange = viewModel::updateCompactCards,
                            onClearCompletedHomework = viewModel::clearCompletedHomework,
                            onResetSampleData = viewModel::resetSampleData
                        )
                    }
                }
            }
        }
    }
}
