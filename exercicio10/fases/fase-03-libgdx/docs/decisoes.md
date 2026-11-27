# Decisoes da Fase 3

## Origem e destino

A Fase 2 usa um projeto Gradle de modulo unico, pacote `br.unifor.missaomarte` e apresentacao no console. A Fase 3 e um projeto independente de dois modulos: `core` contem regras, persistencia e apresentacao grafica; `lwjgl3` inicia a janela desktop.

A pasta de referencia tem uma implementacao em outros pacotes e com classes nomeadas de outra forma. Para manter continuidade com este repositorio, foram copiadas as pastas `dominio`, `aplicacao` e `infraestrutura` da Fase 2, sem alterar seus arquivos, e a camada grafica foi escrita para chamar as mesmas classes de dominio.

## Arquitetura

- `MissaoMarteGame` cria e compartilha `SpriteBatch`, `ShapeRenderer`, fonte, camera e viewport.
- `Lwjgl3Launcher` cria o repositorio de ranking e o gerador aleatorio e abre a janela 800 x 600.
- `MenuScreen`, `NovaPartidaScreen`, `GameScreen` e `RankingScreen` controlam a navegacao.
- `TecladoParaComando` traduz teclas para `Comando`; tecla desconhecida nao consome turno.
- `MapaGeometria` inverte o eixo vertical da grade para desenhar no sistema de coordenadas do libGDX.
- O turno, pontuacao, colisao, embarque e vitoria continuam em `Partida` e `Missao`, copiados da fase anterior.

## Configuracao

A versao libGDX fica centralizada em `build.gradle` (1.12.1). `core` depende da API `gdx`; `lwjgl3` depende de `core`, do backend desktop e das bibliotecas nativas. O projeto usa Java 17 e o wrapper Gradle 8.7.

## Limites desta entrega

Esta etapa usa formas e a fonte padrao. Sprites, sons, animacoes e HUD mais elaborado pertencem a fase seguinte. A janela desktop requer suporte a OpenGL. O ranking permanece no arquivo local desta fase.
