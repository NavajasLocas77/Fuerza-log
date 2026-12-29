package com.personal.fuerzalog.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.personal.fuerzalog.platform.UpdateInfo
import com.personal.fuerzalog.ui.theme.LocalPersonaPalette
import kotlinx.coroutines.delay

/**
 * Overlay de transición diagonal estilo Persona 5 Royal / Persona 3 Reload.
 * Ejecuta 3 franjas afiladas en ~260ms, intercambiando la pantalla exactamente en el punto medio
 * para que NUNCA se vea texto encimado ni crossfades lentos.
 */
@Composable
fun PersonaSlashTransitionOverlay(
    triggerCount: Int,
    onMidpoint: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPersonaPalette.current
    val context = LocalContext.current
    val reduceMotion = remember { context.shouldReduceMotion() }

    val progress = remember { Animatable(0f) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(triggerCount) {
        if (triggerCount == 0) return@LaunchedEffect
        if (reduceMotion) {
            onMidpoint()
            return@LaunchedEffect
        }
        isRunning = true
        progress.snapTo(0f)
        // Fase 1: barrido explosivo de entrada (cubre pantalla)
        progress.animateTo(
            targetValue = 0.5f,
            animationSpec = tween(durationMillis = 120, easing = PersonaExpoIn)
        )
        // Cambio invisible de pantalla bajo la cuchilla diagonal
        onMidpoint()
        // Fase 2: revelado con salida rápida
        progress.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 170, easing = PersonaExpoOut)
        )
        isRunning = false
    }

    if (isRunning) {
        val primary = palette.primary
        val gold = palette.secondaryGold
        val dark = Color.Black

        Canvas(modifier = modifier.fillMaxSize()) {
            val p = progress.value
            val w = size.width
            val h = size.height
            val slant = w * 0.28f

            // Desplazamiento diagonal: entra por la derecha/izquierda y sale por el opuesto
            val totalSpan = w + slant * 2.6f
            val baseX = (1f - p) * totalSpan - slant * 1.3f

            fun drawBlade(offsetX: Float, width: Float, color: Color) {
                val x = baseX + offsetX
                val path = Path().apply {
                    moveTo(x + slant, 0f)
                    lineTo(x + slant + width, 0f)
                    lineTo(x + width, h)
                    lineTo(x, h)
                    close()
                }
                drawPath(path = path, color = color)
            }

            // 3 cuchillas estilo Persona: dorada fina líder, carmesí/cian ancha, negra de remate
            drawBlade(offsetX = -w * 0.26f, width = w * 0.14f, color = gold)
            drawBlade(offsetX = -w * 0.15f, width = w * 1.35f, color = dark)
            drawBlade(offsetX = -w * 0.08f, width = w * 0.52f, color = primary)
            drawBlade(offsetX = w * 0.42f, width = w * 0.06f, color = gold)
        }
    }
}

/**
 * Entrada escalonada diagonal tipo menú Persona ("slam-in") para tarjetas de listas.
 * Corre 100% en graphicsLayer (fase de dibujo = cero recomposiciones y 60-120 FPS).
 */
fun Modifier.personaSlamIn(
    index: Int,
    key: Any? = Unit
): Modifier = composed {
    val context = LocalContext.current
    val reduceMotion = remember { context.shouldReduceMotion() }
    val clampedIndex = index.coerceAtMost(6)
    val anim = remember(key) { Animatable(if (reduceMotion) 1f else 0f) }

    LaunchedEffect(key) {
        if (reduceMotion) {
            anim.snapTo(1f)
            return@LaunchedEffect
        }
        anim.snapTo(0f)
        delay(clampedIndex * 28L)
        anim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 210, easing = PersonaExpoOut)
        )
    }

    this.graphicsLayer {
        val t = anim.value
        val inv = 1f - t
        alpha = (t * 1.35f).coerceIn(0f, 1f)
        translationX = inv * 56f
        translationY = inv * 14f
        rotationZ = inv * -2.8f
        val scale = 0.96f + (0.04f * t)
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Diálogo estilo Persona para avisar de una nueva actualización desde GitHub Releases.
 */
@Composable
fun PersonaUpdateDialog(
    updateInfo: UpdateInfo,
    currentVersion: String,
    isDownloading: Boolean,
    downloadProgress: Float,
    errorMessage: String?,
    onUpdateClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalPersonaPalette.current

    Dialog(onDismissRequest = { if (!isDownloading) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { rotationZ = -1f }
                .hardShadow(color = palette.primary, offsetX = 5.dp, offsetY = 5.dp, cornerRadius = 4.dp)
                .background(palette.card, RoundedCornerShape(4.dp))
                .border(2.dp, palette.secondaryGold, RoundedCornerShape(4.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .graphicsLayer { rotationZ = -4f }
                        .background(palette.secondaryGold, RoundedCornerShape(2.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "¡ACTUALIZACIÓN!",
                        color = Color.Black,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic
                    )
                }
                Text(
                    text = "v$currentVersion → v${updateInfo.latestVersion}",
                    color = palette.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Text(
                text = updateInfo.title.uppercase(),
                color = palette.textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                text = updateInfo.notes.take(400),
                color = palette.textSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            if (isDownloading) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinearProgressIndicator(
                        progress = { downloadProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = palette.primary,
                        trackColor = palette.elevated
                    )
                    Text(
                        text = "Descargando... ${(downloadProgress * 100).toInt()}%",
                        color = palette.secondaryGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    color = palette.error,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (!isDownloading) {
                PersonaCtaButton(
                    text = "ACTUALIZAR AHORA",
                    icon = Icons.Default.SystemUpdate,
                    onClick = onUpdateClick,
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                    shadowColor = palette.secondaryGold,
                    height = 46.dp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "MÁS TARDE",
                            color = palette.textSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
