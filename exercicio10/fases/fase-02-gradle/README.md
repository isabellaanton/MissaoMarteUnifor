# Fase 02 — Migração para Gradle (Console)

Versão autocontida do jogo de console, preparada a partir da Fase 1. Esta etapa
mantém as classes Java e as regras do jogo sem alterações; inclui os fontes, os
testes e a configuração Gradle dentro do caminho previsto para a entrega.

## Requisitos

- JDK 17.
- Não é necessário instalar Gradle: o projeto inclui o Gradle Wrapper.
- A primeira execução pode precisar de internet para baixar a distribuição do
  Gradle e a toolchain Java 17.

## Comandos

Execute dentro desta pasta (`exercicio10/fases/fase-02-gradle`).

Windows PowerShell:

```powershell
.\gradlew.bat --version
.\gradlew.bat clean build
.\gradlew.bat test
.\gradlew.bat run --console=plain
```

Linux ou macOS:

```bash
chmod +x ./gradlew
./gradlew --version
./gradlew clean build
./gradlew test
./gradlew run --console=plain
```

`build` compila e empacota a aplicação. `test` executa os testes JUnit 5. `run`
inicia o jogo no console. O arquivo `ranking.json` fica nesta pasta e é
ignorado pelo Git.

## Estrutura

```text
fase-02-gradle/
├── .gitignore
├── build.gradle
├── settings.gradle
├── gradlew, gradlew.bat
├── gradle/wrapper/
├── docs/phase-02-migracao-gradle.md
└── src/
    ├── main/java/br/unifor/missaomarte/
    └── test/
        ├── java/br/unifor/missaomarte/
        └── resources/golden/
```

## Configuração

- Gradle Wrapper 9.9.1, herdado da configuração já usada na Fase 1.
- Java 17 definido por toolchain em `build.gradle`.
- Classe principal: `br.unifor.missaomarte.Main`.
- JUnit 5 configurado com `useJUnitPlatform()`.

As decisões e os passos desta etapa estão registrados em
[`docs/phase-02-migracao-gradle.md`](docs/phase-02-migracao-gradle.md).
