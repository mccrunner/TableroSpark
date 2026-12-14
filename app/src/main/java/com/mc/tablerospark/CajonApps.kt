package com.mc.tablerospark

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Una app instalada: su nombre, cómo abrirla y su ícono.
private data class AppInstalada(
    val nombre: String,
    val paquete: String,
    val actividad: String,
    val icono: ImageBitmap
)

// Busca todas las apps que se pueden abrir (en segundo plano, porque el radio es lento).
private suspend fun cargarApps(contexto: Context): List<AppInstalada> = withContext(Dispatchers.IO) {
    val pm = contexto.packageManager
    val busqueda = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    pm.queryIntentActivities(busqueda, 0)
        .filter { it.activityInfo.packageName != contexto.packageName } // sin nuestra propia app
        .map { info ->
            AppInstalada(
                nombre = info.loadLabel(pm).toString(),
                paquete = info.activityInfo.packageName,
                actividad = info.activityInfo.name,
                icono = info.loadIcon(pm).toBitmap(128, 128).asImageBitmap()
            )
        }
        .sortedBy { it.nombre.lowercase() }
}

private fun abrir(contexto: Context, app: AppInstalada) {
    try {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setClassName(app.paquete, app.actividad)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        contexto.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(contexto, "No se pudo abrir ${app.nombre}", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun CajonApps(alCerrar: () -> Unit) {
    val contexto = LocalContext.current
    var apps by remember { mutableStateOf<List<AppInstalada>?>(null) }

    LaunchedEffect(Unit) { apps = cargarApps(contexto) }

    // El botón Atrás cierra el cajón y vuelve al Home.
    BackHandler { alCerrar() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .vidrio(34.dp)
            .padding(horizontal = 28.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Encabezado: título + botón cerrar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Tus apps", color = Blanco, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text(
                    apps?.let { "${it.size} instaladas" } ?: "Cargando…",
                    color = BlancoSuave, fontSize = 14.sp
                )
            }
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .vidrio(26.dp)
                    .clickable { alCerrar() }
                    .semantics { contentDescription = "Cerrar" },
                contentAlignment = Alignment.Center
            ) {
                Glifo("M6 6l12 12M18 6L6 18", 22.dp, grosor = 2.4f)
            }
        }

        // Cuadrícula de apps
        val lista = apps
        if (lista != null) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 118.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(lista, key = { it.paquete + it.actividad }) { app ->
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                abrir(contexto, app)
                                alCerrar()
                            }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            bitmap = app.icono,
                            contentDescription = null,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(15.dp))
                        )
                        Text(
                            app.nombre,
                            color = Blanco,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        }
    }
}