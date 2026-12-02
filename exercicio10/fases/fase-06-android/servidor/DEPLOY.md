# Publicar e acessar o servidor da Fase 6

## Wi-Fi local

1. No computador que executará o servidor, entre na pasta `servidor` desta fase.
2. Defina uma chave JWT longa e exclusiva para o teste e inicie o serviço:

   ```powershell
   $env:SERVER_ADDRESS = "0.0.0.0"
   $env:MISSAOMARTE_JWT_SEGREDO = "substitua-por-uma-chave-com-pelo-menos-32-caracteres"
   .\gradlew.bat bootRun
   ```

3. Consulte `ipconfig` e anote o IPv4 da rede Wi-Fi do computador. Permita conexões de entrada na porta TCP 8080 no Firewall do Windows, se solicitado.
4. No telefone conectado à mesma rede, abra o jogo, escolha **6 - Configurar servidor** e informe `http://IP-DO-PC:8080`. Use **Testar conexão** e depois **Salvar**.
5. Para validar no computador, abra `http://localhost:8080/api/saude`.

Não use o servidor de desenvolvimento em uma rede pública. HTTP sem TLS serve somente para a rede local de confiança.

## USB com ADB

Com o servidor iniciado no computador, conecte o aparelho com depuração USB habilitada e execute:

```powershell
adb reverse tcp:8080 tcp:8080
```

O endereço `http://localhost:8080` do aplicativo Android passa a apontar para o computador.

## Contêiner Docker

Na pasta `servidor`, configure a chave e execute:

```powershell
$env:MISSAOMARTE_JWT_SEGREDO = "substitua-por-uma-chave-com-pelo-menos-32-caracteres"
docker build -t missao-marte-servidor .
docker run --name missao-marte-servidor --restart unless-stopped -p 8080:8080 `
  -e MISSAOMARTE_JWT_SEGREDO=$env:MISSAOMARTE_JWT_SEGREDO `
  -v missao-marte-dados:/dados missao-marte-servidor
```

O volume preserva o banco H2 quando o contêiner é recriado. Em hospedagem externa, configure a mesma variável secreta, um volume persistente e HTTPS no proxy reverso; use a URL HTTPS na tela **Configurar servidor** do jogo.

## Configuração do serviço

- `SERVER_ADDRESS`: endereço de escuta; `0.0.0.0` aceita conexões da rede.
- `PORT`: porta HTTP (padrão `8080`).
- `MISSAOMARTE_JWT_SEGREDO`: chave privada de assinatura, mantenha fora do repositório.
- `MISSAOMARTE_DADOS`: diretório do banco H2; monte armazenamento persistente.
- `GET /api/saude`: verificação pública de disponibilidade.

Esta publicação é acadêmica. Não inclui alta disponibilidade, backup automatizado, TLS próprio nem proteção contra abuso.
