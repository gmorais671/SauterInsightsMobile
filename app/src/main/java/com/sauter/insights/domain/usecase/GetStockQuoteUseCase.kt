package com.sauter.insights.domain.usecase

import com.sauter.insights.domain.model.StockInfo
import com.sauter.insights.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import kotlin.Result

class GetStockQuoteUseCase @Inject constructor(
    private val repository: StockRepository
) {
    operator fun invoke(symbol: String): Flow<Result<StockInfo>> =
        repository.getStockQuote(symbol)
}