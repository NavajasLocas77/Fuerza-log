package com.personal.fuerzalog.data.backup

import com.personal.fuerzalog.data.local.AppDatabase
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.BufferedWriter
import java.io.OutputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object BackupExporter {

    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    private val csvDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.US)
            .withZone(ZoneId.systemDefault())

    suspend fun exportJson(db: AppDatabase, outputStream: OutputStream): Result<Int> = runCatching {
        val exercises = db.exerciseDao().getAll()
        val routines = db.routineDao().getAllRoutines()
        val routineExercises = db.routineDao().getAllRoutineExercises()
        val sessions = db.workoutDao().getAllSessions()
        val sets = db.workoutDao().getAllSets()
        val measurements = db.measurementDao().getAll()

        val payload = FullBackupPayload(
            version = 1,
            exportedAt = System.currentTimeMillis(),
            exercises = exercises.map { it.toBackupDto() },
            routines = routines.map { it.toBackupDto() },
            routineExercises = routineExercises.map { it.toBackupDto() },
            sessions = sessions.map { it.toBackupDto() },
            sets = sets.map { it.toBackupDto() },
            measurements = measurements.map { it.toBackupDto() }
        )

        val encoded = json.encodeToString(payload)
        BufferedWriter(OutputStreamWriter(outputStream, StandardCharsets.UTF_8)).use { writer ->
            writer.write(encoded)
            writer.flush()
        }

        exercises.size + routines.size + sessions.size + sets.size + measurements.size
    }

    suspend fun exportCsv(db: AppDatabase, outputStream: OutputStream): Result<Int> = runCatching {
        val sessionsById = db.workoutDao().getAllSessions().associateBy { it.id }
        val sets = db.workoutDao().getAllSets()
            .sortedWith(compareBy({ it.completedAt }, { it.sessionId }, { it.setOrder }))

        var exportedRows = 0
        BufferedWriter(OutputStreamWriter(outputStream, StandardCharsets.UTF_8)).use { writer ->
            writer.write("fecha,rutina,ejercicio,orden_serie,peso_kg,repeticiones,rpe,tipo_serie,es_pr,volumen_kg")
            writer.newLine()

            for (set in sets) {
                val session = sessionsById[set.sessionId]
                val dateMillis = session?.startedAt ?: set.completedAt
                val dateStr = csvDateFormatter.format(Instant.ofEpochMilli(dateMillis))
                val routineName = session?.routineName ?: "Entreno libre"
                val volume = set.weightKg * set.reps

                val line = listOf(
                    escapeCsv(dateStr),
                    escapeCsv(routineName),
                    escapeCsv(set.exerciseName),
                    set.setOrder.toString(),
                    formatNumber(set.weightKg),
                    set.reps.toString(),
                    set.rpe?.let { formatNumber(it) } ?: "",
                    escapeCsv(set.setType),
                    if (set.isPr) "true" else "false",
                    formatNumber(volume)
                ).joinToString(",")

                writer.write(line)
                writer.newLine()
                exportedRows++
            }
            writer.flush()
        }

        exportedRows
    }

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        if (!needsQuotes) return value
        return "\"" + value.replace("\"", "\"\"") + "\""
    }

    private fun formatNumber(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
        }
    }
}
