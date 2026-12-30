package com.example.presentation.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.MathEvaluator
import com.example.services.FeedbackHelper
import com.example.ui.components.NexoraGlassCard
import com.example.ui.components.NexoraTopBar
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonIndigo

@Composable
fun CalculatorScreen(
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onBack: () -> Unit
) {
    CalculatorBody(
        title = "Calculator",
        subtitle = "Fast everyday arithmetic",
        scientific = false,
        soundEnabled = soundEnabled,
        hapticsEnabled = hapticsEnabled,
        onBack = onBack
    )
}

@Composable
fun ScientificCalculatorScreen(
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onBack: () -> Unit
) {
    CalculatorBody(
        title = "Scientific Calculator",
        subtitle = "Trig, logs, powers & factorials",
        scientific = true,
        soundEnabled = soundEnabled,
        hapticsEnabled = hapticsEnabled,
        onBack = onBack
    )
}

@Composable
private fun CalculatorBody(
    title: String,
    subtitle: String,
    scientific: Boolean,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current

    var expression by remember { mutableStateOf("") }
    var displayResult by remember { mutableStateOf("0") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var useDegrees by remember { mutableStateOf(true) }
    val history = remember { mutableStateListOf<String>() }

    fun clickFeedback(heavy: Boolean = false) {
        FeedbackHelper.performHaptic(context, hapticsEnabled, heavy)
        FeedbackHelper.playClickSound(view, soundEnabled)
    }

    fun evaluatePreview(expr: String) {
        errorText = null
        if (expr.isBlank()) {
            displayResult = "0"
            return
        }
        MathEvaluator.evaluate(expr, useDegrees).onSuccess { value ->
            displayResult = MathEvaluator.formatResult(value)
        }
    }

    fun pressKey(key: String) {
        when (key) {
            "C" -> {
                clickFeedback(true)
                expression = ""
                displayResult = "0"
                errorText = null
            }
            "⌫" -> {
                clickFeedback()
                if (expression.isNotEmpty()) {
                    expression = expression.dropLast(1)
                    evaluatePreview(expression)
                }
            }
            "=" -> {
                clickFeedback(true)
                if (expression.isBlank()) return
                MathEvaluator.evaluate(expression, useDegrees).onSuccess { value ->
                    val formatted = MathEvaluator.formatResult(value)
                    history.add(0, "$expression = $formatted")
                    if (history.size > 12) history.removeAt(history.lastIndex)
                    displayResult = formatted
                    expression = formatted
                    errorText = null
                }.onFailure { err ->
                    errorText = err.message ?: "Invalid expression"
                }
            }
            else -> {
                clickFeedback()
                expression += key
                evaluatePreview(expression)
            }
        }
    }

    val basicRows = listOf(
        listOf("C", "(", ")", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "⌫", "=")
    )

    val sciRow1 = listOf("sin(", "cos(", "tan(", "√(", "^")
    val sciRow2 = listOf("ln(", "log(", "π", "e", "!")
    val sciRow3 = listOf("asin(", "acos(", "atan(", "abs(", "%")

    Column(modifier = Modifier.fillMaxSize()) {
        NexoraTopBar(
            title = title,
            subtitle = subtitle,
            onBack = onBack,
            actions = {
                if (scientific) {
                    FilterChip(
                        selected = useDegrees,
                        onClick = {
                            useDegrees = !useDegrees
                            evaluatePreview(expression)
                        },
                        label = { Text(if (useDegrees) "DEG" else "RAD") }
                    )
                }
            }
        )

        if (history.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(history) { item ->
                    Surface(
                        color = CosmicViolet.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.clickable {
                            expression = item.substringAfterLast("= ").trim()
                            evaluatePreview(expression)
                        }
                    ) {
                        Text(
                            text = item,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // Display Card
        NexoraGlassCard(
            borderColor = ElectricCyan.copy(alpha = 0.3f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = expression.ifBlank { " " },
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().testTag("calc_expression")
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = errorText ?: displayResult,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = if (errorText != null) 20.sp else 40.sp,
                fontWeight = FontWeight.Bold,
                color = if (errorText != null) AlertCoral else ElectricCyan,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().testTag("calc_result")
            )
        }

        Spacer(Modifier.weight(1f))

        // Scientific function rows
        if (scientific) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(sciRow1, sciRow2, sciRow3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { key ->
                            CalcKey(
                                label = key.removeSuffix("("),
                                background = NeonIndigo.copy(alpha = 0.22f),
                                contentColor = ElectricCyan,
                                heightDp = 48,
                                modifier = Modifier.weight(1f),
                                onClick = { pressKey(key) }
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // Core Keypad
        Column(
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            basicRows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { key ->
                        val isEquals = key == "="
                        val isClear = key == "C"
                        val isOp = key in listOf("÷", "×", "−", "+", "(", ")")
                        val bg = when {
                            isEquals -> ElectricCyan
                            isClear -> AlertCoral.copy(alpha = 0.22f)
                            isOp -> CosmicViolet.copy(alpha = 0.24f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val fg = when {
                            isEquals -> Color(0xFF05030B)
                            isClear -> AlertCoral
                            isOp -> ElectricCyan
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        CalcKey(
                            label = key,
                            background = bg,
                            contentColor = fg,
                            heightDp = if (scientific) 56 else 68,
                            modifier = Modifier.weight(1f),
                            onClick = { pressKey(key) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcKey(
    label: String,
    background: Color,
    contentColor: Color,
    heightDp: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(heightDp.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(background)
            .clickable(onClick = onClick)
            .testTag("calc_key_$label"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = if (label.length > 2) 13.sp else 21.sp,
            fontWeight = FontWeight.SemiBold,
            color = contentColor
        )
    }
}
