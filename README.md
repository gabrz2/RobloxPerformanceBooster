# Roblox Performance Booster (RPB)

Aplicativo Android de apoio ao desempenho durante sessões Roblox. O RPB monitora indicadores acessíveis pelo Android e oferece recomendações e atalhos para configurações nativas. **Não altera o Roblox nem promete aumentar FPS por meio de hacks.**

## Estado do projeto

Versão inicial `0.1.0-beta` — base funcional em desenvolvimento. Inclui painel com memória disponível/total, nível e temperatura da bateria, seleção persistente de perfis, atalhos e biblioteca de categorias. Ainda requer validação em dispositivos físicos e evolução dos módulos de sessão/rede.

## Requisitos
- Android Studio compatível com Android Gradle Plugin 8.9.2
- JDK 17
- Android SDK 35
- Android 8.0 (API 26) ou superior

## Compilar
```bash
gradle testDebugUnitTest assembleDebug
```
O APK de depuração será gerado em `app/build/outputs/apk/debug/`.

## Limitações e privacidade
O Android não permite que um app comum controle a CPU/GPU de outro aplicativo, encerre arbitrariamente processos de terceiros ou leia métricas internas do Roblox. A leitura de CPU por processo também é restrita em versões modernas do Android. O RPB não usa root, acessibilidade para automatizar ações, injeção, modificação do APK do Roblox ou manipulação de memória do jogo. Os indicadores são processados localmente nesta versão.

## CI
O workflow `Android CI` executa testes unitários e gera o APK debug em pushes e pull requests para `main`.
