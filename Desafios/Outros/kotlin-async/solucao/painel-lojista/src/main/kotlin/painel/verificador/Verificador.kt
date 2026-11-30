package painel.verificador

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import painel.AppDispatchers
import painel.FakeLojaApi
import painel.PainelState
import painel.PainelViewModel
import painel.Pedido
import painel.calcularMetricas
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.system.exitProcess
import kotlin.system.measureTimeMillis

/*
 * VERIFICADOR DO DESAFIO — não altere este arquivo.
 *
 * Rode a função main (botão ▶ ao lado dela no IntelliJ).
 * Para verificar só uma missão, passe o número como argumento
 * (Run > Edit Configurations > Program arguments: 3).
 */

private const val PEDIDOS_PESADOS = 200

private class Falha(mensagem: String) : Exception(mensagem)

private fun exigir(condicao: Boolean, mensagem: () -> String) {
    if (!condicao) throw Falha(mensagem())
}

private suspend fun PainelViewModel.esperarFimDoCarregamento(limiteMs: Long): PainelState? =
    withTimeoutOrNull(limiteMs) { estado.first { it !is PainelState.Carregando } }

private class Missao(val numero: Int, val titulo: String, val teste: suspend () -> Unit)

private val missoes = listOf(
    Missao(1, "Paralelismo: carregar em ~1 latência, não 3") {
        val api = FakeLojaApi(latenciaMs = 300, quantidadePedidos = 10)
        val vm = PainelViewModel(api)
        var estado: PainelState? = null
        val tempo = measureTimeMillis {
            vm.carregar()
            estado = vm.esperarFimDoCarregamento(5_000)
        }
        vm.fechar()
        exigir(estado is PainelState.Pronto) { "o painel terminou em $estado em vez de Pronto" }
        exigir(tempo < 700) {
            "carregar() levou $tempo ms. As 3 chamadas de 300 ms são independentes: em paralelo levariam ~300 ms"
        }
    },

    Missao(2, "Ciclo de vida: fechar() cancela tudo, sem virar erro") {
        val api = FakeLojaApi(latenciaMs = 300, quantidadePedidos = 10)
        val vm = PainelViewModel(api)
        vm.carregar()
        delay(100)
        vm.fechar()
        delay(800)
        val concluidas = api.chamadasConcluidas.get()
        exigir(concluidas == 0) {
            "$concluidas chamada(s) terminaram depois de fechar(): a coroutine não pertence ao escopo da tela"
        }
        exigir(vm.estado.value !is PainelState.Erro) {
            "após fechar() o estado virou ${vm.estado.value}: o cancelamento foi capturado como se fosse um erro"
        }
    },

    Missao(3, "Falha parcial: sem avaliações, o painel ainda aparece") {
        val api = FakeLojaApi(latenciaMs = 200, quantidadePedidos = 10, avaliacoesFalham = true)
        val vm = PainelViewModel(api)
        val mensagens = CopyOnWriteArrayList<String>()
        coroutineScope {
            val coletor = launch { vm.mensagens.collect { mensagens += it } }
            delay(50)
            vm.carregar()
            val estado = vm.esperarFimDoCarregamento(5_000)
            delay(100)
            coletor.cancel()
            vm.fechar()
            exigir(estado is PainelState.Pronto) {
                "com as avaliações fora do ar o painel terminou em $estado; loja e pedidos deveriam aparecer"
            }
            exigir((estado as PainelState.Pronto).avaliacoes.isEmpty()) { "as avaliações deveriam vir vazias" }
            exigir(mensagens.isNotEmpty()) {
                "nenhuma mensagem foi publicada em `mensagens` avisando que as avaliações estão indisponíveis"
            }
        }
    },

    Missao(4, "Timeout: pedidos travados viram erro em vez de loading eterno") {
        val api = FakeLojaApi(latenciaMs = 100, quantidadePedidos = 10, pedidosTravam = true)
        val vm = PainelViewModel(api, timeoutPedidosMs = 400)
        vm.carregar()
        val estado = vm.esperarFimDoCarregamento(1_500)
        vm.fechar()
        exigir(estado != null) { "após 1,5 s o painel continuava em Carregando (o timeout configurado é 400 ms)" }
        exigir(estado is PainelState.Erro && estado.mensagem.contains("Tempo esgotado")) {
            "o estado final foi $estado; esperado Erro com a mensagem \"Tempo esgotado...\""
        }
    },

    Missao(5, "CPU pesada: fora da thread principal e cancelável") {
        // (a) A thread principal precisa continuar respondendo durante o cálculo
        val dispatchers = AppDispatchers()
        val api = FakeLojaApi(latenciaMs = 50, quantidadePedidos = PEDIDOS_PESADOS)
        val vm = PainelViewModel(api, dispatchers)
        vm.carregar()
        var maiorPausa = 0L
        while (vm.estado.value is PainelState.Carregando) {
            val pausa = measureTimeMillis { withContext(dispatchers.main) { } }
            maiorPausa = maxOf(maiorPausa, pausa)
            delay(20)
        }
        vm.fechar()
        exigir(maiorPausa < 250) {
            "a thread principal ficou travada por $maiorPausa ms: o cálculo das métricas está rodando nela"
        }

        // (b) O cálculo precisa parar logo quando é cancelado
        val pedidos = List(PEDIDOS_PESADOS) { Pedido(it, 20.0 + it % 50) }
        coroutineScope {
            val job = launch(Dispatchers.Default) { calcularMetricas(pedidos) }
            delay(100)
            val tempoParaParar = measureTimeMillis { job.cancelAndJoin() }
            exigir(tempoParaParar < 300) {
                "cancelar o cálculo levou $tempoParaParar ms: o loop nunca verifica se foi cancelado"
            }
        }
    },

    Missao(6, "Eventos: a mensagem não reaparece para um novo coletor") {
        val api = FakeLojaApi(latenciaMs = 100, quantidadePedidos = 10, avaliacoesFalham = true)
        val vm = PainelViewModel(api)
        coroutineScope {
            val primeira = async { withTimeoutOrNull(3_000) { vm.mensagens.first() } }
            delay(50)
            vm.carregar()
            exigir(primeira.await() != null) { "nenhuma mensagem chegou (conclua a missão 3 antes)" }
            // Simula a rotação de tela: a UI volta a coletar
            val repetida = withTimeoutOrNull(500) { vm.mensagens.first() }
            vm.fechar()
            exigir(repetida == null) {
                "um novo coletor recebeu de novo \"$repetida\": depois de girar a tela, o Snackbar apareceria outra vez"
            }
        }
    },

    Missao(7, "Fluxo ao vivo: uma conexão compartilhada entre as telas") {
        val api = FakeLojaApi(latenciaMs = 100)
        val vm = PainelViewModel(api)
        coroutineScope {
            val valoresTelaA = CopyOnWriteArrayList<Int>()
            val telaA = launch { vm.pedidosAoVivo.collect { valoresTelaA += it } }
            delay(450)
            val primeiroDaTelaB = withTimeoutOrNull(1_000) { vm.pedidosAoVivo.first() }
            telaA.cancel()
            vm.fechar()
            val conexoes = api.conexoesAoVivo.get()
            exigir(conexoes == 1) {
                "$conexoes conexões ao vivo foram abertas para 2 telas: cada coletor reiniciou o fluxo frio"
            }
            exigir(primeiroDaTelaB != null && primeiroDaTelaB >= 2) {
                "a segunda tela começou em $primeiroDaTelaB em vez do total atual (${valoresTelaA.lastOrNull()})"
            }
        }
    },
)

fun main(args: Array<String>) {
    val filtro = args.firstOrNull()?.toIntOrNull()
    val selecionadas = missoes.filter { filtro == null || it.numero == filtro }
    var concluidas = 0

    runBlocking {
        for (missao in selecionadas) {
            print("Missão ${missao.numero} — ${missao.titulo}: ")
            val erro = try {
                withTimeout(15_000) { missao.teste() }
                null
            } catch (e: Falha) {
                e.message
            } catch (e: TimeoutCancellationException) {
                "o teste não terminou em 15 s"
            } catch (e: Throwable) {
                "${e::class.simpleName}: ${e.message}"
            }
            if (erro == null) {
                concluidas++
                println("✅")
            } else {
                println("❌\n    → $erro")
            }
        }
    }

    println("\n$concluidas/${selecionadas.size} missões concluídas")
    exitProcess(if (concluidas == selecionadas.size) 0 else 1)
}
