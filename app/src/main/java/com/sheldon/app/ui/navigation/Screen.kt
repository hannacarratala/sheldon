package com.sheldon.app.ui.navigation

import com.sheldon.app.domain.model.Difficulty

sealed class Screen(val route: String) {
    data object Home : Screen("home")

    data object Config : Screen("config/{difficulty}") {
        fun route(d: Difficulty) = "config/${d.jsonKey}"
    }

    data object Game : Screen("game/{difficulty}/{player}/{seconds}/{correctToLevelUp}") {
        fun route(d: Difficulty, player: String, seconds: Int, correctToLevelUp: Int) =
            "game/${d.jsonKey}/${player.ifBlank { "Jugador" }}/$seconds/$correctToLevelUp"
    }

    data object Result : Screen("result/{difficulty}/{player}/{score}/{total}/{avgReactionMs}") {
        fun route(d: Difficulty, player: String, score: Int, total: Int, avgReactionMs: Long) =
            "result/${d.jsonKey}/$player/$score/$total/$avgReactionMs"
    }

    data object Scores : Screen("scores")
}
