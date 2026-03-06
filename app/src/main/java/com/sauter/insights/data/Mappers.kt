package com.sauter.insights.data

import com.sauter.insights.data.local.StockEntity
import com.sauter.insights.data.remote.StockDto
import com.sauter.insights.domain.model.StockInfo

// DTO -> Entity
fun StockDto.toEntity(): StockEntity {
    return StockEntity(
        symbol = symbol,
        price = price ?: "0",                // StockDto hoje não é nulo, mas deixamos seguro
        change = "0",                        // seu DTO atual não tem 'change' -> fallback
        changePercent = changePercent ?: "0%",
        lastUpdated = System.currentTimeMillis()
    )
}

// Entity -> Domain
fun StockEntity.toDomain(): StockInfo {
    return StockInfo(
        symbol = symbol,
        price = price.toDoubleOrNull() ?: 0.0,
        changePercent = changePercent
    )
}

// Domain -> Entity (útil para salvar no DB)
fun StockInfo.toEntity(): StockEntity {
    return StockEntity(
        symbol = symbol,
        price = price.toString(),
        change = "0",
        changePercent = changePercent,
        lastUpdated = System.currentTimeMillis()
    )
}