# Desafio: Painel do Lojista com Coroutines

Projeto Kotlin puro (JVM). Não precisa de Android nem de emulador.

## Como rodar

1. No IntelliJ IDEA: **File > Open** e escolha a pasta que contém o `build.gradle.kts`
   (atenção: ao descompactar, às vezes fica `painel-lojista/painel-lojista/` — abra a de dentro).
2. Aguarde o Gradle sincronizar. Se aparecer o aviso "Gradle build scripts found", clique em **Load Gradle Project**.
3. No topo da janela, escolha a configuração **Verificador** e clique em ▶.
   (Ou abra `Verificador.kt` e clique no ▶ ao lado de `fun main`.)
4. Para verificar só uma missão: **Run > Edit Configurations > Verificador**, campo *Run*: `run --args="3"`.

Se aparecer "No main class specified", o projeto não foi carregado como Gradle: veja o passo 1 e 2.

Pelo terminal: `./gradlew run` (todas) ou `./gradlew run --args="3"` (só a 3).

## O que você pode alterar

- `PainelViewModel.kt` — onde está a maior parte do trabalho
- `Metricas.kt` — só a função `calcularMetricas`

Não altere `FakeLojaApi`, `AppDispatchers` nem o `Verificador.kt`: o verificador depende deles.

O enunciado completo, com as 7 missões e o modelo de relatório, está no documento do desafio.
