package com.personal.fuerzalog.ui.components

import android.content.Context
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.fuerzalog.ui.theme.LocalPersonaPalette

/**
 * Curvas y tiempos característicos estilo Persona (rápidos, secos y de bajo consumo).
 */
val PersonaExpoOut = CubicBezierEasing(0.16f, 1.0f, 0.3f, 1.0f)
val PersonaExpoIn = CubicBezierEasing(0.7f, 0.0f, 0.84f, 0.0f)

fun Context.shouldReduceMotion(): Boolean {
    val animatorScale = runCatching {
        Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }.getOrDefault(1f)
    val powerSave = runCatching {
        (getSystemService(Context.POWER_SERVICE) as? PowerManager)?.isPowerSaveMode == true
    }.getOrDefault(false)
    return animatorScale == 0f || powerSave
}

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
 * Patrón halftone (semitono de cómic) al 4% de opacidad precalculado una sola vez con drawWithCache.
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
 * Encabezado angular de pantalla estilo Persona (inclinación -4° + sombra dura).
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
            .graphicsLayer { rotationZ = -3f }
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
 * Botón principal CTA estilo Persona: corte angular sutil + sombra sólida que se cierra al presionar.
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
    val bg = containerColor ?: palette.primary
    val fg = contentColor ?: palette.onPrimary
    val sh = shadowColor ?: palette.secondaryGold

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val context = LocalContext.current
    val reduceMotion = remember { context.shouldReduceMotion() }

    val shadowOffset by animateDpAsState(
        targetValue = if (pressed) 0.dp else 4.dp,
        animationSpec = if (reduceMotion) tween(0) else spring(
            dampingRatio = 0.75f,
            stiffness = 2200f
        ),
        label = "cta_shadow"
    )
    val pressShift by animateFloatAsState(
        targetValue = if (pressed) 3f else 0f,
        animationSpec = if (reduceMotion) tween(0) else tween(60),
        label = "cta_shift"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer {
                rotationZ = skewDegrees
                translationX = pressShift
                translationY = pressShift
            }
            .hardShadow(
                color = sh,
                offsetX = shadowOffset,
                offsetY = shadowOffset,
                cornerRadius = 4.dp
            )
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
 * Sello / banner estilo "All-Out Attack" para celebrar un NUEVO PR sin tapar el registro.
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
    val context = LocalContext.current
    val reduceMotion = remember { context.shouldReduceMotion() }

    AnimatedVisibility(
        visible = visible,
        enter = if (reduceMotion) {
            fadeIn(tween(80))
        } else {
            slideInHorizontally(
                animationSpec = tween(200, easing = PersonaExpoOut),
                initialOffsetX = { -it / 2 }
            ) + scaleIn(
                initialScale = 1.15f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = 1200f
                )
            ) + fadeIn(tween(90))
        },
        exit = fadeOut(tween(140)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 4.dp)
                .graphicsLayer { rotationZ = -1.5f }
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
