package com.sauter.insights.domain.model

data class StockInfo(
    val symbol: String,
    val price: Double,
    val changePercent: String
)