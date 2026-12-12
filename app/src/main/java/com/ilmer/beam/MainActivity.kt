package com.ilmer.beam

import android.app.Activity
import android.app.PendingIntent
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.tan
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private val BeamBlueBase = Color(0xFF0099FF)
private val BeamSkyHalo = Color(0xFF8CD3FF)
private val BeamDeepNavy = Color(0xFF071A2B)
private val BeamSlateBlue = Color(0xFF0E2D47)
private val BeamTealAccent = Color(0xFF00B8D9)
private val BeamAmberAccent = Color(0xFFFFB74D)
private val BeamActiveBlue = Color(0xFF38BDF8)

private val BeamBlueScheme = darkColorScheme(
    primary = BeamBlueBase,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF0E3A5C),
    onPrimaryContainer = Color(0xFFD6EEFF),
    secondary = BeamTealAccent,
    onSecondary = Color(0xFF05242B),
    secondaryContainer = Color(0xFF0B3542),
    onSecondaryContainer = Color(0xFFC8F3FA),
    tertiary = BeamAmberAccent,
    background = BeamDeepNavy,
    onBackground = Color(0xFFF0F8FF),
    surface = Color(0x14FFFFFF),
    onSurface = Color(0xFFF0F8FF),
    surfaceVariant = Color(0x248CD3FF),
    onSurfaceVariant = Color(0xFFB8D9F0),
    outline = Color(0x408CD3FF),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFFFFFFFF)
)

private enum class BeamTab {
    FAVORITOS,
    BUSCAR,
    ESTADISTICAS
}

data class Emisora(
    val id: String = "",
    val pais: String = "",
    val activa: Boolean = true,
    val favicon: String = "",
    val nombre: String = "",
    val ubicacion: String = "",
    val urls: String = "",
    val categoria: String = "",
    val genero: String = "",
    val latitud: Double? = null,
    val longitud: Double? = null
)

private data class EmisoraStatItem(
    val emisora: Emisora,
    val segundos: Long
)

private data class EtiquetaStatItem(
    val etiqueta: String,
    val segundos: Long
)

private data class DiaStatItem(
    val fechaIso: String,
    val etiquetaCorta: String,
    val segundos: Long
)

private val faviconCache = ConcurrentHashMap<String, Bitmap>()

private val respaldoCoordenadas = mapOf(
    "bogota, colombia" to Pair(4.7110, -74.0721),
    "medellin, colombia" to Pair(6.2442, -75.5812),
    "cali, colombia" to Pair(3.4500, -76.5333),
    "barranquilla, colombia" to Pair(10.9685, -74.7813),
    "cartagena, colombia" to Pair(10.3910, -75.4794),
    "mocoa, colombia" to Pair(1.1528, -76.6521),
    "puerto asis, colombia" to Pair(0.5050, -76.5011)
)

private fun normalizarClave(texto: String): String {
    return texto.trim().lowercase()
        .replace("á", "a")
        .replace("é", "e")
        .replace("í", "i")
        .replace("ó", "o")
        .replace("ú", "u")
}

private fun resolverCoordenadasEmisora(emisora: Emisora): Pair<Double, Double>? {
    if (emisora.latitud != null && emisora.longitud != null) {
        return Pair(emisora.latitud, emisora.longitud)
    }
    val key = "${normalizarClave(emisora.ubicacion)}, ${normalizarClave(emisora.pais)}"
    return respaldoCoordenadas[key]
}

private fun extraerDialEmisora(emisora: Emisora?): String? {
    if (emisora == null) return null
    val texto = emisora.nombre.trim()
    if (texto.isBlank()) return null

    val fmRegex = Regex("""\b(8[7-9]|9\d|10[0-8])([.,]\d+)?\s*(fm|mhz)?\b""", RegexOption.IGNORE_CASE)
    val matchFm = fmRegex.find(texto)
    if (matchFm != null) {
        val num = matchFm.groupValues[1] + matchFm.groupValues[2].replace(",", ".")
        val banda = matchFm.groupValues[3].uppercase().ifBlank { "FM" }
        return "$num $banda"
    }

    val amRegex = Regex("""\b(5\d\d|[6-9]\d\d|1[0-6]\d\d|1700)\s*(am|khz)\b""", RegexOption.IGNORE_CASE)
    val matchAm = amRegex.find(texto)
    if (matchAm != null) {
        val num = matchAm.groupValues[1]
        val banda = matchAm.groupValues[2].uppercase()
        return "$num $banda"
    }

    return null
}

private fun formatearDuracionHms(segundosTotales: Long): String {
    val total = segundosTotales.coerceAtLeast(0L)
    if (total == 0L) return "0s"
    val horas = total / 3600L
    val minutos = (total % 3600L) / 60L
    val segundos = total % 60L
    return when {
        horas > 0L -> "${horas}h ${minutos}m ${segundos}s"
        minutos > 0L -> "${minutos}m ${segundos}s"
        else -> "${segundos}s"
    }
}

private fun fechaHoyIso(): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return fmt.format(Date())
}

private fun ultimos7Dias(mapaDias: Map<String, Long>): List<DiaStatItem> {
    val fmtIso = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val fmtDia = SimpleDateFormat("EEE", Locale.forLanguageTag("es"))
    val cal = Calendar.getInstance()
    val items = ArrayList<DiaStatItem>(7)
    for (offset in -6..0) {
        val c = cal.clone() as Calendar
        c.add(Calendar.DAY_OF_YEAR, offset)
        val iso = fmtIso.format(c.time)
        val etiqueta = fmtDia.format(c.time).replace(".", "").take(3).replaceFirstChar { it.uppercase() }
        items.add(
            DiaStatItem(
                fechaIso = iso,
                etiquetaCorta = etiqueta,
                segundos = mapaDias[iso] ?: 0L
            )
        )
    }
    return items
}

private fun validarNuevaContrasena(password: String, confirmPassword: String): String? {
    if (password.length < 8) return "8+ chars"
    if (!password.any { it.isUpperCase() }) return "A-Z"
    if (!password.any { it.isLowerCase() }) return "a-z"
    if (!password.any { it.isDigit() }) return "0-9"
    if (password != confirmPassword) return "!="
    return null
}

private fun acumularSegundoEnMapa(
    origen: Map<String, Long>,
    clave: String,
    deltaSegundos: Long
): Map<String, Long> {
    if (clave.isBlank() || deltaSegundos <= 0L) return origen
    val copia = LinkedHashMap<String, Long>(origen)
    val previo: Long = copia[clave] ?: 0L
    copia[clave] = previo + deltaSegundos
    return copia
}

private fun extraerMapaTiempos(raw: Any?): Map<String, Long> {
    val mapaRaw = raw as? Map<*, *> ?: return emptyMap()
    val limpio = LinkedHashMap<String, Long>()
    for ((k, v) in mapaRaw) {
        val clave = k?.toString()?.trim().orEmpty()
        val valor = (v as? Number)?.toLong() ?: 0L
        if (clave.isNotEmpty() && valor > 0L) {
            limpio[clave] = valor
        }
    }
    return limpio
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        } catch (_: Exception) {
        }

        setContent {
            MaterialTheme(colorScheme = BeamBlueScheme) {
                val view = LocalView.current
                if (!view.isInEditMode) {
                    SideEffect {
                        try {
                            val window = (view.context as Activity).window
                            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                        } catch (_: Exception) {
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BeamApp(
                        webClientId = "68877147868-lell1078al5amjt9q2392r8dhekbroti.apps.googleusercontent.com"
                    )
                }
            }
        }
    }
}

@Composable
fun BeamPulseLogo(
    modifier: Modifier = Modifier,
    size: Dp = 86.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.50f
        val cy = h * 0.50f
        val stroke = w * 0.042f

        drawCircle(
            color = Color.White,
            radius = w * 0.07f,
            center = Offset(cx, cy)
        )

        listOf(
            Pair(w * 0.19f, 52f),
            Pair(w * 0.30f, 58f),
            Pair(w * 0.41f, 64f)
        ).forEach { (r, sweep) ->
            drawArc(
                color = Color.White,
                startAngle = 180f - sweep / 2f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = Color.White,
                startAngle = -sweep / 2f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun HeartIconCanvas(
    filled: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
    iconSize: Dp = 36.dp
) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.50f, h * 0.83f)
            cubicTo(w * 0.15f, h * 0.59f, w * 0.09f, h * 0.27f, w * 0.30f, h * 0.21f)
            cubicTo(w * 0.42f, h * 0.18f, w * 0.48f, h * 0.27f, w * 0.50f, h * 0.33f)
            cubicTo(w * 0.52f, h * 0.27f, w * 0.58f, h * 0.18f, w * 0.70f, h * 0.21f)
            cubicTo(w * 0.91f, h * 0.27f, w * 0.85f, h * 0.59f, w * 0.50f, h * 0.83f)
            close()
        }
        if (filled) {
            drawPath(path = path, color = tint)
        } else {
            drawPath(
                path = path,
                color = tint,
                style = Stroke(width = size.minDimension * 0.065f, join = StrokeJoin.Round)
            )
        }
    }
}

