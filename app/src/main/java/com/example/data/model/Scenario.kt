package com.example.data.model

data class StressScenario(
    val name: String,
    val description: String,
    val descriptionId: String, // "1998", "2013", "2020", "custom"
    val ihsgShockPct: Float,    // e.g. -50f means IHSG drops 50%
    val idrDepreciationPct: Float, // e.g. 80f means IDR depreciates 80% (or IDR/USD jumps)
    val biRateShockBps: Int,    // e.g. +1200 means BI Rate increases by 1200 bps (12.00%)
    val isCustom: Boolean = false
) {
    companion object {
        val PREDEFINED_SCENARIOS = listOf(
            StressScenario(
                name = "Asian Financial Crisis 1998",
                description = "Severe regional currency collapse, skyrocketing interest rates, and massive equity selloff.",
                descriptionId = "1998",
                ihsgShockPct = -50f,
                idrDepreciationPct = 80f,
                biRateShockBps = 1200
            ),
            StressScenario(
                name = "Taper Tantrum 2013",
                description = "FED tapering fears trigger emerging market capital outflows, Rupiah selloff, and rate hikes.",
                descriptionId = "2013",
                ihsgShockPct = -15f,
                idrDepreciationPct = 20f,
                biRateShockBps = 200
            ),
            StressScenario(
                name = "COVID Crash 2020",
                description = "Global liquidity squeeze, capital flight, and equity correction, followed by central bank rate cuts.",
                descriptionId = "2020",
                ihsgShockPct = -35f,
                idrDepreciationPct = 25f,
                biRateShockBps = -100
            )
        )

        val CUSTOM_TEMPLATE = StressScenario(
            name = "Custom Macro Shock",
            description = "Define your own extreme shock parameters to test portfolio resilience under custom conditions.",
            descriptionId = "custom",
            ihsgShockPct = -25f,
            idrDepreciationPct = 15f,
            biRateShockBps = 300,
            isCustom = true
        )
    }
}
