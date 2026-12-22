package com.amora.rpb.monitor

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

class NetworkMonitor(context: Context) {
    private val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    fun describe(): String {
        val network = manager.activeNetwork ?: return "Nenhuma rede ativa detectada."
        val capabilities = manager.getNetworkCapabilities(network)
            ?: return "Rede encontrada, mas os recursos não puderam ser identificados."
        val type = when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Rede móvel"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Outro tipo de conexão"
        }
        val validated = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        val meteredHint = if (capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)) "não tarifada" else "possivelmente tarifada"
        return "$type detectado. Internet validada: ${if (validated) "sim" else "não"}. Rede $meteredHint."
    }
}
