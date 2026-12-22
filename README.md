# Roblox Performance Booster (RPB)

Aplicativo Android de apoio ao desempenho durante sessões Roblox. O RPB monitora indicadores acessíveis pelo Android e oferece recomendações e atalhos para configurações nativas. **Não altera o Roblox nem promete aumentar FPS por meio de hacks.**

## Estado do projeto

Versão inicial `0.1.0-beta`. Inclui painel de memória/bateria, perfis persistidos, cronômetro de sessão com histórico local de até 10 registros, identificação do tipo de conexão e validação de internet pelo Android, biblioteca de categorias e atalhos.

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
O cronômetro e o histórico são locais; o cronômetro não é um serviço em segundo plano e pausa se o app for encerrado. O diagnóstico de rede informa transporte e validação de conectividade, mas não mede latência até os servidores Roblox. O Android não permite que um app comum controle a CPU/GPU de outro aplicativo, encerre arbitrariamente processos de terceiros ou leia métricas internas do Roblox. O RPB não usa root, injeção, modificação do APK do Roblox ou manipulação de memória do jogo.

## CI
O workflow `Android CI` executa testes unitários e gera o APK debug em pushes e pull requests para `main`.
