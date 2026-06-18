package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PortfolioEntity
import com.example.ui.components.HistoricalLineChart
import com.example.viewmodel.PortfolioViewModel
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoricalPlaybackScreen(
    portfolio: PortfolioEntity,
    isEnglish: Boolean,
    viewModel: PortfolioViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedEra by remember { mutableStateOf("1998") } // "1998", "2013", "2020"
    var selectedMetric by remember { mutableStateOf("NAV") } // "NAV", "IHSG", "IDR", "BI"

    val points = remember(portfolio, selectedEra) {
        viewModel.calculateHistoricalPlayback(portfolio, selectedEra)
    }

    val idrFormatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    idrFormatter.maximumFractionDigits = 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isEnglish) "Crisis Historical Playback" else "Playback Krisis Historis",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        }

        // Segmented tabs to select Crisis Era
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = if (isEnglish) "Select Historical Crisis Period" else "Pilih Periode Krisis Historis",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val eras = listOf(
                    Triple("1998", "AFC 1997-1998", "AFC 1997-1998"),
                    Triple("2013", "Taper Tantrum 2013", "Taper 2013"),
                    Triple("2020", "COVID 2020", "COVID 2020")
                )

                eras.forEach { (id, labelEn, labelId) ->
                    val isSelected = selectedEra == id
                    Button(
                        onClick = { selectedEra = id },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline
                        ),
                        border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isEnglish) labelEn else labelId,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Live Dynamic Line Chart
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Metric selectors beneath card
                ScrollableTabRow(
                    selectedTabIndex = when (selectedMetric) {
                        "NAV" -> 0
                        "IHSG" -> 1
                        "IDR" -> 2
                        "BI" -> 3
                        else -> 0
                    },
                    edgePadding = 0.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[if (selectedMetric == "NAV") 0 else if (selectedMetric == "IHSG") 1 else if (selectedMetric == "IDR") 2 else 3]),
                            color = when (selectedMetric) {
                                "NAV" -> MaterialTheme.colorScheme.primary
                                "IHSG" -> Color(0xFF22D3EE)
                                "IDR" -> Color(0xFFFBBF24)
                                "BI" -> Color(0xFF818CF8)
                                else -> MaterialTheme.colorScheme.primary
                            }
                        )
                    },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    val metrics = listOf(
                        "NAV" to (if (isEnglish) "Portfolio NAV" else "NAV Forto"),
                        "IHSG" to "IHSG Index",
                        "IDR" to "USD / IDR",
                        "BI" to "BI-Rate"
                    )

                    metrics.forEachIndexed { idx, (metricId, label) ->
                        Tab(
                            selected = selectedMetric == metricId,
                            onClick = { selectedMetric = metricId },
                            text = {
                                Text(
                                    text = label,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (selectedMetric == metricId) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
                                )
                            }
                        )
                    }
                }

                // Line Chart rendering
                HistoricalLineChart(
                    points = points,
                    selectedMetric = selectedMetric,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Explanatory Note regarding performance
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0x1322D3EE)),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0x3322D3EE))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = Color(0xFF22D3EE))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isEnglish) {
                        "The chart tracks daily simulation path based on your allocated Equities Beta (${portfolio.equityBeta}), Bond Duration (${portfolio.bondBeta}), and Forex USD Beta (${portfolio.forexBeta}) relative to market indicators starting cumulative return on day 1."
                    } else {
                        "Grafik melacak jalur simulasi harian berdasarkan alokasi Beta Saham (${portfolio.equityBeta}), Durasi Obligasi (${portfolio.bondBeta}), dan Beta Valas (${portfolio.forexBeta}) relatif terhadap kumulatif hari pertama."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD1F5F9),
                    lineHeight = 16.sp
                )
            }
        }

        // Daily table rows listing
        Text(
            text = if (isEnglish) "DAILY TIMELINE DATA" else "DATA STATISTIK HARIAN",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.sp
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column {
                // Table header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x0EFFFFFF))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Date", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                    Text("IHSG / FX", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1.5f))
                    Text("BI-Rate", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(0.8f))
                    Text("Portfolio NAV", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1.5f))
                }

                points.take(40).forEach { pt ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Date label
                        Text(
                            text = pt.date,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        // IHSG / FX
                        Column(modifier = Modifier.weight(1.5f)) {
                            Text(
                                text = "IHSG: ${String.format("%,.0f", pt.ihsg)}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.sp,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                )
                            )
                            Text(
                                text = "Rp${String.format("%,.0f", pt.idrUsd)}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 10.sp,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                ),
                                color = MaterialTheme.colorScheme.outline
                            )
                        }

                        // BI rate
                        Text(
                            text = "${String.format("%.2f", pt.biRate)}%",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            ),
                            modifier = Modifier.weight(0.8f)
                        )

                        // Portfolio NAV with color coding
                        val navDiffColor = if (pt.pctChange >= 0f) Color(0xFF10B981) else Color(0xFFF43F5E)

                        Column(modifier = Modifier.weight(1.5f), horizontalAlignment = Alignment.End) {
                            Text(
                                text = idrFormatter.format(pt.portfolioNAV),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                )
                            )
                            Text(
                                text = (if (pt.pctChange >= 0f) "+" else "") + String.format("%.2f%%", pt.pctChange),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                ),
                                color = navDiffColor
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
