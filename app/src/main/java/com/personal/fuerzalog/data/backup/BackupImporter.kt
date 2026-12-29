package com.personal.fuerzalog.data.backup

import androidx.room.withTransaction
import com.personal.fuerzalog.data.local.AppDatabase
import com.personal.fuerzalog.data.local.entity.ExerciseEntity
import com.personal.fuerzalog.data.local.entity.WorkoutSessionEntity
import com.personal.fuerzalog.data.local.entity.WorkoutSetEntity
import com.personal.fuerzalog.domain.model.Equipment
import com.personal.fuerzalog.domain.model.MuscleGroup
import com.personal.fuerzalog.domain.model.SetType
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class ImportSummary(
    val exercisesCount: Int,
    val routinesCount: Int,
    val sessionsCount: Int,
    val setsCount: Int
)

object BackupImporter {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun importJson(
        db: AppDatabase,
        inputStream: InputStream,
        replaceExisting: Boolean = false
    ): Result<ImportSummary> = runCatching {
        val raw = BufferedReader(InputStreamReader(inputStream, StandardCharsets.UTF_8)).use { it.readText() }
        val payload = json.decodeFromString<FullBackupPayload>(raw)

        db.withTransaction {
            val exerciseDao = db.exerciseDao()
            val routineDao = db.routineDao()
            val workoutDao = db.workoutDao()
            val measurementDao = db.measurementDao()

            if (replaceExisting) {
                workoutDao.deleteAllSets()
                workoutDao.deleteAllSessions()
                routineDao.deleteAllRoutineExercises()
                routineDao.deleteAllRoutines()
                exerciseDao.deleteAll()
                measurementDao.deleteAll()

                exerciseDao.insertAll(payload.exercises.map { it.toEntity() })
                for (routine in payload.routines) {
                    routineDao.insertRoutine(routine.toEntity())
                }
                routineDao.insertRoutineExercises(payload.routineExercises.map { it.toEntity() })
                for (session in payload.sessions) {
                    workoutDao.insertSession(session.toEntity())
                }
                workoutDao.insertSets(payload.sets.map { it.toEntity() })
                measurementDao.insertAll(payload.measurements.map { it.toEntity() })

                ImportSummary(
                    exercisesCount = payload.exercises.size,
                    routinesCount = payload.routines.size,
                    sessionsCount = payload.sessions.size,
                    setsCount = payload.sets.size
                )
            } else {
                val existingExercisesByName = exerciseDao.getAll()
                    .associateBy { it.name.trim().lowercase(Locale.ROOT) }
                    .toMutableMap()

                val exerciseIdMap = mutableMapOf<Long, Long>()
                var insertedExercises = 0

                for (dto in payload.exercises) {
                    val key = dto.name.trim().lowercase(Locale.ROOT)
                    val existing = existingExercisesByName[key]
                    if (existing != null) {
                        exerciseIdMap[dto.id] = existing.id
                    } else {
                        val newId = exerciseDao.insert(dto.toEntity(overrideId = 0))
                        exerciseIdMap[dto.id] = newId
                        existingExercisesByName[key] = dto.toEntity(overrideId = newId)
                        insertedExercises++
                    }
                }

                val routineIdMap = mutableMapOf<Long, Long>()
                for (dto in payload.routines) {
                    val newId = routineDao.insertRoutine(dto.toEntity(overrideId = 0))
                    routineIdMap[dto.id] = newId
                }

                val mappedRoutineExercises = payload.routineExercises.mapNotNull { dto ->
                    val mappedRoutineId = routineIdMap[dto.routineId] ?: return@mapNotNull null
                    val mappedExerciseId = exerciseIdMap[dto.exerciseId] ?: return@mapNotNull null
                    dto.toEntity(
                        overrideId = 0,
                        overrideRoutineId = mappedRoutineId,
                        overrideExerciseId = mappedExerciseId
                    )
                }
                if (mappedRoutineExercises.isNotEmpty()) {
                    routineDao.insertRoutineExercises(mappedRoutineExercises)
                }

                val sessionIdMap = mutableMapOf<Long, Long>()
                for (dto in payload.sessions) {
                    val mappedRoutineId = dto.routineId?.let { routineIdMap[it] }
                    val newId = workoutDao.insertSession(
                        dto.toEntity(overrideId = 0, overrideRoutineId = mappedRoutineId)
                    )
                    sessionIdMap[dto.id] = newId
                }

                var insertedSets = 0
                val mappedSets = payload.sets.mapNotNull { dto ->
                    val mappedSessionId = sessionIdMap[dto.sessionId] ?: return@mapNotNull null
                    val mappedExerciseId = exerciseIdMap[dto.exerciseId]
                        ?: existingExercisesByName[dto.exerciseName.trim().lowercase(Locale.ROOT)]?.id
                        ?: run {
                            val newExId = exerciseDao.insert(
                                ExerciseEntity(
                                    name = dto.exerciseName,
                                    muscleGroup = MuscleGroup.CHEST.name,
                                    equipment = Equipment.OTHER.name,
                                    rankCategory = "ISOLATION",
                                    isCustom = true
                                )
                            )
                            existingExercisesByName[dto.exerciseName.trim().lowercase(Locale.ROOT)] =
                                ExerciseEntity(
                                    id = newExId,
                                    name = dto.exerciseName,
                                    muscleGroup = MuscleGroup.CHEST.name,
                                    equipment = Equipment.OTHER.name,
                                    rankCategory = "ISOLATION",
                                    isCustom = true
                                )
                            insertedExercises++
                            newExId
                        }
                    insertedSets++
                    dto.toEntity(
                        overrideId = 0,
                        overrideSessionId = mappedSessionId,
                        overrideExerciseId = mappedExerciseId
                    )
                }
                if (mappedSets.isNotEmpty()) {
                    workoutDao.insertSets(mappedSets)
                }

                if (payload.measurements.isNotEmpty()) {
                    measurementDao.insertAll(payload.measurements.map { it.toEntity(overrideId = 0) })
                }

                ImportSummary(
                    exercisesCount = insertedExercises,
                    routinesCount = payload.routines.size,
                    sessionsCount = payload.sessions.size,
                    setsCount = insertedSets
                )
            }
        }
    }

