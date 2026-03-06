package com.sauter.insights.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sauter.insights.domain.model.StockInfo
import com.sauter.insights.domain.usecase.GetStockQuoteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StockViewModel @Inject constructor(
    private val getStockQuoteUseCase: GetStockQuoteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun loadStock(symbol: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            getStockQuoteUseCase(symbol)
                .catch { e -> _uiState.value = UiState.Error(e.message ?: "Erro desconhecido") }
                .collect { result ->
                    result.fold(
                        onSuccess = { stock -> _uiState.value = UiState.Success(stock) },
                        onFailure = { e -> _uiState.value = UiState.Error(e.message ?: "Erro na API") }
                    )
                }
        }
    }
}

sealed interface UiState {
    object Idle : UiState
    object Loading : UiState
    data class Success(val stock: StockInfo) : UiState
    data class Error(val message: String) : UiState
}