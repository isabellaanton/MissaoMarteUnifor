# Relatório técnico — Projeto Integrador Missão Marte Unifor

**Equipe:** Isabella Gaspar Anton, Anderson Herculano de Lima e Rafaele Gomes  
**Repositório:** [Missão Marte Unifor](https://github.com/isabellaanton/MissaoMarteUnifor)  
**Escopo:** evolução incremental do jogo, da versão de console às versões gráficas e à melhoria da Fase 7.

## 1. Evolução e arquitetura

O projeto foi desenvolvido em etapas para preservar o comportamento existente enquanto a aplicação ganhava novas capacidades. A versão inicial roda no console e contém as regras da missão. Nas etapas seguintes, o código foi organizado, passou a usar Gradle e recebeu um cliente gráfico em libGDX. Depois foram adicionados o servidor de ranking e o módulo Android. A Fase 7 acrescenta uma opção de jogo em tempo real sem remover o modo clássico por turnos.

A arquitetura separa regras de jogo, aplicação, apresentação e plataforma. As classes de domínio representam os elementos e as regras da missão; a camada de aplicação coordena uma partida e aplica ações. As telas do libGDX recebem entrada e desenham o estado, sem serem responsáveis pelas regras centrais. Isso mantém as regras testáveis sem abrir uma janela ou depender de OpenGL.

O cliente compartilha o módulo `core` entre desktop e Android. Os módulos de plataforma cuidam da inicialização e da entrada específica: teclado e mouse no desktop, toque no celular. O servidor Spring Boot é um programa independente. O cliente envia pedidos HTTP para cadastro, autenticação e operações de partidas e ranking. A API usa DTOs para definir os dados de entrada e saída, enquanto repositórios isolam o acesso à persistência H2. Senhas são armazenadas como hash e as operações autenticadas usam token.

Na Fase 7, a aplicação ainda controla as regras do modo dinâmico: `GameSession` recebe o tempo decorrido e avança a partida por intervalos definidos. Assim, o relógio do sistema não fica embutido nas regras. A interface pode pausar e retomar o jogo sem assumir a lógica da simulação.

## 2. Decisões, princípios e padrões

- **Separação de responsabilidades:** domínio e aplicação contêm regras; telas desenham e tratam entrada; módulos de plataforma inicializam a aplicação. Isso reduz dependências e facilita testar as regras isoladamente.
- **Strategy:** `MovimentoDoInimigo` permite usar movimento aleatório ou perseguidor sem concentrar todas as variações em uma única classe. A Fase 7 adiciona o comportamento perseguidor e mantém o comportamento anterior.
- **DTO e Repository no servidor:** DTOs evitam expor diretamente as entidades persistidas como contrato da API; repositórios encapsulam as consultas e gravações.
- **Compatibilidade incremental:** o modo clássico permanece disponível; tiro e movimento em tempo real foram acrescentados por pontos de extensão do núcleo do jogo.
- **Cliente e servidor independentes:** o servidor não depende do código do jogo. Se estiver indisponível, o modo convidado e o ranking local continuam utilizáveis.

## 3. Melhoria funcional da Fase 7

A Fase 7 oferece dois modos. No clássico, a missão avança conforme as ações do jogador. No modo dinâmico, a partida progride em intervalos de tempo, a nave se move enquanto a direção está pressionada e os inimigos avançam. Também foram adicionados disparo com munição limitada e um inimigo perseguidor. A interface de partida e os controles foram adaptados a telas móveis em retrato e paisagem, preservando o núcleo compartilhado. A arte escolhida pela equipe e uma fonte com suporte a caracteres portugueses integram os recursos do jogo.

## 4. Testes e resultados

Na verificação da Fase 7, o cliente passou por `clean build`, incluindo compilação dos módulos desktop e Android e **208 testes automatizados aprovados**. O servidor passou por `cleanTest test`, com **36 testes aprovados**. Esses números são totais da suíte executada, não uma medida de qualidade por si só. Os testes do cliente cobrem regras e fluxos como movimento, colisões, embarque, disparo e avanço do tempo; os testes do servidor cobrem serviços, validações e autenticação.

O APK de depuração foi gerado. A compilação não equivale a uma validação completa do APK da Fase 7 em aparelho físico: instalação e controles dessa versão devem ser confirmados na demonstração. O servidor foi testado localmente; uma publicação real em nuvem não foi realizada. Para executar o fluxo global, o servidor precisa estar ativo e o celular deve alcançar o endereço configurado. A API não consegue comprovar que uma pontuação recebida do cliente foi obtida sem alteração local.

## 5. Dificuldades, limitações e próximos passos

A principal decisão de compatibilidade foi acrescentar o modo em tempo real sem alterar a experiência por turnos. A separação entre `core` e módulos de plataforma permite compartilhar regras, mas exige validar entrada, escala e layout em diferentes orientações e densidades. O build Android também depende da instalação local do Android SDK. Não foi feita publicação de nuvem; o serviço de exemplo não oferece alta disponibilidade, cópias de segurança automatizadas ou proteção contra abuso.

Antes da entrega, recomenda-se validar o APK da Fase 7 em um celular, demonstrar cadastro/login e ranking com o servidor em execução, revisar o quadro Kanban e registrar issues, responsáveis e participação ao longo das sprints. Na apresentação, expliquem que o banco H2 guarda dados do servidor, enquanto a API REST transporta as solicitações e respostas entre jogo e servidor.

## 6. Participação da equipe

Integrantes informados pela equipe: **Isabella Gaspar Anton, Anderson Herculano de Lima e Rafaele Gomes**. O histórico Git verificado para a implementação da Fase 7 registra commits sob a conta `isabellaanton`. Para que o relatório reflita todo o trabalho do grupo, registrem também as contribuições de Anderson e Rafaele com base nas issues, revisões, testes, documentação e tarefas efetivamente realizadas. Não atribuam atividades que não possam confirmar.

---

**Comandos de referência (PowerShell, a partir da raiz do repositório):**

```powershell
# Cliente: testes e compilação
cd exercicio10\fases\fase-07-evolucao-livre\cliente
.\gradlew.bat clean build --console=plain

# Servidor: testes
cd ..\servidor
.\gradlew.bat cleanTest test --console=plain

# Iniciar o servidor (outro terminal)
.\gradlew.bat bootRun --console=plain

# Executar o jogo desktop (outro terminal, pasta cliente)
cd ..\cliente
.\gradlew.bat :lwjgl3:run --console=plain
```
