package com.example.ui.screens

import android.content.Context
import android.content.Intent
import com.example.data.model.PortfolioEntity
import com.example.data.model.StressScenario
import com.example.ui.components.*
import com.example.viewmodel.PortfolioViewModel
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    portfolio: PortfolioEntity,
    scenario: StressScenario,
    isEnglish: Boolean,
    viewModel: PortfolioViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val results = remember(portfolio, scenario) {
        viewModel.calculateStressResults(portfolio, scenario)
    }

    val idrFormatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    idrFormatter.maximumFractionDigits = 0

    val originalPies = listOf(
        PieChartData(if (isEnglish) "Equities" else "Saham", portfolio.equityPct, results.equityValueOriginal, Color(0xFF22D3EE)), // Cyan
        PieChartData(if (isEnglish) "Bonds" else "Obligasi", portfolio.bondPct, results.bondValueOriginal, Color(0xFF818CF8)), // Indigo
        PieChartData(if (isEnglish) "Forex (USD)" else "Forex (USD)", portfolio.forexPct, results.forexValueOriginal, Color(0xFFFBBF24)), // Amber
        PieChartData(if (isEnglish) "Cash" else "Kas", portfolio.cashPct, results.cashValueOriginal, Color(0xFF10B981)) // Emerald
    )

    // Compute direct remaining slices to see post-stressed asset ratios
    val stressedTotal = results.stressedPortfolioValue.coerceAtLeast(1.0)
    val stEqPct = ((results.equityValueStressed / stressedTotal) * 100f).toFloat()
    val stBoPct = ((results.bondValueStressed / stressedTotal) * 100f).toFloat()
    val stFxPct = ((results.forexValueStressed / stressedTotal) * 100f).toFloat()
    val stCaPct = ((results.cashValueStressed / stressedTotal) * 100f).toFloat()

    val stressedPies = listOf(
        PieChartData(if (isEnglish) "Equities" else "Saham", stEqPct, results.equityValueStressed, Color(0xFF22D3EE)),
        PieChartData(if (isEnglish) "Bonds" else "Obligasi", stBoPct, results.bondValueStressed, Color(0xFF818CF8)),
        PieChartData(if (isEnglish) "Forex" else "Forex", stFxPct, results.forexValueStressed, Color(0xFFFBBF24)),
        PieChartData(if (isEnglish) "Cash" else "Kas", stCaPct, results.cashValueStressed, Color(0xFF10B981))
    )

    val barItems = listOf(
        BarChartItem(if (isEnglish) "Equities" else "Saham", if (portfolio.equityPct > 0) -(scenario.ihsgShockPct * portfolio.equityBeta) else 0f, results.equityLossAbs, Color(0xFF22D3EE)),
        BarChartItem(if (isEnglish) "Bonds" else "Obligasi", if (portfolio.bondPct > 0) ((scenario.biRateShockBps / 100f) * -portfolio.bondBeta) else 0f, results.bondLossAbs, Color(0xFF818CF8)),
        BarChartItem(if (isEnglish) "Forex" else "Forex", if (portfolio.forexPct > 0) (scenario.idrDepreciationPct * portfolio.forexBeta) else 0f, results.forexLossAbs, Color(0xFFFBBF24)),
        BarChartItem(if (isEnglish) "Portfolio" else "Portofolio", results.totalLossPct, results.totalLossAbs, MaterialTheme.colorScheme.error)
    )

    var showShareNotification by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Selection Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNavigateBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isEnglish) "Stress Simulation Results" else "Hasil Simulasi Stres",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            IconButton(
                onClick = {
                    sharePortfolioResults(context, scenario, results, isEnglish)
                    showShareNotification = true
                }
            ) {
                Icon(imageVector = Icons.Default.Share, contentDescription = "Share Results", tint = MaterialTheme.colorScheme.primary)
            }
        }

        // Share Notification Toast Equivalent
        if (showShareNotification) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEnglish) "Stats copied & shared!" else "Statistik berhasil disalin & dibagikan!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    IconButton(onClick = { showShareNotification = false }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "dismiss", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Active Scenario Headline
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0x13F43F5E)),
            border = BorderStroke(1.dp, Color(0x2EF43F5E))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = scenario.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
                Text(
                    text = scenario.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Capital Stressed Value Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isEnglish) "STRESSED NAV" else "NAV SETELAH DEGENERASI",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = idrFormatter.format(results.stressedPortfolioValue),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, fontSize = 22.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isEnglish) "EST. PORTFOLIO LOSS" else "EST. KERUGIAN TOTAL",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "-${String.format("%.2f%%", results.totalLossPct)}",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.error, fontSize = 22.sp)
                    )
                }
            }
        }

        // Summary Card containing Risk Metrics (VaR 95% 1-day, Expected Shortfall, max drawdown)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isEnglish) "Stress Risk Metrics (1-Day Horizon)" else "Metrik Risiko Stres (Horison 1-Hari)",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // 1-Day VaR 95%
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1.5f)) {
                        Text(
                            text = if (isEnglish) "Value at Risk (VaR 95% 1-Day)" else "Value at Risk (VaR 95% 1-Hari)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isEnglish) "Max expected loss at 95% confidence level." else "Kerugian maks ekspektasi pada tingkat kepercayaan 95%.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        text = idrFormatter.format(results.var95Abs),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                // Expected Shortfall 95%
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1.5f)) {
                        Text(
                            text = if (isEnglish) "Expected Shortfall (ES 95%)" else "Expected Shortfall (ES 95%)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isEnglish) "Average loss if outcomes exceed VaR limits." else "Rata-rata kerugian ekstrem jika melampaui batas VaR.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        text = idrFormatter.format(results.expectedShortfallAbs),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                // Max Drawdown under scenario
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1.5f)) {
                        Text(
                            text = if (isEnglish) "Maximum Drawdown Under Shock" else "Maximum Drawdown di Bawah Shock",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isEnglish) "Calculated peak-to-trough drop depth." else "Kedalaman penurunan dari puncak ke lembah di skenario ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        text = String.format("%.2f%%", results.maximumDrawdownPct),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        ),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End
                    )
                }
            }
        }

        // Waterfall Chart
        PortfolioWaterfallChart(
            initialValue = results.initialPortfolioValue,
            eqLoss = results.equityLossAbs,
            boLoss = results.bondLossAbs,
            foLoss = results.forexLossAbs,
            stressedValue = results.stressedPortfolioValue,
            modifier = Modifier.fillMaxWidth()
        )

        // Bar Chart
        StressLossBarChart(
            items = barItems,
            modifier = Modifier.fillMaxWidth()
        )

        // Original vs Stressed Pie Cards Side-by-side
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DonutPieChart(
                data = originalPies,
                title = if (isEnglish) "Original Portfolio Composition" else "Komposisi Portofolio Awal",
                modifier = Modifier.fillMaxWidth()
            )

            DonutPieChart(
                data = stressedPies,
                title = if (isEnglish) "Stressed Portfolio Composition" else "Komposisi Portofolio Setelah Stres",
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// Share text generation helper
private fun sharePortfolioResults(
    context: Context,
    scenario: StressScenario,
    r: PortfolioViewModel.StressResults,
    isEnglish: Boolean
) {
    val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    formatter.maximumFractionDigits = 0

    val shareText = if (isEnglish) {
        """
        === STRESSPORT SIMULATION OUTPUT ===
        Scenario Analyzed: ${scenario.name}
        
        Initial Portfolio Value: ${formatter.format(r.initialPortfolioValue)}
        Stressed Portfolio Value: ${formatter.format(r.stressedPortfolioValue)}
        Total Expected Shock Damage: -${String.format("%.2f", r.totalLossPct)}%
        Absolute IDR Capital Lost: ${formatter.format(r.totalLossAbs)}
        
        Asset Stress Contributions:
        - Equities Loss: ${formatter.format(r.equityLossAbs)}
        - Bonds Loss: ${formatter.format(r.bondLossAbs)}
        - Forex USD Loss: ${formatter.format(r.forexLossAbs)}
        
        Analytical Risk Metrics (1-Day):
        - Value at Risk (VaR 95%): ${formatter.format(r.var95Abs)}
        - Expected Shortfall (ES 95%): ${formatter.format(r.expectedShortfallAbs)}
        - Maximum Drawdown: ${String.format("%.2f", r.maximumDrawdownPct)}%
        
        Generated elegantly via StressPort ID.
        """.trimIndent()
    } else {
        """
        === LAPORAN SIMULASI STRESSPORT ===
        Skenario Dianalisis: ${scenario.name}
        
        Nilai Portofolio Awal: ${formatter.format(r.initialPortfolioValue)}
        Nilai Portofolio Setelah Stres: ${formatter.format(r.stressedPortfolioValue)}
        Perkiraan Kerugian Guncangan: -${String.format("%.2f", r.totalLossPct)}%
        Dana Modal Hilang (IDR): ${formatter.format(r.totalLossAbs)}
        
        Kontribusi Kerugian Aset:
        - Kerugian Saham: ${formatter.format(r.equityLossAbs)}
        - Kerugian Obligasi: ${formatter.format(r.bondLossAbs)}
        - Kerugian Valas USD: ${formatter.format(r.forexLossAbs)}
        
        Metrik Risiko Analitis (1-Hari):
        - Value at Risk (VaR 95%): ${formatter.format(r.var95Abs)}
        - Expected Shortfall (ES 95%): ${formatter.format(r.expectedShortfallAbs)}
        - Drawdown Maksimal: ${String.format("%.2f", r.maximumDrawdownPct)}%
        
        Dibuat secara profesional melalui StressPort ID.
        """.trimIndent()
    }

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "StressPort ID Simulation - ${scenario.name}")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "Share Results via"))
}
