# Fase 5 — Servidor e ranking global

Esta fase mantém o cliente libGDX em cliente/ e adiciona uma API REST independente em servidor/. O jogo continua disponível como visitante, com ranking local, e oferece cadastro/login para gravar partidas e consultar o ranking global.

## Requisitos

- JDK 17 ou superior.
- Gradle Wrapper incluído em cada projeto. Os comandos abaixo usam PowerShell no Windows.

## Iniciar o servidor

Em um terminal:

    Set-Location "exercicio10\fases\fase-05-servidor-ranking\servidor"
    $env:MISSAOMARTE_JWT_SEGREDO = "troque-por-uma-chave-secreta-com-32-caracteres-ou-mais"
    .\gradlew.bat bootRun

A API fica em http://127.0.0.1:8080. O banco H2 é gravado em servidor/dados/; a pasta é ignorada pelo Git. Para conferir os endpoints, abra http://127.0.0.1:8080/swagger-ui.html.

## Iniciar o cliente

Em outro terminal:

    Set-Location "exercicio10\fases\fase-05-servidor-ranking\cliente"
    .\gradlew.bat build
    .\gradlew.bat :lwjgl3:run --console=plain

O cliente conecta por padrão a http://127.0.0.1:8080. Também aceita as propriedades missaomarte.servidor, missaomarte.semente e missaomarte.semaudio.

## Fluxo de jogo

- Visitante: nova partida, ranking local, limpeza do ranking local e acesso a cadastro/login.
- Conta autenticada: nova partida, ranking global, histórico individual, sair da conta ou encerrar o jogo.
- Ao terminar uma partida autenticada, o cliente envia o resultado ao servidor sem bloquear a interface. Se a conexão falhar, pressione R na tela de resultado para tentar novamente.
- A senha é usada somente no cadastro/login e não fica guardada na sessão do jogo.

## Verificar

    Set-Location "exercicio10\fases\fase-05-servidor-ranking\servidor"
    .\gradlew.bat test
    Set-Location "..\cliente"
    .\gradlew.bat build

Os testes unitários verificam a normalização de nomes, a proteção por hash da senha e a rejeição de nomes duplicados.

## Limitação conhecida

O servidor registra a pontuação enviada pelo cliente, mas não consegue provar que ela foi obtida sem alteração local. O ranking demonstra a arquitetura de cliente/servidor da atividade e não deve ser tratado como competitivo ou antifraude.
