package com.example.relojvoz

import android.content.Context
import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.relojvoz.ui.CuteAnalogClock
import com.example.relojvoz.ui.theme.RelojVozTheme
import java.util.*

/* ------------------------------------------------------------
   CLASE PRINCIPAL DEL PROYECTO
   ------------------------------------------------------------
   - Se ejecuta al abrir la app.
   - Carga la interfaz con Compose.
   - Aplica el fondo rosita pastel.
------------------------------------------------------------- */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RelojVozTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFFFEAF2) // 🌸 Fondo rosita pastel
                ) {
                    UIPrincipal() // Llama al diseño principal
                }
            }
        }
    }
}

/* ------------------------------------------------------------
   INTERFAZ PRINCIPAL (Composable)
   ------------------------------------------------------------
   - Muestra el reloj analógico.
   - Cambia la imagen (callado/hablando).
   - Incluye el botón "Decir la hora".
   - Controla el estado de reproducción.
------------------------------------------------------------- */
@Composable
fun UIPrincipal() {
    val context = LocalContext.current // Contexto necesario para reproducir los audios
    var isPlaying by remember { mutableStateOf(false) } // Indica si el reloj está hablando
    var imagenActual by remember { mutableStateOf(R.drawable.callado) } // Imagen actual

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Título de la app
        Text(
            text = "RELOJ PARLANTE",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFF6FA5), // Rosita similar al de los números del reloj
            textAlign = TextAlign.Center
        )

        // Mi nombre
        Text(
            text = "Creado por Domínguez Molina Denise Alejandra",
            fontSize = 16.sp,
            color = Color(0xFFB9E4C9), // Verde pastel igual que el botón
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp)) // Separación entre el título y el reloj

        // 🕒 Reloj principal (diseño personalizado)
        CuteAnalogClock(modifier = Modifier.size(250.dp))

        Spacer(modifier = Modifier.height(24.dp))

        // 🖼️ Imagen que cambia según el estado (hablando o callado)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = imagenActual),
                contentDescription = null,
                modifier = Modifier.size(if (isPlaying) 140.dp else 160.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🎤 Botón principal para decir la hora
        Button(
            onClick = {
                // Solo responde si no está hablando
                if (!isPlaying) {
                    isPlaying = true
                    imagenActual = R.drawable.hablando // Cambia la imagen
                    // Inicia la reproducción de la hora actual
                    reproducirHora(context) {
                        // Cuando termina de hablar:
                        isPlaying = false
                        imagenActual = R.drawable.callado
                    }
                }
            },
            enabled = !isPlaying, // Desactiva el botón mientras habla
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isPlaying)
                    Color(0xFFBDBDBD) // Gris suave mientras habla
                else
                    Color(0xFFB9E4C9), // 💚 Verde pastel
                contentColor = Color(0xFFFFF8E7) // Color cremita (igual que el reloj)
            ),
            modifier = Modifier
                .size(width = 220.dp, height = 56.dp)
        ) {
            Text(
                text = if (isPlaying) "Hablando..." else "Decir la hora",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/* ------------------------------------------------------------
   FUNCIÓN PRINCIPAL DE AUDIO: reproducirHora()
   ------------------------------------------------------------
   - Obtiene la hora actual del sistema.
   - Elige los audios correspondientes (saludo, hora y minutos).
   - Arma la secuencia completa de reproducción.
------------------------------------------------------------- */
fun reproducirHora(context: Context, onFinish: () -> Unit) {
    val calendario = Calendar.getInstance()
    val hour24 = calendario.get(Calendar.HOUR_OF_DAY) // Hora en formato 24h
    val hour12raw = calendario.get(Calendar.HOUR) // Hora en formato 12h sin ajustar el 0
    val minutos = calendario.get(Calendar.MINUTE) // Minutos actuales
    val hora12 = if (hour12raw == 0) 12 else hour12raw // Corrige el "0" por "12"

    // 🎧 Selecciona saludo según la hora del día
    val saludo = when (hour24) {
        in 5..11 -> R.raw.buenos_dias
        in 12..18 -> R.raw.buenas_tardes
        else -> R.raw.buenas_noches
    }

    // 📅 Determina el período ("de la mañana", "de la tarde", "de la noche")
    val periodo = when (hour24) {
        in 5..11 -> R.raw.de_maniana
        in 12..18 -> R.raw.de_tarde
        else -> R.raw.de_noche
    }

    // 📜 Lista donde se almacenan los audios en orden
    val audios = mutableListOf<Int>()

    // Estructura de la frase:
    // "Buenos días, son las ... de la mañana con ... minutos"
    audios.add(saludo)
    audios.add(if (hora12 == 1) R.raw.son_la else R.raw.son_las)
    audios.add(horaARecurso(context, hora12)) // Convierte número de hora a su audio
    audios.add(periodo)

    // 🎙️ Parte de los minutos
    if (minutos == 0) {
        // Caso: "con cero minutos"
        audios.add(R.raw.con)
        audios.add(R.raw.cero)
        audios.add(R.raw.minutos)
    } else if (minutos == 1) {
        // Caso: "con un minuto" (singular)
        audios.add(R.raw.con)
        audios.add(R.raw.un)
        audios.add(R.raw.minuto)
    } else {
        // Caso general: "con [número] minutos"
        audios.add(R.raw.con)
        audios.add(numeroARecurso(context, minutos))
        audios.add(R.raw.minutos)
    }

    // 🔁 Reproduce todos los audios en orden
    reproducirSecuencia(context, audios, onFinish)
}

/* ------------------------------------------------------------
   FUNCIÓN: reproducirSecuencia()
   ------------------------------------------------------------
   - Reproduce varios audios en orden uno tras otro.
   - Espera unos milisegundos entre audios para suavizar las pausas.
   - Libera los recursos correctamente después de cada audio.
------------------------------------------------------------- */
fun reproducirSecuencia(context: Context, lista: List<Int>, onFinish: () -> Unit) {
    if (lista.isEmpty()) {
        onFinish()
        return
    }

    var index = 0 // Posición actual en la lista de audios
    var player: MediaPlayer? = null // Objeto de reproducción
    var finished = false // Bandera para evitar llamadas duplicadas
    val delayEntreAudios = 10L // ⏱️ Retraso mínimo entre audios (ajustable)

    // Libera el player al finalizar toda la secuencia
    fun safeFinish() {
        if (!finished) {
            finished = true
            try { player?.release() } catch (e: Exception) {}
            player = null
            onFinish()
        }
    }

    // Reproduce el siguiente audio de la lista
    fun playNext() {
        if (index >= lista.size) {
            safeFinish()
            return
        }

        val resId = lista[index]
        if (resId == 0) {
            // Si el ID no existe, pasa al siguiente
            index++
            playNext()
            return
        }

        try { player?.release() } catch (e: Exception) {}
        player = null

        try {
            // Crea un nuevo reproductor para el siguiente audio
            player = MediaPlayer.create(context, resId)

            // Cuando termina un audio:
            player?.setOnCompletionListener {
                it.release()
                player = null
                index++
                // Pequeño retraso para evitar pausas perceptibles
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    playNext()
                }, delayEntreAudios)
            }

            // En caso de error, libera todo
            player?.setOnErrorListener { mp, _, _ ->
                try { mp.release() } catch (e: Exception) {}
                safeFinish()
                true
            }

            player?.start() // ▶️ Inicia el audio
        } catch (e: Exception) {
            safeFinish()
        }
    }

    playNext() // Comienza la secuencia
}

