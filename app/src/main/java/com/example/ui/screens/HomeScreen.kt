package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.IndicatorEntity
import com.example.data.model.PortfolioEntity
import com.example.ui.theme.Slate400
import com.example.ui.components.DonutPieChart
import com.example.ui.components.PieChartData
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    portfolio: PortfolioEntity,
    latestIndicator: IndicatorEntity?,
    isEnglish: Boolean,
    isLoading: Boolean,
    errorMsg: String?,
    onToggleLanguage: () -> Unit,
    onRefreshRates: () -> Unit,
    onNavigateToPortfolioInput: () -> Unit,
    onNavigateToScenarioSelection: () -> Unit,
    onNavigateToHistoricalPlayback: () -> Unit,
    onUpdateManualRates: (ihsg: Double, idr: Double, biRate: Double) -> Unit,
    onShowOnboarding: () -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showManualDialog by remember { mutableStateOf(false) }

    val idrFormatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    idrFormatter.maximumFractionDigits = 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App bar equivalents
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "StressPort",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (isEnglish) "ID Macro Stress Portfolio Tool" else "Alat Stress Test Makro Portofolio",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Info button to show guide
                IconButton(onClick = onShowOnboarding) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Onboarding Guide",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                // Language Toggle Button
                Button(
                    onClick = onToggleLanguage,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isEnglish) "EN / ID" else "ID / EN",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Display Error Snackbar if any
        if (errorMsg != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.onErrorContainer)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = errorMsg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    IconButton(onClick = onClearError) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }
        }

        // Active Portfolio Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEnglish) "Active Portfolio Composition" else "Komposisi Portofolio Aktif",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onNavigateToPortfolioInput) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Portfolio",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Text(
                    text = idrFormatter.format(portfolio.initialValue),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-1).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Inline pie representation summary
                val items = listOf(
                    PieChartData(if (isEnglish) "Equities" else "Saham", portfolio.equityPct, portfolio.initialValue * (portfolio.equityPct / 100f), Color(0xFF22D3EE)),
                    PieChartData(if (isEnglish) "Bonds" else "Obligasi", portfolio.bondPct, portfolio.initialValue * (portfolio.bondPct / 100f), Color(0xFF818CF8)),
                    PieChartData(if (isEnglish) "Forex (USD)" else "Forex (USD)", portfolio.forexPct, portfolio.initialValue * (portfolio.forexPct / 100f), Color(0xFFFBBF24)),
                    PieChartData(if (isEnglish) "Cash" else "Kas", portfolio.cashPct, portfolio.initialValue * (portfolio.cashPct / 100f), Color(0xFF10B981))
                )

                DonutPieChart(
                    data = items,
                    title = "",
                    size = 130.dp,
                    strokeWidth = 16.dp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onNavigateToPortfolioInput,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.AccountBalanceWallet, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isEnglish) "Adjust Allocations & Betas" else "Atur Alokasi & Nilai Beta")
                }
            }
        }

        // Live Market Rates Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isEnglish) "Indonesian Macro Indicators" else "Indikator Makro Indonesia",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (latestIndicator != null) {
                                "${if (isEnglish) "Last Updated" else "Update Terakhir"}: ${latestIndicator.date}"
                            } else {
                                if (isEnglish) "Loading indices..." else "Memuat data indeks..."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = { showManualDialog = true }) {
                            Icon(imageVector = Icons.Default.Tune, contentDescription = "Manual Tune", tint = MaterialTheme.colorScheme.primary)
                        }

                        IconButton(onClick = onRefreshRates, enabled = !isLoading) {
                            if (isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                // Grid of 3 macro rates
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // LHS: IHSG
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0x0EFFFFFF)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "IHSG",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF22D3EE)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (latestIndicator != null) String.format("%,.1f", latestIndicator.ihsg) else "6,850.0",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Middle: USD/IDR
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0x0EFFFFFF)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "USD / IDR",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFBBF24)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (latestIndicator != null) idrFormatter.format(latestIndicator.idrUsd) else "Rp16.340",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }

                    // RHS: BI Rate
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0x0EFFFFFF)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "BI-Rate",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF818CF8)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (latestIndicator != null) "${String.format("%.2f", latestIndicator.biRate)}%" else "6.25%",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Play stress test banner or direct card
        Card(
            onClick = onNavigateToScenarioSelection,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0x11F43F5E) // transparent rose
            ),
            border = BorderStroke(1.dp, Color(0x2EF43F5E))
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEnglish) "Run Stress Simulator" else "Jalankan Simulator Stres",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF43F5E) // Bright Rose
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isEnglish) "Simulate Asian Financial Crisis 1998, COVID 2020 shocks, or create custom scenarios." else "Simulasikan Krisis Moneter 1998, Taper Tantrum 2013, COVID 2020, atau buat guncangan kustom.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate400
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF43F5E)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color(0xFF121212),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // Playback Cards Row
        Card(
            onClick = onNavigateToHistoricalPlayback,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEnglish) "Historical Crisis Playback" else "Playback Krisis Historis",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isEnglish) "Watch daily NAV change over historical periods like 1997-1998." else "Saksikan perubahan NAV portofolio Anda hari demi hari selama krisis historis nyata.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
            }
        }
    }

    // Manual rates dialog
    if (showManualDialog) {
        var tempIhsg by remember { mutableStateOf(latestIndicator?.ihsg?.toString() ?: "6850.0") }
        var tempIdr by remember { mutableStateOf(latestIndicator?.idrUsd?.toString() ?: "16340.0") }
        var tempBi by remember { mutableStateOf(latestIndicator?.biRate?.toString() ?: "6.25") }

        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            title = {
                Text(if (isEnglish) "Override Macro Indicators" else "Ubah Indikator Makro")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isEnglish) "Manually input current market indicators:" else "Masukkan nilai indikator pasar terkini secara manual:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )

                    OutlinedTextField(
                        value = tempIhsg,
                        onValueChange = { tempIhsg = it },
                        label = { Text("IHSG Index") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = tempIdr,
                        onValueChange = { tempIdr = it },
                        label = { Text("USD/IDR Exchange") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = tempBi,
                        onValueChange = { tempBi = it },
                        label = { Text("BI-Rate (%)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val dIhsg = tempIhsg.toDoubleOrNull() ?: 6850.0
                        val dIdr = tempIdr.toDoubleOrNull() ?: 16340.0
                        val dBi = tempBi.toDoubleOrNull() ?: 6.25
                        onUpdateManualRates(dIhsg, dIdr, dBi)
                        showManualDialog = false
                    }
                ) {
                    Text(if (isEnglish) "Apply" else "Terapkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showManualDialog = false }) {
                    Text(if (isEnglish) "Cancel" else "Batal")
                }
            }
        )
    }
}

// Check fallback helper
private fun androidx.compose.material3.Typography.theme_titleMedium(): androidx.compose.ui.text.TextStyle? = this.titleMedium
