package com.personal.fuerzalog.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.fuerzalog.ui.theme.AtlusExpoIn
import com.personal.fuerzalog.ui.theme.AtlusExpoOut
import com.personal.fuerzalog.ui.theme.LocalFuerzaMotion
import com.personal.fuerzalog.ui.theme.LocalPersonaPalette
import com.personal.fuerzalog.ui.theme.atlusFlashFrame
import com.personal.fuerzalog.ui.theme.atlusImpactShake
import com.personal.fuerzalog.ui.theme.atlusTiltEnter
import kotlinx.coroutines.launch

/** Alias retrocompatibles con curvas Atlus */
val PersonaExpoOut = AtlusExpoOut
val PersonaExpoIn = AtlusExpoIn

/**
 * Sombra sólida sin difuminar (hard offset shadow) estilo Persona 5 / 3.
 * Cero blur = renderizado baratísimo en GPU y máximo contraste OLED.
 */
fun Modifier.hardShadow(
    color: Color,
    offsetX: Dp = 4.dp,
    offsetY: Dp = 4.dp,
    cornerRadius: Dp = 4.dp
): Modifier = drawBehind {
    drawRoundRect(
        color = color,
        topLeft = Offset(offsetX.toPx(), offsetY.toPx()),
        size = size,
        cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
    )
}

/**
 * Patrón halftone (semitono de cómic) al 4.5% de opacidad precalculado una sola vez con drawWithCache.
 */
fun Modifier.subtleHalftoneHeader(
    dotColor: Color = Color.White,
    alpha: Float = 0.045f,
    spacingDp: Dp = 10.dp
): Modifier = drawWithCache {
    val step = spacingDp.toPx().coerceAtLeast(6f)
    val points = ArrayList<Offset>()
    var y = step / 2f
    var row = 0
    while (y < size.height) {
        var x = if (row % 2 == 0) step / 2f else step
        while (x < size.width) {
            points.add(Offset(x, y))
            x += step
        }
        y += step
        row++
    }
    val paintColor = dotColor.copy(alpha = alpha)
    onDrawBehind {
        if (points.isNotEmpty()) {
            drawPoints(
                points = points,
                pointMode = PointMode.Points,
                color = paintColor,
                strokeWidth = 2.5f
            )
        }
    }
}

/**
 * Encabezado angular de pantalla estilo Persona con micro-inclinación dinámica (P5: -5° -> -3° / P3: -2° -> 0°).
 */
@Composable
fun PersonaHeaderBadge(
    text: String,
    modifier: Modifier = Modifier,
    showDot: Boolean = false,
    dotColor: Color = Color(0xFFFFD700)
) {
    val palette = LocalPersonaPalette.current
    Box(
        modifier = modifier
            .atlusTiltEnter(triggerKey = text)
            .hardShadow(color = Color.Black, offsetX = 3.dp, offsetY = 3.dp, cornerRadius = 2.dp)
            .background(palette.primary, RoundedCornerShape(2.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showDot) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(dotColor, RoundedCornerShape(50))
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text.uppercase(),
                color = palette.onPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                letterSpacing = 1.sp,
                maxLines = 1
            )
        }
    }
}

/**
 * Botón principal CTA estilo Persona 100% GPU:
 * - Cero recomposiciones por frame (shadow + shift leídos en draw/graphicsLayer).
 * - Háptica táctil al presionar.
 */
