package com.personal.fuerzalog.ui.theme

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.personal.fuerzalog.domain.model.AppThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Curva asimétrica de entrada / impacto (explosiva al arrancar, frenado seco). */
val AtlusExpoOut = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

/** Curva asimétrica de salida / corte (acelera y desaparece en seco). */
val AtlusExpoIn = CubicBezierEasing(0.7f, 0f, 0.84f, 0f)

@Immutable
data class FuerzaMotionTokens(
    val mode: AppThemeMode,
    val reduceMotion: Boolean,

    // Resortes base
    val dampingRatio: Float,
    val stiffness: Float,
    val pressScale: Float,
    val pressOffsetDp: Dp,

    // Tiempos (ms) — prohibido tween(300) con FastOutSlowInEasing
    val enterDurationMs: Int,
    val exitDurationMs: Int,
    val staggerStepMs: Long,
    val maxStaggerItems: Int,
    val shadowLagMs: Long,

    // Micro-inclinación (SOLO headers, tabs, badges, banners)
    val tiltStartDeg: Float,
    val tiltOvershootDeg: Float,
    val tiltRestDeg: Float,

    // Barrido diagonal de 3 cuchillas
    val wipeBladeEnterMs: Int,
    val wipeBladeStaggerMs: Long,
    val wipeHoldMs: Long,
    val wipeBladeExitMs: Int,
    val wipeSlantRatio: Float,

    // Impact shake y flash frame
    val shakeDurationMs: Int,
    val shakePeakDp: Float,
    val flashDurationMs: Int,

    // Curvas asimétricas
    val enterEasing: CubicBezierEasing = AtlusExpoOut,
    val exitEasing: CubicBezierEasing = AtlusExpoIn
) {
    val floatSpring: SpringSpec<Float>
        get() = spring(dampingRatio = dampingRatio, stiffness = stiffness)

    val pressSpring: SpringSpec<Float>
        get() = spring(
            dampingRatio = if (mode == AppThemeMode.P5_CRIMSON) 0.65f else 0.90f,
            stiffness = Spring.StiffnessHigh
        )
}

/** Perfil P5 Crimson OLED — Punk / cómic: mecánico, expresivo, con rebote firme. */
val P5CrimsonMotion = FuerzaMotionTokens(
    mode = AppThemeMode.P5_CRIMSON,
    reduceMotion = false,
    dampingRatio = 0.60f,
    stiffness = Spring.StiffnessHigh,
    pressScale = 0.95f,
    pressOffsetDp = 2.dp,
    enterDurationMs = 190,
    exitDurationMs = 120,
    staggerStepMs = 34L,
    maxStaggerItems = 7,
    shadowLagMs = 32L,
    tiltStartDeg = -5f,
    tiltOvershootDeg = -2f,
    tiltRestDeg = -3f,
    wipeBladeEnterMs = 110,
    wipeBladeStaggerMs = 24L,
    wipeHoldMs = 18L,
    wipeBladeExitMs = 125,
    wipeSlantRatio = 0.24f,
    shakeDurationMs = 110,
    shakePeakDp = 6f,
    flashDurationMs = 32
)

/** Perfil P3 Cyber Cyan — Táctico / cristal: frío, quirúrgico, cortes secos. */
val P3CyanMotion = FuerzaMotionTokens(
    mode = AppThemeMode.P3_CYAN,
    reduceMotion = false,
    dampingRatio = 0.86f,
    stiffness = Spring.StiffnessHigh,
    pressScale = 0.97f,
    pressOffsetDp = 1.5.dp,
    enterDurationMs = 140,
    exitDurationMs = 110,
    staggerStepMs = 30L,
    maxStaggerItems = 7,
    shadowLagMs = 20L,
    tiltStartDeg = -2f,
    tiltOvershootDeg = 0f,
    tiltRestDeg = 0f,
    wipeBladeEnterMs = 95,
    wipeBladeStaggerMs = 18L,
    wipeHoldMs = 14L,
    wipeBladeExitMs = 105,
    wipeSlantRatio = 0.30f,
    shakeDurationMs = 100,
    shakePeakDp = 4f,
    flashDurationMs = 18
)

val LocalFuerzaMotion = staticCompositionLocalOf { P5CrimsonMotion }

/**
 * Detecta de forma reactiva si el sistema tiene animaciones desactivadas o modo ahorro de batería.
 * Cero polling y 100% compatible con Android 8–15 (RECEIVER_NOT_EXPORTED).
 */
