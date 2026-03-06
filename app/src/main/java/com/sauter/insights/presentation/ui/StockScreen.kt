package com.sauter.insights.presentation.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sauter.insights.presentation.StockViewModel
import com.sauter.insights.presentation.UiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockScreen(viewModel: StockViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    var symbol by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Sauter Insights", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Busca
            OutlinedTextField(
                value = symbol,
                onValueChange = { symbol = it.uppercase() },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Ticker (ex: AAPL)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (symbol.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear",
                            modifier = Modifier
                                .clickable { symbol = "" }
                                .padding(4.dp)
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (symbol.isNotBlank()) {
                        viewModel.loadStock(symbol.trim())
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar("Digite um ticker válido")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Buscar cotação", color = MaterialTheme.colorScheme.onPrimary)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Conteúdo principal
            when (state) {
                UiState.Idle -> {
                    Text("Digite um ticker e pressione Buscar", color = MaterialTheme.colorScheme.onBackground)
                }
                UiState.Loading -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Buscando...", color = MaterialTheme.colorScheme.onBackground)
                    }
                }
                is UiState.Success -> {
                    val stock = (state as UiState.Success).stock
                    val change = (stock.changePercent.toDoubleOrNull() ?: 0.0)
                    StockResultCard(stockSymbol = stock.symbol, price = stock.price, changePercent = change)
                }
                is UiState.Error -> {
                    val err = (state as UiState.Error).message
                    LaunchedEffect(err) {
                        snackbarHostState.showSnackbar("Erro: $err")
                    }
                    Text("Erro: $err", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun StockResultCard(stockSymbol: String, price: Double, changePercent: Double) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stockSymbol,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Cotação atual",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$${"%.4f".format(price)}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                ChangeText(changePercent = changePercent)
            }
        }
    }
}

@Composable
private fun ChangeText(changePercent: Double) {
    val isPositive = changePercent >= 0.0
    val color = if (isPositive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
    Text(
        text = "${if (isPositive) "+" else ""}${"%.2f".format(changePercent)}%",
        style = MaterialTheme.typography.bodyMedium,
        color = color,
        fontWeight = FontWeight.Medium
    )
}