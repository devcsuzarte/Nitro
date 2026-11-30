package painel

data class Loja(val nome: String)

data class Pedido(val id: Int, val valor: Double)

data class Avaliacao(val nota: Int, val comentario: String)

data class Metricas(
    val faturamento: Double,
    val ticketMedio: Double,
    val pedidosSuspeitos: Int,
)

sealed interface PainelState {
    data object Carregando : PainelState

    data class Pronto(
        val loja: Loja,
        val pedidos: List<Pedido>,
        val avaliacoes: List<Avaliacao>,
        val metricas: Metricas,
    ) : PainelState

    data class Erro(val mensagem: String) : PainelState
}
