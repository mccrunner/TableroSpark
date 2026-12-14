package com.mc.tablerospark

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// ---------- Colores ----------
internal val Blanco = Color(0xFFF5F5F7)
internal val BlancoSuave = Color(0xB3F5F5F7) // blanco al 70 %

// ---------- Íconos (dibujados con trazos, en una cuadrícula de 24x24) ----------
private const val GLIFO_RADIO = "M4 9h16v11H4zM8 9l9-5M8 15h4M16 15h.01"
private const val GLIFO_MUSICA = "M9 18V5l12-2v13M9 18a3 3 0 1 1-3-3 3 3 0 0 1 3 3zM21 16a3 3 0 1 1-3-3 3 3 0 0 1 3 3z"
private const val GLIFO_MAPA = "M12 21s-7-6.2-7-11a7 7 0 0 1 14 0c0 4.8-7 11-7 11zM12 12.5a2.5 2.5 0 1 0 0-5 2.5 2.5 0 0 0 0 5z"
private const val GLIFO_TELEFONO = "M22 16.9v3a2 2 0 0 1-2.2 2 19.8 19.8 0 0 1-8.6-3.1 19.5 19.5 0 0 1-6-6A19.8 19.8 0 0 1 2.1 4.2 2 2 0 0 1 4.1 2h3a2 2 0 0 1 2 1.7c0.1 0.9 0.4 1.8 0.7 2.7a2 2 0 0 1-0.5 2.1L8 9.8a16 16 0 0 0 6 6l1.3-1.3a2 2 0 0 1 2.1-0.5c0.9 0.3 1.8 0.6 2.7 0.7a2 2 0 0 1 1.7 2z"
private const val GLIFO_AJUSTES = "M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6zM12 2v3M12 19v3M4.2 4.2l2.1 2.1M17.7 17.7l2.1 2.1M2 12h3M19 12h3M4.2 19.8l2.1-2.1M17.7 6.3l2.1-2.1"
private const val GLIFO_APPS = "M3 3h7v7H3zM14 3h7v7h-7zM14 14h7v7h-7zM3 14h7v7H3z"
private const val GLIFO_BT = "M7 7l10 10-5 5V2l5 5L7 17"
private const val GLIFO_PLAY = "M8 5v14l11-7z"
private const val GLIFO_PAUSA = "M7 5h4v14H7zM13 5h4v14h-4z"
private const val GLIFO_ANTERIOR = "M11 6v12L3 12zM21 6v12l-8-6z"
private const val GLIFO_SIGUIENTE = "M13 6v12l8-6zM3 6v12l8-6z"
private const val GLIFO_NUBE = "M17.5 19H8a5 5 0 1 1 1-9.9A6 6 0 0 1 20.5 11a4 4 0 0 1-3 8z"
private const val GLIFO_SOL = "M12 17a5 5 0 1 0 0-10 5 5 0 0 0 0 10zM12 1v2M12 21v2M4.2 4.2l1.4 1.4M18.4 18.4l1.4 1.4M1 12h2M21 12h2M4.2 19.8l1.4-1.4M18.4 5.6l1.4-1.4"
private const val GLIFO_LLUVIA = "M16 13v8M8 13v8M12 15v8M20 16.6A5 5 0 0 0 18 7h-1.3A8 8 0 1 0 4 15.3"
private const val GLIFO_TORMENTA = "M19 16.9A5 5 0 0 0 18 7h-1.3a8 8 0 1 0-11.7 8.9M13 11l-4 6h6l-4 6"

// ---------- Apps del dock ----------
private data class AppDock(
    val nombre: String,
    val degradado: List<Color>,
    val glifo: String,
    val abrir: (Context) -> Unit
)

