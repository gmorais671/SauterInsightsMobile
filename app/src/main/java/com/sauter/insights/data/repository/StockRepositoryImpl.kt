package com.sauter.insights.data.repository

import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.sauter.insights.data.local.StockDao
import com.sauter.insights.data.toDomain
import com.sauter.insights.data.toEntity
import com.sauter.insights.data.remote.AlphaVantageApi
import com.sauter.insights.data.remote.StockDto
import com.sauter.insights.domain.model.StockInfo
import com.sauter.insights.domain.repository.StockRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import javax.inject.Inject

class StockRepositoryImpl @Inject constructor(
    private val api: AlphaVantageApi,
    private val dao: StockDao,
    private val ioDispatcher: CoroutineDispatcher
) : StockRepository {

    override fun getStockQuote(symbol: String): Flow<Result<StockInfo>> = flow {
        val crashlytics = FirebaseCrashlytics.getInstance()

        Log.d("Repo", ">>> INICIANDO BUSCA: $symbol")

        // 1) Tenta obter da API
        val apiDto: StockDto? = try {
            withContext(ioDispatcher) {
                Log.d("Repo", "Chamando API AlphaVantage...")
                val response = api.getStockQuote(symbol, "WMFFWO5BZS84XYZR")
                response.quote
            }
        } catch (t: Throwable) {
            // Reporta non-fatal e segue para tentar o cache
            Log.e("Repo", "FALHA NA API: ${t.message}", t)
            crashlytics.setCustomKey("ticker_buscado", symbol)
            crashlytics.setCustomKey("erro_origem", "api")
            crashlytics.log("Falha na chamada API para $symbol: ${t.message}")
            crashlytics.recordException(t)
            null
        }

        // Se a API retornou dados, tenta salvar e emitir
        if (apiDto != null) {
            try {
                Log.d("Repo", "API -> symbol=${apiDto.symbol}, price=${apiDto.price}")

                val entity = apiDto.toEntity()
                withContext(ioDispatcher) {
                    dao.insertStock(entity)
                }

                Log.d("Repo", "Dados salvos no Room com sucesso")
                emit(Result.success(entity.toDomain()))
                return@flow
            } catch (e: Throwable) {
                // Falha ao salvar em DB — reportamos e tentamos continuar para buscar cache (ou emitir failure)
                Log.e("Repo", "FALHA AO SALVAR NO DB: ${e.message}", e)
                crashlytics.setCustomKey("ticker_buscado", symbol)
                crashlytics.setCustomKey("erro_origem", "db_insert")
                crashlytics.log("Falha ao inserir $symbol no DB: ${e.message}")
                crashlytics.recordException(e)
                // Não return; vamos tentar recuperar do cache em seguida
            }
        }

        // 2) Tenta retornar do cache (Room)
        Log.w("Repo", "API falhou ou nula. Tentando buscar no CACHE (Room)...")
        try {
            val cached = withContext(ioDispatcher) {
                // usa firstOrNull para evitar NoSuchElementException caso o Flow não emita
                dao.getStockBySymbol(symbol).firstOrNull()
            }

            if (cached != null) {
                Log.i("Repo", "SUCESSO CACHE: Recuperado do banco local")
                emit(Result.success(cached.toDomain()))
            } else {
                Log.e("Repo", "ERRO FINAL: Sem internet e sem cache para $symbol")
                crashlytics.setCustomKey("ticker_buscado", symbol)
                crashlytics.setCustomKey("erro_origem", "no_cache_no_network")
                crashlytics.log("Sem internet e sem cache para $symbol")
                crashlytics.recordException(Exception("Sem internet e sem cache para $symbol"))
                emit(Result.failure(Exception("Não foi possível obter cotação (sem internet e sem cache)")))
            }
        } catch (e: Throwable) {
            // Erro ao ler do cache — reporta e repassa para UI
            Log.e("Repo", "ERRO AO LER CACHE: ${e.message}", e)
            crashlytics.setCustomKey("ticker_buscado", symbol)
            crashlytics.setCustomKey("erro_origem", "cache_read")
            crashlytics.log("Erro ao ler cache para $symbol: ${e.message}")
            crashlytics.recordException(e)
            emit(Result.failure(e))
        }
    }.catch { e ->
        // Fallback geral: reporta e repassa
        Log.e("Repo", "Erro capturado no Flow: ${e.message}", e)
        val crashlytics = FirebaseCrashlytics.getInstance()
        crashlytics.setCustomKey("ticker_buscado", symbol)
        crashlytics.log("Falha inesperada na busca de cotação para $symbol")
        crashlytics.recordException(e)
        emit(Result.failure(e))
    }
}