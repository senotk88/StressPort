package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OnboardingScreen(
    isEnglish: Boolean,
    onDismissOnboarding: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentPage by remember { mutableStateOf(0) }
    val totalPages = 4

    val titles = if (isEnglish) listOf(
        "Welcome to StressPort",
        "Understanding IHSG (Equities)",
        "Rupiah Rate & BI-Rate",
        "Betas & Sensitivity Coefficients"
    ) else listOf(
        "Selamat Datang di StressPort",
        "Memahami IHSG (Saham)",
        "Nilai Tukar Rupiah & BI-Rate",
        "Beta & Koefisien Sensitivitas"
    )

    val descriptions = if (isEnglish) listOf(
        "StressPort allows you to simulate how your multi-asset portfolio reacts to extreme historical and custom macroeconomic shocks in Indonesia.",
        "The IHSG (Jakarta Composite Index) represents the Indonesian stock market. Equities are sensitive to IHSG drops, scaled by your personalized Equity Beta.",
        "The Rupiah exchange rate (IDR/USD) and the BI-Rate are markers of monetary health. Interest rate shocks impact fixed-income bonds, while Rupiah depreciation affects foreign currency (USD) assets.",
        "Each asset uses sensitivity factors. Equity Beta (default 1.0), Bond Modified Duration (e.g., -8% loss per +100bps rate hike), and FX multiplier to model actual losses."
    ) else listOf(
        "StressPort memungkinkan Anda menyimulasikan bagaimana portofolio multi-aset Anda bereaksi terhadap guncangan makroekonomi ekstrem di Indonesia patokan historis maupun kustom.",
        "IHSG (Indeks Harga Saham Gabungan) mewakili pasar saham Indonesia. Aset saham sensitif terhadap penurunan IHSG, yang diukur dengan Koefisien Beta Saham Anda.",
        "Nilai Tukar Rupiah (IDR/USD) dan BI-rate adalah tolok ukur kesehatan moneter. Guncangan suku bunga berdampak pada obligasi, sedangkan depresiasi Rupiah memengaruhi nilai aset mata uang asing (USD).",
        "Setiap kelas aset menggunakan koefisien sensitivitas: Beta Saham (default 1.0), Durasi Modifikasi Obligasi (misal, rugi -8% per kenaikan BI-rate +100bps), dan Multiplier Valas."
    )

    val icons = listOf(
        Icons.Default.TrendingUp,
        Icons.Default.ShowChart,
        Icons.Default.Info,
        Icons.Default.WbSunny
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                        MaterialTheme.colorScheme.surfaceColorAtElevation(6.dp)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // App header with beautiful title
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.TrendingUp,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "StressPort ID",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                ),
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Inner Card content
        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Circle icon placeholder
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icons[currentPage],
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = titles[currentPage],
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = descriptions[currentPage],
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Stepper dots and navigation controls
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Stepper dots
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                for (i in 0 until totalPages) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (i == currentPage) 24.dp else 8.dp, 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (i == currentPage) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                            )
                    )
                }
            }

            // Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentPage > 0) {
                    IconButton(onClick = { currentPage-- }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }

                if (currentPage < totalPages - 1) {
                    Button(
                        onClick = { currentPage++ },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isEnglish) "Next" else "Lanjut")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null)
                    }
                } else {
                    Button(
                        onClick = onDismissOnboarding,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Text(if (isEnglish) "Get Started" else "Mulai Sekarang")
                    }
                }
            }
        }
    }
}
