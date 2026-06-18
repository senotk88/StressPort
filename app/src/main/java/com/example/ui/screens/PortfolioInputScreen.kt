package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PortfolioEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioInputScreen(
    portfolio: PortfolioEntity,
    isEnglish: Boolean,
    onSavePortfolio: (
        equityPct: Float,
        bondPct: Float,
        forexPct: Float,
        cashPct: Float,
        equityBeta: Float,
        bondBeta: Float,
        forexBeta: Float,
        initialValue: Double
    ) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Allocation States
    var eqPctStr by remember { mutableStateOf(portfolio.equityPct.toString()) }
    var boPctStr by remember { mutableStateOf(portfolio.bondPct.toString()) }
    var fxPctStr by remember { mutableStateOf(portfolio.forexPct.toString()) }
    var caPctStr by remember { mutableStateOf(portfolio.cashPct.toString()) }

    // Beta States
    var eqBetaStr by remember { mutableStateOf(portfolio.equityBeta.toString()) }
    var boBetaStr by remember { mutableStateOf(portfolio.bondBeta.toString()) }
    var fxBetaStr by remember { mutableStateOf(portfolio.forexBeta.toString()) }

    // Portfolio Value State
    var initValueStr by remember { mutableStateOf(String.format("%.0f", portfolio.initialValue)) }

    // Computes sum
    val eqF = eqPctStr.toFloatOrNull() ?: 0f
    val boF = boPctStr.toFloatOrNull() ?: 0f
    val fxF = fxPctStr.toFloatOrNull() ?: 0f
    val caF = caPctStr.toFloatOrNull() ?: 0f
    val totalSum = eqF + boF + fxF + caF
    val isSumValid = totalSum in 99.9..100.1

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isEnglish) "Portfolio Composer" else "Atur Komposisi Portofolio",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        }

        // Aggregate validation banner
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isSumValid) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (isEnglish) "Total Target Allocation" else "Total Target Alokasi",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSumValid) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = "${String.format("%.1f%%", totalSum)} / 100.0%",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = if (isSumValid) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                    )
                }

                if (!isSumValid) {
                    Text(
                        text = if (isEnglish) "Must sum to 100%" else "Harus berjumlah 100%",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }

        // Section: Total Capital
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isEnglish) "Total Investment Capital (IDR)" else "Total Dana Investasi (IDR)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = initValueStr,
                    onValueChange = { initValueStr = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("e.g. 1,000,000,000") }
                )
            }
        }

        // Section: Allocation Weights
        Text(
            text = if (isEnglish) "Asset Allocation Weights (%)" else "Bobot Alokasi Aset (%)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Equities weight
            OutlinedTextField(
                value = eqPctStr,
                onValueChange = { eqPctStr = it },
                label = { Text(if (isEnglish) "Equities %" else "Saham %") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            // Bonds weight
            OutlinedTextField(
                value = boPctStr,
                onValueChange = { boPctStr = it },
                label = { Text(if (isEnglish) "Bonds %" else "Obligasi %") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Forex weight
            OutlinedTextField(
                value = fxPctStr,
                onValueChange = { fxPctStr = it },
                label = { Text("Forex % (USD)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            // Cash weight
            OutlinedTextField(
                value = caPctStr,
                onValueChange = { caPctStr = it },
                label = { Text(if (isEnglish) "Cash %" else "Tunai %") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        // Section: Sensitivity Coefficients (Betas)
        Text(
            text = if (isEnglish) "Risk Sensitivity Parameters" else "Parameter Sensitivitas Risiko",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Equities Beta
                Column {
                    Text(
                        text = if (isEnglish) "Equity Beta to IHSG" else "Beta Saham terhadap IHSG",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isEnglish) "Defines equity market volatility sensitivity. Standard default is 1.0." else "Menentukan sensitivitas volatilitas pasar saham. Deviasi standar default adalah 1.0.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = eqBetaStr,
                        onValueChange = { eqBetaStr = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Bonds modified duration
                Column {
                    Text(
                        text = if (isEnglish) "Bond Modified Duration (to BI-Rate)" else "Durasi Modifikasi Obligasi (terhadap BI-rate)",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isEnglish) "Expected price loss per +100bps BI interest rate rise. Typically negative (e.g. -8.0)." else "Ekspektasi kerugian harga obligasi per kenaikan suku bunga BI +100bps. Nilainya negatif (misal -8.0).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = boBetaStr,
                        onValueChange = { boBetaStr = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Forex Beta
                Column {
                    Text(
                        text = "Forex (USD) Sensitivity",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isEnglish) "Direct IDR translation damage coefficient. Positive (+) is literal prompt formula; negative (-) is economic hedging." else "Koefisien translasi langsung dalam IDR. Nilai positif (+) mengikuti rumus literal proyek; nilai negatif (-) merefleksikan lindung nilai alami.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = fxBetaStr,
                        onValueChange = { fxBetaStr = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Save Button and disclaimer info
        Button(
            onClick = {
                val eqParam = eqPctStr.toFloatOrNull() ?: 40f
                val boParam = boPctStr.toFloatOrNull() ?: 30f
                val fxParam = fxPctStr.toFloatOrNull() ?: 20f
                val caParam = caPctStr.toFloatOrNull() ?: 10f

                val eqB = eqBetaStr.toFloatOrNull() ?: 1.0f
                val boB = boBetaStr.toFloatOrNull() ?: -8.0f
                val fxB = fxBetaStr.toFloatOrNull() ?: 1.0f

                val capValue = initValueStr.toDoubleOrNull() ?: 1_000_000_000.0

                onSavePortfolio(eqParam, boParam, fxParam, caParam, eqB, boB, fxB, capValue)
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(imageVector = Icons.Default.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (isEnglish) "Save & Rebalance Portfolio" else "Simpan & Rebalance Portofolio")
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