    suspend fun importCsv(
        db: AppDatabase,
        inputStream: InputStream
    ): Result<ImportSummary> = runCatching {
        val rawText = BufferedReader(InputStreamReader(inputStream, StandardCharsets.UTF_8)).use { it.readText() }
        val lines = rawText
            .removePrefix("\uFEFF")
            .lineSequence()
            .filter { it.isNotBlank() }
            .toList()

        require(lines.size >= 2) { "El archivo CSV no contiene registros." }

        val delimiter = if (lines.first().count { it == ';' } > lines.first().count { it == ',' }) ';' else ','
        val headers = parseCsvLine(lines.first(), delimiter).map { normalizeHeader(it) }

        val idxDate = findHeader(headers, "fecha", "start_time", "date", "starttime")
        val idxRoutine = findHeader(headers, "rutina", "title", "workout_name", "workout name", "name")
        val idxExercise = findHeader(headers, "ejercicio", "exercise_title", "exercise_name", "exercise name", "exercise")
        val idxOrder = findHeader(headers, "orden_serie", "set_index", "set_order", "set order")
        val idxWeight = findHeader(headers, "peso_kg", "weight_kg", "weight", "peso")
        val idxReps = findHeader(headers, "repeticiones", "reps")
        val idxRpe = findHeader(headers, "rpe")
        val idxSetType = findHeader(headers, "tipo_serie", "set_type", "set type")
        val idxIsPr = findHeader(headers, "es_pr", "is_pr", "pr")
        val idxNotes = findHeader(headers, "notes", "workout_notes", "notas")

        require(idxExercise >= 0) { "No se encontró columna de ejercicio en el CSV." }

        val parsedRows = mutableListOf<ParsedCsvRow>()
        for (i in 1 until lines.size) {
            val cols = parseCsvLine(lines[i], delimiter)
            val exerciseName = cols.getOrNull(idxExercise)?.trim().orEmpty()
            if (exerciseName.isBlank()) continue

            val dateRaw = if (idxDate >= 0) cols.getOrNull(idxDate)?.trim().orEmpty() else ""
            val timestamp = parseDateToMillis(dateRaw)
            val routineName = if (idxRoutine >= 0) {
                cols.getOrNull(idxRoutine)?.trim().takeUnless { it.isNullOrBlank() } ?: "Importado CSV"
            } else {
                "Importado CSV"
            }
            val setOrder = if (idxOrder >= 0) {
                cols.getOrNull(idxOrder)?.trim()?.toIntOrNull() ?: 0
            } else {
                0
            }
            val weightKg = if (idxWeight >= 0) {
                cols.getOrNull(idxWeight)?.trim()?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
            } else {
                0.0
            }
            val reps = if (idxReps >= 0) {
                cols.getOrNull(idxReps)?.trim()?.replace(',', '.')?.toDoubleOrNull()?.toInt() ?: 0
            } else {
                0
            }
            val rpe = if (idxRpe >= 0) {
                cols.getOrNull(idxRpe)?.trim()?.replace(',', '.')?.toDoubleOrNull()
            } else {
                null
            }
            val setType = if (idxSetType >= 0) {
                normalizeSetType(cols.getOrNull(idxSetType)?.trim().orEmpty())
            } else {
                SetType.NORMAL.name
            }
            val isPr = if (idxIsPr >= 0) {
                cols.getOrNull(idxIsPr)?.trim()?.lowercase(Locale.ROOT) in setOf("true", "1", "si", "sí", "yes")
            } else {
                false
            }
            val notes = if (idxNotes >= 0) cols.getOrNull(idxNotes)?.trim().orEmpty() else ""

            parsedRows.add(
                ParsedCsvRow(
                    dateKey = dateRaw.ifBlank { timestamp.toString() },
                    timestamp = timestamp,
                    routineName = routineName,
                    exerciseName = exerciseName,
                    setOrder = setOrder,
                    weightKg = weightKg,
                    reps = reps,
                    rpe = rpe,
                    setType = setType,
                    isPr = isPr,
                    notes = notes
                )
            )
        }

        require(parsedRows.isNotEmpty()) { "No se encontraron series válidas para importar." }

        db.withTransaction {
            val exerciseDao = db.exerciseDao()
            val workoutDao = db.workoutDao()

            val exercisesByName = exerciseDao.getAll()
                .associateBy { it.name.trim().lowercase(Locale.ROOT) }
                .toMutableMap()

            var createdExercises = 0
            var createdSessions = 0
            var createdSets = 0

            val grouped = parsedRows.groupBy { it.dateKey to it.routineName }

            for ((_, rows) in grouped) {
                val first = rows.first()
                val totalVolume = rows.sumOf { it.weightKg * it.reps }
                val sessionNotes = rows.firstNotNullOfOrNull { row -> row.notes.takeIf { it.isNotBlank() } }.orEmpty()

                val sessionId = workoutDao.insertSession(
                    WorkoutSessionEntity(
                        routineId = null,
                        routineName = first.routineName,
                        startedAt = first.timestamp,
                        finishedAt = first.timestamp,
                        durationSeconds = 0,
                        notes = sessionNotes,
                        totalVolumeKg = totalVolume
                    )
                )
                createdSessions++

                val setsToInsert = rows.mapIndexed { index, row ->
                    val exKey = row.exerciseName.trim().lowercase(Locale.ROOT)
                    val exId = exercisesByName[exKey]?.id ?: run {
                        val entity = ExerciseEntity(
                            name = row.exerciseName.trim(),
                            muscleGroup = MuscleGroup.CHEST.name,
                            equipment = Equipment.OTHER.name,
                            rankCategory = "ISOLATION",
                            isCustom = true
                        )
                        val newId = exerciseDao.insert(entity)
                        exercisesByName[exKey] = entity.copy(id = newId)
                        createdExercises++
                        newId
                    }

                    val normalizedOrder = if (row.setOrder > 0) row.setOrder else index + 1
                    WorkoutSetEntity(
                        sessionId = sessionId,
                        exerciseId = exId,
                        exerciseName = row.exerciseName.trim(),
                        setOrder = normalizedOrder,
                        weightKg = row.weightKg,
                        reps = row.reps,
                        rpe = row.rpe,
                        setType = row.setType,
                        supersetGroup = null,
                        isCompleted = true,
                        isPr = row.isPr,
                        completedAt = row.timestamp + (index * 1000L)
                    )
                }

                workoutDao.insertSets(setsToInsert)
                createdSets += setsToInsert.size
            }

            ImportSummary(
                exercisesCount = createdExercises,
                routinesCount = 0,
                sessionsCount = createdSessions,
                setsCount = createdSets
            )
        }
    }

