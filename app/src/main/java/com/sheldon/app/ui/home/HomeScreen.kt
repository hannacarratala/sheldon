package com.sheldon.app.ui.home

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sheldon.app.R
import com.sheldon.app.domain.model.Difficulty
import com.sheldon.app.ui.theme.*

@Composable
fun HomeScreen(
    onDifficultySelected: (Difficulty) -> Unit,
    onViewScores: () -> Unit
) {
    var showHelp by remember { mutableStateOf(false) }
    val context  = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SheldonBg)
            .systemBarsPadding()
    ) {
        IconButton(
            onClick  = { showHelp = true },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        ) {
            Icon(
                imageVector        = Icons.Outlined.HelpOutline,
                contentDescription = "Ayuda",
                tint               = SheldonBlue,
                modifier           = Modifier.size(28.dp)
            )
        }

        IconButton(
            onClick  = onViewScores,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
        ) {
            Icon(
                imageVector        = Icons.Outlined.EmojiEvents,
                contentDescription = "Ver puntajes",
                tint               = SheldonYellow,
                modifier           = Modifier.size(28.dp)
            )
        }

        Column(
            modifier                = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            verticalArrangement    = Arrangement.Center,
            horizontalAlignment    = Alignment.CenterHorizontally
        ) {
            Image(
                painter            = painterResource(R.drawable.logo_sheldon),
                contentDescription = "Logo",
                modifier           = Modifier.size(140.dp)
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text       = "Sheldon",
                fontSize   = 44.sp,
                fontWeight = FontWeight.ExtraBold,
                color      = SheldonText
            )

            Spacer(Modifier.height(56.dp))

            DifficultyButton("Fácil",   SheldonGreen)  { onDifficultySelected(Difficulty.EASY) }
            Spacer(Modifier.height(14.dp))
            DifficultyButton("Medio",   SheldonYellow) { onDifficultySelected(Difficulty.MEDIUM) }
            Spacer(Modifier.height(14.dp))
            DifficultyButton("Difícil", SheldonRed)    { onDifficultySelected(Difficulty.HARD) }
            Spacer(Modifier.height(14.dp))
            DifficultyButton("Entrenamiento", SheldonBlue) { onDifficultySelected(Difficulty.TRAINING) }

            Spacer(Modifier.height(32.dp))

            TextButton(onClick = { (context as? Activity)?.finish() }) {
                Text(
                    text     = "Salir de la aplicación",
                    fontSize = 14.sp,
                    color    = SheldonGray
                )
            }
        }
    }

    if (showHelp) {
        HelpDialog(onDismiss = { showHelp = false })
    }
}

@Composable
private fun DifficultyButton(label: String, color: Color, onClick: () -> Unit) {
    Button(
        onClick   = onClick,
        modifier  = Modifier
            .fillMaxWidth()
            .height(58.dp),
        colors    = ButtonDefaults.buttonColors(containerColor = color),
        shape     = RoundedCornerShape(14.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
    ) {
        Text(
            text       = label,
            fontSize   = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color      = Color.White
        )
    }
}

@Composable
private fun HelpDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = SheldonBg,
        title = {
            Text(
                text       = "Bienvenido a Sheldon",
                fontWeight = FontWeight.Bold,
                color      = SheldonText
            )
        },
        text = {
            Text(
                text  = "Practicá tu rapidez mental haciendo operaciones matemáticas.\n\n" +
                        "• Fácil: sumas y restas. Avanzás a Medio al acertar el número de veces configurado.\n" +
                        "• Medio: se agrega multiplicación. Avanzás a Difícil al acertar el número de veces configurado.\n" +
                        "• Difícil: se agrega la división.\n" +
                        "• Entrenamiento: igual que Fácil con avance de nivel, pero el puntaje no se guarda en la tabla. Ideal para practicar sin presión.\n\n" +
                        "Tenés 3 vidas. Cada respuesta incorrecta o tiempo agotado te quita una vida. " +
                        "¡Cuidado con las trampas: si hay una expresión engañosa, no toques nada y dejá que el tiempo corra!",
                color = SheldonText
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Entendido", color = SheldonBlue, fontWeight = FontWeight.Bold)
            }
        }
    )
}
