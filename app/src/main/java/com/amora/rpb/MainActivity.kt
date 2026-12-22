package com.amora.rpb

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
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
import com.amora.rpb.data.SessionRepository
import com.amora.rpb.data.SettingsRepository
import com.amora.rpb.monitor.DeviceMonitor
import com.amora.rpb.monitor.NetworkMonitor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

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
    val sessionRepository = remember { SessionRepository(context) }
    val scope = rememberCoroutineScope()
    val profile by repository.profile.collectAsState(initial = PerformanceProfile.BALANCED)
    val sessions by sessionRepository.sessions.collectAsState(initial = emptyList())
    var tab by remember { mutableIntStateOf(0) }
    var snapshot by remember { mutableStateOf(DeviceMonitor(context).snapshot()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            snapshot = DeviceMonitor(context).snapshot()
        }
    }
    var running by remember { mutableStateOf(false) }
    var startedAt by remember { mutableLongStateOf(0L) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var networkStatus by remember { mutableStateOf("Toque para verificar sua conexão.") }

    LaunchedEffect(running) {
        while (running) {
            elapsedMs = SystemClock.elapsedRealtime() - startedAt
            delay(1000)
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Background, surface = Panel)) {
        Scaffold(containerColor = Background, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("Início", "Perfis", "Sessão", "Biblioteca").forEachIndexed { index, label ->
                    NavigationBarItem(selected = tab == index, onClick = { tab = index }, icon = {
                        Icon(when (index) {
                            0 -> Icons.Default.Dashboard
                            1 -> Icons.Default.Tune
                            2 -> Icons.Default.Timer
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
                        Text(listOf("Painel de desempenho", "Perfis de desempenho", "Sessão de gameplay", "Biblioteca Roblox")[tab], style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = Accent, modifier = Modifier.size(32.dp))
                }
                when (tab) {
                    0 -> {
                        Text("Visão geral do dispositivo", color = Muted)
                        val warnings = com.amora.rpb.monitor.AlertPolicy.warnings(snapshot)
                        warnings.forEach { warning -> InfoCard("Atenção", warning) }
                        if (warnings.isEmpty()) InfoCard("Condição do dispositivo", "Nenhum alerta nos limites configurados. Os indicadores são atualizados a cada 30 segundos enquanto esta tela está aberta.")
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricCard("RAM disponível", "${snapshot.availableRamMb} MB", Modifier.weight(1f))
                            MetricCard("Bateria", snapshot.batteryPercent?.let { "$it%" } ?: "N/D", Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricCard("Temperatura", snapshot.batteryTemperatureC?.let { "${String.format(Locale.getDefault(), "%.1f", it)} °C" } ?: "N/D", Modifier.weight(1f))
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
                        InfoCard("Cronômetro da sessão", "Registre a duração das suas partidas. O cronômetro funciona enquanto o aplicativo permanece aberto.")
                        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(if (running) "SESSÃO EM ANDAMENTO" else "TEMPO DE JOGO", color = Muted, style = MaterialTheme.typography.labelLarge)
                                Text(formatDuration(elapsedMs), color = Color.White, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
                                Button(onClick = {
                                    if (running) {
                                        elapsedMs = SystemClock.elapsedRealtime() - startedAt
                                        running = false
                                        scope.launch { sessionRepository.addSession(elapsedMs) }
                                    } else {
                                        startedAt = SystemClock.elapsedRealtime() - elapsedMs
                                        running = true
                                    }
                                }, modifier = Modifier.fillMaxWidth()) {
                                    Icon(if (running) Icons.Default.Stop else Icons.Default.PlayArrow, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(if (running) "Finalizar e salvar sessão" else if (elapsedMs > 0L) "Continuar sessão" else "Iniciar sessão")
                                }
                                if (!running && elapsedMs > 0L) {
                                    TextButton(onClick = { elapsedMs = 0L }) { Text("Zerar cronômetro") }
                                }
                            }
                        }
                        InfoCard("Diagnóstico de conexão", networkStatus)
                        Button(onClick = { networkStatus = NetworkMonitor(context).describe() }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Wifi, null); Spacer(Modifier.width(8.dp)); Text("Verificar conexão")
                        }
                        Text("O diagnóstico identifica o tipo de rede e a validação de internet pelo Android. Não mede ping até os servidores Roblox.", color = Muted, style = MaterialTheme.typography.bodySmall)
                        Text("Histórico recente", color = Color.White, fontWeight = FontWeight.SemiBold)
                        if (sessions.isEmpty()) InfoCard("Nenhuma sessão salva", "Finalize uma sessão para ela aparecer aqui.")
                        sessions.forEachIndexed { index, item ->
                            InfoCard("Sessão ${index + 1}", "${formatDuration(item.durationMs)} • ${item.finishedAt}")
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

private fun formatDuration(milliseconds: Long): String {
    val totalSeconds = milliseconds.coerceAtLeast(0L) / 1000L
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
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