@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    val powerManager = remember(context) {
        context.getSystemService(PowerManager::class.java)
    }

    fun readState(): Boolean {
        val animScale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        }.getOrDefault(1f)
        return animScale == 0f || (powerManager?.isPowerSaveMode == true)
    }

    val reducedState = remember { mutableStateOf(readState()) }

    DisposableEffect(context) {
        val scaleObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reducedState.value = readState()
            }
        }
        val powerReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                reducedState.value = readState()
            }
        }

        runCatching {
            context.contentResolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
                false,
                scaleObserver
            )
        }
        runCatching {
            ContextCompat.registerReceiver(
                context,
                powerReceiver,
                IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }

        onDispose {
            runCatching { context.contentResolver.unregisterContentObserver(scaleObserver) }
            runCatching { context.unregisterReceiver(powerReceiver) }
        }
    }

    return reducedState.value
}

/** Pausa breve independiente de Hz (1 frame en 60Hz, 2 en 120Hz) para peso físico de impacto. */
suspend fun hitStopOneFrame(targetMs: Long = 16L) {
    val startNanos = withFrameNanos { it }
    val targetNanos = targetMs * 1_000_000L
    while (true) {
        val now = withFrameNanos { it }
        if (now - startNanos >= targetNanos) break
    }
}

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float {
    return start + (stop - start) * fraction
}

// =====================================================================
// 1. atlusPress — Respuesta física de botón/tarjeta + háptica
// =====================================================================

fun Modifier.atlusPress(
    enabled: Boolean = true,
    haptic: Boolean = true,
    strongHaptic: Boolean = false,
    onClick: () -> Unit
): Modifier = composed {
    val tokens = LocalFuerzaMotion.current
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val density = LocalDensity.current

    val scaleAnim = remember { Animatable(1f) }
    val shiftAnim = remember { Animatable(0f) }

    LaunchedEffect(pressed, tokens.reduceMotion) {
        if (pressed && haptic && enabled) {
            haptics.performHapticFeedback(
                if (strongHaptic) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
            )
        }
        if (tokens.reduceMotion) {
            scaleAnim.snapTo(1f)
            shiftAnim.snapTo(0f)
            return@LaunchedEffect
        }
        val targetScale = if (pressed) tokens.pressScale else 1f
        val targetShift = if (pressed) with(density) { tokens.pressOffsetDp.toPx() } else 0f
        launch { scaleAnim.animateTo(targetScale, tokens.pressSpring) }
        launch { shiftAnim.animateTo(targetShift, tokens.pressSpring) }
    }

    this
        .graphicsLayer {
            val s = scaleAnim.value
            val sh = shiftAnim.value
            scaleX = s
            scaleY = s
            translationX = sh
            translationY = sh
        }
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

// =====================================================================
// 2. atlusCardEnter — 2-layer offset parallax (tarjeta + sombra dura)
// =====================================================================

fun Modifier.atlusCardEnter(
    shadowColor: Color,
    shadowOffsetX: Dp = 4.dp,
    shadowOffsetY: Dp = 4.dp,
    cornerRadius: Dp = 4.dp,
    triggerKey: Any = Unit
): Modifier = composed {
    val tokens = LocalFuerzaMotion.current
    val cardProgress = remember(triggerKey) { Animatable(if (tokens.reduceMotion) 1f else 0f) }
    val shadowProgress = remember(triggerKey) { Animatable(if (tokens.reduceMotion) 1f else 0f) }

    LaunchedEffect(triggerKey, tokens.reduceMotion) {
        if (tokens.reduceMotion) {
            cardProgress.snapTo(1f)
            shadowProgress.snapTo(1f)
            return@LaunchedEffect
        }
        cardProgress.snapTo(0f)
        shadowProgress.snapTo(0f)
        launch {
            cardProgress.animateTo(
                targetValue = 1f,
                animationSpec = if (tokens.mode == AppThemeMode.P5_CRIMSON) {
                    tokens.floatSpring
                } else {
                    tween(tokens.enterDurationMs, easing = tokens.enterEasing)
                }
            )
        }
        launch {
            delay(tokens.shadowLagMs)
            shadowProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(tokens.enterDurationMs, easing = tokens.enterEasing)
            )
        }
    }

    this
        .drawWithCache {
            val radiusPx = cornerRadius.toPx()
            val cr = CornerRadius(radiusPx, radiusPx)
            val baseDx = shadowOffsetX.toPx()
            val baseDy = shadowOffsetY.toPx()
            onDrawBehind {
                val sp = shadowProgress.value.coerceIn(0f, 1f)
                if (shadowColor.alpha > 0f && sp > 0.01f) {
                    val mult = lerpFloat(1.65f, 1f, sp)
                    drawRoundRect(
                        color = shadowColor.copy(alpha = shadowColor.alpha * sp),
                        topLeft = Offset(baseDx * mult, baseDy * mult),
                        size = size,
                        cornerRadius = cr
                    )
                }
            }
        }
        .graphicsLayer {
            val cp = cardProgress.value.coerceIn(0f, 1.08f)
            // alpha llega a 1f en el primer 25% de la entrada (sin fade lento)
            alpha = (cp * 4f).coerceIn(0f, 1f)
            translationY = (1f - cp) * 18.dp.toPx()
            val scale = lerpFloat(0.965f, 1f, cp)
            scaleX = scale
            scaleY = scale
            rotationZ = 0f
        }
}

