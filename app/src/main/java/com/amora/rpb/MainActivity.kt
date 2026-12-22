package com.amora.rpb

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.amora.rpb.data.PerformanceProfile
import com.amora.rpb.data.SettingsRepository
import com.amora.rpb.monitor.DeviceMonitor
import kotlinx.coroutines.launch

private val Background = Color(0xFF090D18)
private val Panel = Color(0xFF151C2D)
private val Accent = Color(0xFF6578FF)
private val Muted = Color(0xFF9AA6C0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RpbApp() }
    }
}

@Composable
private fun RpbApp() {
    val context = LocalContext.current
    val repository = remember { SettingsRepository(context) }
    val scope = rememberCoroutineScope()
    val profile by repository.profile.collectAsState(initial = PerformanceProfile.BALANCED)
    var tab by remember { mutableIntStateOf(0) }
    var snapshot by remember { mutableStateOf(DeviceMonitor(context).snapshot()) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Background, surface = Panel)) {
        Scaffold(containerColor = Background, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("Início", "Perfis", "Ferramentas", "Biblioteca").forEachIndexed { index, label ->
                    NavigationBarItem(selected = tab == index, onClick = { tab = index }, icon = {
                        Icon(when (index) {
                            0 -> Icons.Default.Dashboard
                            1 -> Icons.Default.Tune
                            2 -> Icons.Default.Build
                            else -> Icons.Default.SportsEsports
                        }, contentDescription = null)
                    }, label = { Text(label) })
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("RPB", color = Accent, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                        Text(listOf("Painel de desempenho", "Perfis de desempenho", "Ferramentas", "Biblioteca Roblox")[tab], style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = Accent, modifier = Modifier.size(32.dp))
                }
                when (tab) {
                    0 -> {
                        Text("Visão geral do dispositivo", color = Muted)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricCard("RAM disponível", "${snapshot.availableRamMb} MB", Modifier.weight(1f))
                            MetricCard("Bateria", snapshot.batteryPercent?.let { "$it%" } ?: "N/D", Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricCard("Temperatura", snapshot.batteryTemperatureC?.let { "${"%.1f".format(it)} °C" } ?: "N/D", Modifier.weight(1f))
                            MetricCard("RAM total", "${snapshot.totalRamMb} MB", Modifier.weight(1f))
                        }
                        InfoCard("Dispositivo", snapshot.deviceName)
                        InfoCard("Perfil ativo", "${profile.title} — ${profile.description}")
                        Button(onClick = { snapshot = DeviceMonitor(context).snapshot() }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Refresh, null); Spacer(Modifier.width(8.dp)); Text("Atualizar diagnóstico")
                        }
                        OutlinedButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.roblox.com"))) }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.SportsEsports, null); Spacer(Modifier.width(8.dp)); Text("Abrir Roblox")
                        }
                        Text("Os dados são informativos. O Android limita a leitura de CPU e o controle de outros aplicativos.", color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                    1 -> {
                        Text("Escolha como deseja equilibrar o dispositivo.", color = Muted)
                        PerformanceProfile.entries.forEach { item ->
                            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(item.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                                        Text(item.description, color = Muted, style = MaterialTheme.typography.bodySmall)
                                    }
                                    RadioButton(selected = profile == item, onClick = { scope.launch { repository.setProfile(item) } })
                                }
                            }
                        }
                    }
                    2 -> {
                        InfoCard("Preparar sessão", "Feche manualmente aplicativos que não estiver usando e mantenha o aparelho ventilado.")
                        InfoCard("Bateria", "Confira se a economia de energia está limitando o desempenho do jogo.")
                        InfoCard("Conexão", "Use uma rede Wi-Fi estável e aproxime-se do roteador para reduzir interferências.")
                        OutlinedButton(onClick = { context.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS)) }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Settings, null); Spacer(Modifier.width(8.dp)); Text("Abrir configurações do Android")
                        }
                    }
                    else -> {
                        Text("Atalhos para explorar experiências Roblox.", color = Muted)
                        listOf("Competitivos", "Mundo aberto", "Simuladores", "Sobrevivência", "Exploração").forEach { category ->
                            InfoCard(category, "Explore experiências da categoria diretamente no Roblox.")
                        }
                        Button(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.roblox.com/discover"))) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Explorar experiências")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(title, color = Muted, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(8.dp))
            Text(value, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(body, color = Muted)
        }
    }
}
