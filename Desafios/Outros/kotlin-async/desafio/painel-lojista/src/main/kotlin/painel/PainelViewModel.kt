package painel

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.launch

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
    private val _mensagem = MutableStateFlow<String?>(null)
    val mensagens: Flow<String> = _mensagem.filterNotNull()

    /** Quantos pedidos novos chegaram desde que a tela abriu. */
    val pedidosAoVivo: Flow<Int> = api.novosPedidos()
        .runningFold(0) { total, _ -> total + 1 }

    @OptIn(DelicateCoroutinesApi::class)
    fun carregar() {
        GlobalScope.launch(dispatchers.main) {
            try {
                val loja = api.buscarLoja()
                val pedidos = api.buscarPedidos()
                val avaliacoes = api.buscarAvaliacoes()
                val metricas = calcularMetricas(pedidos)
                _estado.value = PainelState.Pronto(loja, pedidos, avaliacoes, metricas)
            } catch (e: Exception) {
                _estado.value = PainelState.Erro(e.message ?: "Erro desconhecido")
            }
        }
    }

    /** Chamado quando o usuário sai da tela (equivale ao onCleared do ViewModel). */
    fun fechar() {
        scope.cancel()
    }
}
