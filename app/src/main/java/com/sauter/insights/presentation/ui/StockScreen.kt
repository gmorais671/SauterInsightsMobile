package com.sauter.insights.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sauter.insights.presentation.StockViewModel
import com.sauter.insights.presentation.UiState

@Composable
fun StockScreen(viewModel: StockViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    var symbol by remember { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = symbol,
                onValueChange = { symbol = it },
                label = { Text("Ticker (ex: AAPL)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { if (symbol.isNotBlank()) viewModel.loadStock(symbol.trim()) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Buscar cotação")
            }

            Spacer(modifier = Modifier.height(24.dp))

            when (state) {
                UiState.Idle -> Text("Digite um ticker e pressione Buscar")
                UiState.Loading -> CircularProgressIndicator()
                is UiState.Success -> {
                    val stock = (state as UiState.Success).stock
                    Text("Symbol: ${stock.symbol}")
                    Text("Price: ${stock.price}")
                    Text("Change: ${stock.changePercent}")
                }
                is UiState.Error -> Text("Erro: ${(state as UiState.Error).message}")
            }
        }
    }
}