@Composable
private fun SearchIconCanvas(
    tint: Color,
    modifier: Modifier = Modifier,
    iconSize: Dp = 36.dp
) {
    Canvas(modifier = modifier.size(iconSize)) {
        val strokeWidth = size.minDimension * 0.068f
        val radius = size.minDimension * 0.32f
        val circleCenter = Offset(size.width * 0.43f, size.height * 0.43f)
        drawCircle(
            color = tint,
            radius = radius,
            center = circleCenter,
            style = Stroke(width = strokeWidth)
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.66f, size.height * 0.66f),
            end = Offset(size.width * 0.86f, size.height * 0.86f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun StatsIconCanvas(
    tint: Color,
    modifier: Modifier = Modifier,
    iconSize: Dp = 36.dp
) {
    Canvas(modifier = modifier.size(iconSize)) {
        val sw = size.minDimension * 0.068f
        val barWidth = size.width * 0.13f
        val baseY = size.height * 0.82f

        listOf(
            Pair(size.width * 0.22f, size.height * 0.28f),
            Pair(size.width * 0.44f, size.height * 0.52f),
            Pair(size.width * 0.66f, size.height * 0.38f)
        ).forEach { (x, hBar) ->
            drawRoundRect(
                color = tint,
                topLeft = Offset(x, baseY - hBar),
                size = Size(barWidth, hBar),
                cornerRadius = CornerRadius(4f, 4f),
                style = Stroke(width = sw)
            )
        }
        drawLine(
            color = tint,
            start = Offset(size.width * 0.16f, baseY),
            end = Offset(size.width * 0.84f, baseY),
            strokeWidth = sw,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun ExitIconCanvas(
    tint: Color,
    modifier: Modifier = Modifier,
    iconSize: Dp = 36.dp
) {
    Canvas(modifier = modifier.size(iconSize)) {
        val sw = size.minDimension * 0.065f
        val doorPath = Path().apply {
            moveTo(size.width * 0.52f, size.height * 0.22f)
            lineTo(size.width * 0.25f, size.height * 0.22f)
            lineTo(size.width * 0.25f, size.height * 0.78f)
            lineTo(size.width * 0.52f, size.height * 0.78f)
        }
        drawPath(
            path = doorPath,
            color = tint,
            style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.44f, size.height * 0.50f),
            end = Offset(size.width * 0.83f, size.height * 0.50f),
            strokeWidth = sw,
            cap = StrokeCap.Round
        )
        val arrowPath = Path().apply {
            moveTo(size.width * 0.68f, size.height * 0.35f)
            lineTo(size.width * 0.84f, size.height * 0.50f)
            lineTo(size.width * 0.68f, size.height * 0.65f)
        }
        drawPath(
            path = arrowPath,
            color = tint,
            style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun StepArrowIconCanvas(
    forward: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
    iconSize: Dp = 20.dp
) {
    Canvas(modifier = modifier.size(iconSize)) {
        val sw = size.minDimension * 0.11f
        val path = Path().apply {
            if (forward) {
                moveTo(size.width * 0.34f, size.height * 0.22f)
                lineTo(size.width * 0.70f, size.height * 0.50f)
                lineTo(size.width * 0.34f, size.height * 0.78f)
            } else {
                moveTo(size.width * 0.66f, size.height * 0.22f)
                lineTo(size.width * 0.30f, size.height * 0.50f)
                lineTo(size.width * 0.66f, size.height * 0.78f)
            }
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun MailIconCanvas(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(18.dp)) {
        val sw = size.minDimension * 0.08f
        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.14f, size.height * 0.24f),
            size = Size(size.width * 0.72f, size.height * 0.52f),
            cornerRadius = CornerRadius(size.minDimension * 0.12f),
            style = Stroke(width = sw)
        )
        val flap = Path().apply {
            moveTo(size.width * 0.18f, size.height * 0.28f)
            lineTo(size.width * 0.50f, size.height * 0.54f)
            lineTo(size.width * 0.82f, size.height * 0.28f)
        }
        drawPath(
            path = flap,
            color = tint,
            style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun LockIconCanvas(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(18.dp)) {
        val sw = size.minDimension * 0.08f
        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.22f, size.height * 0.44f),
            size = Size(size.width * 0.56f, size.height * 0.40f),
            cornerRadius = CornerRadius(size.minDimension * 0.12f),
            style = Stroke(width = sw)
        )
        val shackle = Path().apply {
            moveTo(size.width * 0.33f, size.height * 0.44f)
            lineTo(size.width * 0.33f, size.height * 0.31f)
            cubicTo(
                size.width * 0.33f, size.height * 0.16f,
                size.width * 0.67f, size.height * 0.16f,
                size.width * 0.67f, size.height * 0.31f
            )
            lineTo(size.width * 0.67f, size.height * 0.44f)
        }
        drawPath(
            path = shackle,
            color = tint,
            style = Stroke(width = sw, cap = StrokeCap.Round)
        )
        drawCircle(
            color = tint,
            radius = size.minDimension * 0.055f,
            center = Offset(size.width * 0.50f, size.height * 0.63f)
        )
    }
}

@Composable
private fun KeyResetIconCanvas(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(18.dp)) {
        val sw = size.minDimension * 0.085f
        drawCircle(
            color = tint,
            radius = size.minDimension * 0.20f,
            center = Offset(size.width * 0.34f, size.height * 0.50f),
            style = Stroke(width = sw)
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.54f, size.height * 0.50f),
            end = Offset(size.width * 0.86f, size.height * 0.50f),
            strokeWidth = sw,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.72f, size.height * 0.50f),
            end = Offset(size.width * 0.72f, size.height * 0.66f),
            strokeWidth = sw,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.84f, size.height * 0.50f),
            end = Offset(size.width * 0.84f, size.height * 0.66f),
            strokeWidth = sw,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun UserSwitchIconCanvas(isRegisterMode: Boolean, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(18.dp)) {
        val sw = size.minDimension * 0.085f
        drawCircle(
            color = tint,
            radius = size.minDimension * 0.18f,
            center = Offset(size.width * 0.42f, size.height * 0.34f),
            style = Stroke(width = sw)
        )
        val body = Path().apply {
            moveTo(size.width * 0.18f, size.height * 0.78f)
            cubicTo(
                size.width * 0.18f, size.height * 0.58f,
                size.width * 0.66f, size.height * 0.58f,
                size.width * 0.66f, size.height * 0.78f
            )
        }
        drawPath(path = body, color = tint, style = Stroke(width = sw, cap = StrokeCap.Round))

        if (!isRegisterMode) {
            drawLine(
                color = tint,
                start = Offset(size.width * 0.78f, size.height * 0.30f),
                end = Offset(size.width * 0.78f, size.height * 0.54f),
                strokeWidth = sw,
                cap = StrokeCap.Round
            )
            drawLine(
                color = tint,
                start = Offset(size.width * 0.66f, size.height * 0.42f),
                end = Offset(size.width * 0.90f, size.height * 0.42f),
                strokeWidth = sw,
                cap = StrokeCap.Round
            )
        } else {
            val check = Path().apply {
                moveTo(size.width * 0.68f, size.height * 0.44f)
                lineTo(size.width * 0.77f, size.height * 0.53f)
                lineTo(size.width * 0.91f, size.height * 0.35f)
            }
            drawPath(
                path = check,
                color = tint,
                style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

@Composable
private fun GoogleGIconCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(20.dp)) {
        val sw = size.minDimension * 0.16f
        val inset = sw * 0.6f
        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 215f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = sw, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 145f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = sw, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = sw, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -5f,
            sweepAngle = 52f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = sw, cap = StrokeCap.Butt)
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, size.height * 0.50f),
            end = Offset(size.width * 0.88f, size.height * 0.50f),
            strokeWidth = sw * 0.90f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun CloseIconCanvas(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(15.dp)) {
        val strokeWidth = size.minDimension * 0.09f
        drawLine(
            color = tint,
            start = Offset(size.width * 0.24f, size.height * 0.24f),
            end = Offset(size.width * 0.76f, size.height * 0.76f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.76f, size.height * 0.24f),
            end = Offset(size.width * 0.24f, size.height * 0.76f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun PlayPauseIconCanvas(
    isPlaying: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(20.dp)) {
        if (isPlaying) {
            val barWidth = size.width * 0.18f
            val barHeight = size.height * 0.64f
            val top = (size.height - barHeight) / 2f
            drawRoundRect(
                color = tint,
                topLeft = Offset(size.width * 0.25f, top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = tint,
                topLeft = Offset(size.width * 0.57f, top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(4f, 4f)
            )
        } else {
            val path = Path().apply {
                moveTo(size.width * 0.30f, size.height * 0.20f)
                lineTo(size.width * 0.80f, size.height * 0.50f)
                lineTo(size.width * 0.30f, size.height * 0.80f)
                close()
            }
            drawPath(path = path, color = tint)
        }
    }
}

@Composable
private fun TopNavPillButton(
    active: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val bgBrush = if (active) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0x420099FF),
                Color(0x1E00B8D9)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0x1A8CD3FF),
                Color(0x0B071A2B)
            )
        )
    }
    val borderColor = if (active) BeamActiveBlue.copy(alpha = 0.75f) else Color(0x2E8CD3FF)

    Box(
        modifier = Modifier
            .size(54.dp)
            .shadow(
                elevation = if (active) 8.dp else 2.dp,
                shape = CircleShape,
                ambientColor = BeamBlueBase,
                spotColor = BeamBlueBase
            )
            .clip(CircleShape)
            .background(bgBrush)
            .border(1.dp, borderColor, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun EmisoraLogoAvatar(
    url: String,
    nombre: String,
    size: Dp = 44.dp,
    transparentBackdrop: Boolean = false
) {
    var bitmap by remember(url) { mutableStateOf(faviconCache[url]) }

    LaunchedEffect(url) {
        if (url.isBlank()) {
            bitmap = null
            return@LaunchedEffect
        }
        if (faviconCache.containsKey(url)) {
            bitmap = faviconCache[url]
            return@LaunchedEffect
        }
        val loaded = withContext(Dispatchers.IO) {
            try {
                val conn = URL(url).openConnection() as HttpURLConnection
                conn.connectTimeout = 4000
                conn.readTimeout = 4000
                conn.instanceFollowRedirects = true
                conn.inputStream.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            } catch (_: Exception) {
                null
            }
        }
        if (loaded != null) {
            faviconCache[url] = loaded
            bitmap = loaded
        }
    }

    val boxModifier = if (transparentBackdrop) {
        Modifier.size(size)
    } else {
        Modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x1C0099FF))
    }

    Box(
        modifier = boxModifier,
        contentAlignment = Alignment.Center
    ) {
        val currentBmp = bitmap
        if (currentBmp != null) {
            Image(
                bitmap = currentBmp.asImageBitmap(),
                contentDescription = nombre,
                contentScale = if (transparentBackdrop) ContentScale.Fit else ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = nombre.take(2).uppercase().ifBlank { "FM" },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = BeamSkyHalo,
                maxLines = 1
            )
        }
    }
}

private data class ContinentBox(
    val minLat: Double,
    val maxLat: Double,
    val minLon: Double,
    val maxLon: Double
)

private val WorldLandMasks = listOf(
    ContinentBox(55.0, 71.0, -166.0, -136.0),
    ContinentBox(49.0, 68.0, -136.0, -62.0),
    ContinentBox(70.0, 81.0, -115.0, -68.0),
    ContinentBox(30.0, 49.0, -124.0, -68.0),
    ContinentBox(25.0, 31.0, -82.0, -80.0),
    ContinentBox(15.0, 32.0, -116.0, -87.0),
    ContinentBox(7.5, 16.0, -92.0, -77.5),
    ContinentBox(18.0, 23.2, -85.0, -66.0),
    ContinentBox(1.0, 12.2, -79.0, -52.0),
    ContinentBox(-10.0, 1.0, -81.0, -35.0),
    ContinentBox(-22.0, -10.0, -76.0, -38.0),
    ContinentBox(-34.0, -22.0, -72.0, -50.0),
    ContinentBox(-45.0, -34.0, -74.0, -62.0),
    ContinentBox(-55.0, -45.0, -75.0, -66.0),
    ContinentBox(60.0, 83.0, -55.0, -18.0),
    ContinentBox(63.5, 66.5, -24.0, -13.5),
    ContinentBox(50.0, 58.6, -10.5, 1.8),
    ContinentBox(36.0, 44.0, -9.5, 3.5),
    ContinentBox(37.5, 46.5, 7.5, 18.0),
    ContinentBox(43.5, 55.0, -4.5, 32.0),
    ContinentBox(55.0, 71.0, 5.0, 32.0),
    ContinentBox(14.0, 36.8, -17.2, 34.5),
    ContinentBox(4.0, 14.0, -16.5, 51.2),
    ContinentBox(-12.0, 4.0, 9.0, 42.0),
    ContinentBox(-24.0, -12.0, 12.0, 40.5),
    ContinentBox(-34.8, -24.0, 16.5, 32.5),
    ContinentBox(-25.5, -12.0, 43.2, 50.4),
    ContinentBox(12.5, 32.0, 35.0, 59.5),
    ContinentBox(36.0, 42.0, 26.0, 44.5),
    ContinentBox(25.0, 45.0, 45.0, 74.0),
    ContinentBox(45.0, 74.0, 32.0, 142.0),
    ContinentBox(60.0, 71.0, 142.0, 178.0),
    ContinentBox(8.0, 28.0, 68.5, 89.0),
    ContinentBox(6.0, 9.8, 79.6, 81.9),
    ContinentBox(20.0, 45.0, 89.0, 124.0),
    ContinentBox(34.0, 42.5, 125.0, 130.5),
    ContinentBox(31.0, 45.5, 130.0, 145.5),
    ContinentBox(2.0, 22.0, 92.5, 109.0),
    ContinentBox(-8.5, 6.0, 95.5, 126.0),
    ContinentBox(-9.5, -1.0, 131.0, 150.0),
    ContinentBox(-38.8, -11.2, 113.5, 153.5),
    ContinentBox(-43.5, -40.5, 144.5, 148.5),
    ContinentBox(-47.0, -34.5, 166.5, 178.5)
)

private fun esTierraPrecisa(lat: Double, lon: Double): Boolean {
    return WorldLandMasks.any { box ->
        lat >= box.minLat && lat <= box.maxLat && lon >= box.minLon && lon <= box.maxLon
    }
}

private fun proyectarMercator(
    lat: Double,
    lon: Double,
    width: Float,
    height: Float
): Offset {
    val clampedLat = lat.coerceIn(-68.0, 78.0)
    val clampedLon = lon.coerceIn(-180.0, 180.0)
    val x = (((clampedLon + 180.0) / 360.0) * width).toFloat()

    val maxLatRad = Math.toRadians(78.0)
    val latRad = Math.toRadians(clampedLat)
    val mercY = ln(tan(PI / 4.0 + latRad / 2.0))
    val maxMercY = ln(tan(PI / 4.0 + maxLatRad / 2.0))
    val normY = 1.0 - ((mercY + maxMercY) / (2.0 * maxMercY))
    val y = (normY.coerceIn(0.05, 0.95) * height).toFloat()
    return Offset(x, y)
}

@Composable
private fun WorldMapEmissionCanvas(
    latitud: Double?,
    longitud: Double?,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val accentColor = if (isPlaying) BeamActiveBlue else BeamBlueBase

    Canvas(modifier = modifier) {
        val w = this.size.width
        val h = this.size.height

        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x280099FF),
                    Color(0x10071A2B)
                ),
                center = Offset(w * 0.5f, h * 0.5f),
                radius = maxOf(w, h) * 0.78f
            )
        )

        val gridColor = Color(0x168CD3FF)
        val ecuadorY = proyectarMercator(0.0, 0.0, w, h).y
        drawLine(
            color = gridColor,
            start = Offset(0f, ecuadorY),
            end = Offset(w, ecuadorY),
            strokeWidth = 1f
        )
        listOf(-120.0, -60.0, 0.0, 60.0, 120.0).forEach { mer ->
            val mx = proyectarMercator(0.0, mer, w, h).x
            drawLine(
                color = gridColor,
                start = Offset(mx, 0f),
                end = Offset(mx, h),
                strokeWidth = 1f
            )
        }

        val puntoEmision = if (latitud != null && longitud != null) {
            proyectarMercator(latitud, longitud, w, h)
        } else {
            null
        }

        val stepX = 7.5f
        val stepY = 7.5f
        val cols = (w / stepX).toInt()
        val rows = (h / stepY).toInt()
        val maxLatRad = Math.toRadians(78.0)
        val maxMercY = ln(tan(PI / 4.0 + maxLatRad / 2.0))

        for (r in 0..rows) {
            val normY = (r * stepY / h).toDouble().coerceIn(0.02, 0.98)
            val mercY = (1.0 - normY) * 2.0 * maxMercY - maxMercY
            val lat = Math.toDegrees(2.0 * atan(exp(mercY)) - PI / 2.0)

            for (c in 0..cols) {
                val px = c * stepX + stepX * 0.5f
                val py = r * stepY + stepY * 0.5f
                val lon = ((px / w) * 360.0 - 180.0).toDouble()

                if (esTierraPrecisa(lat, lon)) {
                    val dist = puntoEmision?.let { hypot((px - it.x).toDouble(), (py - it.y).toDouble()) } ?: 999.0
                    val nearEmission = dist < 56.0
                    val dotColor = if (nearEmission) {
                        accentColor.copy(alpha = 0.78f)
                    } else {
                        BeamSkyHalo.copy(alpha = 0.28f)
                    }
                    val radius = if (nearEmission) 1.9f else 1.4f
                    drawCircle(
                        color = dotColor,
                        radius = radius,
                        center = Offset(px, py)
                    )
                }
            }
        }

        if (puntoEmision != null) {
            drawCircle(
                color = accentColor.copy(alpha = 0.14f),
                radius = 40f,
                center = puntoEmision
            )
            drawCircle(
                color = accentColor.copy(alpha = 0.30f),
                radius = 24f,
                center = puntoEmision,
                style = Stroke(width = 1.5f)
            )
            drawCircle(
                color = accentColor.copy(alpha = 0.55f),
                radius = 12f,
                center = puntoEmision,
                style = Stroke(width = 1.8f)
            )
            drawCircle(
                color = accentColor,
                radius = 5.5f,
                center = puntoEmision
            )
            drawCircle(
                color = Color.White,
                radius = 2.0f,
                center = puntoEmision
            )
        }
    }
}

@Composable
fun BeamApp(webClientId: String) {
    val context = LocalContext.current
    val auth = remember {
        try {
            FirebaseAuth.getInstance()
        } catch (_: Exception) {
            null
        }
    }
    val authManager = remember(webClientId, auth) {
        auth?.let { GoogleAuthManager(context, webClientId, it) }
    }
    var currentUser by remember {
        mutableStateOf<FirebaseUser?>(
            try {
                authManager?.currentUser()
            } catch (_: Exception) {
                null
            }
        )
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            BeamSlateBlue,
            BeamDeepNavy,
            Color(0xFF05111C)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .statusBarsPadding()
    ) {
        if (auth == null || authManager == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Firebase",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        } else if (currentUser == null) {
            LoginScreen(
                auth = auth,
                authManager = authManager,
                onAuthenticated = { user -> currentUser = user }
            )
        } else {
            MainEmisorasScreen(
                user = currentUser!!,
                onSignOut = {
                    authManager.signOut()
                    currentUser = null
                }
            )
        }
    }
}

@Composable
fun MainEmisorasScreen(
    user: FirebaseUser,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val db = remember {
        try {
            FirebaseFirestore.getInstance()
        } catch (_: Exception) {
            null
        }
    }
    val coroutineScope = rememberCoroutineScope()

    val exoPlayer = remember {
        try {
            ExoPlayer.Builder(context).build().apply {
                playWhenReady = true
            }
        } catch (_: Exception) {
            null
        }
    }

    var currentTab by remember { mutableStateOf(BeamTab.FAVORITOS) }
    var emisoras by remember { mutableStateOf(emptyList<Emisora>()) }
    var favoritosIds by remember { mutableStateOf(emptySet<String>()) }
    var tiempoTotalSegundos by remember { mutableStateOf(0L) }
    var tiempoPorEmisora by remember { mutableStateOf(mapOf<String, Long>()) }
    var tiempoPorDia by remember { mutableStateOf(mapOf<String, Long>()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var emisoraSeleccionada by remember { mutableStateOf<Emisora?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(false) }
    var playerError by remember { mutableStateOf<String?>(null) }
    var sessionStartRealtime by remember { mutableStateOf<Long?>(null) }
    var tickEnVivo by remember { mutableStateOf(0L) }
    var isResettingStats by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(isPlaying, sessionStartRealtime, currentTab) {
        if (isPlaying && sessionStartRealtime != null) {
            while (true) {
                tickEnVivo = ((SystemClock.elapsedRealtime() - sessionStartRealtime!!) / 1000L).coerceAtLeast(0L)
                delay(1000L)
            }
        } else {
            tickEnVivo = 0L
        }
    }

    val emisorasFavoritas = remember(emisoras, favoritosIds) {
        emisoras.filter { favoritosIds.contains(it.id) }
    }

    var onAnteriorFavoritaRef by remember { mutableStateOf({}) }
    var onSiguienteFavoritaRef by remember { mutableStateOf({}) }

    fun persistirTiempoEscuchado(onDone: (() -> Unit)? = null) {
        val start = sessionStartRealtime
        val activa = emisoraSeleccionada
        sessionStartRealtime = if (isPlaying && activa != null) SystemClock.elapsedRealtime() else null
        tickEnVivo = 0L

        if (start == null || activa == null || activa.id.isBlank()) {
            onDone?.invoke()
            return
        }

        val deltaSegundos: Long = ((SystemClock.elapsedRealtime() - start) / 1000L).coerceAtLeast(0L)
        if (deltaSegundos <= 0L) {
            onDone?.invoke()
            return
        }

        val hoy = fechaHoyIso()
        tiempoTotalSegundos = tiempoTotalSegundos + deltaSegundos
        tiempoPorEmisora = acumularSegundoEnMapa(
            origen = tiempoPorEmisora,
            clave = activa.id,
            deltaSegundos = deltaSegundos
        )
        tiempoPorDia = acumularSegundoEnMapa(
            origen = tiempoPorDia,
            clave = hoy,
            deltaSegundos = deltaSegundos
        )

        val firestore = db
        if (firestore == null) {
            onDone?.invoke()
            return
        }

        coroutineScope.launch {
            try {
                val updates: Map<String, Any> = mapOf(
                    "tiempoTotalSegundos" to FieldValue.increment(deltaSegundos),
                    "tiempoPorEmisora.${activa.id}" to FieldValue.increment(deltaSegundos),
                    "tiempoPorDia.$hoy" to FieldValue.increment(deltaSegundos)
                )
                firestore.collection("usuarios")
                    .document(user.uid)
                    .set(updates, SetOptions.merge())
                    .await()
            } catch (_: Exception) {
            } finally {
                onDone?.invoke()
            }
        }
    }

    fun reiniciarEstadisticasUsuario() {
        if (isResettingStats) return
        if (isPlaying) {
            persistirTiempoEscuchado()
        }
        sessionStartRealtime = if (isPlaying && emisoraSeleccionada != null) SystemClock.elapsedRealtime() else null
        tickEnVivo = 0L
        tiempoTotalSegundos = 0L
        tiempoPorEmisora = emptyMap()
        tiempoPorDia = emptyMap()

        val firestore = db ?: return
        isResettingStats = true
        coroutineScope.launch {
            try {
                val payload: Map<String, Any> = mapOf(
                    "tiempoTotalSegundos" to 0L,
                    "tiempoPorEmisora" to emptyMap<String, Long>(),
                    "tiempoPorDia" to emptyMap<String, Long>()
                )
                firestore.collection("usuarios")
                    .document(user.uid)
                    .set(payload, SetOptions.merge())
                    .await()
            } catch (_: Exception) {
            } finally {
                isResettingStats = false
            }
        }
    }

    fun reproducirEmisora(emisora: Emisora) {
        if (isPlaying) {
            persistirTiempoEscuchado()
        }
        emisoraSeleccionada = emisora
        playerError = null
        val stream = emisora.urls.trim()
        if (stream.isBlank()) {
            playerError = "No URL"
            return
        }
        val player = exoPlayer ?: return
        try {
            isBuffering = true
            sessionStartRealtime = SystemClock.elapsedRealtime()
            tickEnVivo = 0L
            player.setMediaItem(MediaItem.fromUri(stream))
            player.prepare()
            player.play()
        } catch (e: Exception) {
            isBuffering = false
            sessionStartRealtime = null
            tickEnVivo = 0L
            playerError = e.localizedMessage ?: "Error"
        }
    }

    fun alternarFavorita(paso: Int) {
        if (emisorasFavoritas.isEmpty()) return
        val actualId = emisoraSeleccionada?.id
        val idxActual = emisorasFavoritas.indexOfFirst { it.id == actualId }
        val nextIdx = if (idxActual == -1) {
            0
        } else {
            ((idxActual + paso) % emisorasFavoritas.size + emisorasFavoritas.size) % emisorasFavoritas.size
        }
        reproducirEmisora(emisorasFavoritas[nextIdx])
    }

    onAnteriorFavoritaRef = { alternarFavorita(-1) }
    onSiguienteFavoritaRef = { alternarFavorita(1) }

    DisposableEffect(exoPlayer) {
        val player = exoPlayer ?: return@DisposableEffect onDispose {}
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                if (playing) {
                    isPlaying = true
                    if (sessionStartRealtime == null && emisoraSeleccionada != null) {
                        sessionStartRealtime = SystemClock.elapsedRealtime()
                    }
                } else {
                    if (isPlaying) {
                        persistirTiempoEscuchado()
                    }
                    isPlaying = false
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_SEEK) {
                    onSiguienteFavoritaRef()
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                if (isPlaying) {
                    persistirTiempoEscuchado()
                }
                isPlaying = false
                isBuffering = false
                playerError = error.errorCodeName
            }
        }
        player.addListener(listener)

        val beamMediaSession = try {
            val launchIntent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            MediaSession.Builder(context, player)
                .setSessionActivity(pendingIntent)
                .build()
        } catch (_: Exception) {
            null
        }

        onDispose {
            persistirTiempoEscuchado()
            try {
                beamMediaSession?.release()
            } catch (_: Exception) {
            }
            try {
                player.removeListener(listener)
                player.release()
            } catch (_: Exception) {
            }
        }
    }

    fun alternarPlayPause() {
        if (emisoraSeleccionada == null) return
        val player = exoPlayer ?: return
        playerError = null
        try {
            if (player.isPlaying) {
                persistirTiempoEscuchado()
                player.pause()
            } else {
                if (player.playbackState == Player.STATE_IDLE) {
                    reproducirEmisora(emisoraSeleccionada!!)
                } else {
                    sessionStartRealtime = SystemClock.elapsedRealtime()
                    player.play()
                }
            }
        } catch (_: Exception) {
        }
    }

    fun toggleFavorito(emisoraId: String) {
        val firestore = db ?: return
        val actualizado = favoritosIds.toMutableSet().apply {
            if (contains(emisoraId)) remove(emisoraId) else add(emisoraId)
        }
        favoritosIds = actualizado
        coroutineScope.launch {
            try {
                firestore.collection("usuarios")
                    .document(user.uid)
                    .set(mapOf("favoritos" to actualizado.toList()), SetOptions.merge())
                    .await()
            } catch (_: Exception) {
            }
        }
    }

    DisposableEffect(db) {
        val firestore = db
        if (firestore == null) {
            isLoading = false
            errorMessage = "Firestore"
            return@DisposableEffect onDispose {}
        }
        val registration = firestore.collection("emisoras")
            .addSnapshotListener { snapshot, error ->
                isLoading = false
                if (error != null) {
                    errorMessage = error.localizedMessage ?: "Error"
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    errorMessage = null
                    val lista = snapshot.documents.mapNotNull { doc ->
                        val activa = doc.getBoolean("activa") ?: true
                        if (!activa) return@mapNotNull null
                        Emisora(
                            id = doc.id,
                            pais = doc.getString("Pais") ?: doc.getString("pais").orEmpty(),
                            activa = activa,
                            favicon = doc.getString("favicon").orEmpty(),
                            nombre = doc.getString("nombre").orEmpty().ifBlank { doc.id },
                            ubicacion = doc.getString("ubicacion").orEmpty(),
                            urls = doc.getString("urls").orEmpty(),
                            categoria = doc.getString("categoria").orEmpty(),
                            genero = doc.getString("genero").orEmpty(),
                            latitud = doc.getDouble("latitud"),
                            longitud = doc.getDouble("longitud")
                        )
                    }
                    emisoras = lista
                }
            }

        onDispose {
            registration.remove()
        }
    }

    DisposableEffect(db, user.uid) {
        val firestore = db ?: return@DisposableEffect onDispose {}
        val favReg = firestore.collection("usuarios")
            .document(user.uid)
            .addSnapshotListener { docSnapshot, _ ->
                if (docSnapshot != null && docSnapshot.exists()) {
                    val rawList = docSnapshot.get("favoritos") as? List<*>
                    if (rawList != null) {
                        favoritosIds = rawList.filterNotNull().map { it.toString() }.toSet()
                    }
                    val totalRemote = docSnapshot.getLong("tiempoTotalSegundos")
                    if (totalRemote != null && sessionStartRealtime == null && !isResettingStats) {
                        tiempoTotalSegundos = totalRemote.coerceAtLeast(0L)
                    }
                    if (docSnapshot.contains("tiempoPorEmisora") && sessionStartRealtime == null && !isResettingStats) {
                        tiempoPorEmisora = extraerMapaTiempos(docSnapshot.get("tiempoPorEmisora"))
                    }
                    if (docSnapshot.contains("tiempoPorDia") && sessionStartRealtime == null && !isResettingStats) {
                        tiempoPorDia = extraerMapaTiempos(docSnapshot.get("tiempoPorDia"))
                    }
                }
            }
        onDispose {
            favReg.remove()
        }
    }

    val emisorasBuscadas = remember(emisoras, searchQuery) {
        val q = normalizarClave(searchQuery)
        if (q.isEmpty()) {
            emisoras
        } else {
            emisoras.filter { e ->
                val registroCompleto = normalizarClave(
                    listOf(
                        e.id,
                        e.nombre,
                        e.genero,
                        e.categoria,
                        e.ubicacion,
                        e.pais,
                        e.urls
                    ).joinToString(" ")
                )
                registroCompleto.contains(q)
            }
        }
    }

    val extraActivo: Long = if (isPlaying && emisoraSeleccionada != null) tickEnVivo else 0L
    val idActiva: String? = if (isPlaying) emisoraSeleccionada?.id else null
    val hoyIso = fechaHoyIso()

    val tiempoTotalAlDia: Long = tiempoTotalSegundos + extraActivo

    val mapaEmisorasAlDia: Map<String, Long> = remember(tiempoPorEmisora, idActiva, extraActivo) {
        if (idActiva != null && extraActivo > 0L) {
            acumularSegundoEnMapa(tiempoPorEmisora, idActiva, extraActivo)
        } else {
            tiempoPorEmisora
        }
    }

    val mapaDiasAlDia: Map<String, Long> = remember(tiempoPorDia, hoyIso, extraActivo) {
        if (extraActivo > 0L) {
            acumularSegundoEnMapa(tiempoPorDia, hoyIso, extraActivo)
        } else {
            tiempoPorDia
        }
    }

    val top10Emisoras: List<EmisoraStatItem> = remember(emisoras, mapaEmisorasAlDia) {
        val porId: Map<String, Emisora> = emisoras.associateBy { it.id }
        mapaEmisorasAlDia.entries
            .filter { entry -> entry.value > 0L }
            .sortedByDescending { entry -> entry.value }
            .take(10)
            .map { entry ->
                val base = porId[entry.key] ?: Emisora(id = entry.key, nombre = entry.key)
                EmisoraStatItem(emisora = base, segundos = entry.value)
            }
    }

    val rankingPaises: List<EtiquetaStatItem> = remember(emisoras, mapaEmisorasAlDia) {
        val porId: Map<String, Emisora> = emisoras.associateBy { it.id }
        val acum = LinkedHashMap<String, Long>()
        for ((idEmisora, seg) in mapaEmisorasAlDia) {
            if (seg <= 0L) continue
            val pais = porId[idEmisora]?.pais?.trim().orEmpty().ifBlank { "Sin país" }
            acum[pais] = (acum[pais] ?: 0L) + seg
        }
        acum.entries
            .sortedByDescending { it.value }
            .map { EtiquetaStatItem(etiqueta = it.key, segundos = it.value) }
    }

    val rankingGeneros: List<EtiquetaStatItem> = remember(emisoras, mapaEmisorasAlDia) {
        val porId: Map<String, Emisora> = emisoras.associateBy { it.id }
        val acum = LinkedHashMap<String, Long>()
        for ((idEmisora, seg) in mapaEmisorasAlDia) {
            if (seg <= 0L) continue
            val em = porId[idEmisora]
            val genero = em?.genero?.trim().orEmpty()
                .ifBlank { em?.categoria?.trim().orEmpty() }
                .ifBlank { "General" }
            acum[genero] = (acum[genero] ?: 0L) + seg
        }
        acum.entries
            .sortedByDescending { it.value }
            .map { EtiquetaStatItem(etiqueta = it.key, segundos = it.value) }
    }

    val segundosEnFavoritos: Long = remember(mapaEmisorasAlDia, favoritosIds) {
        mapaEmisorasAlDia.entries
            .filter { favoritosIds.contains(it.key) }
            .sumOf { it.value }
    }

    val dias7: List<DiaStatItem> = remember(mapaDiasAlDia) {
        ultimos7Dias(mapaDiasAlDia)
    }

    val coordsActivas = remember(emisoraSeleccionada) {
        emisoraSeleccionada?.let { resolverCoordenadasEmisora(it) }
    }

    val dialActivo = remember(emisoraSeleccionada) {
        extraerDialEmisora(emisoraSeleccionada)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TopNavPillButton(
                active = currentTab == BeamTab.FAVORITOS,
                onClick = { currentTab = BeamTab.FAVORITOS }
            ) {
                HeartIconCanvas(
                    filled = currentTab == BeamTab.FAVORITOS,
                    tint = if (currentTab == BeamTab.FAVORITOS) BeamActiveBlue else BeamSkyHalo,
                    iconSize = 32.dp
                )
            }

            TopNavPillButton(
                active = currentTab == BeamTab.BUSCAR,
                onClick = { currentTab = BeamTab.BUSCAR }
            ) {
                SearchIconCanvas(
                    tint = if (currentTab == BeamTab.BUSCAR) Color.White else BeamSkyHalo,
                    iconSize = 32.dp
                )
            }

            TopNavPillButton(
                active = currentTab == BeamTab.ESTADISTICAS,
                onClick = {
                    if (isPlaying) {
                        persistirTiempoEscuchado()
                    }
                    currentTab = BeamTab.ESTADISTICAS
                }
            ) {
                StatsIconCanvas(
                    tint = if (currentTab == BeamTab.ESTADISTICAS) BeamActiveBlue else BeamSkyHalo,
                    iconSize = 32.dp
                )
            }

            TopNavPillButton(
                active = false,
                onClick = {
                    try {
                        exoPlayer?.stop()
                    } catch (_: Exception) {
                    }
                    persistirTiempoEscuchado {
                        onSignOut()
                    }
                }
            ) {
                ExitIconCanvas(
                    tint = BeamSkyHalo,
                    iconSize = 32.dp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (currentTab != BeamTab.ESTADISTICAS) {
            WorldMapPlayerCard(
                emisora = emisoraSeleccionada,
                dialTexto = dialActivo,
                latitud = coordsActivas?.first,
                longitud = coordsActivas?.second,
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                playerError = playerError,
                hasMultipleFavorites = emisorasFavoritas.size > 1,
                onPrevFavorite = { alternarFavorita(-1) },
                onNextFavorite = { alternarFavorita(1) },
                onTogglePlayPause = { alternarPlayPause() }
            )

            Spacer(modifier = Modifier.height(14.dp))
        }

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = BeamBlueBase)
                }
            }

            errorMessage != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            currentTab == BeamTab.FAVORITOS -> {
                FavoritosGridView(
                    favoritas = emisorasFavoritas,
                    emisoraActivaId = emisoraSeleccionada?.id,
                    isPlaying = isPlaying,
                    onSelectEmisora = { reproducirEmisora(it) },
                    onGoBuscar = { currentTab = BeamTab.BUSCAR }
                )
            }

            currentTab == BeamTab.BUSCAR -> {
                BuscarEmisorasView(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    resultados = emisorasBuscadas,
                    favoritosIds = favoritosIds,
                    emisoraActivaId = emisoraSeleccionada?.id,
                    isPlaying = isPlaying,
                    onSelectEmisora = { reproducirEmisora(it) },
                    onToggleFavorito = { toggleFavorito(it) }
                )
            }

            else -> {
                EstadisticasUsuarioView(
                    tiempoTotalSegundos = tiempoTotalAlDia,
                    segundosEnFavoritos = segundosEnFavoritos,
                    dias7 = dias7,
                    top10 = top10Emisoras,
                    paises = rankingPaises,
                    generos = rankingGeneros,
                    emisoraActivaId = emisoraSeleccionada?.id,
                    isPlaying = isPlaying,
                    isResetting = isResettingStats,
                    onReiniciarEstadisticas = { reiniciarEstadisticasUsuario() },
                    onSelectEmisora = {
                        reproducirEmisora(it)
                        currentTab = BeamTab.FAVORITOS
                    }
                )
            }
        }
    }
}

@Composable
private fun EstadisticasUsuarioView(
    tiempoTotalSegundos: Long,
    segundosEnFavoritos: Long,
    dias7: List<DiaStatItem>,
    top10: List<EmisoraStatItem>,
    paises: List<EtiquetaStatItem>,
    generos: List<EtiquetaStatItem>,
    emisoraActivaId: String?,
    isPlaying: Boolean,
    isResetting: Boolean,
    onReiniciarEstadisticas: () -> Unit,
    onSelectEmisora: (Emisora) -> Unit
) {
    var confirmReset by remember { mutableStateOf(false) }
    var selectedDiaIndex by remember(dias7) {
        mutableStateOf(dias7.indices.maxByOrNull { dias7[it].segundos } ?: (dias7.size - 1).coerceAtLeast(0))
    }

    val diaPico = remember(dias7) {
        dias7.maxByOrNull { it.segundos }
    }
    val diaSeleccionado = dias7.getOrNull(selectedDiaIndex) ?: diaPico
    val maxDiaSegundos = remember(dias7) {
        (dias7.maxOfOrNull { it.segundos } ?: 1L).coerceAtLeast(1L)
    }
    val pctFavoritos = remember(tiempoTotalSegundos, segundosEnFavoritos) {
        if (tiempoTotalSegundos <= 0L) 0 else ((segundosEnFavoritos * 100L) / tiempoTotalSegundos).toInt().coerceIn(0, 100)
    }
    val maxEmisoraSegundos = remember(top10) {
        (top10.maxOfOrNull { it.segundos } ?: 1L).coerceAtLeast(1L)
    }
    val maxPaisSegundos = remember(paises) {
        (paises.maxOfOrNull { it.segundos } ?: 1L).coerceAtLeast(1L)
    }
    val maxGeneroSegundos = remember(generos) {
        (generos.maxOfOrNull { it.segundos } ?: 1L).coerceAtLeast(1L)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tu actividad",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                if (isResetting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = BeamActiveBlue
                    )
                } else if (!confirmReset) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x16FFFFFF))
                            .border(1.dp, Color(0x338CD3FF), RoundedCornerShape(10.dp))
                            .clickable(enabled = tiempoTotalSegundos > 0L) {
                                confirmReset = true
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Reiniciar",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (tiempoTotalSegundos > 0L) BeamSkyHalo else BeamSkyHalo.copy(alpha = 0.4f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x28FF6B6B))
                                .border(1.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(10.dp))
                                .clickable {
                                    confirmReset = false
                                    onReiniciarEstadisticas()
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Confirmar",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x14FFFFFF))
                                .border(1.dp, Color(0x2E8CD3FF), RoundedCornerShape(10.dp))
                                .clickable { confirmReset = false }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Cancelar",
                                style = MaterialTheme.typography.labelMedium,
                                color = BeamSkyHalo
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.25f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x180099FF))
                        .border(1.dp, Color(0x2E8CD3FF), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 11.dp)
                ) {
                    Text(
                        text = formatearDuracionHms(tiempoTotalSegundos),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Total",
                        style = MaterialTheme.typography.labelSmall,
                        color = BeamSkyHalo
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1.35f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x180099FF))
                        .border(1.dp, Color(0x2E8CD3FF), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 11.dp)
                ) {
                    val picoTexto = if (diaPico != null && diaPico.segundos > 0L) {
                        "${diaPico.etiquetaCorta} · ${formatearDuracionHms(diaPico.segundos)}"
                    } else {
                        "—"
                    }
                    Text(
                        text = picoTexto,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = BeamActiveBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Día pico",
                        style = MaterialTheme.typography.labelSmall,
                        color = BeamSkyHalo
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.8f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x180099FF))
                        .border(1.dp, Color(0x2E8CD3FF), RoundedCornerShape(16.dp))
                        .padding(horizontal = 10.dp, vertical = 11.dp)
                ) {
                    Text(
                        text = "$pctFavoritos%",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Favs",
                        style = MaterialTheme.typography.labelSmall,
                        color = BeamSkyHalo
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0x140099FF))
                    .border(1.dp, Color(0x2E8CD3FF), RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tiempo por día",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (diaSeleccionado != null) {
                        Text(
                            text = "${diaSeleccionado.fechaIso} · ${formatearDuracionHms(diaSeleccionado.segundos)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = BeamActiveBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(116.dp)
                        .pointerInput(dias7) {
                            detectTapGestures { offset ->
                                if (dias7.isEmpty()) return@detectTapGestures
                                val barSlot = size.width / dias7.size.toFloat()
                                val idx = (offset.x / barSlot).toInt().coerceIn(0, dias7.size - 1)
                                selectedDiaIndex = idx
                            }
                        }
                ) {
                    if (dias7.isEmpty()) return@Canvas
                    val n = dias7.size
                    val slotWidth = size.width / n.toFloat()
                    val barWidth = (slotWidth * 0.48f).coerceAtLeast(10f)
                    val bottomPadding = 6f
                    val maxBarHeight = (size.height - bottomPadding).coerceAtLeast(12f)

                    drawLine(
                        color = Color(0x248CD3FF),
                        start = Offset(0f, size.height - 1f),
                        end = Offset(size.width, size.height - 1f),
                        strokeWidth = 1.5f
                    )

                    dias7.forEachIndexed { idx, dia ->
                        val ratio = if (dia.segundos > 0L) {
                            (dia.segundos.toFloat() / maxDiaSegundos.toFloat()).coerceIn(0.08f, 1f)
                        } else {
                            0.02f
                        }
                        val barH = maxBarHeight * ratio
                        val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                        val top = size.height - bottomPadding - barH

                        val esSeleccionado = idx == selectedDiaIndex
                        val esPico = dia.segundos > 0L && dia.segundos == maxDiaSegundos
                        val colorBarra = when {
                            esSeleccionado -> BeamActiveBlue
                            esPico -> BeamBlueBase
                            dia.segundos > 0L -> BeamSkyHalo.copy(alpha = 0.55f)
                            else -> Color(0x1C8CD3FF)
                        }

                        drawRoundRect(
                            color = colorBarra,
                            topLeft = Offset(left, top),
                            size = Size(barWidth, barH),
                            cornerRadius = CornerRadius(7f, 7f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    dias7.forEachIndexed { idx, dia ->
                        val esSeleccionado = idx == selectedDiaIndex
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedDiaIndex = idx },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = dia.etiquetaCorta,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (esSeleccionado) FontWeight.Bold else FontWeight.Normal,
                                color = if (esSeleccionado) Color.White else BeamSkyHalo,
                                maxLines = 1
                            )
                            Text(
                                text = formatearDuracionHms(dia.segundos),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (esSeleccionado) BeamActiveBlue else BeamSkyHalo.copy(alpha = 0.75f),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (paises.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0x0EFFFFFF))
                        .border(1.dp, Color(0x1E8CD3FF), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Por país",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    paises.take(5).forEach { item ->
                        val ratio = (item.segundos.toFloat() / maxPaisSegundos.toFloat()).coerceIn(0.08f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = item.etiqueta,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = formatearDuracionHms(item.segundos),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BeamSkyHalo
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x1A8CD3FF))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(BeamTealAccent)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (generos.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0x0EFFFFFF))
                        .border(1.dp, Color(0x1E8CD3FF), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Por género",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    generos.take(5).forEach { item ->
                        val ratio = (item.segundos.toFloat() / maxGeneroSegundos.toFloat()).coerceIn(0.08f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = item.etiqueta,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = formatearDuracionHms(item.segundos),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BeamSkyHalo
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x1A8CD3FF))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(BeamBlueBase)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Top 10 emisoras",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        if (top10.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "0s",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            itemsIndexed(top10, key = { _, item -> item.emisora.id }) { index, item ->
                val esActiva = item.emisora.id == emisoraActivaId
                val sonando = esActiva && isPlaying
                val ratio = (item.segundos.toFloat() / maxEmisoraSegundos.toFloat()).coerceIn(0.08f, 1f)
                val bgColor = when {
                    sonando -> Color(0x300099FF)
                    esActiva -> Color(0x220099FF)
                    else -> Color(0x0EFFFFFF)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(bgColor)
                        .border(1.dp, Color(0x1E8CD3FF), RoundedCornerShape(16.dp))
                        .clickable { onSelectEmisora(item.emisora) }
                        .padding(horizontal = 14.dp, vertical = 11.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#${index + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (index == 0) BeamActiveBlue else BeamSkyHalo,
                            modifier = Modifier.width(28.dp)
                        )
                        EmisoraLogoAvatar(
                            url = item.emisora.favicon,
                            nombre = item.emisora.nombre,
                            size = 38.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.emisora.nombre,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val meta = listOf(
                                item.emisora.pais.takeIf { it.isNotBlank() },
                                item.emisora.genero.takeIf { it.isNotBlank() }
                            ).filterNotNull().joinToString(" · ")
                            if (meta.isNotBlank()) {
                                Text(
                                    text = meta,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = formatearDuracionHms(item.segundos),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (sonando) BeamActiveBlue else BeamSkyHalo,
                            maxLines = 1
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Color(0x1A8CD3FF))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(BeamBlueBase, BeamActiveBlue)
                                    )
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorldMapPlayerCard(
    emisora: Emisora?,
    dialTexto: String?,
    latitud: Double?,
    longitud: Double?,
    isPlaying: Boolean,
    isBuffering: Boolean,
    playerError: String?,
    hasMultipleFavorites: Boolean,
    onPrevFavorite: () -> Unit,
    onNextFavorite: () -> Unit,
    onTogglePlayPause: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(184.dp)
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0x1C0099FF))
            .border(1.dp, Color(0x288CD3FF), RoundedCornerShape(20.dp))
    ) {
        WorldMapEmissionCanvas(
            latitud = latitud,
            longitud = longitud,
            isPlaying = isPlaying && emisora != null,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val dotColor = when {
                        emisora == null -> BeamSkyHalo.copy(alpha = 0.6f)
                        isPlaying -> BeamActiveBlue
                        isBuffering -> BeamAmberAccent
                        else -> BeamSkyHalo
                    }
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    val estadoLabel = when {
                        emisora == null -> "Beam"
                        isBuffering -> "..."
                        isPlaying -> "Live"
                        else -> "Paused"
                    }
                    Text(
                        text = estadoLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (emisora != null && isPlaying) BeamActiveBlue else BeamSkyHalo,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (dialTexto != null) {
                    Text(
                        text = dialTexto,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = BeamSkyHalo
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    EmisoraLogoAvatar(
                        url = emisora?.favicon.orEmpty(),
                        nombre = emisora?.nombre.orEmpty(),
                        size = 52.dp,
                        transparentBackdrop = true
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = emisora?.nombre ?: "—",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val ciudadInfo = listOfNotNull(
                            emisora?.ubicacion?.takeIf { it.isNotBlank() },
                            emisora?.pais?.takeIf { it.isNotBlank() }
                        ).joinToString(", ")
                        Text(
                            text = ciudadInfo.ifBlank { "FM" },
                            style = MaterialTheme.typography.bodySmall,
                            color = BeamSkyHalo,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (hasMultipleFavorites) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0x28071A2B))
                                .border(1.dp, Color(0x458CD3FF), CircleShape)
                                .clickable(onClick = onPrevFavorite),
                            contentAlignment = Alignment.Center
                        ) {
                            StepArrowIconCanvas(forward = false, tint = BeamSkyHalo, iconSize = 18.dp)
                        }
                    }

                    if (emisora != null) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .shadow(elevation = 6.dp, shape = CircleShape)
                                .clip(CircleShape)
                                .background(BeamBlueBase)
                                .border(1.dp, BeamSkyHalo.copy(alpha = 0.45f), CircleShape)
                                .clickable(onClick = onTogglePlayPause),
                            contentAlignment = Alignment.Center
                        ) {
                            PlayPauseIconCanvas(
                                isPlaying = isPlaying,
                                tint = Color.White
                            )
                        }
                    }

                    if (hasMultipleFavorites) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0x28071A2B))
                                .border(1.dp, Color(0x458CD3FF), CircleShape)
                                .clickable(onClick = onNextFavorite),
                            contentAlignment = Alignment.Center
                        ) {
                            StepArrowIconCanvas(forward = true, tint = BeamSkyHalo, iconSize = 18.dp)
                        }
                    }
                }
            }
        }
    }

    if (playerError != null) {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = playerError,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error
        )
    }
}

