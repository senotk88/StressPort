package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.*

@Composable
fun PortfolioWaterfallChart(
    initialValue: Double,
    eqLoss: Double,
    boLoss: Double,
    foLoss: Double,
    stressedValue: Double,
    modifier: Modifier = Modifier
) {
    var animateInProgress by remember { mutableStateOf(false) }
    LaunchedEffect(initialValue) {
        animateInProgress = true
    }

    val scaleProgress by animateFloatAsState(
        targetValue = if (animateInProgress) 1f else 0f,
        animationSpec = tween(1200)
    )

    val idrFormatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    idrFormatter.maximumFractionDigits = 0

    val maxVal = initialValue.coerceAtLeast(1.0)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp)
    ) {
        Text(
            text = "Macro Shock Waterfall Breakdown (IDR)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Waterfall Item Helper
        @Composable
        fun WaterfallRow(
            label: String,
            amount: Double,
            displayAmount: String,
            barWeightFraction: Double,
            color: Color,
            isNegative: Boolean,
            alignment: Alignment
        ) {
            val widthFraction = (barWeightFraction * scaleProgress).coerceIn(0.01..1.0).toFloat()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = displayAmount,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isNegative && amount > 0) MaterialTheme.colorScheme.error else if (!isNegative && label.contains("Stressed")) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp),
                    contentAlignment = alignment
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(widthFraction)
                            .height(14.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(color)
                    )
                }
            }
        }

        // 1. Initial Portfolio Value
        WaterfallRow(
            label = "1. Initial Portfolio Value",
            amount = initialValue,
            displayAmount = idrFormatter.format(initialValue),
            barWeightFraction = 1.0,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
            isNegative = false,
            alignment = Alignment.TopStart
        )

        // 2. Equities Shock Loss
        if (eqLoss != 0.0) {
            WaterfallRow(
                label = "– Equities Stress Loss",
                amount = eqLoss,
                displayAmount = "– " + idrFormatter.format(eqLoss),
                barWeightFraction = eqLoss / maxVal,
                color = MaterialTheme.colorScheme.error,
                isNegative = true,
                alignment = Alignment.TopEnd
            )
        }

        // 3. Bonds Shock Loss
        if (boLoss != 0.0) {
            WaterfallRow(
                label = "– Bonds Stress Loss",
                amount = boLoss,
                displayAmount = "– " + idrFormatter.format(boLoss),
                barWeightFraction = boLoss / maxVal,
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.80f),
                isNegative = true,
                alignment = Alignment.TopEnd
            )
        }

        // 4. Forex USD Shock Loss
        if (foLoss != 0.0) {
            WaterfallRow(
                label = "– Forex (USD) Stress Loss",
                amount = foLoss,
                displayAmount = "– " + idrFormatter.format(foLoss),
                barWeightFraction = foLoss / maxVal,
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.65f),
                isNegative = true,
                alignment = Alignment.TopEnd
            )
        }

        // 5. Stressed Portfolio Value
        WaterfallRow(
            label = "5. Stressed Portfolio Value",
            amount = stressedValue,
            displayAmount = idrFormatter.format(stressedValue),
            barWeightFraction = stressedValue / maxVal,
            color = MaterialTheme.colorScheme.secondary,
            isNegative = false,
            alignment = Alignment.TopStart
        )
    }
}
