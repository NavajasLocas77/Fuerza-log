package com.personal.fuerzalog.ui.screens.routines

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.fuerzalog.data.local.entity.ExerciseEntity
import com.personal.fuerzalog.data.local.entity.RoutineWithExercises
import com.personal.fuerzalog.domain.model.Equipment
import com.personal.fuerzalog.domain.model.MuscleGroup
import com.personal.fuerzalog.ui.components.PersonaConfirmDialog
import com.personal.fuerzalog.ui.components.PersonaCtaButton
import com.personal.fuerzalog.ui.components.PersonaDateStreakWidget
import com.personal.fuerzalog.ui.components.PersonaHeaderBadge
import com.personal.fuerzalog.ui.components.SectionCard
import com.personal.fuerzalog.ui.components.hardShadow
import com.personal.fuerzalog.ui.components.subtleHalftoneHeader
import com.personal.fuerzalog.ui.theme.LocalPersonaPalette
import com.personal.fuerzalog.ui.theme.atlusCardEnter
import com.personal.fuerzalog.ui.theme.atlusStaggerItem
import com.personal.fuerzalog.ui.theme.rememberAtlusStagger
import com.personal.fuerzalog.ui.theme.supersetColor

@Composable
fun RoutinesScreen(
    viewModel: RoutinesViewModel,
    onStartEmptyWorkout: () -> Unit,
    onStartRoutine: (RoutineWithExercises) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPersonaPalette.current
    val stagger = rememberAtlusStagger(screenKey = "routines")
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val groupedRoutines = remember(state.routines) {
        state.routines
            .groupBy { it.routine.folder.ifBlank { "General" } }
            .toSortedMap(String.CASE_INSENSITIVE_ORDER)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = palette.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.openNewRoutineEditor() },
                containerColor = palette.primary,
                contentColor = palette.onPrimary,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .hardShadow(
                        color = palette.secondaryGold,
                        offsetX = 3.dp,
                        offsetY = 3.dp,
                        cornerRadius = 4.dp
                    )
                    .border(1.5.dp, Color.Black, RoundedCornerShape(4.dp))
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Nueva rutina")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MIS RUTINAS",
                        color = palette.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "${state.routines.size} GUARDADAS",
                        color = palette.secondaryGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            item(key = "date_streak_widget") {
                PersonaDateStreakWidget(streakDays = state.streakDays)
            }

            item(key = "empty_workout_cta") {
                Box(modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)) {
                    PersonaCtaButton(
                        text = "ENTRENO VACÍO",
                        onClick = onStartEmptyWorkout,
                        icon = Icons.Rounded.Bolt,
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary,
                        shadowColor = palette.secondaryGold,
                        skewDegrees = -1.5f,
                        height = 54.dp
                    )
                }
            }

            if (groupedRoutines.isEmpty()) {
                item(key = "empty_state") {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = palette.card,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .hardShadow(palette.primary, 4.dp, 4.dp, 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FitnessCenter,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "AÚN NO TIENES RUTINAS",
                                color = palette.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.6.sp
                            )
                            Text(
                                text = "Toca + para crear tu primera rutina o inicia un entreno vacío ahora mismo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            } else {
                groupedRoutines.forEach { (folder, folderRoutines) ->
                    item(key = "folder_$folder") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Folder,
                                    contentDescription = null,
                                    tint = palette.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = folder.uppercase(),
                                    color = palette.textPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.8.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Box(
                                    modifier = Modifier
                                        .background(palette.primary, RoundedCornerShape(2.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = folderRoutines.size.toString(),
                                        color = palette.onPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = palette.elevated,
                                border = BorderStroke(1.dp, palette.border),
                                modifier = Modifier.clickable {
                                    viewModel.openNewRoutineEditor(defaultFolder = folder)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = palette.textPrimary
                                    )
                                    Text(
                                        text = "NUEVA",
                                        color = palette.textPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.6.sp
                                    )
                                }
                            }
                        }
                    }

                    itemsIndexed(
                        items = folderRoutines,
                        key = { _, r -> r.routine.id }
                    ) { index, routineWithExercises ->
                        RoutineCard(
                            item = routineWithExercises,
                            featuredShadow = index == 0,
                            modifier = if (index == 0) {
                                Modifier
                            } else {
                                Modifier.atlusStaggerItem(
                                    index = index,
                                    itemKey = routineWithExercises.routine.id,
                                    stagger = stagger
                                )
                            },
                            onStart = { onStartRoutine(routineWithExercises) },
                            onEdit = { viewModel.openEditRoutineEditor(routineWithExercises) },
                            onDuplicate = { viewModel.duplicateRoutine(routineWithExercises) },
                            onDelete = { viewModel.requestDeleteRoutine(routineWithExercises) }
                        )
                    }
                }
            }
        }
    }

    val editorState = state.editor
    if (editorState != null) {
        RoutineEditorDialog(
            state = editorState,
            existingFolders = state.folders,
            allExercises = state.allExercises,
            onDismiss = viewModel::closeEditor,
            onNameChange = viewModel::updateEditorName,
            onFolderChange = viewModel::updateEditorFolder,
            onNotesChange = viewModel::updateEditorNotes,
            onOpenPicker = { viewModel.setExercisePickerVisible(true) },
            onClosePicker = { viewModel.setExercisePickerVisible(false) },
            onAddExercise = viewModel::addExerciseToEditor,
            onRemoveExercise = viewModel::removeExerciseFromEditor,
            onMoveExercise = viewModel::moveExercise,
            onUpdateExercise = viewModel::updateExerciseItem,
            onSave = viewModel::saveEditorRoutine
        )
    }

    val deleteTarget = state.deleteCandidate
    if (deleteTarget != null) {
        PersonaConfirmDialog(
            tag = "CONFIRMAR ACCIÓN",
            title = "¿ELIMINAR RUTINA?",
            message = "Se borrará \"${deleteTarget.routine.name}\" de tu dispositivo. Tu historial de entrenamientos pasados NO se borrará.",
            confirmLabel = "SÍ, ELIMINAR",
            cancelLabel = "NO, CANCELAR",
            onConfirm = viewModel::confirmDeleteRoutine,
            onDismiss = viewModel::dismissDeleteDialog
        )
    }
}

