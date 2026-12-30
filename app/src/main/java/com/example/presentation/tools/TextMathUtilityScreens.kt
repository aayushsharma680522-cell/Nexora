package com.example.presentation.tools

import android.app.DatePickerDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.MathEvaluator
import com.example.ui.components.NexoraGlassCard
import com.example.ui.components.NexoraGradientButton
import com.example.ui.components.NexoraTopBar
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.PulseAmber
import com.example.ui.theme.SignalEmerald
import com.example.utils.analyzeText
import com.example.utils.calculateAge
import java.util.Calendar

@Composable
fun WordCounterScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var text by remember { mutableStateOf("") }
    val stats = remember(text) { analyzeText(text) }

    Column(modifier = Modifier.fillMaxSize()) {
        NexoraTopBar(title = "Word Counter", subtitle = "Live text analytics & reading time", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Words", stats.words.toString(), ElectricCyan, Modifier.weight(1f))
                StatCard("Chars", stats.characters.toString(), CosmicViolet, Modifier.weight(1f))
                StatCard("Sentences", stats.sentences.toString(), SignalEmerald, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("No Spaces", stats.charsNoSpaces.toString(), PulseAmber, Modifier.weight(1f))
                StatCard("Paragraphs", stats.paragraphs.toString(), NeonMagenta, Modifier.weight(1f))
                val readLabel = if (stats.readingTimeSec < 60) "${stats.readingTimeSec}s" else "${stats.readingTimeSec / 60}m"
                StatCard("Read Time", readLabel, ElectricCyan, Modifier.weight(1f))
            }

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Paste or write your text here to analyze…") },
                minLines = 8,
                maxLines = 16,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("word_counter_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { text = "" },
                    enabled = text.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Clear")
                }
                OutlinedButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Text", text))
                        Toast.makeText(context, "Text copied", Toast.LENGTH_SHORT).show()
                    },
                    enabled = text.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Copy")
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    NexoraGlassCard(borderColor = color.copy(alpha = 0.35f), modifier = modifier) {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontFamily = JetBrainsMonoFontFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AgeCalculatorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var birthYear by remember { mutableIntStateOf(2000) }
    var birthMonth by remember { mutableIntStateOf(0) } // 0-indexed
    var birthDay by remember { mutableIntStateOf(15) }

    val breakdown = remember(birthYear, birthMonth, birthDay) {
        calculateAge(birthYear, birthMonth, birthDay)
    }

    val monthNames = remember {
        listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NexoraTopBar(title = "Age Calculator", subtitle = "Exact age & birthday countdown", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            NexoraGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Date of Birth", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${monthNames[birthMonth]} $birthDay, $birthYear",
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = JetBrainsMonoFontFamily
                )
                Spacer(Modifier.height(14.dp))
                NexoraGradientButton(
                    text = "Pick Birth Date",
                    icon = Icons.Rounded.CalendarMonth,
                    onClick = {
                        val picker = DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                birthYear = y
                                birthMonth = m
                                birthDay = d
                            },
                            birthYear,
                            birthMonth,
                            birthDay
                        )
                        picker.datePicker.maxDate = Calendar.getInstance().timeInMillis
                        picker.show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "age_pick_date_button"
                )
            }

            if (breakdown == null) {
                Text("Please pick a valid date in the past.", color = AlertCoral, style = MaterialTheme.typography.bodyMedium)
            } else {
                NexoraGlassCard(borderColor = ElectricCyan.copy(alpha = 0.45f), modifier = Modifier.fillMaxWidth()) {
                    Text("Exact Age", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${breakdown.years}", fontFamily = JetBrainsMonoFontFamily, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = ElectricCyan)
                            Text("Years", style = MaterialTheme.typography.labelMedium)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${breakdown.months}", fontFamily = JetBrainsMonoFontFamily, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = CosmicViolet)
                            Text("Months", style = MaterialTheme.typography.labelMedium)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${breakdown.days}", fontFamily = JetBrainsMonoFontFamily, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = SignalEmerald)
                            Text("Days", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("Total Days", breakdown.totalDays.toString(), PulseAmber, Modifier.weight(1f))
                    StatCard("Total Weeks", breakdown.totalWeeks.toString(), NeonMagenta, Modifier.weight(1f))
                    StatCard("Next B-Day", "${breakdown.nextBirthdayDays}d", SignalEmerald, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun PercentageCalculatorScreen(onBack: () -> Unit) {
    var mode by remember { mutableIntStateOf(0) } // 0 = X% of Y, 1 = X is what % of Y, 2 = Discount / % Change
    var fieldA by remember { mutableStateOf("20") }
    var fieldB by remember { mutableStateOf("250") }

    val a = fieldA.toDoubleOrNull()
    val b = fieldB.toDoubleOrNull()

    val (labelA, labelB, resultText, detailText) = when (mode) {
        0 -> {
            val res = if (a != null && b != null) (a / 100.0) * b else null
            Quad(
                "Percentage (%)",
                "Of Value",
                res?.let { MathEvaluator.formatResult(it) } ?: "—",
                if (res != null && b != null) "Total +%: ${MathEvaluator.formatResult(b + res)} · Discounted: ${MathEvaluator.formatResult(b - res)}" else "Enter valid numbers"
            )
        }
        1 -> {
            val res = if (a != null && b != null && b != 0.0) (a / b) * 100.0 else null
            Quad(
                "Part Value",
                "Total Value",
                res?.let { "${MathEvaluator.formatResult(it)}%" } ?: "—",
                if (res != null) "$fieldA is ${MathEvaluator.formatResult(res)}% of $fieldB" else "Total cannot be zero"
            )
        }
        else -> {
            val res = if (a != null && b != null && a != 0.0) ((b - a) / a) * 100.0 else null
            val diff = if (a != null && b != null) b - a else null
            Quad(
                "Original Value",
                "New Value",
                res?.let { "${if (it >= 0) "+" else ""}${MathEvaluator.formatResult(it)}%" } ?: "—",
                if (diff != null) "Difference: ${MathEvaluator.formatResult(diff)}" else "Original value cannot be zero"
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NexoraTopBar(title = "Percentage Calc", subtitle = "Ratios, discounts & growth deltas", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = mode == 0, onClick = { mode = 0 }, label = { Text("X% of Y") })
                FilterChip(selected = mode == 1, onClick = { mode = 1 }, label = { Text("Ratio %") })
                FilterChip(selected = mode == 2, onClick = { mode = 2 }, label = { Text("% Change") })
            }

            NexoraGlassCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = fieldA,
                    onValueChange = { fieldA = it },
                    label = { Text(labelA) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("percent_input_a")
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = fieldB,
                    onValueChange = { fieldB = it },
                    label = { Text(labelB) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("percent_input_b")
                )
            }

            NexoraGlassCard(borderColor = ElectricCyan.copy(alpha = 0.45f), modifier = Modifier.fillMaxWidth()) {
                Text("Result", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = resultText,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = ElectricCyan,
                    modifier = Modifier.testTag("percent_result")
                )
                Spacer(Modifier.height(6.dp))
                Text(detailText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private data class Quad(val a: String, val b: String, val c: String, val d: String)
