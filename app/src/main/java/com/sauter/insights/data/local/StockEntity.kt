package com.sauter.insights.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stocks")
data class StockEntity(
    @PrimaryKey val symbol: String,
    val price: String,
    val change: String,
    val changePercent: String,
    val lastUpdated: Long = System.currentTimeMillis()
)