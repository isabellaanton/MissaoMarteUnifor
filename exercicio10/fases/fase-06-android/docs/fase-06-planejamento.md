# Planejamento da Fase 6

## Objetivo

Executar o jogo em desktop e Android usando o mesmo domínio e cliente libGDX, acrescentar controles de toque, persistir a URL do servidor de ranking e fornecer instruções para conectar o aplicativo a um servidor acessível pela rede.

## Critérios de aceite

- [x] O domínio e as regras de jogo vêm da fase anterior, sem cópia de regras para o launcher Android.
- [x] O projeto mantém módulos `core`, `lwjgl3` e `android` no mesmo Gradle.
- [x] A tela de configuração valida, testa e salva o endereço HTTP(S) do ranking.
- [x] O servidor expõe uma verificação de saúde e lê porta, endereço, segredo JWT e diretório do banco por ambiente.
- [x] O desktop oferece modo de toque; os formulários acionam entrada de texto nativa e a partida aceita gestos e controles virtuais.
- [x] Há instruções de rede local, USB/ADB e Docker.
- [ ] APK e fluxo de jogo devem ser compilados e verificados no ambiente da equipe.
- [ ] O toque e o teclado do sistema devem ser conferidos em aparelho ou emulador real.

## Arquitetura

O módulo `core` concentra domínio, aplicação, infraestrutura e telas. Os launchers são adaptadores: LWJGL3 usa arquivos locais e o Android usa a pasta privada do aplicativo para o ranking. As preferências de servidor ficam no armazenamento de preferências do libGDX. A rede é assíncrona e reutiliza a API global da Fase 5.

O backend Spring Boot mantém H2 em arquivo. `GET /api/saude` é público para facilitar o teste de conexão. O servidor pode bindar `0.0.0.0` em uma rede controlada ou ser executado em contêiner com volume persistente.

## Limitações e validação manual

Não publicar segredo JWT nem usar HTTP em rede pública. Testar: inicialização do menu, entrada do nome/senha pelo teclado Android, movimentação e embarque por toque, configurações persistentes, conexão com servidor via Wi-Fi/USB e retorno gracioso quando o servidor estiver indisponível. A configuração de dispositivo, bateria e tamanho da tela também merece validação presencial.
