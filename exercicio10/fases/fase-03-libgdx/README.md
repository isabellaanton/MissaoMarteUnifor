# Fase 3 - Introducao ao libGDX

Versao grafica por turnos do Missao Marte. A Fase 2 permanece intacta; esta pasta e um projeto separado, no mesmo nivel das outras fases.

## Modulos

- `core`: copia das regras e persistencia da Fase 2, mais telas e adaptadores libGDX.
- `lwjgl3`: launcher desktop.
- `docs`: registro das decisoes desta adaptacao.

## Requisitos e execucao

Requer JDK 17. O Gradle 8.7 e baixado pelo wrapper na primeira execucao; e necessario acesso ao Maven Central para obter libGDX 1.12.1.

```powershell
cd exercicio10\fases\fase-03-libgdx
.\gradlew.bat --version
.\gradlew.bat :lwjgl3:run --console=plain
```

## Controles

- Menu: `1` jogar, `2` ranking, `3` limpar ranking, `4` sair.
- Nova partida: digite o piloto, setas esquerda/direita alteram a dificuldade, `Enter` inicia e `Esc` retorna.
- Partida: `W/A/S/D` ou setas movem, `E` ou `C` embarcam, `Q` ou `Esc` abortam.
- Fim: `Enter` abre o ranking apos vitoria ou volta ao menu apos derrota.

O ranking continua sendo salvo em `ranking.json` na raiz desta fase. A capacidade e as regras de pontuacao permanecem as da Fase 2.
