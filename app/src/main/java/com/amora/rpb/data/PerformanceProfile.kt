package com.amora.rpb.data

enum class PerformanceProfile(val title: String, val description: String) {
    SAVER("Economia", "Prioriza autonomia e reduz atividades em segundo plano."),
    BALANCED("Equilibrado", "Equilibra fluidez, temperatura e consumo."),
    PERFORMANCE("Performance", "Recomenda priorizar o desempenho durante o jogo."),
    CUSTOM("Personalizado", "Use suas próprias preferências de monitoramento.")
}
