package com.sheldon.app.ui.config

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sheldon.app.domain.model.Difficulty
import com.sheldon.app.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun ConfigScreen(
    difficulty: Difficulty,
    onStart: (playerName: String, seconds: Int, correctToLevelUp: Int) -> Unit,
    onBack: () -> Unit
) {
    val defaultSeconds = when (difficulty) {
        Difficulty.EASY     -> 20f
        Difficulty.MEDIUM   -> 15f
        Difficulty.HARD     -> 10f
        Difficulty.TRAINING -> 20f
    }

    var playerName       by remember { mutableStateOf("") }
    var sliderValue      by remember { mutableFloatStateOf(defaultSeconds) }
    var iterationsValue  by remember { mutableFloatStateOf(20f) }
    val seconds          = sliderValue.roundToInt()
    val correctToLevelUp = iterationsValue.roundToInt()

    val accentColor = when (difficulty) {
        Difficulty.EASY     -> SheldonGreen
        Difficulty.MEDIUM   -> SheldonYellow
        Difficulty.HARD     -> SheldonRed
        Difficulty.TRAINING -> SheldonBlue
    }

    val canLevelUp = difficulty != Difficulty.HARD

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SheldonBg)
            .systemBarsPadding()
            .padding(horizontal = 28.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(32.dp))

        Column(verticalArrangement = Arrangement.spacedBy(28.dp)) {
            Column {
                Text(
                    text       = difficulty.label,
                    fontSize   = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color      = accentColor
                )
                if (difficulty == Difficulty.TRAINING) {
                    Text(
                        text     = "El puntaje no se registrará",
                        fontSize = 13.sp,
                        color    = SheldonGray
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Nombre del jugador", fontSize = 14.sp, color = SheldonGray)
                OutlinedTextField(
                    value         = playerName,
                    onValueChange = { playerName = it },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true,
                    placeholder   = { Text("Ingresa tu nombre") },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction      = ImeAction.Done
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = accentColor,
                        unfocusedBorderColor = SheldonGray
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text("Tiempo por pregunta", fontSize = 14.sp, color = SheldonGray)
                    Text(
                        text       = "$seconds seg",
                        fontSize   = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color      = accentColor
                    )
                }
                Slider(
                    value         = sliderValue,
                    onValueChange = { sliderValue = it },
                    valueRange    = 1f..30f,
                    steps         = 28,
                    colors        = SliderDefaults.colors(
                        thumbColor         = accentColor,
                        activeTrackColor   = accentColor,
                        inactiveTrackColor = accentColor.copy(alpha = 0.3f)
                    )
                )
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("1 seg", fontSize = 12.sp, color = SheldonGray)
                    Text("30 seg", fontSize = 12.sp, color = SheldonGray)
                }
            }

            if (canLevelUp) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Text("Aciertos para subir de nivel", fontSize = 14.sp, color = SheldonGray)
                        Text(
                            text       = "$correctToLevelUp",
                            fontSize   = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color      = accentColor
                        )
                    }
                    Slider(
                        value         = iterationsValue,
                        onValueChange = { iterationsValue = it },
                        valueRange    = 3f..20f,
                        steps         = 16,
                        colors        = SliderDefaults.colors(
                            thumbColor         = accentColor,
                            activeTrackColor   = accentColor,
                            inactiveTrackColor = accentColor.copy(alpha = 0.3f)
                        )
                    )
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("3", fontSize = 12.sp, color = SheldonGray)
                        Text("20", fontSize = 12.sp, color = SheldonGray)
                    }
                }
            }
        }

        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick  = onBack,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape  = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SheldonText)
            ) {
                Text("Volver", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick  = {
                    onStart(
                        playerName.ifBlank { "Jugador" },
                        seconds,
                        if (canLevelUp) correctToLevelUp else 5
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                shape  = RoundedCornerShape(14.dp)
            ) {
                Text("Comenzar", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }
        }
    }
}
