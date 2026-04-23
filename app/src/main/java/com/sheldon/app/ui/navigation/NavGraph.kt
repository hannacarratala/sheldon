package com.sheldon.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.sheldon.app.domain.model.Difficulty
import com.sheldon.app.ui.config.ConfigScreen
import com.sheldon.app.ui.game.GameScreen
import com.sheldon.app.ui.home.HomeScreen
import com.sheldon.app.ui.result.ResultScreen
import com.sheldon.app.ui.result.ScoresScreen

@Composable
fun SheldonNavGraph(navController: NavHostController) {
    NavHost(
        navController    = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onDifficultySelected = { difficulty ->
                    navController.navigate(Screen.Config.route(difficulty))
                },
                onViewScores = {
                    navController.navigate(Screen.Scores.route)
                }
            )
        }

        composable(Screen.Scores.route) {
            ScoresScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Config.route) { back ->
            val difficulty = Difficulty.fromKey(
                back.arguments?.getString("difficulty") ?: "easy"
            )
            ConfigScreen(
                difficulty = difficulty,
                onStart    = { player, seconds, correctToLevelUp ->
                    navController.navigate(
                        Screen.Game.route(difficulty, player, seconds, correctToLevelUp)
                    )
                },
                onBack     = { navController.popBackStack() }
            )
        }

        composable(Screen.Game.route) { back ->
            val args            = back.arguments!!
            val difficulty      = Difficulty.fromKey(args.getString("difficulty") ?: "easy")
            val player          = args.getString("player") ?: "Jugador"
            val seconds         = args.getString("seconds")?.toIntOrNull() ?: 10
            val correctToLevelUp = args.getString("correctToLevelUp")?.toIntOrNull() ?: 5

            GameScreen(
                difficulty       = difficulty,
                playerName       = player,
                seconds          = seconds,
                correctToLevelUp = correctToLevelUp,
                onFinished       = { score, total, avgReactionMs ->
                    navController.navigate(
                        Screen.Result.route(difficulty, player, score, total, avgReactionMs)
                    ) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onStop = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Result.route) { back ->
            val args          = back.arguments!!
            val difficulty    = Difficulty.fromKey(args.getString("difficulty") ?: "easy")
            val player        = args.getString("player") ?: "Jugador"
            val score         = args.getString("score")?.toIntOrNull() ?: 0
            val total         = args.getString("total")?.toIntOrNull() ?: 0
            val avgReactionMs = args.getString("avgReactionMs")?.toLongOrNull() ?: 0L

            ResultScreen(
                difficulty    = difficulty,
                playerName    = player,
                score         = score,
                total         = total,
                avgReactionMs = avgReactionMs,
                onHome        = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
