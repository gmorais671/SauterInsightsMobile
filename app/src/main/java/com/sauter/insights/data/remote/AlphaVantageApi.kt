package com.sauter.insights.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

interface AlphaVantageApi {
    @GET("query?function=GLOBAL_QUOTE")
    suspend fun getStockQuote(
        @Query("symbol") symbol: String,
        @Query("apikey") apiKey: String
    ): StockResponseDto // Precisaremos de um wrapper para o JSON da Alpha Vantage
}

data class StockResponseDto(
    @SerializedName("Global Quote") val quote: StockDto?
)