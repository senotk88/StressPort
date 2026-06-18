package com.example.data.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class YahooChartResponse(
    @Json(name = "chart") val chart: YahooChartData?
)

@JsonClass(generateAdapter = true)
data class YahooChartData(
    @Json(name = "result") val result: List<YahooResult>?
)

@JsonClass(generateAdapter = true)
data class YahooResult(
    @Json(name = "meta") val meta: YahooMeta?,
    @Json(name = "indicators") val indicators: YahooIndicators?
)

@JsonClass(generateAdapter = true)
data class YahooMeta(
    @Json(name = "symbol") val symbol: String?,
    @Json(name = "regularMarketPrice") val regularMarketPrice: Double?,
    @Json(name = "chartPreviousClose") val chartPreviousClose: Double?
)

@JsonClass(generateAdapter = true)
data class YahooIndicators(
    @Json(name = "quote") val quote: List<YahooQuote>?
)

@JsonClass(generateAdapter = true)
data class YahooQuote(
    @Json(name = "close") val close: List<Double?>?
)
