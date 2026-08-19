package com.codtrack.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Signup : Screen("signup")
    object Main : Screen("main")
    object ProblemDetail : Screen("problem_detail/{problemId}") {
        fun createRoute(problemId: Int) = "problem_detail/$problemId"
    }
}

enum class BottomNavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    Dashboard("dashboard", "Home", Icons.Default.Home),
    Problems("problems", "Problems", Icons.Default.MenuBook),
    Revision("revision", "Revision", Icons.Default.Refresh),
    Analytics("analytics", "Analytics", Icons.Default.BarChart)
}
