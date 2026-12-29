package com.personal.fuerzalog.ui.screens.intro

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.fuerzalog.domain.model.AppThemeMode
import com.personal.fuerzalog.ui.components.hardShadow
import com.personal.fuerzalog.ui.components.subtleHalftoneHeader
import com.personal.fuerzalog.ui.theme.AtlusExpoOut
import com.personal.fuerzalog.ui.theme.LocalFuerzaMotion
import com.personal.fuerzalog.ui.theme.LocalPersonaPalette
import com.personal.fuerzalog.ui.theme.atlusPress
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class IntroAction {
    ROUTINES,
    QUICK_WORKOUT,
    EXERCISES,
    HISTORY
}

/**
 * Pantalla de intro animada estilo menú principal de Persona 5 Royal / Persona 3 Reload.
 * Cero videos, cero Lottie: 100% Canvas + graphicsLayer a 60–120 FPS.
 */
@Composable
fun PersonaIntroScreen(
    streakDays: Int,
    onSelectAction: (IntroAction) -> Unit
) {
    val palette = LocalPersonaPalette.current
    val tokens = LocalFuerzaMotion.current
    val isP3 = palette.mode == AppThemeMode.P3_CYAN

    val slashProgress = remember { Animatable(if (tokens.reduceMotion) 1f else 0f) }
    val titleProgress = remember { Animatable(if (tokens.reduceMotion) 1f else 0f) }
    val menuProgress = remember { Animatable(if (tokens.reduceMotion) 1f else 0f) }

    LaunchedEffect(tokens.reduceMotion) {
        if (tokens.reduceMotion) {
            slashProgress.snapTo(1f)
            titleProgress.snapTo(1f)
            menuProgress.snapTo(1f)
            return@LaunchedEffect
        }
        launch {
            slashProgress.animateTo(1f, tween(340, easing = AtlusExpoOut))
        }
        launch {
            delay(90L)
            titleProgress.animateTo(1f, tween(280, easing = AtlusExpoOut))
        }
        launch {
            delay(190L)
            menuProgress.animateTo(1f, tween(320, easing = AtlusExpoOut))
        }
    }

    val menuItems = remember {
        listOf(
            Triple(IntroAction.ROUTINES, "ENTRENAR", "MIS RUTINAS Y PLANES"),
            Triple(IntroAction.QUICK_WORKOUT, "ENTRENO RÁPIDO", "EMPEZAR AHORA MISMO"),
            Triple(IntroAction.EXERCISES, "EJERCICIOS", "BIBLIOTECA +370"),
            Triple(IntroAction.HISTORY, "HISTORIAL", "PROGRESO Y RÉCORDS")
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .subtleHalftoneHeader(dotColor = Color.White, alpha = 0.05f)
    ) {
        // Fondo diagonal dramático + estrella concéntrica estilo Persona 5 / P3 Reload
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sp = slashProgress.value
            val w = size.width
            val h = size.height

            val diag = Path().apply {
                moveTo(w * (1.2f - 0.85f * sp), 0f)
                lineTo(w, 0f)
                lineTo(w, h * 0.58f)
                lineTo(w * (0.9f - 0.9f * sp), h * 0.36f)
                close()
            }
            drawPath(diag, color = palette.primary)

            val accentLine = Path().apply {
                moveTo(0f, h * 0.34f)
                lineTo(w * sp, h * 0.55f)
                lineTo(w * sp, h * 0.568f)
                lineTo(0f, h * 0.358f)
                close()
            }
            drawPath(accentLine, color = palette.secondaryGold)

            // Estrella geométrica concéntrica en la esquina superior izquierda
            val center = Offset(w * 0.20f, h * 0.21f)
            val outerR = w * 0.34f * sp
            val innerR = outerR * 0.44f
            if (outerR > 4f) {
                val star = Path()
                val pts = 5
                for (i in 0 until pts * 2) {
                    val a = (i * PI / pts) - (PI / 2.0) - 0.22
                    val r = if (i % 2 == 0) outerR else innerR
                    val px = center.x + (r * cos(a)).toFloat()
                    val py = center.y + (r * sin(a)).toFloat()
                    if (i == 0) star.moveTo(px, py) else star.lineTo(px, py)
                }
                star.close()
                drawPath(star, color = Color.White.copy(alpha = 0.08f))
                drawPath(star, color = palette.secondaryGold.copy(alpha = 0.45f), style = Stroke(width = 3f))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 48.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Bloque superior: título impactante estilo portada de Persona
            Column(
                modifier = Modifier.graphicsLayer {
                    val t = titleProgress.value
                    alpha = (t * 3f).coerceIn(0f, 1f)
                    translationX = (1f - t) * -80f
                    rotationZ = if (isP3) -1.5f else -4.5f
                },
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(Color.White, RoundedCornerShape(2.dp))
                        .border(2.dp, Color.Black, RoundedCornerShape(2.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (isP3) "P3 CYBER MODE · RACHA ${streakDays.toString().padStart(2, '0')}D" else "PHANTOM MODE · RACHA ${streakDays.toString().padStart(2, '0')}D",
                        color = Color.Black,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = 0.8.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .hardShadow(color = Color.Black, offsetX = 5.dp, offsetY = 5.dp, cornerRadius = 2.dp)
                        .background(palette.secondaryGold, RoundedCornerShape(2.dp))
                        .border(2.dp, Color.Black, RoundedCornerShape(2.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "FUERZALOG",
                        color = Color.Black,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = 2.sp
                    )
                }
            }

            // Bloque inferior: menú diagonal estilo selección principal de Persona
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                menuItems.forEachIndexed { index, (action, title, subtitle) ->
                    val isPrimary = index == 0
                    val itemShift = remember { 1f }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                val mp = ((menuProgress.value - index * 0.12f) / 0.52f).coerceIn(0f, 1f)
                                val eased = AtlusExpoOut.transform(mp)
                                alpha = (mp * 3f).coerceIn(0f, 1f)
                                translationX = (1f - eased) * (90f * itemShift)
                                rotationZ = if (isP3) -1.5f else -3f
                            }
                            .hardShadow(
                                color = if (isPrimary) palette.secondaryGold else palette.primary,
                                offsetX = 4.dp,
                                offsetY = 4.dp,
                                cornerRadius = 3.dp
                            )
                            .background(
                                color = if (isPrimary && !isP3) palette.primary
                                else if (isPrimary && isP3) Color.White
                                else palette.card,
                                shape = RoundedCornerShape(3.dp)
                            )
                            .border(
                                width = 2.dp,
                                color = if (isPrimary) Color.Black else Color.White.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(3.dp)
                            )
                            .atlusPress(
                                haptic = true,
                                strongHaptic = isPrimary,
                                onClick = { onSelectAction(action) }
                            )
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = title,
                                    color = when {
                                        isPrimary && isP3 -> Color(0xFF031927)
                                        isPrimary -> palette.onPrimary
                                        else -> Color.White
                                    },
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = subtitle,
                                    color = when {
                                        isPrimary && isP3 -> Color(0xFF031927).copy(alpha = 0.72f)
                                        isPrimary -> palette.onPrimary.copy(alpha = 0.85f)
                                        else -> palette.textSecondary
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(width = 12.dp, height = 28.dp)
                                    .background(
                                        if (isPrimary && isP3) Color(0xFFE30220) else palette.secondaryGold
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}
