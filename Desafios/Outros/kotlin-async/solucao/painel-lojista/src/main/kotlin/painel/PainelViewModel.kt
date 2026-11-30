package painel

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.collections.emptyList
import kotlin.time.Duration.Companion.milliseconds

/**
 * Painel do lojista: mostra a loja, os pedidos do dia, as avaliações,
 * as métricas e um contador de pedidos chegando ao vivo.
 *
 * Este código compila e "funciona" no caminho feliz, mas os usuários
 * estão reclamando. Leia o enunciado do desafio e corrija-o.
 */
class PainelViewModel(
    private val api: LojaApi,
    private val dispatchers: AppDispatchers = AppDispatchers(),
    private val timeoutPedidosMs: Long = 3_000,
) {
    /** Equivalente ao viewModelScope: cancelado em [fechar]. */
    private val scope = CoroutineScope(SupervisorJob() + dispatchers.main)

    private val _estado = MutableStateFlow<PainelState>(PainelState.Carregando)
    val estado: StateFlow<PainelState> = _estado.asStateFlow()

    /** Mensagens únicas para mostrar em um Snackbar. */
    private val _mensagem = MutableSharedFlow<String?>(0)
    val mensagens: Flow<String> = _mensagem.filterNotNull()

    /** Quantos pedidos novos chegaram desde que a tela abriu. */
    val pedidosAoVivo: Flow<Int> = api.novosPedidos()
        .runningFold(0) { total, _ -> total + 1 }
        .stateIn(
            scope = scope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0
        )

    @OptIn(DelicateCoroutinesApi::class)
    fun carregar() = scope.launch {
        try {
            supervisorScope {
                val loja = async { api.buscarLoja() }
                val pedidos = async { api.buscarPedidos() }
                val avaliacoes = async { api.buscarAvaliacoes() }

                val listaAvaliacoes = try {
                    avaliacoes.await()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    _mensagem.emit("Avaliações indisponíveis no momento")
                    emptyList()
                }

                var listaPedidos = try {
                    withTimeout(400.milliseconds) {
                        pedidos.await()
                    }
                } catch (e: TimeoutCancellationException) {
                    _estado.value = PainelState.Erro( "Tempo esgotado...")
                    emptyList()
                }

                val metricas = withContext(dispatchers.default) {
                    calcularMetricas(listaPedidos)
                }

                _estado.value = PainelState.Pronto(
                    loja.await(),
                    listaPedidos,
                    listaAvaliacoes,
                    metricas
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _estado.value = PainelState.Erro(e.message ?: "Erro desconhecido")
        }
    }

    /** Chamado quando o usuário sai da tela (equivale ao onCleared do ViewModel). */
    fun fechar() {
        scope.cancel()
    }
}
