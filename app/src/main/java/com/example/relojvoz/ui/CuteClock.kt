package com.example.relojvoz.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CuteAnalogClock(modifier: Modifier = Modifier) {
    // 🎀 Colores pastel inspirados en tu imagen
    val pink = Color(0xFFFFB6C1)      // Rosa claro del borde
    val darkerPink = Color(0xFFD36FA8) // Rosa fuerte (manecillas)
    val cream = Color(0xFFFFF8E7)      // Fondo crema

    // 🕒 Guardar la hora actual
    var calendar by remember { mutableStateOf(Calendar.getInstance()) }

    // 🔁 Actualizar la hora cada segundo
    LaunchedEffect(Unit) {
        while (true) {
            calendar = Calendar.getInstance()
            delay(1000)
        }
    }

    // 📏 Dibujo del reloj
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(16.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {

            // ✅ Centro del reloj (tipo Offset, no Size)
            val center = Offset(x = size.width / 2, y = size.height / 2)
            val radius = size.minDimension / 2.2f

            // 🎀 Borde rosita
            drawCircle(
                color = pink,
                radius = radius + 25f,
                center = center
            )

            // 🍦 Fondo color crema
            drawCircle(
                color = cream,
                radius = radius,
                center = center
            )

            // 🍓 Dibujar números
            val textPaint = Paint().asFrameworkPaint().apply {
                isAntiAlias = true
                textSize = 50f
                color = android.graphics.Color.parseColor("#D36FA8") // rosa fuerte
                textAlign = android.graphics.Paint.Align.CENTER
                isFakeBoldText = true
            }

            for (i in 1..12) {
                // Calcula la posición de cada número
                val angle = Math.toRadians((i * 30 - 90).toDouble())
                val x = center.x + cos(angle) * (radius - 45)
                val y = center.y + sin(angle) * (radius - 45) + 18 // ajustar centrado vertical
                drawContext.canvas.nativeCanvas.drawText(
                    i.toString(),
                    x.toFloat(),
                    y.toFloat(),
                    textPaint
                )
            }

            // 🕓 Calcular ángulos de las manecillas
            val hour = calendar.get(Calendar.HOUR)
            val minute = calendar.get(Calendar.MINUTE)
            val second = calendar.get(Calendar.SECOND)

            val hourAngle = Math.toRadians(((hour + minute / 60f) * 30 - 90).toDouble())
            val minuteAngle = Math.toRadians((minute * 6 - 90).toDouble())
            val secondAngle = Math.toRadians((second * 6 - 90).toDouble())

            // 💗 Manecilla de hora
            val hourLength = radius * 0.5f
            drawLine(
                color = darkerPink,
                start = center,
                end = Offset(
                    center.x + cos(hourAngle).toFloat() * hourLength,
                    center.y + sin(hourAngle).toFloat() * hourLength
                ),
                strokeWidth = 12f,
                cap = StrokeCap.Round
            )

            // 💖 Manecilla de minuto
            val minuteLength = radius * 0.7f
            drawLine(
                color = darkerPink,
                start = center,
                end = Offset(
                    center.x + cos(minuteAngle).toFloat() * minuteLength,
                    center.y + sin(minuteAngle).toFloat() * minuteLength
                ),
                strokeWidth = 8f,
                cap = StrokeCap.Round
            )

            // 💞 Manecilla de segundos
            val secondLength = radius * 0.8f
            drawLine(
                color = Color(0xFFFFA1C5),
                start = center,
                end = Offset(
                    center.x + cos(secondAngle).toFloat() * secondLength,
                    center.y + sin(secondAngle).toFloat() * secondLength
                ),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )

            // 💜 Centro del reloj
            drawCircle(color = darkerPink, radius = 10f, center = center)
        }
    }
}
