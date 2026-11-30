package painel

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import java.util.concurrent.Executors

/**
 * Os Dispatchers do app, injetados para facilitar testes.
 *
 * Como este projeto roda na JVM (sem Android), a "thread principal"
 * é simulada por uma única thread chamada "main-ui".
 */
class AppDispatchers(
    val main: CoroutineDispatcher = Executors.newSingleThreadExecutor { r ->
        Thread(r, "main-ui").apply { isDaemon = true }
    }.asCoroutineDispatcher(),
    val io: CoroutineDispatcher = Dispatchers.IO,
    val default: CoroutineDispatcher = Dispatchers.Default,
)
