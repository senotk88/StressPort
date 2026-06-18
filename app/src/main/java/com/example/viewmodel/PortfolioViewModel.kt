package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.IndicatorEntity
import com.example.data.model.PortfolioEntity
import com.example.data.model.StressScenario
import com.example.data.network.FinancialDataRepository
import com.example.data.network.YahooFinanceService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import kotlin.math.sqrt

class PortfolioViewModel(
    application: Application,
    private val repository: FinancialDataRepository
) : AndroidViewModel(application) {

    // Main UI States
    val portfolio = repository.portfolioFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PortfolioEntity()
    )

    val latestIndicator = repository.latestIndicatorFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val allIndicators = repository.allIndicatorsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _selectedScenario = MutableStateFlow(StressScenario.PREDEFINED_SCENARIOS[0])
    val selectedScenario: StateFlow<StressScenario> = _selectedScenario.asStateFlow()

    private val _customScenarioState = MutableStateFlow(StressScenario.CUSTOM_TEMPLATE)
    val customScenarioState: StateFlow<StressScenario> = _customScenarioState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMsg = MutableStateFlow<String?>(null)
    val errorMsg: StateFlow<String?> = _errorMsg.asStateFlow()

    private val _isEnglish = MutableStateFlow(true)
    val isEnglish: StateFlow<Boolean> = _isEnglish.asStateFlow()

    fun toggleLanguage() {
        _isEnglish.value = !_isEnglish.value
    }

    // Flag for showing onboarding instructions
    private val _showOnboarding = MutableStateFlow(true)
    val showOnboarding: StateFlow<Boolean> = _showOnboarding.asStateFlow()

    init {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.initializeDefaultPortfolioIfEmpty()
                repository.seedHistoricalDataIfEmpty()
                // Auto refresh
                repository.refreshLatestRates()
            } catch (e: Exception) {
                Log.e("PortfolioViewModel", "Initialize error", e)
                _errorMsg.value = "Failed to load local database: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun dismissOnboarding() {
        _showOnboarding.value = false
    }

    fun showOnboardingGuide() {
        _showOnboarding.value = true
    }

    fun selectScenario(scenario: StressScenario) {
        _selectedScenario.value = scenario
    }

    fun updateCustomScenario(ihsg: Float, idr: Float, biBps: Int) {
        val updated = StressScenario.CUSTOM_TEMPLATE.copy(
            ihsgShockPct = ihsg,
            idrDepreciationPct = idr,
            biRateShockBps = biBps
        )
        _customScenarioState.value = updated
        if (_selectedScenario.value.isCustom) {
            _selectedScenario.value = updated
        }
    }

    fun updatePortfolio(
        equityPct: Float,
        bondPct: Float,
        forexPct: Float,
        cashPct: Float,
        eqBeta: Float,
        boBeta: Float,
        foBeta: Float,
        initVal: Double
    ) {
        viewModelScope.launch {
            val updated = PortfolioEntity(
                id = 1,
                initialValue = initVal,
                equityPct = equityPct,
                bondPct = bondPct,
                forexPct = forexPct,
                cashPct = cashPct,
                equityBeta = eqBeta,
                bondBeta = boBeta,
                forexBeta = foBeta
            )
            repository.savePortfolio(updated)
        }
    }

    fun refreshMarketRates() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMsg.value = null
            repository.refreshLatestRates()
                .onFailure {
                    _errorMsg.value = "Network failure. Using cached rates."
                }
            _isLoading.value = false
        }
    }

    fun updateManualRates(ihsg: Double, idr: Double, biRate: Double) {
        viewModelScope.launch {
            repository.updateManualIndicator(ihsg, idr, biRate)
        }
    }

    fun clearError() {
        _errorMsg.value = null
    }

    // Stress Calculations Model
    data class StressResults(
        val initialPortfolioValue: Double,
        val equityValueOriginal: Double,
        val bondValueOriginal: Double,
        val forexValueOriginal: Double,
        val cashValueOriginal: Double,

        val equityLossAbs: Double,
        val bondLossAbs: Double,
        val forexLossAbs: Double,
        val cashLossAbs: Double,

        val equityValueStressed: Double,
        val bondValueStressed: Double,
        val forexValueStressed: Double,
        val cashValueStressed: Double,

        val totalLossAbs: Double,
        val totalLossPct: Float,
        val stressedPortfolioValue: Double,

        // Analytical Risk Metrics
        val var95Abs: Double,
        val expectedShortfallAbs: Double,
        val maximumDrawdownPct: Float
    )

    fun calculateStressResults(
        p: PortfolioEntity,
        scenario: StressScenario
    ): StressResults {
        val totalPct = p.equityPct + p.bondPct + p.forexPct + p.cashPct
        val rawEquPct = p.equityPct / totalPct
        val rawBondPct = p.bondPct / totalPct
        val rawForexPct = p.forexPct / totalPct
        val rawCashPct = p.cashPct / totalPct

        // Original allocations in absolute IDR
        val eqVal = p.initialValue * rawEquPct
        val boVal = p.initialValue * rawBondPct
        val foVal = p.initialValue * rawForexPct
        val caVal = p.initialValue * rawCashPct

        // Loss computations per asset class
        // 1. Equities linked to IHSG
        // Shock of e.g. -50% means IHSG decreases.
        // Loss % = – (ihsgShockPct * beta)
        // If IHSG drops -50% and beta is 1.0, Equities lose 50%. Loss ratio is 0.50
        val eqLossPct = -(scenario.ihsgShockPct * p.equityBeta)
        val eqLossAbs = eqVal * (eqLossPct / 100.0)

        // 2. Bonds linked to BI Rate
        // If BI rate rises +1200bps (12%), duration beta is e.g. -8% per +100bps yield hike.
        // Duration shock faction = biRateShockBps / 100.0 (represents how many 100bps increments)
        // Bond Loss % = (biRateShockBps / 100.0) * (-bondBeta)
        // e.g., Rise of 200bps, beta -8: 2.0 * (- (-8.0)) = 16% loss.
        val boLossPct = (scenario.biRateShockBps / 100.0) * (-p.bondBeta)
        val boLossAbs = boVal * (boLossPct / 100.0)

        // 3. Foreign exchange (USD) USD assets linked to Rupiah depreciation
        // Under IDR depreciation, standard IDR depreciation of 20% causes forex USD asset loss = depreciationPct * forexBeta
        // Note: Forex assets appreciate in IDR during IDR depreciation.
        // We calculate exact loss per scenario shock:
        val foLossPct = scenario.idrDepreciationPct * p.forexBeta
        val foLossAbs = foVal * (foLossPct / 100.0)

        // 4. Cash has 0 shock
        val caLossAbs = 0.0

        val totalLossAbs = eqLossAbs + boLossAbs + foLossAbs + caLossAbs
        val totalLossPct = ((totalLossAbs / p.initialValue) * 100.0).toFloat()
        val stressedValue = p.initialValue - totalLossAbs

        // Quantitative Volatility / Risk metrics under stressed environment
        // Base asset daily volatilities (IHSG: 1.5%, Bonds 10Y: 0.6%, USDIDR: 0.8%)
        val eqVol = 0.015f * p.equityBeta
        val boVol = 0.006f * (p.bondBeta / -8.0f) // normalized bond yield volatility
        val foVol = 0.008f * p.forexBeta
        
        // Compute standard portfolio daily volatility (approximate covariance as negligible in shock correlation multiplier)
        // Adding shock-multiplier of 2.5x to daily volatility under stress
        val rawVar = (rawEquPct * eqVol).pow(2) + (rawBondPct * boVol).pow(2) + (rawForexPct * foVol).pow(2)
        val dailyVolatility = sqrt(rawVar) * 2.5 // Stressed environment volatility boost

        // 95% 1-Day Value at Risk = 1.645 * Volatility * Portfolio Value
        val var95Pct = 1.645 * dailyVolatility
        val var95Abs = stressedValue * var95Pct

        // Expected Shortfall (ES 95% tail-average) = 2.06 * Volatility * Portfolio Value
        val esPct = 2.06 * dailyVolatility
        val expectedShortfallAbs = stressedValue * esPct

        val maximumDrawdownPct = totalLossPct.coerceAtLeast(0f)

        return StressResults(
            initialPortfolioValue = p.initialValue,
            equityValueOriginal = eqVal,
            bondValueOriginal = boVal,
            forexValueOriginal = foVal,
            cashValueOriginal = caVal,
            equityLossAbs = eqLossAbs,
            bondLossAbs = boLossAbs,
            forexLossAbs = foLossAbs,
            cashLossAbs = caLossAbs,
            equityValueStressed = (eqVal - eqLossAbs).coerceAtLeast(0.0),
            bondValueStressed = (boVal - boLossAbs).coerceAtLeast(0.0),
            forexValueStressed = (foVal - foLossAbs).coerceAtLeast(0.0),
            cashValueStressed = caVal,
            totalLossAbs = totalLossAbs,
            totalLossPct = totalLossPct,
            stressedPortfolioValue = stressedValue.coerceAtLeast(0.0),
            var95Abs = var95Abs,
            expectedShortfallAbs = expectedShortfallAbs,
            maximumDrawdownPct = maximumDrawdownPct
        )
    }

    private fun Float.pow(n: Int): Float {
        var res = 1f
        for (i in 0 until n) res *= this
        return res
    }

    // Historical NAV Playback series calculation
    data class PlaybackDataPoint(
        val date: String,
        val label: String, // formatted short date
        val ihsg: Double,
        val idrUsd: Double,
        val biRate: Double,
        val portfolioNAV: Double,
        val pctChange: Float
    )

    fun calculateHistoricalPlayback(
        p: PortfolioEntity,
        crisisId: String
    ): List<PlaybackDataPoint> {
        val allData = allIndicators.value
        // Filter by era date prefixes
        val filtered = allData.filter {
            when (crisisId) {
                "1998" -> it.date.startsWith("1997") || it.date.startsWith("1998")
                "2013" -> it.date.startsWith("2013")
                "2020" -> it.date.startsWith("2020")
                else -> false
            }
        }.sortedBy { it.date }

        if (filtered.isEmpty()) return emptyList()

        val basePoint = filtered[0]
        val totalPct = p.equityPct + p.bondPct + p.forexPct + p.cashPct
        val wEq = p.equityPct / totalPct
        val wBo = p.bondPct / totalPct
        val wFo = p.forexPct / totalPct
        val wCa = p.cashPct / totalPct

        return filtered.map { current ->
            // Let's compute individual returns compared to baseline (point 0)
            // Equities Return = (IHSG_T / IHSG_0 - 1) * Beta
            val eqRet = if (basePoint.ihsg > 0) {
                ((current.ihsg / basePoint.ihsg) - 1.0) * p.equityBeta
            } else 0.0

            // Bond Return = (BI_0 - BI_T) * Beta
            // Beta is e.g. -8 (bondBeta). If rates cut (BI_T is smaller), return is positive.
            // (Current_BI - Base_BI) in percentage terms * Beta
            // Return = (BI_T - BI_0) * (bondBeta / 100.0) -> Yield rise, value drop.
            val boRet = (current.biRate - basePoint.biRate) * (p.bondBeta / 100.0)

            // Forex Return = (USDIDR_T / USDIDR_0 - 1) * ForexBeta
            // If IDR depreciates, rate rises (e.g. 10000 to 12000), return is positive (+20% forex return in IDR space).
            // But we use the exact prompt formula direction for forex return loss if needed:
            // Since the user is holding foreign assets, their IDR NAV appreciates when USDIDR goes up.
            // Hence: (USDIDR_T / USDIDR_0 - 1.0) * forexBeta
            val foRet = if (basePoint.idrUsd > 0) {
                ((current.idrUsd / basePoint.idrUsd) - 1.0) * p.forexBeta
            } else 0.0

            val totalReturn = (wEq * eqRet) + (wBo * boRet) + (wFo * foRet)
            val computedNAV = p.initialValue * (1.0 + totalReturn)
            val pctDiff = (totalReturn * 100.0).toFloat()

            // Format date string (e.g., "97-07" or "07/15")
            val shortLabel = try {
                val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val formatter = SimpleDateFormat("yy-MM", Locale.US)
                val dateVal = parser.parse(current.date)
                formatter.format(dateVal ?: Date())
            } catch (e: Exception) {
                current.date.substringAfter("-")
            }

            PlaybackDataPoint(
                date = current.date,
                label = shortLabel,
                ihsg = current.ihsg,
                idrUsd = current.idrUsd,
                biRate = current.biRate,
                portfolioNAV = computedNAV,
                pctChange = pctDiff
            )
        }
    }
}

// Custom ViewModel Factory supporting Manual injection
class PortfolioViewModelFactory(
    private val application: Application,
    private val repository: FinancialDataRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PortfolioViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PortfolioViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
