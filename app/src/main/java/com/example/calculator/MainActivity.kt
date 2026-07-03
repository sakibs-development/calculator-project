package com.example.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.ui.theme.CalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculatorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF17171C) // Modern dark background
                ) {
                    CalculatorScreen()
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    var display by remember { mutableStateOf("0") }
    var firstOperand by remember { mutableStateOf<Double?>(null) }
    var pendingOperator by remember { mutableStateOf<String?>(null) }
    var shouldReset by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf<List<String>>(emptyList()) }
    var showHistory by remember { mutableStateOf(false) }

    fun onDigitClick(digit: String) {
        if (shouldReset) {
            display = if (digit == ".") "0." else digit
            shouldReset = false
        } else {
            if (digit == "." && display.contains(".")) return
            if (display == "0" && digit != ".") {
                display = digit
            } else {
                if (display.length < 10) {
                    display += digit
                }
            }
        }
    }

    fun onOperatorClick(op: String) {
        if (op == "±") {
            display = if (display.startsWith("-")) display.drop(1) else "-$display"
            return
        }
        if (op == "%") {
            val value = display.toDoubleOrNull() ?: 0.0
            display = (value / 100).toString().let {
                if (it.endsWith(".0")) it.dropLast(2) else it
            }
            return
        }
        firstOperand = display.toDoubleOrNull()
        pendingOperator = op
        shouldReset = true
    }

    fun onEqualClick() {
        val secondOperand = display.toDoubleOrNull()
        if (firstOperand != null && pendingOperator != null && secondOperand != null) {
            val result = when (pendingOperator) {
                "+" -> firstOperand!! + secondOperand
                "-" -> firstOperand!! - secondOperand
                "*" -> firstOperand!! * secondOperand
                "/" -> if (secondOperand != 0.0) firstOperand!! / secondOperand else Double.NaN
                else -> 0.0
            }
            val formattedFirst = if (firstOperand.toString().endsWith(".0")) firstOperand.toString().dropLast(2) else firstOperand.toString()
            val formattedSecond = if (secondOperand.toString().endsWith(".0")) secondOperand.toString().dropLast(2) else secondOperand.toString()
            val formattedResult = result.toString().let {
                if (it.endsWith(".0")) it.dropLast(2) else it
            }
            
            // Add to history
            val calculation = "$formattedFirst $pendingOperator $formattedSecond = $formattedResult"
            history = (listOf(calculation) + history).take(20)

            display = formattedResult
            if (display.length > 10) display = display.take(10)
            firstOperand = null
            pendingOperator = null
            shouldReset = true
        }
    }

    fun onClearClick() {
        display = "0"
        firstOperand = null
        pendingOperator = null
        shouldReset = false
    }

    fun onDeleteClick() {
        if (shouldReset) {
            onClearClick()
        } else if (display != "0") {
            display = if (display.length > 1) display.dropLast(1) else "0"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 32.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        // Header with Logo and History Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { showHistory = !showHistory }) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = "History",
                    tint = if (showHistory) Color(0xFF4B5EFC) else Color.White
                )
            }

            // App Logo in Center
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_logo),
                    contentDescription = "App Logo",
                    tint = Color(0xFF4B5EFC),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "CALC",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                )
            }

            if (showHistory && history.isNotEmpty()) {
                IconButton(onClick = { history = emptyList() }) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = "Clear History",
                        tint = Color.Red.copy(alpha = 0.7f)
                    )
                }
            } else {
                // Placeholder to keep logo centered
                Spacer(modifier = Modifier.size(48.dp))
            }
        }

        // Display or History Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.BottomEnd
        ) {
            if (showHistory) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    reverseLayout = true,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(history) { item ->
                        Text(
                            text = item,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = Color.Gray,
                                textAlign = TextAlign.End
                            )
                        )
                    }
                }
            } else {
                Column(horizontalAlignment = Alignment.End) {
                    if (pendingOperator != null && firstOperand != null) {
                        Text(
                            text = "${if (firstOperand.toString().endsWith(".0")) firstOperand.toString().dropLast(2) else firstOperand.toString()} $pendingOperator",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = Color.Gray,
                                fontWeight = FontWeight.Light
                            ),
                            textAlign = TextAlign.End
                        )
                    }
                    Text(
                        text = display,
                        modifier = Modifier.padding(bottom = 8.dp),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 80.sp,
                            fontWeight = FontWeight.Light,
                            color = Color.White
                        ),
                        textAlign = TextAlign.End,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = Color(0xFF2E2F3E), thickness = 1.dp)
        Spacer(modifier = Modifier.height(16.dp))

        // Buttons Grid
        val buttons = listOf(
            listOf("C", "⌫", "%", "/"),
            listOf("7", "8", "9", "*"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "=")
        )

        buttons.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { symbol ->
                    val isOperator = symbol in listOf("/", "*", "-", "+", "=")
                    val isSpecial = symbol in listOf("C", "⌫", "%")
                    
                    val backgroundColor = when {
                        symbol == "=" || isOperator -> Color(0xFF4B5EFC) // Modern blue
                        isSpecial -> Color(0xFF4E505F) // Grey
                        else -> Color(0xFF2E2F3E) // Darker grey for numbers
                    }

                    CalculatorButton(
                        symbol = symbol,
                        onClick = {
                            when {
                                symbol.all { it.isDigit() } || symbol == "." -> onDigitClick(symbol)
                                symbol == "C" -> onClearClick()
                                symbol == "⌫" -> onDeleteClick()
                                symbol == "=" -> onEqualClick()
                                else -> onOperatorClick(symbol)
                            }
                        },
                        backgroundColor = backgroundColor,
                        contentColor = Color.White,
                        modifier = Modifier.weight(if (symbol == "0") 2f else 1f)
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(
    symbol: String,
    onClick: () -> Unit,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .aspectRatio(if (symbol == "0") 2.2f else 1f),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
    ) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 28.sp,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CalculatorPreview() {
    CalculatorTheme {
        CalculatorScreen()
    }
}
