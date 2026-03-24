package com.ramanirushabh.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ramanirushabh.calculator.ui.theme.CalculatorTheme
import java.math.BigDecimal

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculatorTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CalculatorScreen()
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    var state by remember { mutableStateOf(CalculatorState()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Calculator",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(20.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = state.expression.ifBlank { " " },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = state.display,
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CalculatorButtonRow(
                buttons = listOf(
                    CalculatorButtonSpec("AC", ButtonKind.Function) { state = state.reset() },
                    CalculatorButtonSpec("±", ButtonKind.Function) { state = state.toggleSign() },
                    CalculatorButtonSpec("%", ButtonKind.Function) { state = state.percent() },
                    CalculatorButtonSpec("÷", ButtonKind.Operator) { state = state.applyOperation(Operation.Divide) }
                )
            )

            CalculatorButtonRow(
                buttons = listOf(
                    CalculatorButtonSpec("7", ButtonKind.Number) { state = state.inputDigit("7") },
                    CalculatorButtonSpec("8", ButtonKind.Number) { state = state.inputDigit("8") },
                    CalculatorButtonSpec("9", ButtonKind.Number) { state = state.inputDigit("9") },
                    CalculatorButtonSpec("×", ButtonKind.Operator) { state = state.applyOperation(Operation.Multiply) }
                )
            )

            CalculatorButtonRow(
                buttons = listOf(
                    CalculatorButtonSpec("4", ButtonKind.Number) { state = state.inputDigit("4") },
                    CalculatorButtonSpec("5", ButtonKind.Number) { state = state.inputDigit("5") },
                    CalculatorButtonSpec("6", ButtonKind.Number) { state = state.inputDigit("6") },
                    CalculatorButtonSpec("-", ButtonKind.Operator) { state = state.applyOperation(Operation.Subtract) }
                )
            )

            CalculatorButtonRow(
                buttons = listOf(
                    CalculatorButtonSpec("1", ButtonKind.Number) { state = state.inputDigit("1") },
                    CalculatorButtonSpec("2", ButtonKind.Number) { state = state.inputDigit("2") },
                    CalculatorButtonSpec("3", ButtonKind.Number) { state = state.inputDigit("3") },
                    CalculatorButtonSpec("+", ButtonKind.Operator) { state = state.applyOperation(Operation.Add) }
                )
            )

            CalculatorButtonRow(
                buttons = listOf(
                    CalculatorButtonSpec("0", ButtonKind.Number, weight = 2f) { state = state.inputDigit("0") },
                    CalculatorButtonSpec(".", ButtonKind.Number) { state = state.inputDecimal() },
                    CalculatorButtonSpec("=", ButtonKind.Equal) { state = state.calculateResult() }
                )
            )
        }
    }
}

@Composable
private fun CalculatorButtonRow(buttons: List<CalculatorButtonSpec>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        buttons.forEach { spec ->
            CalculatorButton(
                label = spec.label,
                kind = spec.kind,
                modifier = Modifier
                    .weight(spec.weight)
                    .aspectRatio(if (spec.weight > 1f) 2f else 1f),
                onClick = spec.onClick
            )
        }
    }
}

@Composable
private fun CalculatorButton(
    label: String,
    kind: ButtonKind,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = when (kind) {
        ButtonKind.Number -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        )

        ButtonKind.Function -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )

        ButtonKind.Operator -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        )

        ButtonKind.Equal -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    }

    val shape = if (kind == ButtonKind.Equal) RoundedCornerShape(30.dp) else CircleShape

    Button(
        onClick = onClick,
        modifier = modifier,
        shape = shape,
        colors = colors,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
    ) {
        Text(
            text = label,
            fontSize = when (kind) {
                ButtonKind.Equal -> 28.sp
                else -> 24.sp
            },
            fontWeight = FontWeight.SemiBold
        )
    }
}

private data class CalculatorButtonSpec(
    val label: String,
    val kind: ButtonKind,
    val weight: Float = 1f,
    val onClick: () -> Unit
)

private enum class ButtonKind {
    Number,
    Function,
    Operator,
    Equal
}

private enum class Operation {
    Add,
    Subtract,
    Multiply,
    Divide
}

private data class CalculatorState(
    val display: String = "0",
    val expression: String = "",
    val storedValue: Double? = null,
    val pendingOperation: Operation? = null,
    val clearOnNextInput: Boolean = false,
    val error: Boolean = false
) {
    fun reset(): CalculatorState = CalculatorState()

    fun inputDigit(digit: String): CalculatorState {
        if (error) {
            return CalculatorState(display = digit)
        }

        val nextDisplay = when {
            clearOnNextInput -> digit
            display == "0" -> digit
            else -> display + digit
        }

        return copy(
            display = nextDisplay,
            expression = expression,
            clearOnNextInput = false
        )
    }

    fun inputDecimal(): CalculatorState {
        if (error) {
            return CalculatorState(display = "0.")
        }

        if (clearOnNextInput) {
            return copy(display = "0.", clearOnNextInput = false)
        }

        if (display.contains('.')) {
            return this
        }

        return copy(display = "$display.")
    }

    fun toggleSign(): CalculatorState {
        if (error || display == "0") return this
        return copy(display = if (display.startsWith("-")) display.removePrefix("-") else "-$display")
    }

    fun percent(): CalculatorState {
        if (error) return this
        val value = display.toDoubleOrNull() ?: return this
        return copy(display = formatNumber(value / 100.0), clearOnNextInput = true)
    }

    fun applyOperation(operation: Operation): CalculatorState {
        if (error) {
            return this
        }

        val current = display.toDoubleOrNull() ?: 0.0
        val result = when {
            storedValue == null -> current
            pendingOperation == null -> current
            clearOnNextInput -> storedValue
            else -> evaluate(storedValue, current, pendingOperation)
        }

        if (result.isNaN() || result.isInfinite()) {
            return CalculatorState(display = "Error", error = true)
        }

        return copy(
            display = formatNumber(result),
            expression = "${formatExpression(result)} ${symbolFor(operation)}",
            storedValue = result,
            pendingOperation = operation,
            clearOnNextInput = true
        )
    }

    fun calculateResult(): CalculatorState {
        if (error) return this

        if (clearOnNextInput) return this

        val left = storedValue ?: return this
        val right = display.toDoubleOrNull() ?: return this
        val operation = pendingOperation ?: return this
        val result = evaluate(left, right, operation)

        if (result.isNaN() || result.isInfinite()) {
            return CalculatorState(display = "Error", error = true)
        }

        return copy(
            display = formatNumber(result),
            expression = "",
            storedValue = null,
            pendingOperation = null,
            clearOnNextInput = true
        )
    }

    private fun evaluate(left: Double, right: Double, operation: Operation): Double {
        return when (operation) {
            Operation.Add -> left + right
            Operation.Subtract -> left - right
            Operation.Multiply -> left * right
            Operation.Divide -> left / right
        }
    }

    private fun formatExpression(value: Double): String {
        return formatNumber(value)
    }

    private fun symbolFor(operation: Operation): String {
        return when (operation) {
            Operation.Add -> "+"
            Operation.Subtract -> "-"
            Operation.Multiply -> "×"
            Operation.Divide -> "÷"
        }
    }

    private fun formatNumber(value: Double): String {
        return BigDecimal.valueOf(value)
            .stripTrailingZeros()
            .toPlainString()
    }
}

@Preview(showBackground = true)
@Composable
private fun CalculatorScreenPreview() {
    CalculatorTheme {
        CalculatorScreen()
    }
}
