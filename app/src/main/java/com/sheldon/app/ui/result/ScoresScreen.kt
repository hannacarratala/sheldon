package com.sheldon.app.ui.result

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
fun ScoresScreen(
    onBack: () -> Unit,
    viewModel: ResultViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.loadScores() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SheldonBg)
            .systemBarsPadding()
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector        = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint               = SheldonText,
                    modifier           = Modifier.size(26.dp)
                )
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text       = "Tabla de Puntajes",
                fontSize   = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color      = SheldonText
            )
        }

        if (state.isLoading) {
            Box(
                modifier         = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = SheldonBlue)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Difficulty.entries
                    .filter { it != Difficulty.TRAINING }
                    .forEach { diff ->
                        ScoreCard(
                            title  = diff.label,
                            scores = state.topScores[diff] ?: emptyList(),
                            color  = when (diff) {
                                Difficulty.EASY   -> SheldonGreen
                                Difficulty.MEDIUM -> SheldonYellow
                                else              -> SheldonRed
                            }
                        )
                    }
            }
        }
    }
}

@Composable
private fun ScoreCard(title: String, scores: List<Score>, color: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(2.dp, color, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Text(
            text       = title,
            fontWeight = FontWeight.ExtraBold,
            color      = color,
            fontSize   = 18.sp
        )
        Spacer(Modifier.height(10.dp))
        if (scores.isEmpty()) {
            Text("Sin partidas registradas", color = SheldonGray, fontSize = 15.sp)
        } else {
            scores.take(5).forEachIndexed { i, s ->
                if (i > 0) Spacer(Modifier.height(6.dp))
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text(
                        text     = "${i + 1}. ${s.playerName}",
                        fontSize = 18.sp,
                        color    = SheldonText
                    )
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
