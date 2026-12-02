# Fase 6 — Android

O mesmo jogo libGDX e domínio da Fase 5 rodam em desktop e Android. O app oferece controles por toque, teclado de sistema para os campos e configuração do servidor global de ranking. O servidor pode ficar no computador, na rede local ou em um contêiner.

> Projeto acadêmico para experimentação. Não oferece alta disponibilidade, cópias de segurança automatizadas ou proteção contra abuso.

## Estrutura

```text
fase-06-android/
  cliente/
    core/       domínio e código compartilhado do jogo
    lwjgl3/     versão desktop e modo de toque pelo mouse
    android/    aplicativo Android e geração do APK
  servidor/     API da Fase 5, endpoint de saúde e Dockerfile
  docs/         roteiro e documentação da fase
```

## Requisitos

- JDK 17 em `JAVA_HOME` e primeiro no `PATH`.
- Desktop: suporte OpenGL 2.0 ou superior.
- Android: Android SDK com a plataforma `android-35` e build-tools 35.0.0; o projeto usa Android Gradle Plugin 8.6.1, compileSdk 35 e minSdk 26 (Android 8). A compilação do desktop não depende do SDK. Se você tiver somente `android-36` instalado, gere o APK com `-PandroidCompileSdk=36`.
- Emulador ou telefone Android para executar o APK. A compilação do APK não substitui um teste em aparelho.

Se necessário, informe o caminho do Android SDK em `cliente/local.properties` (arquivo local, ignorado pelo Git):

```properties
sdk.dir=C:/Users/SEU_USUARIO/AppData/Local/Android/Sdk
```

## Executar o servidor

Abra um PowerShell na raiz do repositório:

```powershell
Set-Location "exercicio10\fases\fase-06-android\servidor"
$env:MISSAOMARTE_JWT_SEGREDO = "use-uma-chave-de-teste-com-32-caracteres-ou-mais"
.\gradlew.bat test
.\gradlew.bat bootRun
```

Por padrão, o servidor atende apenas `127.0.0.1:8080`. Para telefone na mesma rede Wi-Fi, abra outro terminal e, antes de iniciar o servidor, configure `$env:SERVER_ADDRESS = "0.0.0.0"`. Veja [servidor/DEPLOY.md](servidor/DEPLOY.md) para firewall, USB e Docker. O banco H2 fica em `servidor/dados/`, ignorado pelo Git.

## Executar o cliente desktop

Em outro PowerShell:

```powershell
Set-Location "exercicio10\fases\fase-06-android\cliente"
.\gradlew.bat clean build
.\gradlew.bat :lwjgl3:run --console=plain
```

Opções do desktop:

| Opção | Efeito |
| --- | --- |
| `-Dmissaomarte.servidor=http://localhost:8080` | endereço inicial do servidor |
| `-Dmissaomarte.toque=true` | simula toque com o mouse e mostra as dicas dos controles |
| `-Dmissaomarte.semente=4` | repete o mesmo cenário |
| `-Dmissaomarte.semaudio=true` | executa sem áudio |

Exemplo de execução com toque:

```powershell
.\gradlew.bat :lwjgl3:run --console=plain "-Dmissaomarte.toque=true" "-Dmissaomarte.semente=4"
```

## Gerar e instalar o APK de depuração

```powershell
Set-Location "exercicio10\fases\fase-06-android\cliente"
.\gradlew.bat :android:assembleDebug
adb install -r android\build\outputs\apk\debug\android-debug.apk
```

O APK fica em `cliente/android/build/outputs/apk/debug/android-debug.apk`. Para o emulador, configure `http://10.0.2.2:8080`. Para aparelho na rede Wi-Fi, use `http://IP-DO-COMPUTADOR:8080` e permita a porta no firewall. Com USB e `adb reverse tcp:8080 tcp:8080`, `http://localhost:8080` aponta para o computador. O servidor deve aceitar conexões externas na rede local (`SERVER_ADDRESS=0.0.0.0`).

O endereço pode ser alterado no jogo, menu **6 - Configurar servidor**. Use **Testar conexão** e **Salvar**. A preferência fica no dispositivo.

## Controles

| Ação | Desktop | Android e modo de toque |
| --- | --- | --- |
| Menu | teclas `1` a `6`; `M` áudio | toque na opção |
| Cadastro/login | digite; `Tab` troca campo; `C` alterna cadastro; `Enter` confirma | toque nos campos para abrir o teclado; toque para confirmar |
| Configuração do servidor | digite; `Enter` salva; `F5` testa; `F6` restaura padrão; `Esc` volta | toque no endereço para editar; botões Salvar/Testar; `Esc` volta |
| Preparar missão | nome, setas, `Enter`, `Esc` | toque no nome, dificuldade, Decolar ou Voltar |
| Partida | `WASD` ou setas; `E` embarca; `M` áudio; `Q` aborta | setas virtuais na faixa inferior ou gesto de deslizar; Embarcar, Som, Abortar |
| Resultado | `Enter`; `R` tenta reenviar o resultado | toque para continuar |

## Servidor e segurança

O servidor adiciona `GET /api/saude` e configura endereço, porta, segredo JWT e diretório do banco pelas variáveis `SERVER_ADDRESS`, `PORT`, `MISSAOMARTE_JWT_SEGREDO` e `MISSAOMARTE_DADOS`. O arquivo [servidor/DEPLOY.md](servidor/DEPLOY.md) detalha a publicação local e Docker.

O APK debug permite HTTP para testes locais. Não envie dados sensíveis por HTTP público. Uma publicação externa deve usar HTTPS e armazenamento persistente para o banco. O Dockerfile está incluído; a imagem precisa ser construída no computador ou serviço de publicação.

## Documentação

- [Tutorial da Fase 6](docs/fase-06-tutorial.md)
- [Planejamento e critérios](docs/fase-06-planejamento.md)
- [Enunciado](docs/fase-06-enunciado.md)
- [API](docs/api.md)
- [Publicar o servidor](servidor/DEPLOY.md)

## Limitações

- O projeto precisa ser compilado no ambiente de desenvolvimento e executado em um aparelho/emulador para avaliar o comportamento real do toque e do teclado do sistema.
- Controle Bluetooth não foi incluído nesta versão.
- APK debug; sem assinatura de release ou publicação em loja.
- A persistência depende de volume durável no servidor. Um disco efêmero em nuvem pode apagar o ranking ao reiniciar.
