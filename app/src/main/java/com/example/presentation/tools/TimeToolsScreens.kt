package com.example.presentation.tools

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.services.FeedbackHelper
import com.example.ui.components.NexoraGlassCard
import com.example.ui.components.NexoraGradientButton
import com.example.ui.components.NexoraTopBar
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonMagenta
import com.example.utils.Formatters
import kotlinx.coroutines.delay

@Composable
fun StopwatchScreen(onBack: () -> Unit) {
    var running by remember { mutableStateOf(false) }
    var elapsedMillis by remember { mutableLongStateOf(0L) }
    var lastStartTime by remember { mutableLongStateOf(0L) }
    val laps = remember { mutableStateListOf<Long>() }

    LaunchedEffect(running) {
        if (running) {
            lastStartTime = System.currentTimeMillis() - elapsedMillis
            while (running) {
                elapsedMillis = System.currentTimeMillis() - lastStartTime
                delay(30L)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NexoraTopBar(title = "Stopwatch", subtitle = "Precision lap timing", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier.size(240.dp),
                contentAlignment = Alignment.Center
            ) {
                val sweep = ((elapsedMillis % 60_000L) / 60_000f) * 360f
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = CosmicViolet.copy(alpha = 0.25f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(listOf(ElectricCyan, CosmicViolet, NeonMagenta, ElectricCyan)),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = Formatters.formatStopwatch(elapsedMillis),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = ElectricCyan,
                    modifier = Modifier.testTag("stopwatch_display")
                )
            }

            Spacer(Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (running) {
                            laps.add(0, elapsedMillis)
                        } else {
                            elapsedMillis = 0L
                            laps.clear()
                        }
                    },
                    enabled = elapsedMillis > 0L || running,
                    modifier = Modifier.weight(1f).height(52.dp).testTag("stopwatch_secondary_btn")
                ) {
                    Icon(
                        if (running) Icons.Rounded.Flag else Icons.Rounded.Refresh,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (running) "Lap" else "Reset")
                }

                NexoraGradientButton(
                    text = if (running) "Pause" else "Start",
                    icon = if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    onClick = { running = !running },
                    modifier = Modifier.weight(1f),
                    testTag = "stopwatch_primary_btn"
                )
            }

            Spacer(Modifier.height(20.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(laps) { idx, lap ->
                    val lapNum = laps.size - idx
                    NexoraGlassCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Lap $lapNum", style = MaterialTheme.typography.titleSmall)
                            Text(
                                Formatters.formatStopwatch(lap),
                                fontFamily = JetBrainsMonoFontFamily,
                                color = ElectricCyan,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TimerScreen(
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onTimerComplete: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var totalMillis by remember { mutableLongStateOf(5 * 60_000L) }
    var remainingMillis by remember { mutableLongStateOf(5 * 60_000L) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        if (running) {
            val endAt = System.currentTimeMillis() + remainingMillis
            while (running && remainingMillis > 0L) {
                val left = (endAt - System.currentTimeMillis()).coerceAtLeast(0L)
                remainingMillis = left
                if (left == 0L) {
                    running = false
                    FeedbackHelper.playTimerAlert(context, soundEnabled, hapticsEnabled)
                    onTimerComplete("Timer Finished", "Your ${Formatters.formatTimer(totalMillis)} countdown is complete!")
                    break
                }
                delay(100L)
            }
        }
    }

    val progress = if (totalMillis > 0L) remainingMillis.toFloat() / totalMillis.toFloat() else 0f

    Column(modifier = Modifier.fillMaxSize()) {
        NexoraTopBar(title = "Timer", subtitle = "Countdown with sound & haptic alert", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Presets
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("1m" to 60_000L, "5m" to 300_000L, "10m" to 600_000L, "25m" to 1_500_000L).forEach { (label, ms) ->
                    FilterChip(
                        selected = totalMillis == ms && !running,
                        onClick = {
                            running = false
                            totalMillis = ms
                            remainingMillis = ms
                        },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Box(modifier = Modifier.size(240.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = CosmicViolet.copy(alpha = 0.25f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(listOf(NeonMagenta, CosmicViolet, ElectricCyan, NeonMagenta)),
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = Formatters.formatTimer(remainingMillis),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (remainingMillis == 0L) NeonMagenta else ElectricCyan,
                    modifier = Modifier.testTag("timer_display")
                )
            }

            Spacer(Modifier.height(20.dp))

            // Fine-tune +/- buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                IconButton(
                    onClick = {
                        if (!running) {
                            val next = (totalMillis - 30_000L).coerceAtLeast(30_000L)
                            totalMillis = next
                            remainingMillis = next
                        }
                    }
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Subtract 30 seconds")
                }
                Text("Adjust ±30s", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                IconButton(
                    onClick = {
                        if (!running) {
                            val next = (totalMillis + 30_000L).coerceAtMost(3_600_000L * 4)
                            totalMillis = next
                            remainingMillis = next
                        }
                    }
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add 30 seconds")
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        running = false
                        remainingMillis = totalMillis
                    },
                    modifier = Modifier.weight(1f).height(52.dp).testTag("timer_reset_btn")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Reset")
                }
                NexoraGradientButton(
                    text = if (running) "Pause" else if (remainingMillis == 0L) "Restart" else "Start",
                    icon = if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    onClick = {
                        if (remainingMillis == 0L) remainingMillis = totalMillis
                        running = !running
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "timer_primary_btn"
                )
            }
        }
    }
}