private val appsDelDock = listOf(
    AppDock("Radio", listOf(Color(0xFFFFB340), Color(0xFFFF5A1F)), GLIFO_RADIO) { abrirApp(it, "com.jancar.radio") },
    AppDock("Música", listOf(Color(0xFFFF6B95), Color(0xFFE11D5C)), GLIFO_MUSICA) { abrirApp(it, "com.jancar.music") },
    AppDock("Mapas", listOf(Color(0xFF6EE9FF), Color(0xFF1A8CFF)), GLIFO_MAPA) { abrirApp(it, "com.waze", "com.google.android.apps.maps") },
    AppDock("Teléfono", listOf(Color(0xFF6EF39A), Color(0xFF16B04F)), GLIFO_TELEFONO) { abrirApp(it, "com.jancar.bluetooth") },
    AppDock("Ajustes", listOf(Color(0xFFB4B4BD), Color(0xFF5C5C68)), GLIFO_AJUSTES) {
        // Abre los ajustes completos de Android (los que el radio escondía).
        it.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    },
    // El botón Apps lo maneja el Home directamente (abre el cajón).
    AppDock("Apps", listOf(Color(0xFFA594FF), Color(0xFF5B3DF5)), GLIFO_APPS) { }
)

// Abre la primera app de la lista que esté instalada.
private fun abrirApp(contexto: Context, vararg paquetes: String) {
    for (paquete in paquetes) {
        val intent = contexto.packageManager.getLaunchIntentForPackage(paquete)
        if (intent != null) {
            contexto.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return
        }
    }
    Toast.makeText(contexto, "Esa app no está instalada", Toast.LENGTH_SHORT).show()
}

// ---------- El efecto vidrio ----------
// Android 8.1 no puede desenfocar en vivo, así que el vidrio es un degradado
// translúcido con un borde brillante arriba. Sobre el fondo de luces se ve igual.
internal fun Modifier.vidrio(radio: Dp): Modifier {
    val forma = RoundedCornerShape(radio)
    return this
        .clip(forma)
        .background(
            Brush.linearGradient(
                listOf(Color(0x2BFFFFFF), Color(0x0AFFFFFF), Color(0x17FFFFFF))
            )
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(listOf(Color(0x8CFFFFFF), Color(0x1AFFFFFF))),
            shape = forma
        )
}

// ---------- Piezas pequeñas ----------
@Composable
internal fun Glifo(
    trazo: String,
    tamano: Dp,
    color: Color = Color.White,
    grosor: Float = 2f,
    relleno: Boolean = false
) {
    val camino = remember(trazo) { PathParser().parsePathString(trazo).toPath() }
    Canvas(Modifier.size(tamano)) {
        val escala = size.width / 24f
        scale(escala, escala, pivot = Offset.Zero) {
            if (relleno) {
                drawPath(camino, color)
            } else {
                drawPath(
                    camino, color,
                    style = Stroke(width = grosor, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

@Composable
private fun BotonVidrio(tamano: Dp, alTocar: () -> Unit, contenido: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .size(tamano)
            .vidrio(tamano / 2)
            .clickable(onClick = alTocar),
        contentAlignment = Alignment.Center,
        content = contenido
    )
}

// ---------- Fondo: luces de colores + tu MC ----------
@Composable
private fun FondoLuces() {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF07070B))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            fun luz(x: Float, y: Float, radio: Float, color: Color) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(color, Color.Transparent),
                        center = Offset(x, y),
                        radius = radio
                    ),
                    radius = radio,
                    center = Offset(x, y)
                )
            }
            luz(size.width * 0.36f, size.height * 0.18f, 280.dp.toPx(), Color(0xCC7C3AED)) // morado
            luz(size.width * 1.00f, size.height * 0.73f, 260.dp.toPx(), Color(0x9906B6D4)) // cian
            luz(size.width * 0.55f, size.height * 1.00f, 230.dp.toPx(), Color(0x99F97316)) // naranja
        }
        Image(
            painter = painterResource(R.drawable.mc_logo),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = 118.dp, y = (-19).dp)
                .width(420.dp)
                .alpha(0.10f)
        )
    }
}

