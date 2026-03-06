package com.sauter.insights

import com.sauter.insights.domain.model.StockInfo
import com.sauter.insights.domain.repository.StockRepository
import com.sauter.insights.domain.usecase.GetStockQuoteUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class GetStockQuoteUseCaseTest {

    private val repository = mockk<StockRepository>()
    private val useCase = GetStockQuoteUseCase(repository)

    @Test
    fun `should return stock info when repository returns success`() = runTest {
        val stockInfo = StockInfo(symbol = "AAPL", price = 150.0, changePercent = "0.0")
        coEvery { repository.getStockQuote("AAPL") } returns flowOf(Result.success(stockInfo))

        val result = useCase("AAPL").first()

        assertTrue(result.isSuccess)
        assertEquals(stockInfo, result.getOrNull())
    }

    @Test
    fun `should return failure when repository returns failure`() = runTest {
        val exception = Exception("Network error")
        coEvery { repository.getStockQuote("AAPL") } returns flowOf(Result.failure(exception))

        val result = useCase("AAPL").first()

        assertTrue(result.isFailure)
        assertEquals(exception.message, result.exceptionOrNull()?.message)
    }
}