// =====================================================================
// 3. atlusStaggerItem — 1 solo Animatable por pantalla (0 jank LazyColumn)
// =====================================================================

@Stable
class AtlusStaggerState(
    val progress: Animatable<Float, AnimationVector1D>,
    val completedKeys: MutableSet<Any> = mutableSetOf()
)

@Composable
fun rememberAtlusStagger(
    screenKey: Any,
    totalDurationMs: Int = 360
): AtlusStaggerState {
    val tokens = LocalFuerzaMotion.current
    val state = remember(screenKey) {
        AtlusStaggerState(Animatable(if (tokens.reduceMotion) 1f else 0f))
    }
    LaunchedEffect(screenKey, tokens.reduceMotion) {
        if (tokens.reduceMotion) {
            state.progress.snapTo(1f)
            return@LaunchedEffect
        }
        if (state.progress.value < 1f) {
            state.progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = totalDurationMs, easing = LinearEasing)
            )
        }
    }
    return state
}

fun Modifier.atlusStaggerItem(
    index: Int,
    itemKey: Any,
    stagger: AtlusStaggerState
): Modifier = composed {
    val tokens = LocalFuerzaMotion.current
    if (tokens.reduceMotion || index < 0 || index >= tokens.maxStaggerItems || itemKey in stagger.completedKeys) {
        return@composed this
    }
    val stepFraction = if (tokens.mode == AppThemeMode.P5_CRIMSON) 0.085f else 0.07f
    val windowFraction = 0.50f
    val shiftXdp = if (tokens.mode == AppThemeMode.P5_CRIMSON) 28.dp else 16.dp

    this.graphicsLayer {
        val raw = stagger.progress.value
        val start = index * stepFraction
        val localLinear = ((raw - start) / windowFraction).coerceIn(0f, 1f)
        val eased = tokens.enterEasing.transform(localLinear)

        // alpha llega a 1f en el primer 25%
        alpha = (localLinear * 4f).coerceIn(0f, 1f)
        translationX = (1f - eased) * shiftXdp.toPx()
        translationY = (1f - eased) * 10.dp.toPx()
        rotationZ = 0f

        if (raw >= 1f) {
            stagger.completedKeys.add(itemKey)
        }
    }
}

// =====================================================================
// 4. atlusDiagonalWipe — Barrido de 3 cuchillas (Path reutilizado, 0 GC)
// =====================================================================

@Stable
class AtlusWipeController(
    internal val isRunningState: MutableState<Boolean> = mutableStateOf(false),
    internal val progressState: MutableFloatState = mutableFloatStateOf(0f),
    internal val bladePrimaryOverride: MutableState<Color?> = mutableStateOf(null),
    internal val bladeSecondaryOverride: MutableState<Color?> = mutableStateOf(null)
) {
    val isRunning: Boolean get() = isRunningState.value

    suspend fun trigger(
        tokens: FuerzaMotionTokens,
        primaryColor: Color? = null,
        secondaryColor: Color? = null,
        onMidpoint: () -> Unit
    ) {
        if (tokens.reduceMotion) {
            onMidpoint()
            return
        }
        bladePrimaryOverride.value = primaryColor
        bladeSecondaryOverride.value = secondaryColor
        isRunningState.value = true
        progressState.floatValue = 0f

        val anim = Animatable(0f)
        // Fase 1: entrada explosiva hasta cubrir pantalla
        anim.animateTo(
            targetValue = 0.5f,
            animationSpec = tween(durationMillis = tokens.wipeBladeEnterMs, easing = tokens.exitEasing)
        ) {
            progressState.floatValue = value
        }

        // Swap limpio bajo oclusión total + hit-stop breve
        onMidpoint()
        hitStopOneFrame(tokens.wipeHoldMs)

        // Fase 2: salida acelerando y frenado seco
        anim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = tokens.wipeBladeExitMs, easing = tokens.enterEasing)
        ) {
            progressState.floatValue = value
        }

        progressState.floatValue = 0f
        isRunningState.value = false
        bladePrimaryOverride.value = null
        bladeSecondaryOverride.value = null
    }
}

@Composable
fun rememberAtlusWipeController(): AtlusWipeController = remember { AtlusWipeController() }

