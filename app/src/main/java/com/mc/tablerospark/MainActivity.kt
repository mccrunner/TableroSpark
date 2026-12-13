package com.mc.tablerospark

import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import android.net.Uri
import android.os.Bundle
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay

enum class Fase { INTRO, SALUDO, HOME }

class MainActivity : ComponentActivity() {

    companion object {
        // Se reinicia cuando el radio arranca: la bienvenida sale una vez por encendido.
        var bienvenidaVista = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ocultarBarras()

        setContent {
            // INTRO (animación MC) → SALUDO ("Hola Martín") → HOME (vidrio)
            var fase by remember { mutableStateOf(if (bienvenidaVista) Fase.HOME else Fase.INTRO) }

            // Un launcher no se cierra con el botón Atrás.
            BackHandler { }

            // Fundido suave entre cada fase.
            Crossfade(
                targetState = fase,
                animationSpec = tween(durationMillis = 800),
                label = "fases"
            ) { actual ->
                when (actual) {
                    Fase.INTRO -> IntroMC(alTerminar = { if (fase == Fase.INTRO) fase = Fase.SALUDO })
                    Fase.SALUDO -> PantallaSaludo(alTerminar = {
                        if (fase == Fase.SALUDO) {
                            bienvenidaVista = true
                            fase = Fase.HOME
                        }
                    })
                    Fase.HOME -> HomeGlass()
                }
            }
        }
    }

    // Android vuelve a mostrar las barras cuando se abre otra app o un aviso.
    // Cada vez que el launcher recupera el foco, las escondemos otra vez.
    override fun onWindowFocusChanged(tieneFoco: Boolean) {
        super.onWindowFocusChanged(tieneFoco)
        if (tieneFoco) ocultarBarras()
    }

    // Pantalla completa: esconde la barra de arriba y la de abajo.
    private fun ocultarBarras() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}

// Pantalla de inicio: reproduce res/raw/intro_mc.mp4. Tocar la pantalla la salta.
@Composable
fun IntroMC(alTerminar: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { alTerminar() },
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { contexto ->
                VideoView(contexto).apply {
                    setVideoURI(
                        Uri.parse("android.resource://${contexto.packageName}/${R.raw.intro_mc}")
                    )
                    setOnCompletionListener { alTerminar() }
                    // Si el video falla por algo, pasa directo al Home.
                    setOnErrorListener { _, _, _ -> alTerminar(); true }
                    start()
                }
            }
        )
    }
}

// Pantalla negra con "Hola Martín" escribiéndose; al terminar pasa al Home.
@Composable
fun PantallaSaludo(alTerminar: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07070B))
            .clickable { alTerminar() },
        contentAlignment = Alignment.Center
    ) {
        SaludoEscrito(texto = "Hola Martín", modifier = Modifier.fillMaxSize(), alTerminar = alTerminar)
    }
}

// "Hola Martín" que se va escribiendo solo, letra por letra, y luego se rellena.
@Composable
fun SaludoEscrito(texto: String, modifier: Modifier = Modifier, alTerminar: () -> Unit = {}) {
    val contexto = LocalContext.current
    val fuente = remember { ResourcesCompat.getFont(contexto, R.font.pinyon_script) }

    // 0 = nada escrito, 1 = todo el contorno dibujado
    val trazo = remember { Animatable(0f) }
    // 0 = letras huecas, 1 = letras rellenas
    val relleno = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        trazo.animateTo(1f, tween(durationMillis = 3200, easing = FastOutSlowInEasing))
        relleno.animateTo(1f, tween(durationMillis = 700))
        delay(1200) // se queda un momento para que se lea
        alTerminar()
    }

    Spacer(
        modifier = modifier.drawWithCache {
            // 1. Convertimos el texto en un dibujo (Path) con la fuente cursiva.
            val pincelTexto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = fuente
                textSize = 130.sp.toPx()
            }
            val contorno = Path()
            pincelTexto.getTextPath(texto, 0, texto.length, 0f, 0f, contorno)

            // 2. Lo centramos en la pantalla.
            val limites = RectF()
            contorno.computeBounds(limites, true)
            contorno.transform(Matrix().apply {
                setTranslate(size.width / 2f - limites.centerX(), size.height / 2f - limites.centerY())
            })

            // 3. Separamos cada trazo (contorno) con su largo, en orden de izquierda a derecha.
            val trazos = mutableListOf<Pair<PathMeasure, Float>>()
            val medidor = PathMeasure(contorno, false)
            do {
                val pedazo = Path()
                medidor.getSegment(0f, medidor.length, pedazo, true)
                trazos.add(PathMeasure(pedazo, false) to medidor.length)
            } while (medidor.nextContour())
            val largoTotal = trazos.sumOf { it.second.toDouble() }.toFloat()

            val pincelTrazo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1.6.dp.toPx()
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                color = android.graphics.Color.rgb(245, 245, 247)
            }
            val pincelRelleno = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = android.graphics.Color.rgb(245, 245, 247)
            }
            val pedazoVisible = Path()

            onDrawBehind {
                val lienzo = drawContext.canvas.nativeCanvas

                // Dibuja solo la parte del contorno que ya "se escribió".
                var porDibujar = trazo.value * largoTotal
                for ((medida, largo) in trazos) {
                    if (porDibujar <= 0f) break
                    pedazoVisible.reset()
                    medida.getSegment(0f, minOf(porDibujar, largo), pedazoVisible, true)
                    lienzo.drawPath(pedazoVisible, pincelTrazo)
                    porDibujar -= largo
                }

                // Al final, las letras se rellenan con un fundido.
                if (relleno.value > 0f) {
                    pincelRelleno.alpha = (relleno.value * 255).toInt()
                    lienzo.drawPath(contorno, pincelRelleno)
                }
            }
        }
    )
}
