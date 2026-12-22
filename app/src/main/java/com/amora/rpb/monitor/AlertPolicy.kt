package com.amora.rpb.monitor

class AlertPolicy(
    private val lowMemoryThresholdMb: Long = 700L,
    private val highBatteryTemperatureC: Float = 42f
) {
    fun evaluate(snapshot: DeviceSnapshot): List<String> = buildList {
        if (snapshot.availableRamMb < lowMemoryThresholdMb) {
            add("Memória disponível baixa (${snapshot.availableRamMb} MB). Feche manualmente apps que não estiver usando.")
        }
        val temperature = snapshot.batteryTemperatureC
        if (temperature != null && temperature >= highBatteryTemperatureC) {
            add("Bateria aquecida (${"%.1f".format(temperature)} °C). Faça uma pausa e deixe o aparelho esfriar.")
        }
    }

    companion object {
        fun warnings(snapshot: DeviceSnapshot): List<String> = AlertPolicy().evaluate(snapshot)
    }
}
