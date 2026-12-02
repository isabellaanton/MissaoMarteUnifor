# Tutorial — Executar Missão Marte no Android

## 1. Preparar o ambiente

Instale JDK 17 e Android SDK. Configure `JAVA_HOME`; o comando `java -version` deve mostrar Java 17. Se o SDK não for encontrado automaticamente, crie `cliente/local.properties` com `sdk.dir` apontando para sua instalação local.

## 2. Compilar e abrir no desktop

Inicie o servidor conforme o README da fase. Em outro terminal, entre em `cliente`, execute `.\gradlew.bat build` e depois `.\gradlew.bat :lwjgl3:run --console=plain`. Para verificar a interface de toque sem aparelho, acrescente `-Dmissaomarte.toque=true`.

## 3. Gerar o APK

Com a plataforma `android-35` e build-tools 35.0.0 instalados, execute `.\gradlew.bat :android:assembleDebug`. Se a instalação tiver apenas `android-36`, use `.\gradlew.bat :android:assembleDebug -PandroidCompileSdk=36`. O arquivo de depuração aparecerá em `android/build/outputs/apk/debug/android-debug.apk`. Instale com `adb install -r android/build/outputs/apk/debug/android-debug.apk` ou abra o APK no aparelho.

## 4. Conectar o telefone ao servidor

No emulador Android, use `http://10.0.2.2:8080`. Na mesma rede Wi-Fi, configure o servidor para escutar `0.0.0.0`, descubra o endereço IPv4 do computador e informe `http://IP-DO-PC:8080` no menu **Configurar servidor**. A conexão USB usa `adb reverse tcp:8080 tcp:8080` e `http://localhost:8080`.

## 5. Conferir o fluxo

Teste a conexão na tela de servidor, crie uma conta, inicie uma missão, use as setas virtuais ou gestos para mover a nave, embarque passageiros e confirme o resultado no histórico/ranking. Em seguida, encerre o servidor para confirmar que o jogo continua acessível como visitante e exibe uma mensagem clara quando o serviço remoto está indisponível.
