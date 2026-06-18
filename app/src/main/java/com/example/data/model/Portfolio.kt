package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "portfolio_composition")
data class PortfolioEntity(
    @PrimaryKey val id: Int = 1, // Only support single active portfolio for now
    val initialValue: Double = 1_000_000_000.0, // Default 1 Billion IDR
    val equityPct: Float = 40f,  // 40% IHSG Equities
    val bondPct: Float = 30f,    // 30% Government Bonds
    val forexPct: Float = 20f,   // 20% USD Foreign Currency Assets
    val cashPct: Float = 10f,    // 10% Cash
    val equityBeta: Float = 1.0f, // adjustable equity beta to IHSG
    val bondBeta: Float = -8.0f,  // modified duration (-8% loss per +100bps BI-Rate rate hike)
    val forexBeta: Float = 1.00f  // exchange rate loss (1% loss per 1% IDR depreciation on USD assets)
) {
    fun toPortfolio() = Portfolio(
        initialValue = initialValue,
        equityPct = equityPct,
        bondPct = bondPct,
        forexPct = forexPct,
        cashPct = cashPct,
        equityBeta = equityBeta,
        bondBeta = bondBeta,
        forexBeta = forexBeta
    )
}

data class Portfolio(
    val initialValue: Double,
    val equityPct: Float,
    val bondPct: Float,
    val forexPct: Float,
    val cashPct: Float,
    val equityBeta: Float,
    val bondBeta: Float,
    val forexBeta: Float
) {
    // Normalization helper
    val totalPct: Float get() = equityPct + bondPct + forexPct + cashPct
}
