# Catálogo de recursos da Fase 4

## Imagens

Os arquivos ficam em `core/assets/imagens` e são carregados pelo enum `Imagem`.

| Recurso | Uso | Origem/formato |
| --- | --- | --- |
| `fundo-estrelado-isabela.png` | Fundo das telas | Céu estrelado enviado pela autora, mantido na proporção 16:9 |
| `terreno-isabela.png` | Textura das células do mapa | Textura de solo enviada pela autora |
| `nave-jogadora-isabela.png` | Nave controlada | Recorte do atlas de naves enviado pela autora; PNG transparente, 48 × 48 |
| `inimigo-isabela.png` | Inimigo | Disco voador enviado pela autora; fundo removido, PNG 48 × 48 |
| `asteroide-isabela.png` | Obstáculo | Asteroide enviado pela autora; fundo removido, PNG 48 × 48 |
| `passageiro-astronauta-1-isabela.png`, `-2-`, `-3-` | Passageiros nas três classes | Três poses recortadas do atlas de astronautas enviado pela autora, PNG transparente 48 × 48 |
| `passageiro-astronauta-4-isabela.png` | Pose adicional | Quarta pose do mesmo atlas, preservada para uso futuro |
| `propulsor.png`, `base.png` | Propulsão e plataforma de pouso | Sprites gerados localmente; 4 quadros horizontais cada |
| `passageiro_*.png`, `desconhecido.png` | Personagens e estado desconhecido | Sprites gerados localmente, 48 × 48 |
| `explosao.png`, `brilho.png` | Efeitos visuais disponíveis | Faixas geradas localmente, 6 e 5 quadros |
| `icone_*.png` | Vidas e lugares de passageiros no HUD | Ícones gerados localmente, 24 × 24 |

O atlas original recebido foi mantido em `naves-isabela.png`. Os arquivos fornecidos foram copiados para esta pasta; os originais do computador da autora não são necessários para compilar ou executar.

## Áudio

Os WAVs em `core/assets/sons` são gerados localmente por `tools/GeradorDeAssets.java`: movimento, seleção, embarque, entrega, colisão, vitória, derrota e música. O carregamento é feito uma vez no início e os recursos são liberados ao encerrar o jogo.

## Regerar os recursos auxiliares

Na raiz desta fase, com JDK 17:

```powershell
java tools/GeradorDeAssets.java
```

O gerador recria os assets genéricos de referência. Os sprites personalizados terminados em `-isabela` e a nave `nave-jogadora-isabela.png` são arquivos separados e permanecem intactos.
