package com.ember.launcher.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ember.launcher.MainViewModel
import com.ember.launcher.perf.JvmArgsBuilder
import com.ember.launcher.perf.Profile
import com.ember.launcher.perf.Recommender
import com.ember.launcher.perf.Renderer
import kotlin.math.roundToInt

@Composable
fun PerformanceScreen(vm: MainViewModel, modifier: Modifier = Modifier) {
    val thermal by vm.thermalStatus.collectAsState()
    val recommended = Recommender.profileFor(vm.device)

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            "${vm.device.model} · ${vm.device.totalRamMb} MB RAM · ${vm.device.cores} núcleos",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )

        SectionTitle("Perfil de rendimiento")
        Profile.entries.forEach { p ->
            ChoiceCard(
                title = p.label + if (p == recommended) "  ·  recomendado" else "",
                subtitle = p.description,
                selected = vm.profile == p,
                onClick = { vm.selectProfile(p) },
            )
        }

        SectionTitle("Memoria del juego")
        val max = JvmArgsBuilder.maxAllowedHeapMb(vm.device)
        val min = JvmArgsBuilder.MIN_HEAP_MB
        val current = vm.heapMb(thermal).coerceIn(min, max)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (vm.customHeapMb == null) "Automática" else "Manual", fontWeight = FontWeight.SemiBold)
                    Text("$current MB")
                }
                Slider(
                    value = current.toFloat(),
                    onValueChange = { vm.setCustomHeap(((it / 128).roundToInt() * 128).coerceIn(min, max)) },
                    valueRange = min.toFloat()..max.toFloat(),
                )
                if (vm.customHeapMb != null) {
                    TextButton(onClick = { vm.setCustomHeap(null) }) { Text("Volver a automática") }
                }
                Text(
                    "Dar demasiada RAM puede hacer que Android cierre el juego. Se reservan 1.5 GB para el sistema.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        SectionTitle("Renderer")
        Renderer.entries.forEach { r ->
            ChoiceCard(
                title = r.label + if (r == Recommender.rendererFor(vm.device)) "  ·  recomendado" else "",
                subtitle = r.description,
                selected = vm.renderer == r,
                onClick = { vm.selectRenderer(r) },
            )
        }

        SectionTitle("Control térmico")
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Row(
                Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Bajar carga si se calienta", fontWeight = FontWeight.SemiBold)
                    Text(
                        "Reduce un perfil automáticamente en Android 10+ cuando el móvil se calienta.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = vm.autoThermal, onCheckedChange = vm::setAutoThermal)
            }
        }

        SectionTitle("Argumentos de la JVM")
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Text(
                vm.jvmArgs(thermal).joinToString("\n"),
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodySmall,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun ChoiceCard(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
        ),
        border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = onClick)
            Column(Modifier.padding(start = 4.dp)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
