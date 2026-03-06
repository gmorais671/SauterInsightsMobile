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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

class StockRepositoryImpl @Inject constructor(
    private val api: AlphaVantageApi,
    private val dao: StockDao,
    private val ioDispatcher: CoroutineDispatcher
) : StockRepository {

    override fun getStockQuote(symbol: String): Flow<Result<StockInfo>> = flow {

        Log.d("Repo", ">>> INICIANDO BUSCA: $symbol")

        // 1) Tenta obter da API
        val apiDto: StockDto? = try {
            withContext(ioDispatcher) {

                Log.d("Repo", "Chamando API AlphaVantage...")

                val response = api.getStockQuote(symbol, "WMFFWO5BZS84XYZR")
                response.quote
            }
        } catch (t: Throwable) {
            Log.e("Repo", "FALHA NA API: ${t.message}")

            // Depois de inserir no DB e antes de emitir:
            FirebaseCrashlytics.getInstance().setCustomKey("erro_origem", "api")
            null
        }

        if (apiDto != null) {

            Log.d("Repo", "API -> symbol=${apiDto.symbol}, price=${apiDto.price}")

            try {
                val entity = apiDto.toEntity()
                withContext(ioDispatcher) {
                    dao.insertStock(entity)
                    Log.d("Repo", "Dados salvos no Room com sucesso")
                }
                emit(Result.success(entity.toDomain()))
                return@flow
            } catch (e: Exception) {

                // Antes de emitir success do cache
                FirebaseCrashlytics.getInstance().setCustomKey("erro_origem", "cache")
            }
        }

        // 2) Tenta retornar do cache (Room)
        Log.w("Repo", "API falhou ou nula. Tentando buscar no CACHE (Room)...")
        try {
            val cached = withContext(ioDispatcher) {
                dao.getStockBySymbol(symbol).first()
            }
            if (cached != null) {

                Log.i("Repo", "SUCESSO CACHE: Recuperado do banco local")

                emit(Result.success(cached.toDomain()))
            } else {

                Log.e("Repo", "ERRO FINAL: Sem internet e sem cache para $symbol")

                FirebaseCrashlytics.getInstance().apply {
                    setCustomKey("ticker_buscado", symbol)
                    setCustomKey("erro_origem", "no_cache_no_network")
                    log("Sem internet e sem cache para $symbol")
                    recordException(Exception("Sem internet e sem cache para $symbol"))
                }

                emit(Result.failure(Exception("Não foi possível obter cotação (sem internet e sem cache)")))
            }
        } catch (e: Throwable) {

            Log.e("Repo", "CRASH NO FLOW: ${e.message}")

            emit(Result.failure(e))
        }
    }.catch { e ->
        // 1. Log local para você ver no Android Studio
        Log.e("Repo", "Erro capturado no Flow: ${e.message}")

        // 2. Enviar para o Firebase Crashlytics (sem dar crash no app)
        val crashlytics = FirebaseCrashlytics.getInstance()
        crashlytics.setCustomKey("ticker_buscado", symbol) // Adiciona contexto ao erro
        crashlytics.log("Falha na busca de cotação - Possível falta de internet")
        crashlytics.recordException(e) // Isso envia o erro como "Non-fatal"

        // 3. Repassar o erro para a UI tratar (mostrar mensagem pro usuário)
        emit(Result.failure(e))
    }
}