# Arte da Fase 7

- `cliente/core/assets/imagens/fundo-marte-ia.png`: fundo original em pixel art, gerado por IA para este projeto. O arquivo não contém texto nem elementos de interface e é usado como fundo comum das telas.
- `cliente/core/assets/fontes/IBMPlexSans.ttf`: IBM Plex Sans distribuída sob a SIL Open Font License; o texto integral da licença acompanha a fonte em `cliente/core/assets/fontes/OFL-IBM-Plex-Sans.txt`.
- Nave, asteroide, inimigo e os três quadros disponíveis do passageiro astronauta usam os sprites já fornecidos pela equipe na Fase 6 (`*-isabela.png`), preservados em arquivos próprios para não serem sobrescritos pelo gerador procedural.
- O perseguidor usa a mesma arte do inimigo e se distingue pelo comportamento de movimento; a faixa mantém dois quadros para seguir o contrato de animação existente. Explosão, brilho, propulsor, base e HUD continuam no formato e nas dimensões declaradas em `Imagem.java`.

Ao substituir qualquer sprite, mantenha o nome do arquivo e as dimensões/quadro registrados em `Imagem.java`, ou atualize o catálogo e os testes juntos. Registre a origem e a licença de qualquer imagem externa adicionada ao projeto.
