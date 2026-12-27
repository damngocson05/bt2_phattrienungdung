package com.gonhanh.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gonhanh.app.data.repository.TypingRepository
import com.gonhanh.app.ui.history.HistoryScreen
import com.gonhanh.app.ui.home.HomeScreen
import com.gonhanh.app.ui.practice.PracticeScreen
import com.gonhanh.app.ui.result.ResultScreen

object Routes {
    const val HOME = "home"
    const val PRACTICE = "practice"
    const val RESULT = "result"
    const val HISTORY = "history"
}

@Composable
fun GoNhanhNavGraph(
    repository: TypingRepository,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                repository = repository,
                onStartPractice = {
                    navController.navigate(Routes.PRACTICE)
                },
                onOpenHistory = {
                    navController.navigate(Routes.HISTORY)
                }
            )
        }

        composable(Routes.PRACTICE) {
            PracticeScreen(
                repository = repository,
                onFinished = {
                    navController.navigate(Routes.RESULT) {
                        popUpTo(Routes.PRACTICE) { inclusive = true }
                    }
                },
                onExit = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.RESULT) {
            ResultScreen(
                repository = repository,
                onRetry = {
                    navController.navigate(Routes.PRACTICE) {
                        popUpTo(Routes.RESULT) { inclusive = true }
                    }
                },
                onBackHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }

        composable(Routes.HISTORY) {
            HistoryScreen(
                repository = repository,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