    private data class ParsedCsvRow(
        val dateKey: String,
        val timestamp: Long,
        val routineName: String,
        val exerciseName: String,
        val setOrder: Int,
        val weightKg: Double,
        val reps: Int,
        val rpe: Double?,
        val setType: String,
        val isPr: Boolean,
        val notes: String
    )

    private fun normalizeHeader(header: String): String {
        return header.trim().lowercase(Locale.ROOT)
    }

    private fun findHeader(headers: List<String>, vararg candidates: String): Int {
        for (candidate in candidates) {
            val idx = headers.indexOf(candidate)
            if (idx >= 0) return idx
        }
        return -1
    }

    private fun normalizeSetType(raw: String): String {
        val value = raw.trim().uppercase(Locale.ROOT)
        return when {
            value.isBlank() || value == "NORMAL" || value == "N" -> SetType.NORMAL.name
            value.contains("WARM") || value.contains("CALENT") || value == "W" -> SetType.WARMUP.name
            value.contains("DROP") || value == "D" -> SetType.DROP.name
            value.contains("FAIL") || value.contains("FALLO") || value == "F" -> SetType.FAILURE.name
            else -> runCatching { SetType.valueOf(value).name }.getOrDefault(SetType.NORMAL.name)
        }
    }

    private fun parseDateToMillis(raw: String): Long {
        if (raw.isBlank()) return System.currentTimeMillis()
        val zone = ZoneId.systemDefault()
        val dateTimePatterns = listOf(
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd HH:mm",
            "d MMM yyyy, HH:mm",
            "dd MMM yyyy, HH:mm",
            "dd/MM/yyyy HH:mm:ss",
            "dd/MM/yyyy HH:mm",
            "MM/dd/yyyy HH:mm"
        )
        for (pattern in dateTimePatterns) {
            runCatching {
                val formatter = DateTimeFormatter.ofPattern(pattern, Locale.US)
                return LocalDateTime.parse(raw, formatter).atZone(zone).toInstant().toEpochMilli()
            }
        }
        val datePatterns = listOf("yyyy-MM-dd", "dd/MM/yyyy", "MM/dd/yyyy")
        for (pattern in datePatterns) {
            runCatching {
                val formatter = DateTimeFormatter.ofPattern(pattern, Locale.US)
                return LocalDate.parse(raw, formatter).atStartOfDay(zone).toInstant().toEpochMilli()
            }
        }
        return raw.toLongOrNull() ?: System.currentTimeMillis()
    }

    private fun parseCsvLine(line: String, delimiter: Char): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        current.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                c == delimiter && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(c)
            }
            i++
        }
        result.add(current.toString())
        return result
    }
}