@Composable
private fun RoutineCard(
    item: RoutineWithExercises,
    featuredShadow: Boolean,
    onStart: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPersonaPalette.current
    val exerciseCount = item.exercises.size
    val totalSets = remember(item.exercises) { item.exercises.sumOf { it.item.targetSets } }
    val previewNames = remember(item.exercises) {
        if (item.exercises.isEmpty()) {
            "Sin ejercicios todavía"
        } else {
            item.exercises.take(4).joinToString(", ") { it.exercise.name } +
                if (item.exercises.size > 4) "…" else ""
        }
    }

    val shadowModifier = if (featuredShadow) {
        modifier.atlusCardEnter(
            shadowColor = palette.primary,
            shadowOffsetX = 4.dp,
            shadowOffsetY = 4.dp,
            cornerRadius = 4.dp,
            triggerKey = item.routine.id
        )
    } else {
        modifier
    }

    Surface(
        shape = RoundedCornerShape(4.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
            .fillMaxWidth()
            .then(shadowModifier)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.routine.name.uppercase(),
                        color = palette.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.4.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "$exerciseCount ejercicio${if (exerciseCount == 1) "" else "s"} · $totalSets serie${if (totalSets == 1) "" else "s"}",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = palette.elevated,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .size(34.dp)
                            .clickable(onClick = onDuplicate)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Duplicar",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = palette.elevated,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .size(34.dp)
                            .clickable(onClick = onDelete)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Eliminar",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = previewNames,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 17.sp
            )

            if (item.routine.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.routine.notes,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary.copy(alpha = 0.72f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onStart,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "INICIAR",
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        letterSpacing = 0.8.sp
                    )
                }

                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.height(42.dp),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, palette.border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.elevated,
                        contentColor = palette.textPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp)
                ) {
                    Text(
                        text = "EDITAR",
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        letterSpacing = 0.6.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoutineEditorDialog(
    state: RoutineEditorState,
    existingFolders: List<String>,
    allExercises: List<ExerciseEntity>,
    onDismiss: () -> Unit,
    onNameChange: (String) -> Unit,
    onFolderChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onOpenPicker: () -> Unit,
    onClosePicker: () -> Unit,
    onAddExercise: (ExerciseEntity) -> Unit,
    onRemoveExercise: (Long) -> Unit,
    onMoveExercise: (Int, Int) -> Unit,
    onUpdateExercise: (Long, (EditableRoutineExercise) -> EditableRoutineExercise) -> Unit,
    onSave: () -> Unit
) {
    val palette = LocalPersonaPalette.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = palette.background,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = if (state.routineId == 0L) "NUEVA RUTINA" else "EDITAR RUTINA",
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp,
                            letterSpacing = 0.8.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = palette.textPrimary)
                        }
                    },
                    actions = {
                        Button(
                            onClick = onSave,
                            enabled = state.name.trim().isNotEmpty(),
                            shape = RoundedCornerShape(4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.primary,
                                contentColor = palette.onPrimary
                            ),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text("GUARDAR", fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.card)
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 148.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "fields") {
                    SectionCard {
                        OutlinedTextField(
                            value = state.name,
                            onValueChange = onNameChange,
                            label = { Text("Nombre de la rutina") },
                            placeholder = { Text("Ej. Empuje A, Pierna fuerte") },
                            singleLine = true,
                            shape = RoundedCornerShape(4.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = palette.primary,
                                unfocusedBorderColor = palette.border,
                                focusedLabelColor = palette.primary,
                                cursorColor = palette.primary,
                                focusedTextColor = palette.textPrimary,
                                unfocusedTextColor = palette.textPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = state.folder,
                            onValueChange = onFolderChange,
                            label = { Text("Carpeta") },
                            placeholder = { Text("Ej. General, Torso/Pierna, PPL") },
                            singleLine = true,
                            shape = RoundedCornerShape(4.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = palette.primary,
                                unfocusedBorderColor = palette.border,
                                focusedLabelColor = palette.primary,
                                cursorColor = palette.primary,
                                focusedTextColor = palette.textPrimary,
                                unfocusedTextColor = palette.textPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (existingFolders.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                existingFolders.forEach { folder ->
                                    FilterChip(
                                        selected = state.folder.equals(folder, ignoreCase = true),
                                        onClick = { onFolderChange(folder) },
                                        shape = RoundedCornerShape(4.dp),
                                        label = { Text(folder) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.primary.copy(alpha = 0.22f),
                                            selectedLabelColor = palette.primary
                                        )
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = state.notes,
                            onValueChange = onNotesChange,
                            label = { Text("Notas (opcional)") },
                            placeholder = { Text("Objetivo del día, orden, recordatorios...") },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(4.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = palette.primary,
                                unfocusedBorderColor = palette.border,
                                focusedLabelColor = palette.primary,
                                cursorColor = palette.primary,
                                focusedTextColor = palette.textPrimary,
                                unfocusedTextColor = palette.textPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                item(key = "exercises_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "EJERCICIOS (${state.exercises.size})",
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp
                        )
                        Button(
                            onClick = onOpenPicker,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, palette.border),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.elevated,
                                contentColor = palette.primary
                            )
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AGREGAR", fontWeight = FontWeight.Black, fontSize = 12.sp)
                        }
                    }
                }

                if (state.exercises.isEmpty()) {
                    item(key = "empty_ex") {
                        SectionCard {
                            Text(
                                text = "Todavía no hay ejercicios. Toca \"AGREGAR\" para armar la rutina.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary.copy(alpha = 0.78f)
                            )
                        }
                    }
                } else {
                    itemsIndexed(
                        items = state.exercises,
                        key = { _, ex -> ex.localId }
                    ) { index, exItem ->
                        RoutineExerciseEditorCard(
                            item = exItem,
                            canMoveUp = index > 0,
                            canMoveDown = index < state.exercises.lastIndex,
                            onMoveUp = { onMoveExercise(index, -1) },
                            onMoveDown = { onMoveExercise(index, 1) },
                            onRemove = { onRemoveExercise(exItem.localId) },
                            onUpdate = { transform -> onUpdateExercise(exItem.localId, transform) }
                        )
                    }
                }
            }
        }
    }

    if (state.showExercisePicker) {
        ExercisePickerSheet(
            exercises = allExercises,
            onDismiss = onClosePicker,
            onSelect = onAddExercise
        )
    }
}

@Composable
private fun RoutineExerciseEditorCard(
    item: EditableRoutineExercise,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
    onUpdate: ((EditableRoutineExercise) -> EditableRoutineExercise) -> Unit
) {
    val palette = LocalPersonaPalette.current
    val ssColor = supersetColor(item.supersetGroup).takeIf { it != Color.Transparent }

    SectionCard(
        borderColor = ssColor?.copy(alpha = 0.85f) ?: palette.border
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (ssColor != null) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(34.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(ssColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.exercise.name.uppercase(),
                    color = palette.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = muscleGroupLabel(item.exercise.muscleGroup),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }
            IconButton(onClick = onMoveUp, enabled = canMoveUp) {
                Icon(
                    Icons.Rounded.ArrowUpward,
                    contentDescription = "Subir",
                    tint = if (canMoveUp) palette.textPrimary else palette.textSecondary.copy(alpha = 0.35f),
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onMoveDown, enabled = canMoveDown) {
                Icon(
                    Icons.Rounded.ArrowDownward,
                    contentDescription = "Bajar",
                    tint = if (canMoveDown) palette.textPrimary else palette.textSecondary.copy(alpha = 0.35f),
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Quitar",
                    tint = palette.error,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SmallIntField(
                label = "Series",
                value = item.targetSets,
                onValueChange = { v -> onUpdate { it.copy(targetSets = v.coerceIn(1, 20)) } },
                modifier = Modifier.weight(1f)
            )
            SmallIntField(
                label = "Min",
                value = item.targetRepsMin,
                onValueChange = { v -> onUpdate { it.copy(targetRepsMin = v.coerceIn(1, 100)) } },
                modifier = Modifier.weight(1f)
            )
            SmallIntField(
                label = "Max",
                value = item.targetRepsMax,
                onValueChange = { v -> onUpdate { it.copy(targetRepsMax = v.coerceIn(1, 100)) } },
                modifier = Modifier.weight(1f)
            )
            SmallIntField(
                label = "Desc(s)",
                value = item.restSeconds,
                onValueChange = { v -> onUpdate { it.copy(restSeconds = v.coerceIn(0, 600)) } },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SUPERSERIE:",
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                color = palette.textSecondary
            )
            listOf<Int?>(null, 1, 2, 3, 4).forEach { group ->
                val selected = item.supersetGroup == group
                val color = supersetColor(group).takeIf { it != Color.Transparent } ?: palette.textSecondary
                FilterChip(
                    selected = selected,
                    onClick = { onUpdate { it.copy(supersetGroup = group) } },
                    shape = RoundedCornerShape(4.dp),
                    label = {
                        Text(
                            text = if (group == null) "Ninguna" else "S$group",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = color.copy(alpha = 0.22f),
                        selectedLabelColor = color
                    )
                )
            }
        }
    }
}

@Composable
private fun SmallIntField(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPersonaPalette.current
    var text by remember(value) { mutableStateOf(value.toString()) }
    OutlinedTextField(
        value = text,
        onValueChange = { raw ->
            val filtered = raw.filter { it.isDigit() }
            text = filtered
            filtered.toIntOrNull()?.let(onValueChange)
        },
        label = { Text(label, maxLines = 1, fontSize = 10.sp) },
        singleLine = true,
        shape = RoundedCornerShape(4.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.primary,
            unfocusedBorderColor = palette.border,
            focusedLabelColor = palette.primary,
            cursorColor = palette.primary,
            focusedTextColor = palette.textPrimary,
            unfocusedTextColor = palette.textPrimary
        ),
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExercisePickerSheet(
    exercises: List<ExerciseEntity>,
    onDismiss: () -> Unit,
    onSelect: (ExerciseEntity) -> Unit
) {
    val palette = LocalPersonaPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf<String?>(null) }
    var selectedEquipment by remember { mutableStateOf<String?>(null) }

    fun normalizeText(input: String): String {
        val norm = java.text.Normalizer.normalize(input, java.text.Normalizer.Form.NFD)
        return norm.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "").lowercase().trim()
    }

    val filtered = remember(exercises, query, selectedMuscle, selectedEquipment) {
        val tokens = normalizeText(query).split(Regex("\\s+")).filter { it.isNotBlank() }
        exercises.filter { ex ->
            val matchesMuscle = selectedMuscle == null || ex.muscleGroup == selectedMuscle
            val matchesEquipment = selectedEquipment == null || ex.equipment == selectedEquipment
            val searchable = normalizeText(
                "${ex.name} ${muscleGroupLabel(ex.muscleGroup)} ${ex.equipment}"
            )
            val matchesQuery = tokens.isEmpty() || tokens.all { searchable.contains(it) }
            matchesMuscle && matchesEquipment && matchesQuery
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.card,
        contentColor = palette.textPrimary,
        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "ELEGIR EJERCICIO",
                color = palette.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.6.sp
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Buscar ejercicio...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(4.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.primary,
                    unfocusedBorderColor = palette.border,
                    cursorColor = palette.primary,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedMuscle == null,
                    onClick = { selectedMuscle = null },
                    shape = RoundedCornerShape(4.dp),
                    label = { Text("Todos") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.primary.copy(alpha = 0.22f),
                        selectedLabelColor = palette.primary
                    )
                )
                MuscleGroup.entries.forEach { mg ->
                    FilterChip(
                        selected = selectedMuscle == mg.name,
                        onClick = {
                            selectedMuscle = if (selectedMuscle == mg.name) null else mg.name
                        },
                        shape = RoundedCornerShape(4.dp),
                        label = { Text(mg.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.primary.copy(alpha = 0.22f),
                            selectedLabelColor = palette.primary
                        )
                    )
                }
            }
            // Filtro combinado de equipamiento
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedEquipment == null,
                    onClick = { selectedEquipment = null },
                    shape = RoundedCornerShape(4.dp),
                    label = { Text("Todo equipo", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.secondaryGold.copy(alpha = 0.24f),
                        selectedLabelColor = palette.secondaryGold
                    )
                )
                Equipment.entries.forEach { eq ->
                    FilterChip(
                        selected = selectedEquipment == eq.name,
                        onClick = {
                            selectedEquipment = if (selectedEquipment == eq.name) null else eq.name
                        },
                        shape = RoundedCornerShape(4.dp),
                        label = { Text(eq.displayName, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.secondaryGold.copy(alpha = 0.24f),
                            selectedLabelColor = palette.secondaryGold
                        )
                    )
                }
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(
                    items = filtered,
                    key = { _, it -> it.id }
                ) { _, ex ->
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = palette.elevated,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(ex) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ex.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = muscleGroupLabel(ex.muscleGroup),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(palette.primary.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = "Seleccionar",
                                    tint = palette.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

internal fun muscleGroupLabel(raw: String): String {
    return runCatching { MuscleGroup.valueOf(raw).displayName }.getOrDefault(raw)
}
