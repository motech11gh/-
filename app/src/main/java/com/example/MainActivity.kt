package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.JuzQuizViewModel
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.TestSetupScreen
import com.example.ui.theme.JuzQuizTheme

private const val ROUTE_HOME = "home"
private const val ROUTE_HISTORY = "history"
private const val ROUTE_SETUP = "setup"
private const val ROUTE_QUIZ = "quiz"
private const val ROUTE_RESULTS = "results"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JuzQuizTheme {
                JuzQuizApp()
            }
        }
    }
}

@Composable
fun JuzQuizApp(
    viewModel: JuzQuizViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute == ROUTE_HOME || currentRoute == ROUTE_HISTORY

    val selectedJuz by viewModel.selectedJuz.collectAsStateWithLifecycle()
    val cachedJuzNumbers by viewModel.cachedJuzNumbers.collectAsStateWithLifecycle()
    val downloadingJuz by viewModel.downloadingJuz.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val previewState by viewModel.previewState.collectAsStateWithLifecycle()
    val quizConfig by viewModel.quizConfig.collectAsStateWithLifecycle()
    val quizSession by viewModel.quizSession.collectAsStateWithLifecycle()
    val lastResult by viewModel.lastResult.collectAsStateWithLifecycle()
    val history by viewModel.quizHistory.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 3.dp,
                ) {
                    val dest = backStackEntry?.destination
                    NavigationBarItem(
                        selected = dest?.hierarchy?.any { it.route == ROUTE_HOME } == true,
                        onClick = {
                            navController.navigate(ROUTE_HOME) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == ROUTE_HOME) {
                                    Icons.Filled.MenuBook
                                } else {
                                    Icons.Outlined.MenuBook
                                },
                                contentDescription = stringResource(R.string.nav_juz),
                            )
                        },
                        label = { Text(stringResource(R.string.nav_juz)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                        modifier = Modifier.testTag("nav_juz"),
                    )
                    NavigationBarItem(
                        selected = dest?.hierarchy?.any { it.route == ROUTE_HISTORY } == true,
                        onClick = {
                            navController.navigate(ROUTE_HISTORY) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == ROUTE_HISTORY) {
                                    Icons.Filled.History
                                } else {
                                    Icons.Outlined.History
                                },
                                contentDescription = stringResource(R.string.nav_history),
                            )
                        },
                        label = { Text(stringResource(R.string.nav_history)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                        modifier = Modifier.testTag("nav_history"),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            NavHost(
                navController = navController,
                startDestination = ROUTE_HOME,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
            ) {
                composable(ROUTE_HOME) {
                    HomeScreen(
                        selectedJuz = selectedJuz,
                        cachedJuzNumbers = cachedJuzNumbers,
                        downloadingJuz = downloadingJuz,
                        searchQuery = searchQuery,
                        previewState = previewState,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onToggleJuz = viewModel::toggleJuz,
                        onApplyPreset = viewModel::applyPreset,
                        onClearSelection = viewModel::clearSelection,
                        onOpenPreview = viewModel::openJuzPreview,
                        onDismissPreview = viewModel::dismissJuzPreview,
                        onDownloadOffline = viewModel::downloadJuzForOffline,
                        onRemoveOffline = viewModel::removeOfflineJuz,
                        onConfigureTest = { navController.navigate(ROUTE_SETUP) },
                        onQuickStartTest = {
                            navController.navigate(ROUTE_QUIZ)
                            viewModel.generateAndStartQuiz()
                        },
                    )
                }

                composable(ROUTE_HISTORY) {
                    HistoryScreen(
                        attempts = history,
                        onReplayAttempt = { attempt ->
                            viewModel.replayFromHistory(attempt) {
                                navController.navigate(ROUTE_QUIZ)
                            }
                        },
                        onDeleteAttempt = viewModel::deleteHistoryItem,
                        onClearHistory = viewModel::clearHistory,
                        onExploreJuz = {
                            navController.navigate(ROUTE_HOME) {
                                popUpTo(ROUTE_HOME) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable(ROUTE_SETUP) {
                    TestSetupScreen(
                        config = quizConfig,
                        selectedJuz = selectedJuz,
                        cachedJuzNumbers = cachedJuzNumbers,
                        onBack = { navController.popBackStack() },
                        onSelectQuestionCount = viewModel::setQuestionCount,
                        onSelectDifficulty = viewModel::setDifficulty,
                        onToggleQuestionType = viewModel::toggleQuestionType,
                        onGenerateTest = {
                            navController.navigate(ROUTE_QUIZ) {
                                popUpTo(ROUTE_HOME) { inclusive = false }
                            }
                            viewModel.generateAndStartQuiz()
                        },
                    )
                }

                composable(ROUTE_QUIZ) {
                    QuizScreen(
                        sessionState = quizSession,
                        onSelectAnswer = viewModel::selectAnswer,
                        onToggleTranslation = viewModel::toggleTranslationHint,
                        onNextOrFinish = {
                            viewModel.nextQuestionOrFinish {
                                navController.navigate(ROUTE_RESULTS) {
                                    popUpTo(ROUTE_HOME) { inclusive = false }
                                }
                            }
                        },
                        onRetry = { viewModel.generateAndStartQuiz() },
                        onExit = {
                            viewModel.resetQuizSession()
                            navController.popBackStack(ROUTE_HOME, inclusive = false)
                        },
                    )
                }

                composable(ROUTE_RESULTS) {
                    val result = lastResult
                    if (result != null) {
                        ResultsScreen(
                            result = result,
                            onRetakeMissed = {
                                viewModel.retakeMissed {
                                    navController.navigate(ROUTE_QUIZ) {
                                        popUpTo(ROUTE_HOME) { inclusive = false }
                                    }
                                }
                            },
                            onNewTest = {
                                navController.navigate(ROUTE_SETUP) {
                                    popUpTo(ROUTE_HOME) { inclusive = false }
                                }
                            },
                            onBackHome = {
                                viewModel.resetQuizSession()
                                navController.popBackStack(ROUTE_HOME, inclusive = false)
                            },
                        )
                    } else {
                        LaunchedEffect(Unit) {
                            navController.popBackStack(ROUTE_HOME, inclusive = false)
                        }
                    }
                }
            }
        }
    }
}
