package com.sheldon.app.ui.game

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sheldon.app.domain.model.AnswerOption
import com.sheldon.app.domain.model.Difficulty
import com.sheldon.app.ui.theme.*

@Composable
fun GameScreen(
    difficulty: Difficulty,
    playerName: String,
    seconds: Int,
    correctToLevelUp: Int,
    onFinished: (score: Int, total: Int, avgReactionMs: Long) -> Unit,
    onStop: () -> Unit,
    viewModel: GameViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showStopDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.startGame(playerName, difficulty, seconds, correctToLevelUp)
    }

    LaunchedEffect(state.phase) {
        if (state.phase == GamePhase.Finished) {
            val avgMs = if (state.reactionTimes.isEmpty()) 0L
                        else state.reactionTimes.sum() / state.reactionTimes.size
            onFinished(state.score, state.questionIndex, avgMs)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SheldonBg)
            .systemBarsPadding()
    ) {
        Column(
            modifier            = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            GameHeader(
                score         = state.score,
                timeRemaining = state.timeRemaining,
                maxTime       = state.maxTime,
                difficulty    = state.difficulty,
                lives         = state.lives,
                isTraining    = state.isTrainingMode,
                onStop        = { showStopDialog = true }
            )

            Box(
                modifier         = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                when (val phase = state.phase) {
                    is GamePhase.LevelUp -> LevelUpBanner(phase.newDifficulty)
                    else -> {
                        val feedbackPhase = phase as? GamePhase.Feedback
                        OperationCard(
                            expression = state.currentOperation?.expression ?: "",
                            difficulty = state.difficulty,
                            isTrap     = state.currentOperation?.isTrap == true,
                            trapResult = if (feedbackPhase?.isTrap == true) feedbackPhase.wasCorrect else null
                        )
                    }
                }
            }

            AnswerGrid(
                options    = state.answerOptions,
                phase      = state.phase,
                onSelected = viewModel::onAnswerSelected,
                modifier   = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.5f)
            )
        }
    }

    if (showStopDialog) {
        StopConfirmDialog(
            isTraining = state.isTrainingMode,
            onConfirm  = {
                showStopDialog = false
                viewModel.stopGame()
                onStop()
            },
            onDismiss  = { showStopDialog = false }
        )
    }
}

@Composable
private fun GameHeader(
    score: Int,
    timeRemaining: Int,
    maxTime: Int,
    difficulty: Difficulty,
    lives: Int,
    isTraining: Boolean,
    onStop: () -> Unit
) {
    val difficultyColor = when (difficulty) {
        Difficulty.EASY     -> SheldonGreen
        Difficulty.MEDIUM   -> SheldonYellow
        Difficulty.HARD     -> SheldonRed
        Difficulty.TRAINING -> SheldonBlue
    }

    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        IconButton(onClick = onStop) {
            Icon(
                imageVector        = Icons.Filled.Close,
                contentDescription = "Detener partida",
                tint               = SheldonGray,
                modifier           = Modifier.size(26.dp)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text       = difficulty.label,
                fontSize   = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color      = difficultyColor
            )
            if (isTraining) {
                Text(
                    text     = "Entrenamiento",
                    fontSize = 11.sp,
                    color    = SheldonBlue
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(GameViewModel.MAX_LIVES) { i ->
                    val alive = i < lives
                    Icon(
                        imageVector        = if (alive) Icons.Filled.Favorite
                                            else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint               = if (alive) SheldonRed else SheldonRed.copy(alpha = 0.25f),
                        modifier           = Modifier.size(20.dp)
                    )
                }
            }
        }

        Row(
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text       = "$score",
                fontSize   = 20.sp,
                fontWeight = FontWeight.Bold,
                color      = SheldonText
            )

            Box(contentAlignment = Alignment.Center) {
                val progress   = if (maxTime > 0) timeRemaining / maxTime.toFloat() else 0f
                val trackColor = when {
                    progress > 0.6f -> SheldonGreen
                    progress > 0.3f -> SheldonYellow
                    else            -> SheldonRed
                }
                CircularProgressIndicator(
                    progress    = { progress },
                    color       = trackColor,
                    trackColor  = trackColor.copy(alpha = 0.2f),
                    strokeWidth = 5.dp,
                    modifier    = Modifier.size(52.dp)
                )
                Text(
                    text       = "$timeRemaining",
                    fontSize   = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color      = SheldonText
                )
            }
        }
    }
}

