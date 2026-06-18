package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StressScenario

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScenarioSelectionScreen(
    currentSelected: StressScenario,
    customScenario: StressScenario,
    isEnglish: Boolean,
    onSelectScenario: (StressScenario) -> Unit,
    onUpdateCustomScenario: (ihsg: Float, idr: Float, biBps: Int) -> Unit,
    onNavigateToResults: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isCustomPanelExpanded by remember { mutableStateOf(false) }

    // Sliding temporary variables
    var customIhsg by remember { mutableStateOf(customScenario.ihsgShockPct) }
    var customIdr by remember { mutableStateOf(customScenario.idrDepreciationPct) }
    var customBiBps by remember { mutableStateOf(customScenario.biRateShockBps.toFloat()) }

    val crises = StressScenario.PREDEFINED_SCENARIOS

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header Tool Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isEnglish) "Select Stress Scenario" else "Pilih Skenario Stress",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        }

        Text(
            text = if (isEnglish) {
                "Select an extreme historical crisis to play against your portfolio, or create your own custom macro shocks."
            } else {
                "Pilih krisis historis ekstrem untuk diujikan pada portofolio Anda, atau rancang guncangan makro kustom Anda sendiri."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Predefined Historical Crisis list
        Text(
            text = if (isEnglish) "HISTORICAL SCENARIOS" else "SKENARIO HISTORIS",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.sp
        )

        crises.forEach { scenario ->
            val isSelected = currentSelected.name == scenario.name

            Card(
                onClick = {
                    onSelectScenario(scenario)
                    onNavigateToResults()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) Color(0x1322D3EE) else MaterialTheme.colorScheme.surface
                ),
                border = if (isSelected) BorderStroke(1.5.dp, Color(0xFF22D3EE)) else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = scenario.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Run Simulation",
                                tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = scenario.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSelected) Color(0xFFE2E8F0) else MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider(color = if (isSelected) Color(0x2222D3EE) else MaterialTheme.colorScheme.outline)

                    // Display shocks
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("IHSG Shock", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                            Text(
                                text = "${scenario.ihsgShockPct}%",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Column {
                            Text("Rupiah Rate", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                            Text(
                                text = "+${scenario.idrDepreciationPct}%",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Column {
                            Text("BI-Rate", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                            Text(
                                text = if (scenario.biRateShockBps >= 0) "+${scenario.biRateShockBps} bps" else "${scenario.biRateShockBps} bps",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (scenario.biRateShockBps >= 0) MaterialTheme.colorScheme.error else Color(0xFF69F0AE)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Custom Macro Shocks Option
        Text(
            text = if (isEnglish) "CUSTOM SIMULATOR" else "SIMULATOR KUSTOM",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.sp
        )

        val isCustomSelected = currentSelected.isCustom

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isCustomSelected) Color(0x1110B981) else MaterialTheme.colorScheme.surface
            ),
            border = if (isCustomSelected) BorderStroke(1.5.dp, Color(0xFF10B981)) else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isCustomPanelExpanded = !isCustomPanelExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEnglish) "Custom Shock Design" else "Rancang Guncangan Kustom",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isCustomSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isEnglish) "Expand to adjust custom shock slide indicators." else "Buka panel untuk mengatur indikator kustom.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = if (isCustomPanelExpanded) "COLLAPSE" else "EXPAND",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (isCustomPanelExpanded) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 1. IHSG Slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "IHSG Equity Shock (%)",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${customIhsg.toInt()}%",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Slider(
                                value = customIhsg,
                                onValueChange = {
                                    customIhsg = it
                                    onUpdateCustomScenario(customIhsg, customIdr, customBiBps.toInt())
                                },
                                valueRange = -100f..0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.error,
                                    activeTrackColor = MaterialTheme.colorScheme.error
                                )
                            )
                        }

                        // 2. IDR Slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "USD/IDR Depreciation (%)",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "+${customIdr.toInt()}%",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Slider(
                                value = customIdr,
                                onValueChange = {
                                    customIdr = it
                                    onUpdateCustomScenario(customIhsg, customIdr, customBiBps.toInt())
                                },
                                valueRange = 0f..150f,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.error,
                                    activeTrackColor = MaterialTheme.colorScheme.error
                                )
                            )
                        }

                        // 3. BI Rate Slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "BI-Rate Shock (bps)",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = if (customBiBps >= 0) "+${customBiBps.toInt()} bps" else "${customBiBps.toInt()} bps",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (customBiBps >= 0) MaterialTheme.colorScheme.error else Color(0xFF69F0AE)
                                )
                            }
                            Slider(
                                value = customBiBps,
                                onValueChange = {
                                    customBiBps = it
                                    onUpdateCustomScenario(customIhsg, customIdr, customBiBps.toInt())
                                },
                                valueRange = -500f..2000f,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.error,
                                    activeTrackColor = MaterialTheme.colorScheme.error
                                )
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        val customDef = customScenario.copy(
                            ihsgShockPct = customIhsg,
                            idrDepreciationPct = customIdr,
                            biRateShockBps = customBiBps.toInt()
                        )
                        onSelectScenario(customDef)
                        onNavigateToResults()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isEnglish) "Run Custom Study" else "Jalankan Analisis Kustom")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
