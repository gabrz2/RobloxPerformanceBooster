# Roblox Performance Booster (RPB)

Aplicativo Android de apoio ao desempenho durante sessões Roblox. O RPB monitora indicadores acessíveis pelo Android e oferece recomendações e atalhos para configurações nativas. **Não altera o Roblox nem promete aumentar FPS por meio de hacks.**

## Recursos atuais
- Painel com RAM disponível/total, nível e temperatura da bateria.
- Atualização automática dos indicadores a cada 30 segundos enquanto o painel está aberto.
- Alertas informativos para RAM disponível abaixo de 700 MB e temperatura da bateria a partir de 42 °C.
- Perfis persistidos: Economia, Equilibrado, Performance e Personalizado.
- Cronômetro de gameplay com histórico local de até 10 sessões.
- Diagnóstico do tipo de conexão e validação de internet pelo Android.
- Biblioteca de categorias e atalhos para Roblox/configurações do sistema.

## Requisitos
- Android Gradle Plugin 8.9.2, JDK 17 e Android SDK 35.
- Android 8.0 (API 26) ou superior.

## Compilar
```bash
gradle testDebugUnitTest assembleDebug
```
O APK debug será gerado em `app/build/outputs/apk/debug/`.

## Limitações e privacidade
Os alertas são informativos e usam limites fixos nesta versão. A temperatura lida é a da bateria, não a temperatura interna da CPU/GPU. O monitoramento automático ocorre apenas enquanto a tela principal está ativa; não é um serviço contínuo. O cronômetro também não sobrevive ao encerramento do app. O diagnóstico de rede não mede ping até servidores Roblox. O Android não permite que um app comum controle a CPU/GPU de outro aplicativo, encerre arbitrariamente processos de terceiros ou leia métricas internas do Roblox. O RPB não usa root, injeção, modificação do APK do Roblox ou manipulação de memória do jogo.