@Composable
private fun OperationCard(
    expression: String,
    difficulty: Difficulty,
    isTrap: Boolean = false,
    trapResult: Boolean? = null
) {
    val baseAccent = when (difficulty) {
        Difficulty.EASY     -> SheldonGreen
        Difficulty.MEDIUM   -> SheldonYellow
        Difficulty.HARD     -> SheldonRed
        Difficulty.TRAINING -> SheldonBlue
    }
    val borderColor = when {
        trapResult == true  -> SheldonGreen
        trapResult == false -> SheldonRed
        isTrap              -> SheldonYellow
        else                -> baseAccent
    }
    val bgColor = when {
        trapResult == true  -> SheldonGreen.copy(alpha = 0.08f)
        trapResult == false -> SheldonRed.copy(alpha = 0.08f)
        isTrap              -> SheldonYellow.copy(alpha = 0.06f)
        else                -> SheldonBg
    }

    Box(
        modifier = Modifier
            .fillMaxWidth(0.88f)
            .shadow(6.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(2.dp, borderColor, RoundedCornerShape(20.dp))
            .padding(vertical = 28.dp, horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text       = expression,
            fontSize   = 54.sp,
            fontWeight = FontWeight.ExtraBold,
            color      = SheldonText,
            textAlign  = TextAlign.Center
        )
    }
}

@Composable
private fun LevelUpBanner(newDifficulty: Difficulty) {
    val color = when (newDifficulty) {
        Difficulty.EASY     -> SheldonGreen
        Difficulty.MEDIUM   -> SheldonYellow
        Difficulty.HARD     -> SheldonRed
        Difficulty.TRAINING -> SheldonBlue
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text       = "Nivel superado",
            fontSize   = 22.sp,
            fontWeight = FontWeight.Bold,
            color      = SheldonGray
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text       = newDifficulty.label,
            fontSize   = 40.sp,
            fontWeight = FontWeight.ExtraBold,
            color      = color,
            textAlign  = TextAlign.Center
        )
    }
}

private val buttonColors = listOf(SheldonBlue, SheldonYellow, SheldonRed, SheldonGreen)

@Composable
private fun AnswerGrid(
    options: List<AnswerOption>,
    phase: GamePhase,
    onSelected: (AnswerOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val isInteractive = phase == GamePhase.Question

    Column(
        modifier            = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        options.chunked(2).forEachIndexed { rowIdx, row ->
            Row(
                modifier              = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEachIndexed { colIdx, option ->
                    val baseColor   = buttonColors[(rowIdx * 2 + colIdx) % buttonColors.size]
                    val targetColor = when (val p = phase) {
                        is GamePhase.Feedback -> when {
                            p.isTrap && p.wasCorrect  -> baseColor.copy(alpha = 0.25f)
                            p.isTrap && !p.wasCorrect -> SheldonRed.copy(alpha = 0.45f)
                            option.isCorrect          -> SheldonGreen
                            else                      -> SheldonRed.copy(alpha = 0.35f)
                        }
                        else -> baseColor
                    }
                    val animatedColor by animateColorAsState(
                        targetValue   = targetColor,
                        animationSpec = tween(300),
                        label         = "answer_color"
                    )
                    Button(
                        onClick   = { if (isInteractive) onSelected(option) },
                        modifier  = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        colors    = ButtonDefaults.buttonColors(containerColor = animatedColor),
                        shape     = RoundedCornerShape(18.dp),
                        enabled   = isInteractive,
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Text(
                            text       = "${option.value}",
                            fontSize   = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color      = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StopConfirmDialog(
    isTraining: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = SheldonBg,
        title = {
            Text("Detener partida", fontWeight = FontWeight.Bold, color = SheldonText)
        },
        text = {
            val msg = if (isTraining)
                "Estás en modo Entrenamiento. El puntaje no se guarda. ¿Querés volver al menú?"
            else
                "Se guardará el puntaje actual. ¿Querés volver al menú?"
            Text(msg, color = SheldonText)
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Salir", color = SheldonRed, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Continuar", color = SheldonBlue, fontWeight = FontWeight.Bold)
            }
        }
    )
}