// ---------- Dock de la izquierda ----------
@Composable
private fun Dock(alAbrirApps: () -> Unit) {
    val contexto = LocalContext.current
    Column(
        modifier = Modifier
            .width(88.dp)
            .fillMaxHeight()
            .vidrio(34.dp)
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        appsDelDock.forEach { app ->
            val forma = RoundedCornerShape(15.dp)
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(forma)
                    .background(Brush.verticalGradient(app.degradado))
                    .border(1.dp, Brush.verticalGradient(listOf(Color(0x73FFFFFF), Color.Transparent)), forma)
                    .clickable {
                        if (app.glifo == GLIFO_APPS) alAbrirApps() else app.abrir(contexto)
                    }
                    .semantics { contentDescription = app.nombre },
                contentAlignment = Alignment.Center
            ) {
                Glifo(app.glifo, 30.dp)
            }
        }
    }
}

// ---------- Tarjeta de música (lo que suene: en el carro, el Bluetooth del iPhone) ----------
@Composable
private fun TarjetaMusica(modifier: Modifier) {
    val musica = rememberControlMusica()
    val cancion = musica.estado
    val hayCancion = cancion != null && cancion.titulo.isNotBlank()

    val titulo = when {
        !musica.hayPermiso -> "Activa la música"
        hayCancion -> cancion!!.titulo
        else -> "Nada sonando"
    }
    val subtitulo = when {
        !musica.hayPermiso -> "Toca aquí y dale permiso a TableroSpark"
        hayCancion -> cancion!!.artista
        else -> "Pon música desde tu celular"
    }
    val avance = if (cancion != null && cancion.duracionMs > 0)
        (cancion.posicionMs.toFloat() / cancion.duracionMs).coerceIn(0f, 1f) else 0f

    Column(
        modifier = modifier
            .vidrio(32.dp)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Glifo(GLIFO_BT, 15.dp, BlancoSuave, grosor = 2.2f)
            Text("BLUETOOTH", color = BlancoSuave, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
        }
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            DiscoPlateado()
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(
                    // Sin permiso, tocar el texto abre la pantalla para darlo.
                    modifier = if (!musica.hayPermiso) Modifier.clickable { musica.pedirPermiso() } else Modifier
                ) {
                    Text(
                        titulo, color = Blanco, fontSize = 32.sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        subtitulo, color = BlancoSuave, fontSize = 16.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0x2EFFFFFF))
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(avance)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color.White)
                        )
                    }
                    if (cancion != null && cancion.duracionMs > 0) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(formatoTiempo(cancion.posicionMs), color = BlancoSuave, fontSize = 12.sp)
                            Text(
                                "-" + formatoTiempo(cancion.duracionMs - cancion.posicionMs),
                                color = BlancoSuave, fontSize = 12.sp
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    BotonVidrio(56.dp, alTocar = { musica.anterior() }) { Glifo(GLIFO_ANTERIOR, 22.dp, relleno = true) }
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(Color(0xEBFFFFFF))
                            .clickable { musica.playPausa() }
                            .semantics { contentDescription = if (cancion?.sonando == true) "Pausa" else "Reproducir" },
                        contentAlignment = Alignment.Center
                    ) {
                        Glifo(
                            if (cancion?.sonando == true) GLIFO_PAUSA else GLIFO_PLAY,
                            28.dp, Color(0xFF0B0B12), relleno = true
                        )
                    }
                    BotonVidrio(56.dp, alTocar = { musica.siguiente() }) { Glifo(GLIFO_SIGUIENTE, 22.dp, relleno = true) }
                }
            }
        }
    }
}