@Composable
private fun FavoritosGridView(
    favoritas: List<Emisora>,
    emisoraActivaId: String?,
    isPlaying: Boolean,
    onSelectEmisora: (Emisora) -> Unit,
    onGoBuscar: () -> Unit
) {
    if (favoritas.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(BeamBlueBase)
                    .clickable(onClick = onGoBuscar),
                contentAlignment = Alignment.Center
            ) {
                SearchIconCanvas(tint = Color.White, iconSize = 24.dp)
            }
        }
        return
    }

    val filas = remember(favoritas) {
        favoritas.chunked(4)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        items(filas) { fila ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                fila.forEach { emisora ->
                    val esActiva = emisora.id == emisoraActivaId
                    val sonando = esActiva && isPlaying
                    val cardBg = when {
                        sonando -> Color(0x300099FF)
                        esActiva -> Color(0x240099FF)
                        else -> Color(0x12FFFFFF)
                    }
                    val cardBorder = if (sonando || esActiva) {
                        Color(0x5538BDF8)
                    } else {
                        Color(0x1E8CD3FF)
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .shadow(elevation = if (sonando) 6.dp else 2.dp, shape = RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .background(cardBg)
                            .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
                            .clickable { onSelectEmisora(emisora) }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            EmisoraLogoAvatar(
                                url = emisora.favicon,
                                nombre = emisora.nombre,
                                size = 44.dp
                            )
                            if (sonando) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(BeamActiveBlue)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = emisora.nombre,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BuscarEmisorasView(
    query: String,
    onQueryChange: (String) -> Unit,
    resultados: List<Emisora>,
    favoritosIds: Set<String>,
    emisoraActivaId: String?,
    isPlaying: Boolean,
    onSelectEmisora: (Emisora) -> Unit,
    onToggleFavorito: (String) -> Unit
) {
    val searchFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BeamBlueBase,
        unfocusedBorderColor = Color(0x338CD3FF),
        focusedTextColor = Color(0xFFF5FAFF),
        unfocusedTextColor = Color(0xFFE6F3FC),
        cursorColor = BeamBlueBase,
        focusedContainerColor = Color(0x140099FF),
        unfocusedContainerColor = Color(0x0DFFFFFF)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                leadingIcon = { SearchIconCanvas(tint = BeamSkyHalo, iconSize = 20.dp) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable { onQueryChange("") },
                            contentAlignment = Alignment.Center
                        ) {
                            CloseIconCanvas(tint = BeamSkyHalo)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = searchFieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            )
        }

        if (resultados.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "0",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(resultados, key = { it.id }) { emisora ->
                val esActiva = emisora.id == emisoraActivaId
                val sonando = esActiva && isPlaying
                val esFav = favoritosIds.contains(emisora.id)
                val bgColor = when {
                    sonando -> Color(0x300099FF)
                    esActiva -> Color(0x220099FF)
                    else -> Color(0x0EFFFFFF)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(bgColor)
                        .border(1.dp, Color(0x1C8CD3FF), RoundedCornerShape(16.dp))
                        .clickable { onSelectEmisora(emisora) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EmisoraLogoAvatar(
                        url = emisora.favicon,
                        nombre = emisora.nombre,
                        size = 42.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (sonando) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(BeamActiveBlue)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = emisora.nombre,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        val lugar = listOf(emisora.ubicacion, emisora.pais)
                            .filter { it.isNotBlank() }
                            .joinToString(" • ")
                        val detalle = listOf(lugar, emisora.genero)
                            .filter { it.isNotBlank() }
                            .joinToString(" | ")
                        if (detalle.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = detalle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable { onToggleFavorito(emisora.id) },
                        contentAlignment = Alignment.Center
                    ) {
                        HeartIconCanvas(
                            filled = esFav,
                            tint = if (esFav) BeamBlueBase else BeamSkyHalo,
                            iconSize = 20.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(
    auth: FirebaseAuth,
    authManager: GoogleAuthManager,
    onAuthenticated: (FirebaseUser) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    var isLoading by remember { mutableStateOf(false) }
    var statusIconOk by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    var isRegisterMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val glassFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BeamBlueBase,
        unfocusedBorderColor = Color(0x3D8CD3FF),
        focusedTextColor = Color(0xFFF5FAFF),
        unfocusedTextColor = Color(0xFFE6F3FC),
        cursorColor = BeamBlueBase,
        focusedContainerColor = Color(0x140099FF),
        unfocusedContainerColor = Color(0x0DFFFFFF)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BeamPulseLogo(size = 86.dp)

        Spacer(modifier = Modifier.height(28.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                statusMessage = null
            },
            leadingIcon = { MailIconCanvas(tint = BeamSkyHalo) },
            placeholder = {
                Text(
                    text = "@",
                    color = Color(0xFF9EC3DC)
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = glassFieldColors,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                statusMessage = null
            },
            leadingIcon = { LockIconCanvas(tint = BeamSkyHalo) },
            placeholder = {
                Text(
                    text = "••••••••",
                    color = Color(0xFF9EC3DC)
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = glassFieldColors,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        if (isRegisterMode) {
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    statusMessage = null
                },
                leadingIcon = { LockIconCanvas(tint = BeamTealAccent) },
                placeholder = {
                    Text(
                        text = "••••••••",
                        color = Color(0xFF9EC3DC)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = glassFieldColors,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    statusMessage = null
                    statusIconOk = false
                    val cleanEmail = email.trim()

                    if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) {
                        statusMessage = "@"
                        return@Button
                    }

                    if (isRegisterMode) {
                        val validationError = validarNuevaContrasena(password, confirmPassword)
                        if (validationError != null) {
                            statusMessage = validationError
                            return@Button
                        }
                    } else {
                        if (password.isBlank()) {
                            statusMessage = "•••"
                            return@Button
                        }
                    }

                    isLoading = true
                    coroutineScope.launch {
                        try {
                            val result = if (isRegisterMode) {
                                auth.createUserWithEmailAndPassword(cleanEmail, password).await()
                            } else {
                                auth.signInWithEmailAndPassword(cleanEmail, password).await()
                            }
                            val user = result.user
                            password = ""
                            confirmPassword = ""
                            if (user != null) {
                                onAuthenticated(user)
                            }
                        } catch (e: Exception) {
                            statusIconOk = false
                            statusMessage = e.localizedMessage ?: "Error"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BeamBlueBase,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    ExitIconCanvas(tint = Color.White, iconSize = 22.dp)
                }
            }

            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isRegisterMode) Color(0x380099FF) else Color(0x12FFFFFF))
                    .border(
                        1.dp,
                        if (isRegisterMode) BeamBlueBase else Color(0x458CD3FF),
                        RoundedCornerShape(14.dp)
                    )
                    .clickable(enabled = !isLoading) {
                        statusMessage = null
                        isRegisterMode = !isRegisterMode
                        confirmPassword = ""
                    },
                contentAlignment = Alignment.Center
            ) {
                UserSwitchIconCanvas(
                    isRegisterMode = isRegisterMode,
                    tint = if (isRegisterMode) Color.White else BeamSkyHalo
                )
            }

            if (!isRegisterMode) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x12FFFFFF))
                        .border(1.dp, Color(0x458CD3FF), RoundedCornerShape(14.dp))
                        .clickable(enabled = !isLoading) {
                            statusMessage = null
                            statusIconOk = false
                            val cleanEmail = email.trim()
                            if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) {
                                statusMessage = "@"
                                return@clickable
                            }
                            isLoading = true
                            coroutineScope.launch {
                                try {
                                    auth.sendPasswordResetEmail(cleanEmail).await()
                                    statusIconOk = true
                                    statusMessage = "✓ $cleanEmail"
                                } catch (e: Exception) {
                                    statusIconOk = false
                                    statusMessage = e.localizedMessage ?: "Error"
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    KeyResetIconCanvas(tint = BeamAmberAccent)
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = Color(0x2E8CD3FF)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(BeamSkyHalo.copy(alpha = 0.5f))
            )
            Spacer(modifier = Modifier.width(12.dp))
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = Color(0x2E8CD3FF)
            )
        }

        OutlinedButton(
            onClick = {
                statusMessage = null
                statusIconOk = false
                isLoading = true
                coroutineScope.launch {
                    val result = authManager.signInWithGoogle()
                    isLoading = false
                    result.onSuccess { user ->
                        onAuthenticated(user)
                    }.onFailure { err ->
                        statusMessage = err.message ?: "Google"
                    }
                }
            },
            enabled = !isLoading,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, Color(0x458CD3FF)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color(0x1200B8D9),
                contentColor = Color(0xFFEAF7FF)
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            GoogleGIconCanvas()
        }

        if (statusMessage != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = statusMessage!!,
                color = if (statusIconOk) BeamActiveBlue else MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}