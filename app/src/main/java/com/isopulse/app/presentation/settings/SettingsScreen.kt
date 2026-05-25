package com.isopulse.app.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.isopulse.app.core.design.theme.EmeraldGlow
import com.isopulse.app.core.design.theme.SurfaceDark
import com.isopulse.app.core.design.theme.TextSecondary
import com.isopulse.app.domain.model.InsightTone

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tone by rememberSaveable { mutableStateOf(InsightTone.WARM) }
    var syncInterval by rememberSaveable { mutableFloatStateOf(45f) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Settings", style = MaterialTheme.typography.headlineLarge)
            OutlinedButton(onClick = onBack) { Text("Done") }
        }

        SettingSection(title = "Insight tone") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InsightTone.entries.forEach { option ->
                    FilterChip(
                        selected = tone == option,
                        onClick = { tone = option },
                        label = { Text(option.name.lowercase().replaceFirstChar { it.titlecase() }) }
                    )
                }
            }
        }

        SettingSection(title = "Sync interval") {
            Text("${syncInterval.toInt()} minutes", color = TextSecondary)
            Slider(
                value = syncInterval,
                onValueChange = { syncInterval = it },
                valueRange = 30f..60f,
                steps = 1
            )
        }

        SettingSection(title = "Local data") {
            Text("Biometric readings remain on this device and are excluded from backup.", color = TextSecondary)
            Button(
                onClick = { showDeleteDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGlow)
            ) {
                Text("Delete Local Data", color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete local data?") },
            text = { Text("This clears Isopulse readings and resets setup on this device.") },
            confirmButton = {
                Button(onClick = { showDeleteDialog = false }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingSection(title: String, content: @Composable () -> Unit) {
    Surface(
        color = SurfaceDark,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}
