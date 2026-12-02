# Fase 4 — Interface gráfica

Evolução da Fase 3 com arte em sprites, fundo espacial, HUD e áudio. As regras por turnos, pontuação e ranking continuam reaproveitando o domínio da Fase 2.

## Executar

Requer JDK 17. Na pasta desta fase:

```powershell
.\gradlew.bat clean build
.\gradlew.bat :lwjgl3:run --console=plain
```

Para repetir o mesmo cenário e iniciar sem áudio:

```powershell
.\gradlew.bat "-Dmissaomarte.semente=4" "-Dmissaomarte.semaudio=true" :lwjgl3:run --console=plain
```

Use `-Dmissaomarte.semente=<número>` para escolher outra semente e `-Dmissaomarte.semaudio=true` para silenciar música e efeitos. A tecla `M` alterna o áudio durante o jogo.

## Controles

- Menu: `1` nova partida, `2` ranking, `3` limpar ranking, `4` sair; `M` alterna o áudio.
- Nova partida: digite o nome, use as setas para escolher a dificuldade, `Enter` inicia e `Esc` retorna.
- Partida: `W/A/S/D` ou setas movem e orientam a nave, `E` ou `C` embarcam, `Q` ou `Esc` abortam; `M` alterna o áudio.
- Fim: `Enter` abre o ranking após vitória ou volta ao menu após derrota.

## Recursos visuais e sonoros

- Fundo espacial estrelado, textura do solo, nave, disco voador, astronautas passageiros e asteroide derivados das imagens fornecidas para o projeto, com remoção do fundo nos sprites que precisavam de transparência e redimensionamento para o jogo.
- Base, demais passageiros, ícones do HUD, efeitos de brilho e explosão gerados localmente pelo projeto.
- Efeitos de movimento, seleção, embarque, entrega, colisão, vitória e derrota, mais música em loop. O áudio pode ser desativado pela opção de execução ou tecla `M`.
- O jogo mantém animação leve na propulsão e na base; os demais elementos ficam estáticos.
- O mapa usa o céu estrelado por trás da grade espacial, sem o piso avermelhado anterior.

## Estrutura

- `core`: regras reaproveitadas, telas, recursos e assets.
- `lwjgl3`: inicializador desktop.
- `tools/GeradorDeAssets.java`: gera os sprites e arquivos WAV auxiliares.
- `docs`: decisões e catálogo de recursos desta fase.

O ranking fica em `ranking.json` na pasta da fase. Arquivos de build e dados locais do ranking são ignorados pelo Git.