/* ------------------------------------------------------------
   FUNCIÓN: horaARecurso()
   ------------------------------------------------------------
   - Convierte la hora (1–12) al nombre del archivo correspondiente.
   - Devuelve el ID del recurso .mp3 en la carpeta /res/raw.
------------------------------------------------------------- */
fun horaARecurso(context: Context, hora: Int): Int {
    val nombre = when (hora) {
        1 -> "una" // archivo una.mp3
        2 -> "dos"
        3 -> "tres"
        4 -> "cuatro"
        5 -> "cinco"
        6 -> "seis"
        7 -> "siete"
        8 -> "ocho"
        9 -> "nueve"
        10 -> "diez"
        11 -> "once"
        12 -> "doce"
        else -> "uno"
    }
    // Busca el recurso por su nombre en /raw
    val resId = context.resources.getIdentifier(nombre, "raw", context.packageName)
    // Si no se encuentra, usa "una" como respaldo
    return if (resId != 0) resId else R.raw.una
}

/* ------------------------------------------------------------
   FUNCIÓN: numeroARecurso()
   ------------------------------------------------------------
   - Convierte un número (1–59) al nombre del archivo de audio.
   - Ejemplo: 25 → veinticinco.mp3
   - Devuelve el ID del recurso .mp3 correspondiente.
------------------------------------------------------------- */
fun numeroARecurso(context: Context, num: Int): Int {
    val nombre = when (num) {
        in 1..19 -> listOf(
            "un", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho", "nueve",
            "diez", "once", "doce", "trece", "catorce", "quince",
            "dieciseis", "diecisiete", "dieciocho", "diecinueve"
        )[num - 1]
        in 20..29 -> if (num == 20) "veinte" else "veinti${num - 20}"
        in 30..39 -> if (num == 30) "treinta" else "treintai${num - 30}"
        in 40..49 -> if (num == 40) "cuarenta" else "cuarentai${num - 40}"
        in 50..59 -> if (num == 50) "cincuenta" else "cincuentai${num - 50}"
        else -> "un"
    }

    // Busca el archivo de audio en la carpeta raw
    val resId = context.resources.getIdentifier(nombre, "raw", context.packageName)
    // Si no existe, usa "un.mp3" como respaldo
    return if (resId != 0) resId else R.raw.un
}