@Composable
private fun DiscoPlateado() {
    Box(
        modifier = Modifier
            .size(150.dp)
            .clip(CircleShape)
            .background(
                Brush.sweepGradient(
                    listOf(
                        Color(0xD9FFFFFF), Color(0x59787884), Color(0x8CFFFFFF),
                        Color(0x59464650), Color(0xD9FFFFFF)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(118.dp)
                .clip(CircleShape)
                .background(Color(0xD10A0A10)),
            contentAlignment = Alignment.Center
        ) {
            Image(painterResource(R.drawable.mc_logo), contentDescription = null, modifier = Modifier.width(70.dp))
        }
    }
}

// ---------- Reloj con saludo según la hora ----------
@Composable
private fun TarjetaReloj(modifier: Modifier) {
    var ahora by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            ahora = Calendar.getInstance()
            delay(1000)
        }
    }
    val espanol = Locale("es", "CO")
    val hora = SimpleDateFormat("h:mm", espanol).format(ahora.time)
    val fecha = SimpleDateFormat("EEEE, d 'de' MMMM", espanol).format(ahora.time)
        .replaceFirstChar { it.uppercase() }
    val saludo = when (ahora.get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "Buenos días"
        in 12..17 -> "Buenas tardes"
        else -> "Buenas noches"
    } + ", Martín"

    Column(
        modifier = modifier
            .vidrio(32.dp)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(saludo, color = BlancoSuave, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Text(
            hora, color = Blanco, fontSize = 104.sp, fontWeight = FontWeight.ExtraLight,
            letterSpacing = (-4).sp, lineHeight = 108.sp
        )
        Text(fecha, color = Blanco, fontSize = 17.sp, fontWeight = FontWeight.Medium)
    }
}

// ---------- Velocímetro con GPS ----------
// Pide permiso de ubicación la primera vez y escucha el GPS cada segundo.
@Composable
private fun rememberVelocidadKmh(): Int {
    val contexto = LocalContext.current
    var kmh by remember { mutableIntStateOf(0) }
    var hayPermiso by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(contexto, Manifest.permission.ACCESS_FINE_LOCATION) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hayPermiso = it
    }
    LaunchedEffect(Unit) {
        if (!hayPermiso) pedirPermiso.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    DisposableEffect(hayPermiso) {
        val gps = contexto.getSystemService(LocationManager::class.java)
        // En Android 8.1 hay que escribir los 4 métodos, aunque no usemos todos.
        val oyente = object : LocationListener {
            override fun onLocationChanged(ubicacion: Location) {
                kmh = if (ubicacion.hasSpeed()) (ubicacion.speed * 3.6f).roundToInt() else 0
            }
            @Deprecated("Requerido en Android 8.1")
            override fun onStatusChanged(proveedor: String?, estado: Int, extras: Bundle?) {}
            override fun onProviderEnabled(proveedor: String) {}
            override fun onProviderDisabled(proveedor: String) { kmh = 0 }
        }
        if (hayPermiso && gps != null) {
            try {
                gps.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, oyente, Looper.getMainLooper())
            } catch (e: SecurityException) {
                // Sin permiso: el velocímetro se queda en 0.
            } catch (e: IllegalArgumentException) {
                // El equipo no tiene GPS.
            }
        }
        onDispose { gps?.removeUpdates(oyente) }
    }
    return kmh
}

