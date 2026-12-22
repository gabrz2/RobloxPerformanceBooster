package com.amora.rpb.monitor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AlertPolicyTest {
    private val policy = AlertPolicy()

    @Test fun warnsWhenAvailableMemoryIsLow() {
        val result = policy.evaluate(DeviceSnapshot("Test", 500, 8000, 80, 34f))
        assertEquals(1, result.size)
        assertTrue(result.first().contains("Memória disponível baixa"))
    }

    @Test fun warnsWhenBatteryIsHot() {
        val result = policy.evaluate(DeviceSnapshot("Test", 2000, 8000, 80, 43f))
        assertEquals(1, result.size)
        assertTrue(result.first().contains("Bateria aquecida"))
    }

    @Test fun returnsNoWarningForNormalReadings() {
        assertTrue(policy.evaluate(DeviceSnapshot("Test", 2500, 8000, 80, 35f)).isEmpty())
    }

    @Test fun handlesUnavailableTemperature() {
        assertTrue(policy.evaluate(DeviceSnapshot("Test", 2500, 8000, 80, null)).isEmpty())
    }
}
