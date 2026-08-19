package com.codtrack.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.codtrack.app.di.AppModule
import com.codtrack.app.ui.screens.analytics.AnalyticsScreen
import com.codtrack.app.ui.screens.analytics.AnalyticsViewModel
import com.codtrack.app.ui.screens.auth.AuthViewModel
import com.codtrack.app.ui.screens.auth.LoginScreen
import com.codtrack.app.ui.screens.auth.SignupScreen
import com.codtrack.app.ui.screens.dashboard.DashboardScreen
import com.codtrack.app.ui.screens.dashboard.DashboardViewModel
import com.codtrack.app.ui.screens.problems.ProblemDetailScreen
import com.codtrack.app.ui.screens.problems.ProblemDetailViewModel
import com.codtrack.app.ui.screens.problems.ProblemListScreen
import com.codtrack.app.ui.screens.problems.ProblemListViewModel
import com.codtrack.app.ui.screens.revision.RevisionScreen
import com.codtrack.app.ui.screens.revision.RevisionViewModel

@Composable
fun AppNavGraph(
    appModule: AppModule,
    startDestination: String
) {
    val rootNavController = rememberNavController()

    NavHost(
        navController = rootNavController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            val authViewModel = remember { AuthViewModel(appModule.authRepository) }
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    rootNavController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToSignup = {
                    rootNavController.navigate(Screen.Signup.route)
                }
            )
        }

        composable(Screen.Signup.route) {
            val authViewModel = remember { AuthViewModel(appModule.authRepository) }
            SignupScreen(
                viewModel = authViewModel,
                onSignupSuccess = {
                    rootNavController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Signup.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    rootNavController.popBackStack()
                }
            )
        }

        composable(Screen.Main.route) {
            MainContainerScreen(
                appModule = appModule,
                onNavigateToProblemDetail = { problemId ->
                    rootNavController.navigate(Screen.ProblemDetail.createRoute(problemId))
                }
            )
        }

        composable(
            route = Screen.ProblemDetail.route,
            arguments = listOf(navArgument("problemId") { type = NavType.IntType })
        ) { backStackEntry ->
            val problemId = backStackEntry.arguments?.getInt("problemId") ?: 1
            val detailViewModel = remember(problemId) {
                ProblemDetailViewModel(problemId, appModule.problemRepository)
            }
            ProblemDetailScreen(
                viewModel = detailViewModel,
                onNavigateBack = { rootNavController.popBackStack() }
            )
        }
    }
}

@Composable
fun MainContainerScreen(
    appModule: AppModule,
    onNavigateToProblemDetail: (Int) -> Unit
) {
    val bottomNavController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                BottomNavDestination.entries.forEach { destination ->
                    val selected = currentDestination?.hierarchy?.any {
                        it.route == destination.route
                    } == true

                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = destination.label
                            )
                        },
                        label = { Text(destination.label) },
                        selected = selected,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        onClick = {
                            bottomNavController.navigate(destination.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = BottomNavDestination.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomNavDestination.Dashboard.route) {
                val dashboardViewModel = remember {
                    DashboardViewModel(
                        appModule.authRepository,
                        appModule.analyticsRepository,
                        appModule.revisionRepository
                    )
                }
                DashboardScreen(
                    viewModel = dashboardViewModel,
                    onNavigateToProblem = onNavigateToProblemDetail,
                    onNavigateToLibrary = {
                        bottomNavController.navigate(BottomNavDestination.Problems.route) {
                            popUpTo(bottomNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToRevision = {
                        bottomNavController.navigate(BottomNavDestination.Revision.route) {
                            popUpTo(bottomNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(BottomNavDestination.Problems.route) {
                val problemListViewModel = remember {
                    ProblemListViewModel(appModule.problemRepository)
                }
                ProblemListScreen(
                    viewModel = problemListViewModel,
                    onProblemClick = onNavigateToProblemDetail
                )
            }

            composable(BottomNavDestination.Revision.route) {
                val revisionViewModel = remember {
                    RevisionViewModel(appModule.revisionRepository)
                }
                RevisionScreen(
                    viewModel = revisionViewModel,
                    onProblemClick = onNavigateToProblemDetail
                )
            }

            composable(BottomNavDestination.Analytics.route) {
                val analyticsViewModel = remember {
                    AnalyticsViewModel(appModule.analyticsRepository)
                }
                AnalyticsScreen(
                    viewModel = analyticsViewModel
                )
            }
        }
    }
}