@Composable
private fun TarjetaVelocidad(modifier: Modifier) {
    val kmh = rememberVelocidadKmh()
    // El arco se mueve suave en vez de saltar.
    val avance by animateFloatAsState(
        targetValue = (kmh / 120f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 800),
        label = "velocidad"
    )
    Box(modifier.vidrio(32.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(160.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val grosor = 12.dp.toPx()
                val esquina = Offset(grosor / 2, grosor / 2)
                val area = Size(size.width - grosor, size.height - grosor)
                drawArc(
                    Color(0x29FFFFFF), startAngle = 135f, sweepAngle = 270f, useCenter = false,
                    topLeft = esquina, size = area, style = Stroke(grosor, cap = StrokeCap.Round)
                )
                drawArc(
                    Color(0xFF5EE7FF), startAngle = 135f, sweepAngle = maxOf(270f * avance, 1f), useCenter = false,
                    topLeft = esquina, size = area, style = Stroke(grosor, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$kmh", color = Blanco, fontSize = 50.sp, fontWeight = FontWeight.SemiBold, lineHeight = 52.sp)
                Text("km/h", color = BlancoSuave, fontSize = 14.sp)
            }
        }
    }
}

// ---------- Clima real de Pereira (Open-Meteo: gratis y sin cuenta) ----------
private data class Clima(val temperatura: Int, val codigo: Int)

private fun pedirClima(): Clima? = try {
    val url = URL(
        "https://api.open-meteo.com/v1/forecast?latitude=4.8133&longitude=-75.6961" +
                "&current=temperature_2m,weather_code&timezone=America%2FBogota"
    )
    val conexion = url.openConnection() as HttpURLConnection
    conexion.connectTimeout = 8000
    conexion.readTimeout = 8000
    val texto = conexion.inputStream.bufferedReader().use { it.readText() }
    conexion.disconnect()
    val actual = JSONObject(texto).getJSONObject("current")
    Clima(actual.getDouble("temperature_2m").roundToInt(), actual.getInt("weather_code"))
} catch (e: Exception) {
    null // sin internet o falló: se queda el último dato
}

@Composable
private fun rememberClima(): Clima? {
    var clima by remember { mutableStateOf<Clima?>(null) }
    LaunchedEffect(Unit) {
        while (true) {
            val nuevo = withContext(Dispatchers.IO) { pedirClima() }
            if (nuevo != null) clima = nuevo
            // Si falló, reintenta en 1 minuto; si funcionó, actualiza cada 15.
            delay(if (nuevo == null) 60_000L else 15 * 60_000L)
        }
    }
    return clima
}

// Traduce el código del clima a palabras e ícono.
private fun describirClima(codigo: Int): Pair<String, String> = when (codigo) {
    0 -> "Despejado" to GLIFO_SOL
    1, 2 -> "Parcial" to GLIFO_NUBE
    3 -> "Nublado" to GLIFO_NUBE
    45, 48 -> "Niebla" to GLIFO_NUBE
    in 51..57 -> "Llovizna" to GLIFO_LLUVIA
    in 61..67, in 80..82 -> "Lluvia" to GLIFO_LLUVIA
    in 95..99 -> "Tormenta" to GLIFO_TORMENTA
    else -> "Clima" to GLIFO_NUBE
}

@Composable
private fun TarjetaClima(modifier: Modifier) {
    val clima = rememberClima()
    val (descripcion, glifo) = describirClima(clima?.codigo ?: -1)
    Column(
        modifier = modifier
            .vidrio(32.dp)
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Pereira", color = Blanco, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text(
            if (clima != null) "${clima.temperatura}°" else "--°",
            color = Blanco, fontSize = 72.sp, fontWeight = FontWeight.ExtraLight, lineHeight = 76.sp
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Glifo(glifo, 28.dp, grosor = 1.8f)
            Text(
                if (clima != null) descripcion else "Sin conexión",
                color = BlancoSuave, fontSize = 15.sp, fontWeight = FontWeight.Medium
            )
        }
    }
}

// ---------- Tu logo ----------
@Composable
private fun TarjetaMC(modifier: Modifier) {
    Column(
        modifier = modifier.vidrio(32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(painterResource(R.drawable.mc_logo), contentDescription = "MC", modifier = Modifier.width(150.dp))
        Text("TABLERO SPARK", color = BlancoSuave, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 3.sp)
    }
}

// ---------- El Home completo ----------
@Composable
fun HomeGlass() {
    var mostrarApps by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        FondoLuces()
        // Fundido entre el Home y el cajón de apps.
        Crossfade(targetState = mostrarApps, animationSpec = tween(350), label = "cajon") { enCajon ->
            if (enCajon) {
                CajonApps(alCerrar = { mostrarApps = false })
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Dock(alAbrirApps = { mostrarApps = true })
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(330f),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            TarjetaMusica(Modifier.weight(1.6f).fillMaxHeight())
                            TarjetaReloj(Modifier.weight(1f).fillMaxHeight())
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(214f),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            TarjetaVelocidad(Modifier.weight(1f).fillMaxHeight())
                            TarjetaClima(Modifier.weight(1f).fillMaxHeight())
                            TarjetaMC(Modifier.weight(1f).fillMaxHeight())
                        }
                    }
                }
            }
        }
    }
}