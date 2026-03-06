package com.sauter.insights.data.remote

import com.google.gson.annotations.SerializedName

data class StockDto(
    @SerializedName("01. symbol") val symbol: String,
    @SerializedName("05. price") val price: String,
    @SerializedName("10. change percent") val changePercent: String
)