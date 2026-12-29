package com.personal.fuerzalog.ui.screens.onboarding

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.fuerzalog.domain.model.DifficultyLevel
import com.personal.fuerzalog.domain.model.EquipmentAccess
import com.personal.fuerzalog.domain.model.TrainingGoal
import com.personal.fuerzalog.domain.model.UserSettingsData
import com.personal.fuerzalog.domain.recommendation.ExerciseRecommender
import com.personal.fuerzalog.ui.components.PersonaCtaButton
import com.personal.fuerzalog.ui.components.PersonaHeaderBadge
import com.personal.fuerzalog.ui.components.hardShadow
import com.personal.fuerzalog.ui.components.subtleHalftoneHeader
import com.personal.fuerzalog.ui.theme.LocalPersonaPalette
import com.personal.fuerzalog.ui.theme.atlusPress

/**
 * Guía rápida de bienvenida (4 preguntas estilo Persona, saltable y editable en Ajustes).
 * Permite personalizar los ejercicios recomendados y generar rutinas en 1 toque.
 */
@Composable
fun OnboardingScreen(
    initialSettings: UserSettingsData,
    onSkip: () -> Unit,
    onFinish: (
        difficulty: DifficultyLevel,
        goal: TrainingGoal,
        equipment: Set<EquipmentAccess>,
        daysPerWeek: Int,
        generateRoutines: Boolean
    ) -> Unit
) {
    val palette = LocalPersonaPalette.current

    var step by remember { mutableIntStateOf(0) }
    var difficulty by remember { mutableStateOf(initialSettings.difficultyLevel) }
    var goal by remember { mutableStateOf(initialSettings.trainingGoal) }
    var equipment by remember { mutableStateOf(initialSettings.equipmentAccess) }
    var days by remember { mutableIntStateOf(initialSettings.trainingDaysPerWeek) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .subtleHalftoneHeader(dotColor = Color.White, alpha = 0.035f)
            .padding(horizontal = 18.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PersonaHeaderBadge(text = "PASO ${step + 1}/4")
                TextButton(onClick = onSkip) {
                    Text(
                        text = "SALTAR",
                        color = palette.textSecondary,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp
                    )
                }
            }

            // Barra de progreso angular
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(4) { idx ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .background(if (idx <= step) palette.primary else palette.elevated)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            when (step) {
                0 -> {
                    StepTitle(
                        title = "¿CUÁL ES TU NIVEL?",
                        subtitle = "Ajusta la dificultad de los ejercicios recomendados."
                    )
                    DifficultyLevel.entries.forEach { level ->
                        val desc = when (level) {
                            DifficultyLevel.BEGINNER -> "Empiezo o vuelvo después de un tiempo."
                            DifficultyLevel.INTERMEDIATE -> "Entreno constante con técnica sólida."
                            DifficultyLevel.ADVANCED -> "Dominio de básicos, cargas pesadas y variantes."
                        }
                        OptionCard(
                            title = level.displayName.uppercase(),
                            subtitle = desc,
                            selected = difficulty == level,
                            onClick = { difficulty = level }
                        )
                    }
                }

                1 -> {
                    StepTitle(
                        title = "¿CUÁL ES TU OBJETIVO?",
                        subtitle = "Define repeticiones, series y descansos sugeridos."
                    )
                    TrainingGoal.entries.forEach { item ->
                        OptionCard(
                            title = item.displayName.uppercase(),
                            subtitle = "${item.repRangeMin}–${item.repRangeMax} reps · Descanso ${item.restCompound}s",
                            selected = goal == item,
                            onClick = { goal = item }
                        )
                    }
                }

                2 -> {
                    StepTitle(
                        title = "¿QUÉ EQUIPO TIENES?",
                        subtitle = "Puedes elegir varias opciones."
                    )
                    EquipmentAccess.entries.forEach { eq ->
                        val selected = eq in equipment
                        OptionCard(
                            title = eq.displayName.uppercase(),
                            subtitle = if (eq == EquipmentAccess.FULL_GYM) {
                                "Incluye máquinas, poleas, barras y mancuernas."
                            } else {
                                "Filtra los ejercicios compatibles con este equipo."
                            },
                            selected = selected,
                            onClick = {
                                equipment = if (eq == EquipmentAccess.FULL_GYM) {
                                    setOf(EquipmentAccess.FULL_GYM)
                                } else {
                                    val base = equipment - EquipmentAccess.FULL_GYM
                                    val toggled = if (eq in base) base - eq else base + eq
                                    toggled.ifEmpty { setOf(EquipmentAccess.BODYWEIGHT_HOME) }
                                }
                            }
                        )
                    }
                }

                else -> {
                    StepTitle(
                        title = "¿CUÁNTOS DÍAS ENTRENAS?",
                        subtitle = "División sugerida: ${ExerciseRecommender.splitLabelForDays(days)}"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (2..6).forEach { d ->
                            val selected = days == d
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(58.dp)
                                    .atlusPress(haptic = true, onClick = { days = d })
                                    .background(
                                        if (selected) palette.primary else palette.card,
                                        RoundedCornerShape(4.dp)
                                    )
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) palette.secondaryGold else palette.border,
                                        shape = RoundedCornerShape(4.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$d",
                                    color = if (selected) palette.onPrimary else palette.textPrimary,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.card, RoundedCornerShape(4.dp))
                            .border(1.5.dp, palette.secondaryGold, RoundedCornerShape(4.dp))
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "RESUMEN DE TU PERFIL",
                                color = palette.secondaryGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "${difficulty.displayName} · ${goal.displayName} · $days días/sem",
                                color = palette.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "Equipo: ${equipment.joinToString { it.displayName }}",
                                color = palette.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (step < 3) {
                PersonaCtaButton(
                    text = "SIGUIENTE",
                    onClick = { step++ },
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                    shadowColor = palette.secondaryGold,
                    height = 50.dp
                )
            } else {
                PersonaCtaButton(
                    text = "GENERAR MIS RUTINAS",
                    icon = Icons.Rounded.Bolt,
                    onClick = { onFinish(difficulty, goal, equipment, days, true) },
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                    shadowColor = palette.secondaryGold,
                    height = 52.dp
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .background(palette.elevated, RoundedCornerShape(4.dp))
                        .border(1.dp, palette.border, RoundedCornerShape(4.dp))
                        .clickable { onFinish(difficulty, goal, equipment, days, false) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "SOLO GUARDAR PERFIL",
                        color = palette.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp
                    )
                }
            }

            if (step > 0) {
                TextButton(
                    onClick = { step-- },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = "← ATRÁS",
                        color = palette.textSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun StepTitle(title: String, subtitle: String) {
    val palette = LocalPersonaPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            color = palette.textPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            letterSpacing = 0.4.sp
        )
        Text(
            text = subtitle,
            color = palette.textSecondary,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun OptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalPersonaPalette.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (selected) {
                    Modifier.hardShadow(palette.secondaryGold, 3.dp, 3.dp, 4.dp)
                } else {
                    Modifier
                }
            )
            .atlusPress(haptic = true, onClick = onClick),
        shape = RoundedCornerShape(4.dp),
        color = if (selected) palette.primary else palette.card,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) Color.Black else palette.border
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                color = if (selected) palette.onPrimary else palette.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp
            )
            Text(
                text = subtitle,
                color = if (selected) palette.onPrimary.copy(alpha = 0.85f) else palette.textSecondary,
                fontSize = 12.sp
            )
        }
    }
}
