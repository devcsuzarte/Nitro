package painel

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlin.math.cos
import kotlin.math.sin

private const val ITERACOES_POR_PEDIDO = 400_000
private const val LIMITE_RISCO = 0.9

/**
 * Calcula as métricas do painel. Para cada pedido roda um
 * "modelo antifraude" caro: com 200 pedidos leva alguns segundos.
 */
suspend fun calcularMetricas(pedidos: List<Pedido>): Metricas {
    var suspeitos = 0
    for (pedido in pedidos) {
        currentCoroutineContext().ensureActive()
        if (pontuarRisco(pedido) > LIMITE_RISCO) suspeitos++
    }
    val faturamento = pedidos.sumOf { it.valor }
    val ticketMedio = if (pedidos.isEmpty()) 0.0 else faturamento / pedidos.size
    return Metricas(faturamento, ticketMedio, suspeitos)
}

private fun pontuarRisco(pedido: Pedido): Double {
    var x = pedido.valor
    repeat(ITERACOES_POR_PEDIDO) { x = sin(x) * 0.5 + cos(x) * 0.5 }
    return (x + 1) / 2
}
