# Arquitetura inicial

- `MainActivity`: entrada e interface Jetpack Compose.
- `data/PerformanceProfile`: perfis de experiência.
- `data/SettingsRepository`: persistência local com Preferences DataStore.
- `monitor/DeviceMonitor`: coleta de RAM e informações de bateria disponibilizadas pelo Android.

## Próximos módulos
1. ViewModel e fluxo de estado de monitoramento.
2. Histórico de sessões e temporizador.
3. Diagnóstico de rede com medição documentada e sem prometer equivalência a ping do servidor Roblox.
4. Alertas configuráveis e testes em aparelhos físicos.
