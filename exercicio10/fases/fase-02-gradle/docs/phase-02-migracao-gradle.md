# Fase 02 — Registro da migração para Gradle

## Objetivo

Manter uma versão de console que possa ser compilada, testada e executada pelo
Gradle Wrapper, no caminho `exercicio10/fases/fase-02-gradle`.

## Decisões

- A Fase 1 já usava o layout convencional do Gradle (`src/main/java`,
  `src/test/java` e `src/test/resources`) e já tinha Wrapper, Java 17 e JUnit 5.
- Para preservar o histórico das etapas e fornecer uma fase executável por si
  só, os arquivos da Fase 1 foram copiados para esta pasta. Os arquivos `.java`
  e os recursos de teste foram mantidos sem alterações.
- O Wrapper 9.9.1 e a configuração de toolchain Java 17 existentes foram
  mantidos. A dependência de testes continua sendo JUnit 5.
- `.gitignore` exclui saídas de compilação e o ranking local gerado durante a
  execução.

## Verificação

Na pasta desta fase, os comandos de conferência são:

```powershell
.\gradlew.bat --version
.\gradlew.bat clean build
.\gradlew.bat test
.\gradlew.bat run --console=plain
```

No Linux ou macOS, execute `chmod +x ./gradlew` uma vez e use `./gradlew` no
lugar de `gradlew.bat`. O resultado de uma execução deve ser registrado pela
equipe após rodar os comandos no ambiente de entrega.

## Limites desta etapa

Esta fase não adiciona mecânicas ao jogo nem altera as regras ou a apresentação
do console. A finalidade é manter a etapa Gradle em uma pasta independente e
com instruções reproduzíveis.
