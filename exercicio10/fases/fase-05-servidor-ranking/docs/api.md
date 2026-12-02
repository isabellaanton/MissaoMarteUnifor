# API da Fase 5

Base local: http://127.0.0.1:8080. Os erros seguem o formato Problem Detail.

| Método e rota | Acesso | Descrição |
| --- | --- | --- |
| POST /api/usuarios | Público | Cadastra {"nome":"Piloto","senha":"senha-com-8-caracteres"}. |
| POST /api/auth/login | Público | Autentica e devolve token Bearer e dados públicos da conta. |
| GET /api/saude | Público | Verifica se a API está disponível. |
| POST /api/partidas | Bearer | Registra dificuldade, resultado, pontuação, duração, movimentos e passageiros resgatados; a conta vem do token. |
| GET /api/partidas/minhas?pagina=0&tamanho=20 | Bearer | Lista somente o histórico da conta autenticada. Tamanho permitido: 1–50. |
| GET /api/ranking | Bearer | Exibe até dez vitórias com pontuação positiva, usando a melhor vitória de cada conta. |

Para partidas e histórico, envie Authorization: Bearer <token>. Cadastro exige nome de 3–20 caracteres (letras ASCII, números, _ ou -) e senha de 8–72 caracteres/bytes, com hash BCrypt no banco. O nome não diferencia maiúsculas e minúsculas para unicidade.

## Decisões de segurança

- JWT HS256 com validade de duas horas; configure MISSAOMARTE_JWT_SEGREDO com pelo menos 32 bytes UTF-8.
- Sessões HTTP e login por formulário ficam desativados. A API escuta apenas em 127.0.0.1 por padrão.
- O cliente não pode escolher o usuário ao registrar partidas: o servidor usa o identificador do token.
- A senha não aparece nos DTOs de resposta.
- A API valida limites dos campos, mas não reexecuta a simulação do jogo para conferir pontuação.
