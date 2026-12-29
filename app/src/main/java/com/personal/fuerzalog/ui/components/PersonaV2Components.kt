package com.personal.fuerzalog.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.personal.fuerzalog.R
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.personal.fuerzalog.ui.theme.LocalPersonaPalette
import com.personal.fuerzalog.ui.theme.atlusCardEnter
import com.personal.fuerzalog.ui.theme.atlusImpactShake
import com.personal.fuerzalog.ui.theme.atlusPress
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Immutable
data class BrokenPrItem(
    val exerciseName: String,
    val detail: String
)

@Immutable
data class CompletedWorkoutSummary(
    val routineName: String,
    val durationSeconds: Int,
    val completedSets: Int,
    val totalVolumeLabel: String,
    val prItems: List<BrokenPrItem>
)

/**
 * Texto numérico con ceros iniciales atenuados (truco directo del HUD de Persona 5: "01:42", "04").
 * Facilita leer el dígito significativo al instante entre series.
 */
@Composable
fun DimmedLeadingZeroText(
    numberText: String,
    color: Color,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight = FontWeight.Black,
    dimmedAlpha: Float = 0.34f,
    suffix: String = "",
    fontFamily: FontFamily = FontFamily.Monospace
) {
    val annotated = remember(numberText, color, dimmedAlpha, suffix) {
        var leadingZeros = 0
        for (ch in numberText) {
            if (ch == '0' && leadingZeros < numberText.length - 1) {
                leadingZeros++
            } else {
                break
            }
        }
        buildAnnotatedString {
            if (leadingZeros > 0) {
                withStyle(SpanStyle(color = color.copy(alpha = dimmedAlpha))) {
                    append(numberText.substring(0, leadingZeros))
                }
            }
            withStyle(SpanStyle(color = color)) {
                append(numberText.substring(leadingZeros))
            }
            if (suffix.isNotEmpty()) {
                withStyle(SpanStyle(color = color, fontSize = fontSize * 0.72f)) {
                    append(suffix)
                }
            }
        }
    }
    Text(
        text = annotated,
        fontSize = fontSize,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        maxLines = 1,
        modifier = modifier
    )
}

/**
 * Widget compacto de fecha y racha estilo "4/11 MONDAY" de Persona 5.
 */
@Composable
fun PersonaDateStreakWidget(
    streakDays: Int = 0,
    modifier: Modifier = Modifier
) {
    val palette = LocalPersonaPalette.current
    val dateLabel = remember {
        val today = LocalDate.now()
        val locale = Locale("es", "ES")
        val dayName = today.dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
            .replace(".", "").uppercase(locale)
        val monthName = today.month.getDisplayName(TextStyle.SHORT, locale)
            .replace(".", "").uppercase(locale)
        "$dayName ${today.dayOfMonth} $monthName"
    }
    val streakPadded = streakDays.coerceAtLeast(0).toString().padStart(2, '0')

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer { rotationZ = -2.5f }
                .hardShadow(color = palette.primary, offsetX = 3.dp, offsetY = 3.dp, cornerRadius = 2.dp)
                .background(Color.White, RoundedCornerShape(2.dp))
                .border(1.5.dp, Color.Black, RoundedCornerShape(2.dp))
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = dateLabel,
                color = Color.Black,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                letterSpacing = 0.6.sp,
                maxLines = 1
            )
        }

        Row(
            modifier = Modifier
                .background(palette.card, RoundedCornerShape(3.dp))
                .border(1.dp, palette.secondaryGold.copy(alpha = 0.85f), RoundedCornerShape(3.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = palette.secondaryGold,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = "RACHA",
                color = palette.textPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp
            )
            DimmedLeadingZeroText(
                numberText = streakPadded,
                color = palette.secondaryGold,
                fontSize = 13.sp
            )
            Text(
                text = "DÍAS",
                color = palette.textPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.4.sp
            )
        }
    }
}

/**
 * Modal de confirmación estilo "Guard? YES / No" de Persona 5 (doble marco, triángulo vacío en esquina).
 */
