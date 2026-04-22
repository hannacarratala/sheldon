package com.sheldon.app.domain.model

enum class Difficulty(val label: String, val jsonKey: String, val levelIndex: Int) {
    EASY("Fácil",               "easy",     0),
    MEDIUM("Medio",             "medium",   1),
    HARD("Difícil",             "hard",     2),
    TRAINING("Entrenamiento",   "training", 0);  // uses easy operations (levelIndex = 0)

    companion object {
        fun fromKey(key: String): Difficulty =
            entries.firstOrNull { it.jsonKey == key } ?: EASY
    }
}
