package com.personal.fuerzalog.ui.screens.routines

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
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
import androidx.compose.material3.HorizontalDivider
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
import com.personal.fuerzalog.domain.model.MuscleGroup
import com.personal.fuerzalog.ui.components.SectionCard
import com.personal.fuerzalog.ui.theme.AccentCyan
import com.personal.fuerzalog.ui.theme.AccentGreen
import com.personal.fuerzalog.ui.theme.AccentRed
import com.personal.fuerzalog.ui.theme.BgDeep
import com.personal.fuerzalog.ui.theme.BorderSubtle
import com.personal.fuerzalog.ui.theme.SurfaceCard
import com.personal.fuerzalog.ui.theme.SurfaceElevated
import com.personal.fuerzalog.ui.theme.TextMuted
import com.personal.fuerzalog.ui.theme.TextPrimary
import com.personal.fuerzalog.ui.theme.TextSecondary
import com.personal.fuerzalog.ui.theme.supersetColor

@Composable
fun RoutinesScreen(
    viewModel: RoutinesViewModel,
    onStartEmptyWorkout: () -> Unit,
    onStartRoutine: (RoutineWithExercises) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val groupedRoutines = remember(state.routines) {
        state.routines
            .groupBy { it.routine.folder.ifBlank { "General" } }
            .toSortedMap(String.CASE_INSENSITIVE_ORDER)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BgDeep,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.openNewRoutineEditor() },
                containerColor = AccentCyan,
                contentColor = Color(0xFF06131E),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Nueva rutina")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Rutinas",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Crea rutinas ilimitadas organizadas por carpeta",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            item(key = "empty_workout_cta") {
                Button(
                    onClick = onStartEmptyWorkout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentGreen,
                        contentColor = Color(0xFF052210)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Entreno vacío",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (groupedRoutines.isEmpty()) {
                item(key = "empty_state") {
                    SectionCard(
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FitnessCenter,
                                contentDescription = null,
                                tint = AccentCyan,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "Aún no tienes rutinas",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Toca + para crear tu primera rutina o inicia un entreno vacío ahora mismo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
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
                                .padding(top = 8.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Folder,
                                    contentDescription = null,
                                    tint = AccentCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = folder,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "(${folderRoutines.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextMuted
                                )
                            }
                            TextButton(
                                onClick = { viewModel.openNewRoutineEditor(defaultFolder = folder) }
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = AccentCyan
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Agregar", color = AccentCyan)
                            }
                        }
                    }

                    items(
                        items = folderRoutines,
                        key = { it.routine.id }
                    ) { routineWithExercises ->
                        RoutineCard(
                            item = routineWithExercises,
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
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteDialog,
            containerColor = SurfaceCard,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Eliminar rutina") },
            text = {
                Text(
                    "¿Seguro que deseas eliminar \"${deleteTarget.routine.name}\"?\n\n" +
                        "Tu historial de entrenamientos pasados NO se borrará."
                )
            },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmDeleteRoutine,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentRed,
                        contentColor = Color.White
                    )
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissDeleteDialog) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun RoutineCard(
    item: RoutineWithExercises,
    onStart: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    val exerciseCount = item.exercises.size
    val previewNames = remember(item.exercises) {
        if (item.exercises.isEmpty()) {
            "Sin ejercicios todavía"
        } else {
            item.exercises.take(4).joinToString(" · ") { it.exercise.name } +
                if (item.exercises.size > 4) " +${item.exercises.size - 4} más" else ""
        }
    }

    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.routine.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${item.routine.folder.ifBlank { "General" }} · $exerciseCount ejercicio${if (exerciseCount == 1) "" else "s"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentCyan
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = previewNames,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        if (item.routine.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.routine.notes,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onStart,
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCyan,
                    contentColor = Color(0xFF06131E)
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Iniciar", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onEdit,
                modifier = Modifier.height(40.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Editar",
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            OutlinedButton(
                onClick = onDuplicate,
                modifier = Modifier.height(40.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Duplicar",
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            OutlinedButton(
                onClick = onDelete,
                modifier = Modifier.height(40.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, AccentRed.copy(alpha = 0.45f)),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Eliminar",
                    tint = AccentRed,
                    modifier = Modifier.size(18.dp)
                )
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
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = BgDeep,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = if (state.routineId == 0L) "Nueva rutina" else "Editar rutina",
                            color = TextPrimary
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = TextPrimary)
                        }
                    },
                    actions = {
                        Button(
                            onClick = onSave,
                            enabled = state.name.trim().isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentCyan,
                                contentColor = Color(0xFF06131E)
                            ),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text("Guardar", fontWeight = FontWeight.Bold)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceCard)
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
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
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentCyan,
                                unfocusedBorderColor = BorderSubtle,
                                focusedLabelColor = AccentCyan,
                                cursorColor = AccentCyan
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
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentCyan,
                                unfocusedBorderColor = BorderSubtle,
                                focusedLabelColor = AccentCyan,
                                cursorColor = AccentCyan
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
                                        label = { Text(folder) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = AccentCyan.copy(alpha = 0.2f),
                                            selectedLabelColor = AccentCyan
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
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentCyan,
                                unfocusedBorderColor = BorderSubtle,
                                focusedLabelColor = AccentCyan,
                                cursorColor = AccentCyan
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
                            text = "Ejercicios (${state.exercises.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Button(
                            onClick = onOpenPicker,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SurfaceElevated,
                                contentColor = AccentCyan
                            )
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Agregar ejercicio")
                        }
                    }
                }

                if (state.exercises.isEmpty()) {
                    item(key = "empty_ex") {
                        SectionCard {
                            Text(
                                text = "Todavía no hay ejercicios. Toca \"Agregar ejercicio\" para armar la rutina.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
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
    val ssColor = supersetColor(item.supersetGroup)
    SectionCard(
        borderColor = ssColor?.copy(alpha = 0.7f) ?: BorderSubtle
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
                        .clip(RoundedCornerShape(4.dp))
                        .background(ssColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.exercise.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = muscleGroupLabel(item.exercise.muscleGroup),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            IconButton(onClick = onMoveUp, enabled = canMoveUp) {
                Icon(
                    Icons.Rounded.ArrowUpward,
                    contentDescription = "Subir",
                    tint = if (canMoveUp) TextPrimary else TextMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onMoveDown, enabled = canMoveDown) {
                Icon(
                    Icons.Rounded.ArrowDownward,
                    contentDescription = "Bajar",
                    tint = if (canMoveDown) TextPrimary else TextMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Quitar",
                    tint = AccentRed,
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
                label = "Min reps",
                value = item.targetRepsMin,
                onValueChange = { v -> onUpdate { it.copy(targetRepsMin = v.coerceIn(1, 100)) } },
                modifier = Modifier.weight(1f)
            )
            SmallIntField(
                label = "Max reps",
                value = item.targetRepsMax,
                onValueChange = { v -> onUpdate { it.copy(targetRepsMax = v.coerceIn(1, 100)) } },
                modifier = Modifier.weight(1f)
            )
            SmallIntField(
                label = "Desc (s)",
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
                text = "Superserie:",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            listOf<Int?>(null, 1, 2, 3, 4).forEach { group ->
                val selected = item.supersetGroup == group
                val color = supersetColor(group) ?: TextSecondary
                FilterChip(
                    selected = selected,
                    onClick = { onUpdate { it.copy(supersetGroup = group) } },
                    label = {
                        Text(
                            text = if (group == null) "Ninguna" else "S$group",
                            fontSize = 12.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = color.copy(alpha = 0.2f),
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
    var text by remember(value) { mutableStateOf(value.toString()) }
    OutlinedTextField(
        value = text,
        onValueChange = { raw ->
            val filtered = raw.filter { it.isDigit() }
            text = filtered
            filtered.toIntOrNull()?.let(onValueChange)
        },
        label = { Text(label, maxLines = 1, fontSize = 11.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AccentCyan,
            unfocusedBorderColor = BorderSubtle,
            focusedLabelColor = AccentCyan,
            cursorColor = AccentCyan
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
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf<String?>(null) }

    val filtered = remember(exercises, query, selectedMuscle) {
        exercises.filter { ex ->
            val matchesQuery = query.isBlank() || ex.name.contains(query.trim(), ignoreCase = true)
            val matchesMuscle = selectedMuscle == null || ex.muscleGroup == selectedMuscle
            matchesQuery && matchesMuscle
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceCard,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Elegir ejercicio",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Buscar ejercicio...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentCyan,
                    unfocusedBorderColor = BorderSubtle,
                    cursorColor = AccentCyan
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
                    label = { Text("Todos") }
                )
                MuscleGroup.entries.forEach { mg ->
                    FilterChip(
                        selected = selectedMuscle == mg.name,
                        onClick = {
                            selectedMuscle = if (selectedMuscle == mg.name) null else mg.name
                        },
                        label = { Text(mg.displayName) }
                    )
                }
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(
                    items = filtered,
                    key = { it.id }
                ) { ex ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceElevated,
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
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = muscleGroupLabel(ex.muscleGroup),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(AccentCyan.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = "Seleccionar",
                                    tint = AccentCyan,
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
