# Cliente da Fase 5

Este é o cliente desktop libGDX da Fase 5. Ele conserva o modo visitante e o ranking local da Fase 4 e acrescenta cadastro, login, envio assíncrono de partidas, histórico individual e ranking global.

Consulte o [README da Fase 5](../README.md) para iniciar primeiro o servidor e depois o cliente.

## Executar somente o cliente

Requer JDK 17. Com o servidor já iniciado:

```powershell
.\gradlew.bat build
.\gradlew.bat :lwjgl3:run --console=plain
```

O endereço padrão é `http://127.0.0.1:8080`; ele pode ser alterado com `-Dmissaomarte.servidor=http://host:porta`. As propriedades `missaomarte.semente` e `missaomarte.semaudio` continuam disponíveis.
