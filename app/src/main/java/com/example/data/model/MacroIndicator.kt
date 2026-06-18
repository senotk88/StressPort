package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "historical_indicators")
data class IndicatorEntity(
    @PrimaryKey
    val date: String, // format "YYYY-MM-DD"
    val ihsg: Double, // Jakarta Composite Index
    val idrUsd: Double, // Rupiah rate (IDR per 1 USD, middle rate)
    val biRate: Double // BI 7-Day Reverse Repo Rate (e.g., 6.25代表6.25%)
) {
    fun toMacroIndicator() = MacroIndicator(
        date = date,
        ihsg = ihsg,
        idrUsd = idrUsd,
        biRate = biRate
    )
}

data class MacroIndicator(
    val date: String,
    val ihsg: Double,
    val idrUsd: Double,
    val biRate: Double
)
