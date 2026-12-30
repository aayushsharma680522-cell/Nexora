package com.example.presentation.tools

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.MathEvaluator
import com.example.ui.components.NeonStatusBadge
import com.example.ui.components.NexoraGlassCard
import com.example.ui.components.NexoraGradientButton
import com.example.ui.components.NexoraTopBar
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PulseAmber
import com.example.ui.theme.SignalEmerald
import com.example.utils.PasswordGeneratorUtil
import com.example.utils.PasswordOptions
import com.example.utils.UnitCategory
import com.example.utils.UnitConverterUtil

@Composable
fun UnitConverterScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf(UnitCategory.LENGTH) }
    var sourceIndex by remember(selectedCategory) { mutableIntStateOf(0) }
    var targetIndex by remember(selectedCategory) { mutableIntStateOf(1.coerceAtMost(selectedCategory.units.lastIndex)) }
    var amountInput by remember { mutableStateOf("1") }

    val sourceUnit = selectedCategory.units[sourceIndex.coerceIn(0, selectedCategory.units.lastIndex)]
    val targetUnit = selectedCategory.units[targetIndex.coerceIn(0, selectedCategory.units.lastIndex)]
    val numeric = amountInput.toDoubleOrNull()
    val outputValue = if (numeric != null) {
        MathEvaluator.formatResult(UnitConverterUtil.convert(numeric, selectedCategory, sourceUnit, targetUnit))
    } else {
        "—"
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NexoraTopBar(title = "Unit Converter", subtitle = "8 real measurement categories", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(UnitCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.label) }
                    )
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NexoraGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Source (${sourceUnit.name})", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        suffix = { Text(sourceUnit.symbol, fontFamily = JetBrainsMonoFontFamily) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("converter_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(selectedCategory.units.size) { idx ->
                            val u = selectedCategory.units[idx]
                            FilterChip(selected = sourceIndex == idx, onClick = { sourceIndex = idx }, label = { Text(u.symbol) })
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    IconButton(onClick = {
                        val prev = sourceIndex
                        sourceIndex = targetIndex
                        targetIndex = prev
                    }) {
                        Icon(Icons.Rounded.SwapVert, contentDescription = "Swap units", tint = ElectricCyan, modifier = Modifier.size(28.dp))
                    }
                }

                NexoraGlassCard(
                    borderColor = ElectricCyan.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Result (${targetUnit.name})", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$outputValue ${targetUnit.symbol}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = ElectricCyan,
                            modifier = Modifier.weight(1f).testTag("converter_result")
                        )
                        IconButton(onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("Converted", "$outputValue ${targetUnit.symbol}"))
                            Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy result")
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(selectedCategory.units.size) { idx ->
                            val u = selectedCategory.units[idx]
                            FilterChip(selected = targetIndex == idx, onClick = { targetIndex = idx }, label = { Text(u.symbol) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PasswordGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var options by remember { mutableStateOf(PasswordOptions(length = 16)) }
    var generatedKey by remember { mutableStateOf(PasswordGeneratorUtil.generate(options)) }
    val strength = remember(generatedKey) { PasswordGeneratorUtil.evaluateStrength(generatedKey) }

    val meterColor = when {
        strength.score < 0.36f -> AlertCoral
        strength.score < 0.65f -> PulseAmber
        else -> SignalEmerald
    }

    fun updateOptions(next: PasswordOptions = options) {
        options = next
        generatedKey = PasswordGeneratorUtil.generate(next)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NexoraTopBar(title = "Password Generator", subtitle = "Cryptographically secure random keys", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            NexoraGlassCard(
                borderColor = meterColor.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NeonStatusBadge("${strength.label} · ${strength.entropyBits} bits", meterColor)
                    IconButton(onClick = { updateOptions() }, modifier = Modifier.testTag("password_refresh")) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Regenerate key", tint = ElectricCyan)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = generatedKey,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.testTag("password_output")
                )
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { strength.score },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                    color = meterColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("Password", generatedKey))
                            Toast.makeText(context, "Password copied", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f).testTag("password_copy")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy")
                    }
                    NexoraGradientButton(
                        text = "New Key",
                        icon = Icons.Rounded.Refresh,
                        onClick = { updateOptions() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            NexoraGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Length: ${options.length}", style = MaterialTheme.typography.titleSmall)
                Slider(
                    value = options.length.toFloat(),
                    onValueChange = { updateOptions(options.copy(length = it.toInt())) },
                    valueRange = 6f..48f
                )
                KeyToggleRow("Uppercase letters", options.includeUpper) { updateOptions(options.copy(includeUpper = it)) }
                KeyToggleRow("Lowercase letters", options.includeLower) { updateOptions(options.copy(includeLower = it)) }
                KeyToggleRow("Digits (0–9)", options.includeDigits) { updateOptions(options.copy(includeDigits = it)) }
                KeyToggleRow("Special symbols", options.includeSymbols) { updateOptions(options.copy(includeSymbols = it)) }
                KeyToggleRow("Avoid lookalike characters", options.excludeAmbiguous) { updateOptions(options.copy(excludeAmbiguous = it)) }
            }
        }
    }
}

@Composable
private fun KeyToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
