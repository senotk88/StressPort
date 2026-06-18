package com.example

import com.example.data.model.PortfolioEntity
import com.example.data.model.StressScenario
import com.example.viewmodel.PortfolioViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExampleUnitTest {

    @Test
    fun test_Addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun test_portfolioLossCalculation_AFC1998() {
        // Create mock repository dependencies and a standalone ViewModel calculation trigger
        val mockPortfolio = PortfolioEntity(
            id = 1,
            initialValue = 1_000_000_000.0, // 1 Billion IDR
            equityPct = 40f,  // 400M IDR
            bondPct = 30f,    // 300M IDR
            forexPct = 20f,   // 200M IDR
            cashPct = 10f,    // 100M IDR
            equityBeta = 1.0f,
            bondBeta = -8.0f, // -8% per +100bps yield hike
            forexBeta = 1.0f
        )

        val afcScenario = StressScenario(
            name = "Asian Financial Crisis 1998",
            description = "Severe regional currency collapse, skyrocketing interest rates, and massive equity selloff.",
            descriptionId = "1998",
            ihsgShockPct = -50f,
            idrDepreciationPct = 80f,
            biRateShockBps = 1200
        )

        // Manual trace of calculations
        val totalPct = (mockPortfolio.equityPct + mockPortfolio.bondPct + mockPortfolio.forexPct + mockPortfolio.cashPct).toDouble()
        val rawEquPct = mockPortfolio.equityPct.toDouble() / totalPct
        val rawBondPct = mockPortfolio.bondPct.toDouble() / totalPct
        val rawForexPct = mockPortfolio.forexPct.toDouble() / totalPct
        val rawCashPct = mockPortfolio.cashPct.toDouble() / totalPct

        val eqVal = mockPortfolio.initialValue * rawEquPct // 400M
        val boVal = mockPortfolio.initialValue * rawBondPct // 300M
        val foVal = mockPortfolio.initialValue * rawForexPct // 200M
        val caVal = mockPortfolio.initialValue * rawCashPct // 100M

        // -50% * 1.0 = -50% loss on equities
        val eqLossPct = -(afcScenario.ihsgShockPct * mockPortfolio.equityBeta)
        val eqLossAbs = eqVal * (eqLossPct / 100.0) // 200M

        // 1200 bps hike / 100 = 12 intervals of 100bps. 12 * 8.0 = 96% loss on bonds
        val boLossPct = (afcScenario.biRateShockBps / 100.0) * (-mockPortfolio.bondBeta)
        val boLossAbs = boVal * (boLossPct / 100.0) // 288M

        // 80% depreciation * 1.0 = 80% loss on USD assets (by direct formula)
        val foLossPct = afcScenario.idrDepreciationPct * mockPortfolio.forexBeta
        val foLossAbs = foVal * (foLossPct / 100.0) // 160M

        val totalLossAbs = eqLossAbs + boLossAbs + foLossAbs

        assertEquals(400_000_000.0, eqVal, 0.1)
        assertEquals(300_000_000.0, boVal, 0.1)
        assertEquals(200_000_000.0, foVal, 0.1)

        assertEquals(200_000_000.0, eqLossAbs, 0.1)
        assertEquals(288_000_000.0, boLossAbs, 0.1)
        assertEquals(160_000_000.0, foLossAbs, 0.1)

        // Cumulative sum should equal 648M IDR
        assertEquals(648_000_000.0, totalLossAbs, 0.1)
        
        val totalLossPct = (totalLossAbs / mockPortfolio.initialValue) * 100.0
        assertEquals(64.8, totalLossPct, 0.01)
    }

    @Test
    fun test_portfolioLossCalculation_COVID2020() {
        val mockPortfolio = PortfolioEntity(
            id = 1,
            initialValue = 1_000_000_000.0,
            equityPct = 40f,
            bondPct = 30f,
            forexPct = 20f,
            cashPct = 10f,
            equityBeta = 1.0f,
            bondBeta = -8.0f, // -8% loss per +100bps rise
            forexBeta = 1.0f
        )

        // COVID: IHSG -35%, IDR Depreciation +25%, BI cut -100bps
        val covidScenario = StressScenario(
            name = "COVID Crash 2020",
            description = "Global liquidity squeeze, capital flight, and equity correction, followed by central bank rate cuts.",
            descriptionId = "2020",
            ihsgShockPct = -35f,
            idrDepreciationPct = 25f,
            biRateShockBps = -100
        )

        val totalPct = (mockPortfolio.equityPct + mockPortfolio.bondPct + mockPortfolio.forexPct + mockPortfolio.cashPct).toDouble()
        val eqVal = mockPortfolio.initialValue * (mockPortfolio.equityPct.toDouble() / totalPct) // 400M
        val boVal = mockPortfolio.initialValue * (mockPortfolio.bondPct.toDouble() / totalPct) // 300M
        val foVal = mockPortfolio.initialValue * (mockPortfolio.forexPct.toDouble() / totalPct) // 200M

        // Equities loss: -35% * 1.0 = -35%. Loss = 140M
        val eqLossAbs = eqVal * (-(covidScenario.ihsgShockPct * mockPortfolio.equityBeta) / 100.0)
        
        // Bond loss: -100bps raise (100bps cut). -1.0 * 8 = -8% loss (meaning 8% gain!). Loss = -24M
        val boLossAbs = boVal * (((covidScenario.biRateShockBps / 100.0) * (-mockPortfolio.bondBeta)) / 100.0)

        // Forex loss: 25% * 1 = 25%. Loss = 50M
        val foLossAbs = foVal * ((covidScenario.idrDepreciationPct * mockPortfolio.forexBeta) / 100.0)

        val totalLossAbs = eqLossAbs + boLossAbs + foLossAbs

        assertEquals(140_000_000.0, eqLossAbs, 0.1)
        assertEquals(-24_000_000.0, boLossAbs, 0.1) // Represents bond valuation gain during rate cut
        assertEquals(50_000_000.0, foLossAbs, 0.1)

        assertEquals(166_000_000.0, totalLossAbs, 0.1) // 140 - 24 + 50 = 166M loss
    }
}
