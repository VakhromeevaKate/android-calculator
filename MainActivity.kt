package com.example.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle.Companion.Italic
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.ui.theme.CalculatorTheme
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.math.sin
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.ln

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculatorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CalculatorScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen() {
    var display by remember { mutableStateOf("0") }
    var firstNumber by remember { mutableStateOf("") }
    var operation by remember { mutableStateOf("") }
    var clearDisplay by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Калькулятор",
                        fontSize = 20.sp,
                        fontStyle = Italic,
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Text(
                text = display,
                fontSize = 25.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            CalculatorKeyboard(
                onDigitClick = { digit ->
                    display = when {
                        display == "0" || clearDisplay -> digit
                        else -> display + digit
                    }
                    clearDisplay = false
                },
                onOperationClick = { op ->
                    if (firstNumber.isEmpty()) {
                        firstNumber = display
                        operation = op
                        clearDisplay = true
                    }
                },
                onEqualsClick = {
                    if (firstNumber.isNotEmpty() && operation.isNotEmpty()) {
                        val first = firstNumber.toDoubleOrNull() ?: 0.0
                        val second = display.toDoubleOrNull() ?: 0.0

                        display = when (operation) {
                            "+" -> (first + second).toString()
                            "-" -> (first - second).toString()
                            "*" -> (first * second).toString()
                            "/" -> {
                                if (second != 0.0) {
                                    (first / second).toString()
                                } else {
                                    "Ошибка"
                                }
                            }
                            "^" -> first.pow(second).toString()
                            else -> display
                        }

                        firstNumber = ""
                        operation = ""
                        clearDisplay = true
                    }
                },
                onClearClick = {
                    display = "0"
                    firstNumber = ""
                    operation = ""
                    clearDisplay = false
                },
                onDotClick = {
                    if (!display.contains(".")) {
                        display += "."
                    }
                },
                onUnaryClick = { func ->
                    val current = display.toDoubleOrNull()
                    if (current != null) {
                        display = when (func) {
                            "√" -> {
                                if (current < 0) "Ошибка"
                                else sqrt(current).toString()
                            }
                            "x²" -> (current * current).toString()
                            "1/x" -> {
                                if (current == 0.0) "Ошибка"
                                else (1.0 / current).toString()
                            }
                            "sin" -> {
                                val radians = Math.toRadians(current)
                                sin(radians).toString()
                            }
                            "cos" -> {
                                val radians = Math.toRadians(current)
                                cos(radians).toString()
                            }
                            "log" -> {
                                if (current <= 0) "Ошибка"
                                else log10(current).toString()
                            }
                            "ln" -> {
                                if (current <= 0) "Ошибка"
                                else ln(current).toString()
                            }
                            else -> display
                        }
                        firstNumber = ""
                        operation = ""
                        clearDisplay = true
                    }
                }
            )
        }
    }
}

@Composable
fun CalculatorKeyboard(
    onDigitClick: (String) -> Unit,
    onOperationClick: (String) -> Unit,
    onEqualsClick: () -> Unit,
    onClearClick: () -> Unit,
    onDotClick: () -> Unit,
    onUnaryClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Строка 1: C и /
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onClearClick,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(
                    text = "C",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = { onOperationClick("/") },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text(
                    text = "/",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Строка 2: 7 8 9 *
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CreateDigitButton("7", onDigitClick)
            CreateDigitButton("8", onDigitClick)
            CreateDigitButton("9", onDigitClick)
            Button(
                onClick = { onOperationClick("*") },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text(
                    text = "×",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Строка 3: 4 5 6 -
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CreateDigitButton("4", onDigitClick)
            CreateDigitButton("5", onDigitClick)
            CreateDigitButton("6", onDigitClick)
            Button(
                onClick = { onOperationClick("-") },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text(
                    text = "-",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Строка 4: 1 2 3 +
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CreateDigitButton("1", onDigitClick)
            CreateDigitButton("2", onDigitClick)
            CreateDigitButton("3", onDigitClick)
            Button(
                onClick = { onOperationClick("+") },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text(
                    text = "+",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Строка 5: 0 . =
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onDigitClick("0") },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "0",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onDotClick,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = ".",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onEqualsClick,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = "=",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Строка 6: √, ^, x², 1/x
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onUnaryClick("√") },
                modifier = Modifier.weight(1f).fillMaxSize(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("√", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { onOperationClick("^") },
                modifier = Modifier.weight(1f).fillMaxSize(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("^", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { onUnaryClick("x²") },
                modifier = Modifier.weight(1f).fillMaxSize(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("x²", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { onUnaryClick("1/x") },
                modifier = Modifier.weight(1f).fillMaxSize(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("1/x", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Строка 7: sin, cos, log, ln
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onUnaryClick("sin") },
                modifier = Modifier.weight(1f).fillMaxSize(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("sin", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { onUnaryClick("cos") },
                modifier = Modifier.weight(1f).fillMaxSize(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("cos", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { onUnaryClick("log") },
                modifier = Modifier.weight(1f).fillMaxSize(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("log", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { onUnaryClick("ln") },
                modifier = Modifier.weight(1f).fillMaxSize(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("ln", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CreateDigitButton(digit: String, onClick: (String) -> Unit) {
    Button(
        onClick = { onClick(digit) },
        modifier = Modifier
            .width(100.dp)
            .fillMaxSize(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = digit,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview
@Composable
fun Test() {
    CreateDigitButton(
        "9",
        onClick = {}
    )
}