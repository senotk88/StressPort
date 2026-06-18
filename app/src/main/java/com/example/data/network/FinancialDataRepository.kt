package com.example.data.network

import android.util.Log
import com.example.data.local.IndicatorDao
import com.example.data.local.PortfolioDao
import com.example.data.model.IndicatorEntity
import com.example.data.model.PortfolioEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.*

class FinancialDataRepository(
    private val portfolioDao: PortfolioDao,
    private val indicatorDao: IndicatorDao,
    private val yahooFinanceService: YahooFinanceService
) {
    val portfolioFlow: Flow<PortfolioEntity?> = portfolioDao.getPortfolioFlow()
    val allIndicatorsFlow: Flow<List<IndicatorEntity>> = indicatorDao.getAllIndicators()
    val latestIndicatorFlow: Flow<IndicatorEntity?> = indicatorDao.getLatestIndicator()

    suspend fun savePortfolio(portfolio: PortfolioEntity) {
        portfolioDao.savePortfolio(portfolio)
    }

    suspend fun initializeDefaultPortfolioIfEmpty() {
        val current = portfolioDao.getPortfolioDirect()
        if (current == null) {
            portfolioDao.savePortfolio(PortfolioEntity())
        }
    }

    // Seeds beautiful historical series for Playback
    suspend fun seedHistoricalDataIfEmpty() {
        val existing = indicatorDao.getAllIndicatorsDirect()
        if (existing.isNotEmpty()) return

        Log.d("FinancialDataRepository", "Seeding database with historical crisis indicators...")
        val items = mutableListOf<IndicatorEntity>()

        // 1. Asian Financial Crisis (AFC) Run 1997-1998
        // Let's create 15 steps representing the progressive devastation
        val afcDates = listOf(
            "1997-07-01", "1997-08-15", "1997-10-01", "1997-11-15", "1997-12-30",
            "1998-01-15", "1998-02-15", "1998-03-15", "1998-04-15", "1998-05-15",
            "1998-06-15", "1998-07-15", "1998-08-15", "1998-09-15", "1998-10-15"
        )
        val afcIhsg = listOf(720.0, 680.0, 540.0, 490.0, 390.0, 350.0, 410.0, 380.0, 340.0, 270.0, 290.0, 310.0, 330.0, 350.0, 370.0)
        val afcIdr = listOf(2430.0, 2800.0, 3400.0, 3900.0, 5600.0, 9500.0, 8900.0, 10500.0, 8000.0, 15000.0, 14200.0, 13700.0, 11500.0, 10700.0, 9200.0)
        val afcBi = listOf(11.5, 15.0, 25.0, 30.0, 45.0, 60.0, 65.0, 70.0, 68.0, 70.0, 68.0, 65.0, 60.0, 55.0, 48.0)

        for (i in afcDates.indices) {
            items.add(IndicatorEntity(afcDates[i], afcIhsg[i], afcIdr[i], afcBi[i]))
        }

        // 2. Taper Tantrum 2013 Run
        val ttDates = listOf(
            "2013-05-01", "2013-05-22", "2013-06-10", "2013-06-25", "2013-07-10",
            "2013-07-25", "2013-08-10", "2013-08-25", "2013-09-10", "2013-09-25",
            "2013-10-10", "2013-10-25", "2013-11-10", "2013-11-25", "2013-12-15"
        )
        val ttIhsg = listOf(5050.0, 5200.0, 4800.0, 4420.0, 4600.0, 4710.0, 4550.0, 4120.0, 4350.0, 4400.0, 4480.0, 4590.0, 4470.0, 4250.0, 4190.0)
        val ttIdr = listOf(9710.0, 9780.0, 9890.0, 9930.0, 9980.0, 10250.0, 10380.0, 10840.0, 11450.0, 11520.0, 11150.0, 11230.0, 11480.0, 11720.0, 12150.0)
        val ttBi = listOf(5.75, 5.75, 6.00, 6.00, 6.50, 6.50, 6.50, 7.00, 7.25, 7.25, 7.25, 7.25, 7.50, 7.50, 7.50)

        for (i in ttDates.indices) {
            items.add(IndicatorEntity(ttDates[i], ttIhsg[i], ttIdr[i], ttBi[i]))
        }

        // 3. COVID Selloff 2020 Run
        val covDates = listOf(
            "2020-01-02", "2020-01-22", "2020-02-10", "2020-02-25", "2020-03-05",
            "2020-03-12", "2020-03-19", "2020-03-24", "2020-04-03", "2020-04-15",
            "2020-04-28", "2020-05-12", "2020-05-26", "2020-06-10", "2020-06-25"
        )
        val covIhsg = listOf(6280.0, 6240.0, 5950.0, 5780.0, 5630.0, 4890.0, 4100.0, 3930.0, 4620.0, 4640.0, 4520.0, 4580.0, 4610.0, 4920.0, 4900.0)
        val covIdr = listOf(13890.0, 13640.0, 13670.0, 13880.0, 14220.0, 14500.0, 15900.0, 16500.0, 16300.0, 15550.0, 15400.0, 14900.0, 14750.0, 13980.0, 14150.0)
        val covBi = listOf(5.00, 5.00, 4.75, 4.75, 4.75, 4.50, 4.50, 4.50, 4.50, 4.50, 4.50, 4.50, 4.50, 4.25, 4.25)

        for (i in covDates.indices) {
            items.add(IndicatorEntity(covDates[i], covIhsg[i], covIdr[i], covBi[i]))
        }

        // 4. Default / Real-time baseline (to seed current rates if empty)
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        items.add(IndicatorEntity(todayStr, 6850.0, 16340.0, 6.25))

        indicatorDao.insertIndicators(items)
    }

    // Fetches Yahoo Finance for IHSG and USDIDR, then caches them
    suspend fun refreshLatestRates(): Result<IndicatorEntity> {
        return try {
            Log.d("FinancialDataRepository", "Refreshing latest rates from Yahoo Finance...")
            
            // 1. Fetch IHSG
            val ihsgPrice = try {
                val response = yahooFinanceService.getChartData("^JKSE")
                response.chart?.result?.firstOrNull()?.meta?.regularMarketPrice ?: 6850.0
            } catch (e: Exception) {
                Log.e("FinancialDataRepository", "Failed to fetch IHSG, using default", e)
                6850.0
            }

            // 2. Fetch USD/IDR
            val idrPrice = try {
                val response = yahooFinanceService.getChartData("USDIDR=X")
                response.chart?.result?.firstOrNull()?.meta?.regularMarketPrice ?: 16340.0
            } catch (e: Exception) {
                Log.e("FinancialDataRepository", "Failed to fetch USDIDR, trying helper IDR=X", e)
                try {
                    val response = yahooFinanceService.getChartData("IDR=X")
                    response.chart?.result?.firstOrNull()?.meta?.regularMarketPrice ?: 16340.0
                } catch (ex: Exception) {
                    Log.e("FinancialDataRepository", "Failed to catch IDR=X too, using default", ex)
                    16340.0
                }
            }

            // 3. Current BI rate (default is 6.25%, can check if we have previous cash records)
            val existingLatest = indicatorDao.getLatestIndicatorDirect()
            val biRate = existingLatest?.biRate ?: 6.25

            // Insert new live snapshot
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val newIndicator = IndicatorEntity(
                date = todayStr,
                ihsg = ihsgPrice,
                idrUsd = idrPrice,
                biRate = biRate
            )

            // Cache it in Room
            indicatorDao.insertIndicators(listOf(newIndicator))
            Log.d("FinancialDataRepository", "Refreshed and cached indicator: $newIndicator")
            Result.success(newIndicator)
        } catch (e: Exception) {
            Log.e("FinancialDataRepository", "Global rate refresh crash", e)
            Result.failure(e)
        }
    }

    suspend fun updateManualIndicator(ihsg: Double, idr: Double, biRate: Double) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val updated = IndicatorEntity(todayStr, ihsg, idr, biRate)
        indicatorDao.insertIndicators(listOf(updated))
    }
}
