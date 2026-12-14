package com.mc.tablerospark

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.service.notification.NotificationListenerService
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.delay

// Android solo deja leer "qué está sonando" a las apps que tienen permiso de
// notificaciones. Este servicio vacío es lo que aparece en esa lista de permisos.
class OyenteMusica : NotificationListenerService()

// Lo que la tarjeta necesita saber de la canción.
data class EstadoMusica(
    val titulo: String,
    val artista: String,
    val duracionMs: Long,
    val posicionMs: Long,
    val sonando: Boolean
)

// Se conecta al reproductor que esté activo (en el carro: el Bluetooth del iPhone).
class ControlMusica(private val contexto: Context) {

    var estado by mutableStateOf<EstadoMusica?>(null)
        private set
    var hayPermiso by mutableStateOf(false)
        private set

    private val sesiones = contexto.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
    private val componente = ComponentName(contexto, OyenteMusica::class.java)
    private val hiloPrincipal = Handler(Looper.getMainLooper())
    private var controlador: MediaController? = null
    private var escuchando = false

    // Avisos del reproductor: cambió la canción o se pausó.
    private val avisos = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) = refrescar()
        override fun onPlaybackStateChanged(state: PlaybackState?) = refrescar()
        override fun onSessionDestroyed() {
            controlador = null
            refrescar()
        }
    }

    // Aviso de Android: se abrió o cerró algún reproductor.
    private val avisoSesiones = MediaSessionManager.OnActiveSessionsChangedListener { elegir(it) }

    // Se llama cada segundo desde la pantalla.
    fun revisar() {
        hayPermiso = NotificationManagerCompat.getEnabledListenerPackages(contexto)
            .contains(contexto.packageName)
        if (!hayPermiso) {
            detener()
            return
        }
        if (!escuchando) {
            try {
                sesiones.addOnActiveSessionsChangedListener(avisoSesiones, componente, hiloPrincipal)
                escuchando = true
            } catch (e: SecurityException) {
                return
            }
        }
        // Si lo que tenemos no está sonando, buscamos otro reproductor que sí.
        if (controlador?.playbackState?.state != PlaybackState.STATE_PLAYING) {
            try {
                elegir(sesiones.getActiveSessions(componente))
            } catch (e: SecurityException) {
                // Permiso quitado mientras corría.
            }
        }
        refrescar() // actualiza la barra de progreso
    }

    fun detener() {
        if (escuchando) sesiones.removeOnActiveSessionsChangedListener(avisoSesiones)
        escuchando = false
        controlador?.unregisterCallback(avisos)
        controlador = null
        estado = null
    }

    // Prioridad: el que esté sonando, luego el que tenga canción, luego cualquiera.
    private fun elegir(lista: List<MediaController>?) {
        val opciones = lista.orEmpty()
        val nuevo = opciones.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
            ?: opciones.firstOrNull { it.metadata != null }
            ?: opciones.firstOrNull()
        if (nuevo?.sessionToken != controlador?.sessionToken) {
            controlador?.unregisterCallback(avisos)
            controlador = nuevo
            nuevo?.registerCallback(avisos, hiloPrincipal)
        }
        refrescar()
    }

    private fun refrescar() {
        val c = controlador
        if (c == null) {
            estado = null
            return
        }
        val datos = c.metadata
        val reproduccion = c.playbackState
        val sonando = reproduccion?.state == PlaybackState.STATE_PLAYING

        // La posición se calcula desde la última vez que el reproductor avisó.
        var posicion = reproduccion?.position ?: 0L
        if (sonando && reproduccion != null && reproduccion.lastPositionUpdateTime > 0) {
            val pasado = SystemClock.elapsedRealtime() - reproduccion.lastPositionUpdateTime
            posicion += (pasado * reproduccion.playbackSpeed).toLong()
        }
        val duracion = datos?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L

        estado = EstadoMusica(
            titulo = datos?.getString(MediaMetadata.METADATA_KEY_TITLE)
                ?: datos?.description?.title?.toString() ?: "",
            artista = datos?.getString(MediaMetadata.METADATA_KEY_ARTIST)
                ?: datos?.description?.subtitle?.toString() ?: "",
            duracionMs = duracion,
            posicionMs = if (duracion > 0) posicion.coerceIn(0L, duracion) else posicion.coerceAtLeast(0L),
            sonando = sonando
        )
    }

    // Botones
    fun playPausa() {
        val c = controlador ?: return
        if (c.playbackState?.state == PlaybackState.STATE_PLAYING) c.transportControls.pause()
        else c.transportControls.play()
    }

    fun siguiente() {
        controlador?.transportControls?.skipToNext()
    }

    fun anterior() {
        controlador?.transportControls?.skipToPrevious()
    }

    // Abre la pantalla de Android donde se da el permiso.
    fun pedirPermiso() {
        contexto.startActivity(
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

@Composable
fun rememberControlMusica(): ControlMusica {
    val contexto = LocalContext.current
    val control = remember { ControlMusica(contexto.applicationContext) }
    LaunchedEffect(Unit) {
        while (true) {
            control.revisar()
            delay(1000)
        }
    }
    DisposableEffect(Unit) {
        onDispose { control.detener() }
    }
    return control
}

// 75000 ms → "1:15"
fun formatoTiempo(ms: Long): String {
    val segundos = ms / 1000
    return "%d:%02d".format(segundos / 60, segundos % 60)
}
