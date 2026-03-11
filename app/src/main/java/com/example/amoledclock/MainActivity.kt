package com.example.amoledclock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Configuración para usar toda la pantalla (modo inmersivo)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        setContent {
            MaterialTheme {
                AmoledClockApp()
            }
        }
    }
}

@Composable
fun AmoledClockApp() {
    var showAd by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(3000) // Muestra el anuncio por 3 segundos
        showAd = false
    }

    if (showAd) {
        AdScreen()
    } else {
        ClockScreen()
    }
}

@Composable
fun AdScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.DarkGray),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Anuncio... \n(Desaparece en 3 segundos)",
            color = Color.White,
            fontSize = 24.sp
        )
    }
}

@Composable
fun ClockScreen() {
    var currentTime by remember { mutableStateOf(getCurrentTime()) }

    // Estados para la configuración del reloj
    var textSize by remember { mutableStateOf(100f) }
    var red by remember { mutableStateOf(1f) }
    var green by remember { mutableStateOf(1f) }
    var blue by remember { mutableStateOf(1f) }
    var alpha by remember { mutableStateOf(1f) }
    var showSettings by remember { mutableStateOf(false) }

    // Actualizador de tiempo
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = getCurrentTime()
            delay(1000)
        }
    }

    val clockColor = Color(red, green, blue, alpha)
    // Usado para evitar que el clic en el reloj muestre el efecto de agua (ripple)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black), // Negro puro para AMOLED/OLED
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = currentTime,
            color = clockColor,
            fontSize = textSize.sp,
            fontWeight = FontWeight.Light,
            modifier = Modifier.clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                showSettings = true
            }
        )
    }

    if (showSettings) {
        AlertDialog(
            onDismissRequest = { showSettings = false },
            title = { Text("Configuración del Reloj") },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Tamaño: ${textSize.toInt()}")
                    Slider(
                        value = textSize,
                        onValueChange = { textSize = it },
                        valueRange = 40f..250f
                    )
                    
                    Text("Intensidad (Brillo): ${(alpha * 100).toInt()}%")
                    Slider(
                        value = alpha,
                        onValueChange = { alpha = it },
                        valueRange = 0.1f..1f
                    )

                    Text("Color - Rojo")
                    Slider(value = red, onValueChange = { red = it })

                    Text("Color - Verde")
                    Slider(value = green, onValueChange = { green = it })

                    Text("Color - Azul")
                    Slider(value = blue, onValueChange = { blue = it })
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettings = false }) {
                    Text("Cerrar")
                }
            }
        )
    }
}

fun getCurrentTime(): String {
    val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
    return sdf.format(Date())
}
