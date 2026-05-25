package com.isopulse.app.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.isopulse.app.core.design.components.GuardianOrb
import com.isopulse.app.core.design.theme.EmeraldGlow
import com.isopulse.app.core.design.theme.MistBlue
import com.isopulse.app.core.design.theme.RestViolet
import com.isopulse.app.core.design.theme.SoftAmber
import com.isopulse.app.core.design.theme.SurfaceDark
import com.isopulse.app.core.design.theme.SurfaceRaised
import com.isopulse.app.core.design.theme.TextMuted
import com.isopulse.app.core.design.theme.TextSecondary
import com.isopulse.app.domain.model.RecoveryState

@Composable
fun HomeScreen(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var state by rememberSaveable { mutableStateOf(RecoveryState.STABLE) }
    val orbColor = state.color

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Isopulse", style = MaterialTheme.typography.headlineLarge)
                    Text("Local recovery companion", color = TextSecondary)
                }
                Button(
                    onClick = onOpenSettings,
                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceRaised)
                ) {
                    Text("Settings")
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GuardianOrb(
                    glowColor = orbColor,
                    modifier = Modifier.testTag("guardian_orb")
                )
                Text(state.label, style = MaterialTheme.typography.titleMedium)
                Text("Mock telemetry, device-only", color = TextMuted)
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TelemetryPanel("Resting HR", "61 bpm", EmeraldGlow)
                TelemetryPanel("Ambient HR", "72 bpm", MistBlue)
                TelemetryPanel("Sleep", "7h 42m", RestViolet)
                TelemetryPanel("Steps", "6,420", SoftAmber)
                TelemetryPanel("SpO2", "98%", EmeraldGlow)
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RecoveryState.entries.filter { it != RecoveryState.NO_DATA }.forEach { option ->
                    Button(
                        onClick = { state = option },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = option.color.copy(alpha = 0.22f))
                    ) {
                        Text(option.shortLabel, color = option.color)
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryPanel(label: String, value: String, color: Color) {
    Surface(
        color = SurfaceDark,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SurfaceRaised, RoundedCornerShape(8.dp))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(color, CircleShape)
                )
                Spacer(modifier = Modifier.size(12.dp))
                Text(label, color = TextSecondary)
            }
            Text(value, fontWeight = FontWeight.SemiBold)
        }
    }
}

private val RecoveryState.color: Color
    get() = when (this) {
        RecoveryState.STRONG -> EmeraldGlow
        RecoveryState.STABLE -> MistBlue
        RecoveryState.SLIGHTLY_LOW -> SoftAmber
        RecoveryState.NEEDS_REST -> RestViolet
        RecoveryState.NO_DATA -> TextMuted
    }

private val RecoveryState.label: String
    get() = when (this) {
        RecoveryState.STRONG -> "Strong recovery"
        RecoveryState.STABLE -> "Stable rhythm"
        RecoveryState.SLIGHTLY_LOW -> "Slightly low"
        RecoveryState.NEEDS_REST -> "Needs rest"
        RecoveryState.NO_DATA -> "Gathering data"
    }

private val RecoveryState.shortLabel: String
    get() = when (this) {
        RecoveryState.STRONG -> "Strong"
        RecoveryState.STABLE -> "Stable"
        RecoveryState.SLIGHTLY_LOW -> "Low"
        RecoveryState.NEEDS_REST -> "Rest"
        RecoveryState.NO_DATA -> "Data"
    }