@Composable
fun PersonaConfirmDialog(
    tag: String = "CONFIRMAR ACCIÓN",
    title: String,
    message: String,
    confirmLabel: String,
    cancelLabel: String = "NO, CANCELAR",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalPersonaPalette.current

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Mascota seria apoyada justo ENCIMA del marco blanco del modal ("¿estás descartando en serio?")
            val mascotPop = remember(title) { Animatable(0f) }
            LaunchedEffect(title) {
                mascotPop.animateTo(1f, tween(220, easing = PersonaExpoOut))
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 18.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                Image(
                    painter = painterResource(id = R.drawable.mascot_judge),
                    contentDescription = "Mascota seria",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(96.dp)
                        .atlusImpactShake(triggerCount = 1)
                        .graphicsLayer {
                            translationY = (1f - mascotPop.value) * 32f + 10f
                            alpha = (mascotPop.value * 3f).coerceIn(0f, 1f)
                        }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .atlusCardEnter(
                        shadowColor = palette.primary,
                        shadowOffsetX = 6.dp,
                        shadowOffsetY = 6.dp,
                        cornerRadius = 2.dp,
                        triggerKey = title
                    )
                    .background(palette.card, RoundedCornerShape(2.dp))
                    .border(2.5.dp, Color.White, RoundedCornerShape(2.dp))
            ) {
            // Triángulo geométrico vacío decorativo en la esquina superior derecha
            Canvas(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(28.dp)
            ) {
                val tri = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(path = tri, color = palette.primary, style = Stroke(width = 3f))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .graphicsLayer { rotationZ = -2.5f }
                        .background(palette.primary, RoundedCornerShape(2.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = tag.uppercase(),
                        color = palette.onPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = 0.8.sp
                    )
                }

                Text(
                    text = title.uppercase(),
                    color = palette.textPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.3.sp
                )

                Text(
                    text = message,
                    color = palette.textSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                PersonaCtaButton(
                    text = confirmLabel,
                    onClick = onConfirm,
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                    shadowColor = palette.secondaryGold,
                    skewDegrees = -1.5f,
                    height = 48.dp
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .graphicsLayer { rotationZ = -1f }
                        .hardShadow(color = Color.Black, offsetX = 3.dp, offsetY = 3.dp, cornerRadius = 2.dp)
                        .background(Color.White, RoundedCornerShape(2.dp))
                        .border(1.5.dp, Color.Black, RoundedCornerShape(2.dp))
                        .atlusPress(haptic = true, onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cancelLabel.uppercase(),
                        color = Color.Black,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                }
            }
        }
        }
    }
}

/**
 * Pantalla de resumen estilo "Results Screen" de Persona 5 al finalizar un entrenamiento.
 */
@Composable
fun PersonaWorkoutSummaryOverlay(
    summary: CompletedWorkoutSummary,
    onDone: () -> Unit
) {
    val palette = LocalPersonaPalette.current
    val minutes = (summary.durationSeconds / 60).coerceAtLeast(1)
    val durationPadded = minutes.toString().padStart(3, '0')
    val setsPadded = summary.completedSets.toString().padStart(3, '0')
    val prsPadded = summary.prItems.size.toString().padStart(2, '0')

    Dialog(
        onDismissRequest = onDone,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.96f))
        ) {
            // Trazo diagonal agresivo estilo P5 Results Screen
            Canvas(modifier = Modifier.fillMaxSize()) {
                val band = Path().apply {
                    moveTo(0f, size.height * 0.08f)
                    lineTo(size.width, size.height * 0.02f)
                    lineTo(size.width, size.height * 0.16f)
                    lineTo(0f, size.height * 0.24f)
                    close()
                }
                drawPath(band, color = palette.primary)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PersonaHeaderBadge(text = "RESULTADOS")

                // Bloque héroe con estrella geométrica detrás del Volumen Total
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .atlusImpactShake(triggerCount = if (summary.prItems.isNotEmpty()) 1 else 0)
                        .hardShadow(color = palette.primary, offsetX = 5.dp, offsetY = 5.dp, cornerRadius = 2.dp)
                        .background(palette.card, RoundedCornerShape(2.dp))
                        .border(2.dp, Color.White, RoundedCornerShape(2.dp))
                        .padding(vertical = 26.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val starScale = remember { Animatable(0.25f) }
                    val starRot = remember { Animatable(-24f) }
                    LaunchedEffect(summary.routineName) {
                        starScale.animateTo(
                            targetValue = 1.15f,
                            animationSpec = tween(220, easing = PersonaExpoOut)
                        )
                        starScale.animateTo(
                            targetValue = 1.0f,
                            animationSpec = tween(160, easing = PersonaExpoOut)
                        )
                    }
                    LaunchedEffect(summary.routineName) {
                        starRot.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(360, easing = PersonaExpoOut)
                        )
                    }
                    Canvas(
                        modifier = Modifier
                            .size(168.dp)
                            .graphicsLayer {
                                scaleX = starScale.value
                                scaleY = starScale.value
                                rotationZ = starRot.value
                            }
                    ) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val outerR = size.minDimension * 0.48f
                        val innerR = outerR * 0.46f
                        val star = Path()
                        val points = 6
                        for (i in 0 until points * 2) {
                            val angle = (i * PI / points) - (PI / 2.0)
                            val r = if (i % 2 == 0) outerR else innerR
                            val x = center.x + (r * cos(angle)).toFloat()
                            val y = center.y + (r * sin(angle)).toFloat()
                            if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
                        }
                        star.close()
                        drawPath(star, color = palette.primary.copy(alpha = 0.22f))
                        drawPath(star, color = palette.secondaryGold.copy(alpha = 0.45f), style = Stroke(width = 3f))
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .graphicsLayer { rotationZ = -2.5f }
                                .background(Color.White, RoundedCornerShape(2.dp))
                                .padding(horizontal = 12.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "ENTRENO COMPLETADO",
                                color = Color.Black,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic
                            )
                        }
                        Text(
                            text = "VOLUMEN TOTAL",
                            color = palette.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = summary.totalVolumeLabel,
                            color = palette.secondaryGold,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = summary.routineName.uppercase(),
                            color = palette.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp
                        )
                    }
                }

                // 3 métricas con ceros atenuados
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryStatCard(
                        label = "DURACIÓN",
                        numberText = durationPadded,
                        suffix = "m",
                        accent = palette.textPrimary,
                        borderColor = palette.border,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatCard(
                        label = "SERIES",
                        numberText = setsPadded,
                        suffix = "",
                        accent = palette.success,
                        borderColor = palette.border,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatCard(
                        label = "PRS",
                        numberText = prsPadded,
                        suffix = "",
                        accent = palette.secondaryGold,
                        borderColor = if (summary.prItems.isNotEmpty()) palette.secondaryGold else palette.border,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (summary.prItems.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.card, RoundedCornerShape(4.dp))
                            .border(1.dp, palette.border, RoundedCornerShape(4.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "RÉCORDS ROTOS",
                                color = palette.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.6.sp
                            )
                            Box(
                                modifier = Modifier
                                    .graphicsLayer { rotationZ = -3f }
                                    .background(palette.secondaryGold, RoundedCornerShape(2.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "ALL-OUT PR",
                                    color = Color.Black,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic
                                )
                            }
                        }

                        summary.prItems.forEach { pr ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(palette.elevated, RoundedCornerShape(3.dp))
                                    .border(1.dp, palette.secondaryGold.copy(alpha = 0.7f), RoundedCornerShape(3.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pr.exerciseName.uppercase(),
                                        color = palette.textPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = pr.detail,
                                        color = palette.secondaryGold,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = palette.secondaryGold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                PersonaCtaButton(
                    text = "LISTO",
                    icon = Icons.Rounded.CheckCircle,
                    onClick = onDone,
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                    shadowColor = palette.secondaryGold,
                    height = 52.dp
                )
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    numberText: String,
    suffix: String,
    accent: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalPersonaPalette.current
    Column(
        modifier = modifier
            .background(palette.card, RoundedCornerShape(3.dp))
            .border(1.5.dp, borderColor, RoundedCornerShape(3.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            color = palette.textSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.6.sp
        )
        DimmedLeadingZeroText(
            numberText = numberText,
            suffix = suffix,
            color = accent,
            fontSize = 22.sp
        )
    }
}

/**
 * Vista previa en vivo del estilo de ítem activo de Persona 3 Reload (banda blanca + corte rojo diagonal).
 */
@Composable
fun P3ReloadPreviewCard(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF031927), RoundedCornerShape(4.dp))
            .border(1.5.dp, Color(0xFF00E4FF), RoundedCornerShape(4.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "VISTA PREVIA · P3 RELOAD",
                color = Color(0xFF00E4FF),
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.6.sp
            )
            Text(
                text = "OLED NAVY",
                color = Color(0xFFFFCC00),
                fontSize = 10.sp,
                fontWeight = FontWeight.Black
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(2.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ENTRENAMIENTO ACTIVO",
                    color = Color(0xFF031927),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "ACTIVO",
                    color = Color(0xFF031927),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black
                )
            }
            // Fragmento diagonal rojo estilo cristal P3 Reload
            Canvas(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(width = 16.dp, height = 22.dp)
            ) {
                val wedge = Path().apply {
                    moveTo(size.width * 0.35f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(wedge, color = Color(0xFFE30220))
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF0073B1), RoundedCornerShape(2.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "HISTORIAL Y PROGRESO",
                color = Color(0xFF00E4FF),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            DimmedLeadingZeroText(
                numberText = "042",
                color = Color(0xFF00E4FF),
                fontSize = 11.sp
            )
        }
    }
}