@Composable
fun AtlusDiagonalWipeOverlay(
    controller: AtlusWipeController,
    modifier: Modifier = Modifier
) {
    val palette = LocalPersonaPalette.current
    val tokens = LocalFuerzaMotion.current
    if (!controller.isRunning) return

    val primaryBlade = controller.bladePrimaryOverride.value ?: palette.primary
    val secondaryBlade = controller.bladeSecondaryOverride.value ?: palette.secondaryGold
    val coreBlade = Color.Black

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val path = Path()
                val w = size.width
                val h = size.height
                val slant = h * tokens.wipeSlantRatio
                val travel = w + slant * 2.4f

                onDrawBehind {
                    val p = controller.progressState.floatValue
                    if (p <= 0f || p >= 1f) return@onDrawBehind

                    fun drawBlade(startOffset: Float, bladeWidth: Float, color: Color) {
                        val x = (1f - p) * travel - slant * 1.2f + startOffset
                        path.rewind()
                        path.moveTo(x + slant, 0f)
                        path.lineTo(x + slant + bladeWidth, 0f)
                        path.lineTo(x + bladeWidth, h)
                        path.lineTo(x, h)
                        path.close()
                        drawPath(path = path, color = color)
                    }

                    // 3 cuchillas escalonadas estilo Persona: filo dorado, cuerpo negro opaco, banda primaria
                    drawBlade(startOffset = -w * 0.24f, bladeWidth = w * 0.14f, color = secondaryBlade)
                    drawBlade(startOffset = -w * 0.14f, bladeWidth = w * 1.42f, color = coreBlade)
                    drawBlade(startOffset = -w * 0.06f, bladeWidth = w * 0.48f, color = primaryBlade)
                    drawBlade(startOffset = w * 0.40f, bladeWidth = w * 0.055f, color = secondaryBlade)
                }
            }
    )
}

// =====================================================================
// 5. atlusImpactShake — Sacudida horizontal seca (+6/-4/+2/0 dp en ~110ms)
// =====================================================================

fun Modifier.atlusImpactShake(
    triggerCount: Int
): Modifier = composed {
    val tokens = LocalFuerzaMotion.current
    val density = LocalDensity.current
    val shakePx = remember { Animatable(0f) }

    LaunchedEffect(triggerCount, tokens.reduceMotion) {
        if (triggerCount <= 0 || tokens.reduceMotion) {
            shakePx.snapTo(0f)
            return@LaunchedEffect
        }
        val peak = with(density) { tokens.shakePeakDp.dp.toPx() }
        hitStopOneFrame(16L)
        shakePx.animateTo(peak, snap())
        delay(28L)
        shakePx.animateTo(-peak * 0.66f, snap())
        delay(28L)
        shakePx.animateTo(peak * 0.33f, snap())
        delay(22L)
        shakePx.animateTo(0f, snap())
    }

    this.graphicsLayer {
        translationX = shakePx.value
    }
}

// =====================================================================
// 6. atlusFlashFrame — Destello plano de 1–2 frames (cero blur/glow)
// =====================================================================

fun Modifier.atlusFlashFrame(
    triggerCount: Int,
    flashColor: Color = Color.White,
    peakAlpha: Float = 0.72f
): Modifier = composed {
    val tokens = LocalFuerzaMotion.current
    val flashAlpha = remember { Animatable(0f) }

    LaunchedEffect(triggerCount, tokens.reduceMotion) {
        if (triggerCount <= 0 || tokens.reduceMotion) {
            flashAlpha.snapTo(0f)
            return@LaunchedEffect
        }
        flashAlpha.snapTo(peakAlpha)
        delay(tokens.flashDurationMs.toLong())
        flashAlpha.animateTo(0f, tween(durationMillis = 48, easing = tokens.exitEasing))
    }

    this.drawWithContent {
        drawContent()
        val a = flashAlpha.value
        if (a > 0.005f) {
            drawRect(color = flashColor, alpha = a)
        }
    }
}

// =====================================================================
// 7. atlusTiltEnter — Micro-inclinación (SOLO headers, tabs, badges, banners)
// =====================================================================

fun Modifier.atlusTiltEnter(
    triggerKey: Any = Unit,
    restTiltOverride: Float? = null
): Modifier = composed {
    val tokens = LocalFuerzaMotion.current
    val targetRest = restTiltOverride ?: tokens.tiltRestDeg
    val rot = remember(triggerKey) {
        Animatable(if (tokens.reduceMotion) targetRest else tokens.tiltStartDeg)
    }

    LaunchedEffect(triggerKey, targetRest, tokens.reduceMotion) {
        if (tokens.reduceMotion) {
            rot.snapTo(targetRest)
            return@LaunchedEffect
        }
        rot.snapTo(tokens.tiltStartDeg)
        rot.animateTo(targetRest, tokens.floatSpring)
    }

    this.graphicsLayer {
        rotationZ = rot.value
    }
}