@Composable
fun PersonaCtaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color? = null,
    contentColor: Color? = null,
    shadowColor: Color? = null,
    skewDegrees: Float = -2f,
    height: Dp = 50.dp
) {
    val palette = LocalPersonaPalette.current
    val tokens = LocalFuerzaMotion.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current

    val bg = containerColor ?: palette.primary
    val fg = contentColor ?: palette.onPrimary
    val sh = shadowColor ?: palette.secondaryGold

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val maxShadowPx = remember(density) { with(density) { 4.dp.toPx() } }

    val pressFraction = remember { Animatable(0f) }

    LaunchedEffect(pressed, tokens.reduceMotion) {
        if (pressed) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        if (tokens.reduceMotion) {
            pressFraction.snapTo(0f)
            return@LaunchedEffect
        }
        val target = if (pressed) 1f else 0f
        launch { pressFraction.animateTo(target, tokens.pressSpring) }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer {
                val p = pressFraction.value
                rotationZ = skewDegrees
                translationX = p * (maxShadowPx * 0.75f)
                translationY = p * (maxShadowPx * 0.75f)
                val s = 1f - p * (1f - tokens.pressScale)
                scaleX = s
                scaleY = s
            }
            .drawBehind {
                val rem = (1f - pressFraction.value).coerceIn(0f, 1f)
                if (rem > 0.02f) {
                    val off = maxShadowPx * rem
                    drawRoundRect(
                        color = sh,
                        topLeft = Offset(off, off),
                        size = size,
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
            }
            .background(bg, RoundedCornerShape(4.dp))
            .border(1.5.dp, Color.Black, RoundedCornerShape(4.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text.uppercase(),
                color = fg,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                maxLines = 1
            )
        }
    }
}

/**
 * Sello / banner estilo "All-Out Attack" para celebrar un NUEVO PR:
 * entrada agresiva + micro-shake + destello de 1-2 frames + háptica + salida por corte lateral.
 */
@Composable
fun PersonaPrBanner(
    visible: Boolean,
    exerciseName: String,
    weightRepsLabel: String,
    estimated1RmLabel: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPersonaPalette.current
    val tokens = LocalFuerzaMotion.current
    val haptics = LocalHapticFeedback.current
    val impactTrigger = if (visible) 1 else 0

    LaunchedEffect(visible) {
        if (visible) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = if (tokens.reduceMotion) {
            EnterTransition.None
        } else {
            slideInHorizontally(
                animationSpec = spring(
                    dampingRatio = tokens.dampingRatio,
                    stiffness = Spring.StiffnessHigh
                ),
                initialOffsetX = { -it }
            )
        },
        exit = if (tokens.reduceMotion) {
            ExitTransition.None
        } else {
            slideOutHorizontally(
                animationSpec = tween(tokens.exitDurationMs, easing = AtlusExpoIn),
                targetOffsetX = { it }
            )
        },
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 4.dp)
                .atlusImpactShake(triggerCount = impactTrigger)
                .atlusFlashFrame(
                    triggerCount = impactTrigger,
                    flashColor = Color.White,
                    peakAlpha = 0.78f
                )
                .graphicsLayer { rotationZ = if (tokens.reduceMotion) 0f else -1.5f }
                .hardShadow(color = palette.primary, offsetX = 4.dp, offsetY = 4.dp, cornerRadius = 4.dp)
                .background(palette.secondaryGold, RoundedCornerShape(4.dp))
                .border(2.dp, Color.Black, RoundedCornerShape(4.dp))
                .clickable(onClick = onDismiss)
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color.Black, RoundedCornerShape(2.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "¡NUEVO\nPR!",
                        color = palette.secondaryGold,
                        fontSize = 13.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exerciseName.uppercase(),
                        color = Color.Black,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                    Text(
                        text = weightRepsLabel,
                        color = Color.Black.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .background(palette.primary, RoundedCornerShape(2.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "1RM\n$estimated1RmLabel",
                        color = palette.onPrimary,
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar aviso",
                        tint = Color.Black,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Badge inclinado de rango de fuerza (Iron -> Symmetric).
 */
@Composable
fun PersonaRankBadge(
    label: String,
    badgeColor: Color,
    modifier: Modifier = Modifier
) {
    val contentColor = if (badgeColor.red * 0.299f + badgeColor.green * 0.587f + badgeColor.blue * 0.114f > 0.55f) {
        Color.Black
    } else {
        Color.White
    }
    Surface(
        modifier = modifier.graphicsLayer { rotationZ = -4f },
        color = badgeColor,
        shape = RoundedCornerShape(2.dp),
        border = BorderStroke(1.dp, Color.Black)
    ) {
        Text(
            text = label.uppercase(),
            color = contentColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            maxLines = 1
        )
    }
}
