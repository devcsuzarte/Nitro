package painel

import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger

interface LojaApi {
    suspend fun buscarLoja(): Loja
    suspend fun buscarPedidos(): List<Pedido>
    suspend fun buscarAvaliacoes(): List<Avaliacao>

    /** Fluxo FRIO: cada coleta abre uma nova conexão e emite um pedido a cada [FakeLojaApi.latenciaMs]. */
    fun novosPedidos(): Flow<Pedido>
}

/**
 * API falsa com latência simulada. Não altere esta classe:
 * o verificador usa os contadores abaixo para avaliar sua solução.
 */
class FakeLojaApi(
    val latenciaMs: Long = 1_000,
    val quantidadePedidos: Int = 200,
    val avaliacoesFalham: Boolean = false,
    val pedidosTravam: Boolean = false,
) : LojaApi {

    /** Quantas chamadas chegaram ao fim (não foram canceladas). */
    val chamadasConcluidas = AtomicInteger(0)

    /** Quantas vezes o fluxo de novos pedidos foi iniciado. */
    val conexoesAoVivo = AtomicInteger(0)

    override suspend fun buscarLoja(): Loja {
        delay(latenciaMs)
        chamadasConcluidas.incrementAndGet()
        return Loja("Café da Bahia")
    }

    override suspend fun buscarPedidos(): List<Pedido> {
        if (pedidosTravam) awaitCancellation() // o servidor nunca responde
        delay(latenciaMs)
        chamadasConcluidas.incrementAndGet()
        return List(quantidadePedidos) { Pedido(id = it, valor = 20.0 + it % 50) }
    }

    override suspend fun buscarAvaliacoes(): List<Avaliacao> {
        delay(latenciaMs)
        if (avaliacoesFalham) throw IOException("Serviço de avaliações fora do ar")
        chamadasConcluidas.incrementAndGet()
        return listOf(Avaliacao(5, "Ótimo café"), Avaliacao(4, "Entrega rápida"))
    }

    override fun novosPedidos(): Flow<Pedido> = flow {
        conexoesAoVivo.incrementAndGet()
        var id = 10_000
        while (true) {
            delay(latenciaMs)
            emit(Pedido(id++, 35.0))
        }
    }
}
