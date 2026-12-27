# Esconderijo

> "Não é esconder o erro, é se esconder em Deus na hora da tentação." — Salmo 91:1

Aplicativo Android cristão, gratuito para sempre, de código aberto e 100% offline, criado para apoiar pessoas a vencer a pornografia com acompanhamento de hábito, acolhimento e fé.

## Princípios

- **Sem conta, sem login, sem servidor, sem anúncios, sem analytics.**
- Todos os dados ficam exclusivamente no celular da pessoa (SQLite via Room).
- Tom direto, acolhedor, sem sermão e sem vergonha.
- Recaída não apaga o que já foi conquistado (contador duplo e altar de pedras permanente).
- Não promete cura nem substitui acompanhamento profissional. Em situação de risco, ligue para o **CVV: 188**.

## Tecnologias

- Kotlin + Jetpack Compose (Material 3)
- Navigation Compose
- Room (SQLite)
- WorkManager (notificações locais discretas)
- Android Biometric + Keystore
- Backup local criptografado (AES-GCM + PBKDF2)

## Como compilar

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## Licença e uso

Código aberto para estudo e contribuição. Os textos da Trilha da Palavra de 30 dias em fase inicial são provisórios e serão revisados antes da publicação.
