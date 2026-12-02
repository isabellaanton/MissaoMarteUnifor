# Decisões da Fase 4

## Continuidade

A Fase 4 é um projeto Gradle separado no mesmo nível das Fases 0 a 7. Ela reaproveita o domínio e a persistência já usados na Fase 3; as regras por turnos continuam em `Partida` e `Missao`.

## Interface

- O fundo espacial, o solo e os sprites personalizados ficam em `core/assets/imagens`, carregados por `Recursos` usando `AssetManager`. O fundo mantém sua proporção original de 16:9.
- Os três tipos de passageiro usam poses diferentes dos astronautas enviados pela autora.
- O mapa mantém a grade e as posições do jogo por turnos, mas desenha texturas e sprites no lugar dos blocos e letras.
- O HUD mostra vidas e lugares disponíveis com ícones, mantendo também pontuação, dificuldade, movimentos e mensagens.
- As animações são limitadas à propulsão, ao pulso da base e a um breve efeito de colisão.
- A nave e a propulsão acompanham a última direção de movimento; o piso vermelho foi removido para deixar o céu estrelado aparecer no mapa.
- Os efeitos sonoros e a música são gerados localmente pelo projeto. A opção `missaomarte.semaudio` e a tecla `M` controlam o silêncio.

## Execução reproduzível

O launcher aceita a semente `missaomarte.semente`; com um valor fixo, a geração aleatória usa a mesma sequência. O Gradle encaminha essas opções para a aplicação desktop. A janela requer suporte a OpenGL.

## Recursos e proveniência

As imagens fornecidas pela autora foram processadas para o tamanho de célula e transparência necessários ao jogo. Os sprites complementares, os ícones do HUD e os sons são gerados localmente. O [catálogo de recursos](recursos-visuais-e-audio.md) registra nomes, dimensões e origem.
