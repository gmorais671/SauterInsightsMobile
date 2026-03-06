package com.sauter.insights.domain.repository

import com.sauter.insights.domain.model.StockInfo
import kotlinx.coroutines.flow.Flow

interface StockRepository {
    fun getStockQuote(symbol: String): Flow<Result<StockInfo>>
}