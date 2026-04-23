package com.sheldon.app.ui.result

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sheldon.app.domain.model.Difficulty
import com.sheldon.app.domain.model.Score
import com.sheldon.app.ui.theme.*

@Composable
fun ResultScreen(
    difficulty: Difficulty,
    playerName: String,
    score: Int,
    total: Int,
    avgReactionMs: Long,
    onHome: () -> Unit,
    viewModel: ResultViewModel = hiltViewModel()
) {
    val state      by viewModel.uiState.collectAsStateWithLifecycle()
    val isTraining  = difficulty == Difficulty.TRAINING
    val accentColor = when (difficulty) {
        Difficulty.EASY     -> SheldonGreen
        Difficulty.MEDIUM   -> SheldonYellow
        Difficulty.HARD     -> SheldonRed
        Difficulty.TRAINING -> SheldonBlue
    }

    LaunchedEffect(Unit) {
        if (!isTraining) viewModel.loadScores()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SheldonBg)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text       = if (isTraining) "Entrenamiento Finalizado" else "Partida Finalizada",
                fontSize   = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color      = SheldonText
            )
            Spacer(Modifier.height(6.dp))
            Text(playerName, fontSize = 16.sp, color = SheldonGray)
            Spacer(Modifier.height(10.dp))
            Text(
                text       = "$score",
                fontSize   = 54.sp,
                fontWeight = FontWeight.ExtraBold,
                color      = accentColor
            )
            Spacer(Modifier.height(6.dp))
            val avgSec = "%.1f".format(avgReactionMs / 1000.0)
            Text(
                text       = "Tiempo de reacción promedio: ${avgSec}s",
                fontSize   = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color      = SheldonGray
            )
            if (isTraining) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text     = "El puntaje no fue registrado en la tabla",
                    fontSize = 13.sp,
                    color    = SheldonBlue
                )
            }
        }

        if (isTraining) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, SheldonBlue, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text      = "¡Seguí practicando para mejorar tu tiempo de reacción!",
                    fontSize  = 15.sp,
                    color     = SheldonText
                )
            }
        } else {
            if (state.isLoading) {
                CircularProgressIndicator(color = SheldonBlue)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Difficulty.entries
                        .filter { it != Difficulty.TRAINING }
                        .forEach { diff ->
                            RankingCard(
                                title       = diff.label,
                                scores      = state.topScores[diff] ?: emptyList(),
                                color       = when (diff) {
                                    Difficulty.EASY   -> SheldonGreen
                                    Difficulty.MEDIUM -> SheldonYellow
                                    else              -> SheldonRed
                                },
                                highlighted = diff == difficulty
                            )
                        }
                }
            }
        }

        Button(
            onClick  = onHome,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SheldonBlue),
            shape  = RoundedCornerShape(14.dp)
        ) {
            Text(
                "Volver al inicio",
                fontSize   = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color      = Color.White
            )
        }
    }
}

@Composable
private fun RankingCard(
    title: String,
    scores: List<Score>,
    color: Color,
    highlighted: Boolean
) {
    val borderWidth = if (highlighted) 2.dp else 1.dp
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(borderWidth, color, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(
            text       = title,
            fontWeight = FontWeight.Bold,
            color      = color,
            fontSize   = 15.sp
        )
        Spacer(Modifier.height(6.dp))
        if (scores.isEmpty()) {
            Text("Sin partidas registradas", color = SheldonGray, fontSize = 13.sp)
        } else {
            scores.take(5).forEachIndexed { i, s ->
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text("${i + 1}. ${s.playerName}", fontSize = 18.sp, color = SheldonText)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        if (s.avgReactionMs > 0) {
                            Text(
                                text     = "${"%.1f".format(s.avgReactionMs / 1000.0)}s",
                                fontSize = 16.sp,
                                color    = SheldonGray
                            )
                        }
                        Text(
                            text       = "${s.points}",
                            fontSize   = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color      = color
                        )
                    }
                }
            }
        }
    }
}
