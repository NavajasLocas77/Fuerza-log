package com.personal.fuerzalog.ui.screens.exercises

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.fuerzalog.data.local.entity.ExerciseEntity
import com.personal.fuerzalog.domain.model.Equipment
import com.personal.fuerzalog.domain.model.MuscleGroup
import com.personal.fuerzalog.domain.model.WeightUnit
import com.personal.fuerzalog.ui.components.PersonaRankBadge
import com.personal.fuerzalog.ui.components.hardShadow
import com.personal.fuerzalog.ui.theme.LocalPersonaPalette
import com.personal.fuerzalog.ui.theme.atlusStaggerItem
import com.personal.fuerzalog.ui.theme.rememberAtlusStagger
import java.util.Locale
import kotlin.math.abs

@Composable
fun ExercisesScreen(
    viewModel: ExercisesViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = LocalPersonaPalette.current

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
    var deletingExercise by remember { mutableStateOf<ExerciseEntity?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = palette.background,
        floatingActionButton = {
            Row(
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .hardShadow(palette.secondaryGold, 3.dp, 3.dp, 4.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(palette.primary)
                    .border(1.5.dp, Color.Black, RoundedCornerShape(4.dp))
                    .clickable { showCreateDialog = true }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Crear ejercicio personalizado",
                    tint = palette.onPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "NUEVO EJERCICIO",
                    color = palette.onPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "EJERCICIOS",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = palette.textPrimary,
                        letterSpacing = 1.sp
                    )
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = palette.card,
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Text(
                            text = "${state.items.size} / ${state.totalCount}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Buscar por nombre, músculo o equipo...",
                            color = palette.textSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = palette.primary
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(
                                    Icons.Default.Clear,
                                    contentDescription = "Limpiar búsqueda",
                                    tint = palette.textSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(4.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.primary,
                        unfocusedBorderColor = palette.border,
                        focusedContainerColor = palette.card,
                        unfocusedContainerColor = palette.card,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary,
                        cursorColor = palette.primary
                    )
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item(key = "ALL") {
                    PersonaFilterChip(
                        label = "Todos",
                        selected = state.selectedMuscle == null,
                        onClick = { viewModel.onSelectMuscle(null) }
                    )
                }
                items(
                    items = MuscleGroup.entries,
                    key = { it.name }
                ) { muscle ->
                    PersonaFilterChip(
                        label = muscle.displayName,
                        selected = state.selectedMuscle == muscle,
                        onClick = { viewModel.onSelectMuscle(muscle) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = palette.primary)
                    }
                }

                state.items.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.FitnessCenter,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = palette.textSecondary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "NO SE ENCONTRARON EJERCICIOS",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = palette.textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Ajusta los filtros o toca + NUEVO EJERCICIO para crear uno personalizado.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                }

                else -> {
                    val stagger = rememberAtlusStagger(screenKey = "exercises_${state.selectedMuscle?.name ?: "all"}")
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 120.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(
                            items = state.items,
                            key = { _, item -> item.id }
                        ) { index, item ->
                            ExerciseCard(
                                item = item,
                                unit = state.settings.unit,
                                modifier = Modifier.atlusStaggerItem(
                                    index = index,
                                    itemKey = item.id,
                                    stagger = stagger
                                ),
                                onEdit = { editingExercise = item.entity },
                                onDelete = if (item.entity.isCustom) {
                                    { deletingExercise = item.entity }
                                } else {
                                    null
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        ExerciseEditorDialog(
            initial = null,
            onDismiss = { showCreateDialog = false },
            onSave = { name, muscle, equipment, rankCat, restSec, note ->
                viewModel.createExercise(name, muscle, equipment, rankCat, restSec, note)
                showCreateDialog = false
            }
        )
    }

    editingExercise?.let { target ->
        ExerciseEditorDialog(
            initial = target,
            onDismiss = { editingExercise = null },
            onSave = { name, muscle, equipment, rankCat, restSec, note ->
                viewModel.updateExercise(target, name, muscle, equipment, rankCat, restSec, note)
                editingExercise = null
            }
        )
    }

    deletingExercise?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingExercise = null },
            containerColor = palette.card,
            shape = RoundedCornerShape(4.dp),
            title = {
                Text(
                    text = "Eliminar ejercicio",
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Black
                )
            },
            text = {
                Text(
                    text = "¿Seguro que quieres eliminar \"${target.name}\"? Si ya forma parte de alguna rutina, primero quítalo de esa rutina.",
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteExercise(target)
                        deletingExercise = null
                    },
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.error,
                        contentColor = Color.White
                    )
                ) {
                    Text("Eliminar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingExercise = null }) {
                    Text("Cancelar", color = palette.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun PersonaFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalPersonaPalette.current
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(4.dp),
        color = if (selected) palette.primary else palette.card,
        border = BorderStroke(1.dp, if (selected) palette.primary else palette.border)
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
            color = if (selected) palette.onPrimary else palette.textSecondary,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            maxLines = 1
        )
    }
}

@Composable
private fun ExerciseCard(
    item: ExerciseUiItem,
    unit: WeightUnit,
    onEdit: () -> Unit,
    onDelete: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val palette = LocalPersonaPalette.current
    val entity = item.entity
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit),
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = palette.card
        ),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = entity.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (entity.isCustom) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = palette.secondaryGold
                            ) {
                                Text(
                                    text = "PROPIO",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Black,
                                    color = palette.onSecondaryGold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${muscleDisplayName(entity.muscleGroup)} · ${equipmentDisplayName(entity.equipment)} · ${entity.defaultRestSeconds} s",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Editar",
                            modifier = Modifier.size(18.dp),
                            tint = palette.textSecondary
                        )
                    }
                    if (onDelete != null) {
                        IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Eliminar",
                                modifier = Modifier.size(18.dp),
                                tint = palette.error
                            )
                        }
                    }
                }
            }

            if (item.rank != null || item.best1RmKg > 0.0) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item.rank?.let { rank ->
                        PersonaRankBadge(
                            label = rank.displayLabel,
                            badgeColor = Color(rank.tier.colorHex)
                        )
                    }

                    if (item.best1RmKg > 0.0) {
                        val display1Rm = unit.kgToDisplay(item.best1RmKg)
                        Text(
                            text = "1RM EST.: ${formatWeight(display1Rm)} ${unit.displayName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.secondaryGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (entity.pinnedNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(palette.elevated)
                        .border(1.dp, palette.border, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Icon(
                        Icons.Default.PushPin,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = palette.secondaryGold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = entity.pinnedNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ExerciseEditorDialog(
    initial: ExerciseEntity?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        muscleGroup: MuscleGroup,
        equipment: Equipment,
        rankCategory: String,
        defaultRestSeconds: Int,
        pinnedNote: String
    ) -> Unit
) {
    val palette = LocalPersonaPalette.current
    val isEditing = initial != null
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var selectedMuscle by remember(initial) {
        mutableStateOf(
            initial?.let { runCatching { MuscleGroup.valueOf(it.muscleGroup.uppercase()) }.getOrNull() }
                ?: MuscleGroup.CHEST
        )
    }
    var selectedEquipment by remember(initial) {
        mutableStateOf(
            initial?.let { runCatching { Equipment.valueOf(it.equipment.uppercase()) }.getOrNull() }
                ?: Equipment.BARBELL
        )
    }
    var selectedRankCategory by remember(initial) {
        mutableStateOf(initial?.rankCategory?.uppercase() ?: "PUSH")
    }
    var restSecondsText by remember(initial) {
        mutableStateOf((initial?.defaultRestSeconds ?: 90).toString())
    }
    var pinnedNote by remember(initial) {
        mutableStateOf(initial?.pinnedNote ?: "")
    }

    val rankCategories = listOf("PUSH", "PULL", "LEGS", "ISOLATION")

    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = palette.elevated,
        labelColor = palette.textSecondary,
        selectedContainerColor = palette.primary,
        selectedLabelColor = palette.onPrimary
    )
    val chipBorder = FilterChipDefaults.filterChipBorder(
        enabled = true,
        selected = false,
        borderColor = palette.border,
        selectedBorderColor = palette.primary
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        shape = RoundedCornerShape(4.dp),
        title = {
            Text(
                text = if (isEditing) "Editar ejercicio" else "Nuevo ejercicio",
                color = palette.textPrimary,
                fontWeight = FontWeight.Black
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del ejercicio") },
                    singleLine = true,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Grupo muscular",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MuscleGroup.entries, key = { it.name }) { muscle ->
                        FilterChip(
                            selected = selectedMuscle == muscle,
                            onClick = { selectedMuscle = muscle },
                            label = {
                                Text(
                                    text = muscle.displayName.uppercase(),
                                    fontWeight = if (selectedMuscle == muscle) FontWeight.Black else FontWeight.Medium
                                )
                            },
                            shape = RoundedCornerShape(4.dp),
                            colors = chipColors,
                            border = chipBorder
                        )
                    }
                }

                Text(
                    text = "Equipo",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(Equipment.entries, key = { it.name }) { eq ->
                        FilterChip(
                            selected = selectedEquipment == eq,
                            onClick = { selectedEquipment = eq },
                            label = {
                                Text(
                                    text = eq.displayName.uppercase(),
                                    fontWeight = if (selectedEquipment == eq) FontWeight.Black else FontWeight.Medium
                                )
                            },
                            shape = RoundedCornerShape(4.dp),
                            colors = chipColors,
                            border = chipBorder
                        )
                    }
                }

                Text(
                    text = "Categoría de rango",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(rankCategories, key = { it }) { cat ->
                        FilterChip(
                            selected = selectedRankCategory == cat,
                            onClick = { selectedRankCategory = cat },
                            label = {
                                Text(
                                    text = rankCategoryDisplayName(cat).uppercase(),
                                    fontWeight = if (selectedRankCategory == cat) FontWeight.Black else FontWeight.Medium
                                )
                            },
                            shape = RoundedCornerShape(4.dp),
                            colors = chipColors,
                            border = chipBorder
                        )
                    }
                }

                OutlinedTextField(
                    value = restSecondsText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() } && input.length <= 3) {
                            restSecondsText = input
                        }
                    },
                    label = { Text("Descanso por defecto (segundos)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = pinnedNote,
                    onValueChange = { pinnedNote = it },
                    label = { Text("Nota fijada (agarre, asiento, técnica)") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rest = restSecondsText.toIntOrNull() ?: 90
                    onSave(name, selectedMuscle, selectedEquipment, selectedRankCategory, rest, pinnedNote)
                },
                enabled = name.trim().isNotEmpty(),
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary
                )
            ) {
                Text("Guardar", fontWeight = FontWeight.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = palette.textSecondary)
            }
        }
    )
}

private fun formatWeight(value: Double): String {
    return if (abs(value - value.toInt()) < 0.05) {
        value.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }
}
