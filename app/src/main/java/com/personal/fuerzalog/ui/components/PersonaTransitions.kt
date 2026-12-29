package com.personal.fuerzalog.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.personal.fuerzalog.platform.UpdateInfo
import com.personal.fuerzalog.ui.theme.LocalPersonaPalette
import com.personal.fuerzalog.ui.theme.atlusCardEnter

/**
 * Diálogo estilo Persona para avisar de una nueva actualización desde GitHub Releases.
 * Usa atlusCardEnter (2-layer offset parallax: diálogo primero, sombra dura después).
 */
@Composable
fun PersonaUpdateDialog(
    updateInfo: UpdateInfo,
    currentVersion: String,
    isDownloading: Boolean,
    downloadProgress: Float,
    errorMessage: String?,
    onUpdateClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalPersonaPalette.current

    Dialog(onDismissRequest = { if (!isDownloading) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .atlusCardEnter(
                    shadowColor = palette.primary,
                    shadowOffsetX = 5.dp,
                    shadowOffsetY = 5.dp,
                    cornerRadius = 4.dp,
                    triggerKey = updateInfo.latestVersion
                )
                .background(palette.card, RoundedCornerShape(4.dp))
                .border(2.dp, palette.secondaryGold, RoundedCornerShape(4.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .graphicsLayer { rotationZ = -4f }
                        .background(palette.secondaryGold, RoundedCornerShape(2.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "¡ACTUALIZACIÓN!",
                        color = Color.Black,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic
                    )
                }
                Text(
                    text = "v$currentVersion → v${updateInfo.latestVersion}",
                    color = palette.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Text(
                text = updateInfo.title.uppercase(),
                color = palette.textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black
            )

            val cleanNotes = updateInfo.notes
                .lines()
                .map { it.trim() }
                .filter { line ->
                    line.isNotBlank() &&
                        !line.contains("Full Changelog", ignoreCase = true) &&
                        !line.startsWith("https://github.com/")
                }
                .joinToString("\n") { line ->
                    line.replace("**", "").replace("`", "")
                }
                .ifBlank { "Mejoras de diseño, ejercicios y estabilidad en FuerzaLog." }

            Text(
                text = cleanNotes.take(400),
                color = palette.textSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            if (isDownloading) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinearProgressIndicator(
                        progress = { downloadProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = palette.primary,
                        trackColor = palette.elevated
                    )
                    Text(
                        text = "Descargando... ${(downloadProgress * 100).toInt()}%",
                        color = palette.secondaryGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    color = palette.error,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (!isDownloading) {
                PersonaCtaButton(
                    text = "ACTUALIZAR AHORA",
                    icon = Icons.Default.SystemUpdate,
                    onClick = onUpdateClick,
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                    shadowColor = palette.secondaryGold,
                    height = 46.dp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "MÁS TARDE",
                            color = palette.textSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
