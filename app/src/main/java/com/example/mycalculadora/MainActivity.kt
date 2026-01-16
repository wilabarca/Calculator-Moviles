package com.example.mycalculadora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mycalculadora.CalculatorLogic
import com.example.mycalculadora.ui.theme.components.CalcButton
import com.example.mycalculadora.ui.theme.components.NumberRow
import com.example.mycalculadora.ui.theme.MycalculadoraTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MycalculadoraTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculatorScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {

    var firstNumber by remember { mutableStateOf("") }
    var currentOperation by remember { mutableStateOf("") }
    var secondNumber by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var isNewNumber by remember { mutableStateOf(true) }

    val calculator = remember { CalculatorLogic() }

    // Construir la operación completa para mostrar arriba
    val operationDisplay = buildString {
        if (firstNumber.isNotEmpty()) {
            append(firstNumber)
            if (currentOperation.isNotEmpty()) {
                val symbol = when(currentOperation) {
                    "+" -> " + "
                    "-" -> " - "
                    "*" -> " × "
                    "/" -> " ÷ "
                    else -> ""
                }
                append(symbol)
                if (secondNumber.isNotEmpty()) {
                    append(secondNumber)
                }
            }
        }
    }

    // Lo que se muestra abajo (el número actual o resultado)
    val mainDisplay = when {
        result.isNotEmpty() -> result
        secondNumber.isNotEmpty() -> secondNumber
        firstNumber.isNotEmpty() && currentOperation.isEmpty() -> firstNumber
        else -> "0"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        // Área de display con dos líneas
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Operación completa (arriba, más pequeña y transparente)
            Text(
                text = operationDisplay,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 32.sp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                textAlign = TextAlign.End,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            // Resultado o número actual (abajo, más grande)
            Text(
                text = mainDisplay,
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 48.sp),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

            NumberRow("7", "8", "9") { number ->
                if (currentOperation.isEmpty()) {
                    // No hay operación, estamos ingresando el primer número
                    if (firstNumber == "0" || isNewNumber) {
                        firstNumber = number
                        isNewNumber = false
                    } else {
                        firstNumber += number
                    }
                } else {
                    // Ya hay operación, ingresamos el segundo número
                    if (isNewNumber) {
                        secondNumber = number
                        isNewNumber = false
                    } else {
                        secondNumber += number
                    }
                }
                result = ""
            }

            NumberRow("4", "5", "6") { number ->
                if (currentOperation.isEmpty()) {
                    if (firstNumber == "0" || isNewNumber) {
                        firstNumber = number
                        isNewNumber = false
                    } else {
                        firstNumber += number
                    }
                } else {
                    if (isNewNumber) {
                        secondNumber = number
                        isNewNumber = false
                    } else {
                        secondNumber += number
                    }
                }
                result = ""
            }

            NumberRow("1", "2", "3") { number ->
                if (currentOperation.isEmpty()) {
                    if (firstNumber == "0" || isNewNumber) {
                        firstNumber = number
                        isNewNumber = false
                    } else {
                        firstNumber += number
                    }
                } else {
                    if (isNewNumber) {
                        secondNumber = number
                        isNewNumber = false
                    } else {
                        secondNumber += number
                    }
                }
                result = ""
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalcButton("0", Modifier.weight(2f)) {
                    if (currentOperation.isEmpty()) {
                        if (firstNumber != "0") {
                            firstNumber += "0"
                        }
                    } else {
                        if (isNewNumber) {
                            secondNumber = "0"
                            isNewNumber = false
                        } else {
                            if (secondNumber != "0") {
                                secondNumber += "0"
                            }
                        }
                    }
                    result = ""
                }
                CalcButton("C", Modifier.weight(1f)) {
                    firstNumber = ""
                    currentOperation = ""
                    secondNumber = ""
                    result = ""
                    isNewNumber = true
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "+" to "+",
                    "-" to "-",
                    "×" to "*",
                    "÷" to "/"
                ).forEach { (symbol, op) ->
                    CalcButton(symbol, Modifier.weight(1f)) {
                        if (firstNumber.isNotEmpty() && secondNumber.isNotEmpty() && currentOperation.isNotEmpty()) {
                            // Calcular resultado intermedio
                            val calcResult = calculator.calculate(
                                firstNumber.toDouble(),
                                secondNumber.toDouble(),
                                currentOperation
                            )
                            firstNumber = if (calcResult % 1.0 == 0.0) {
                                calcResult.toInt().toString()
                            } else {
                                calcResult.toString()
                            }
                        } else if (secondNumber.isNotEmpty()) {
                            firstNumber = secondNumber
                        }
                        currentOperation = op
                        secondNumber = ""
                        result = ""
                        isNewNumber = true
                    }
                }
            }

            CalcButton("=", Modifier.fillMaxWidth()) {
                if (firstNumber.isNotEmpty() && secondNumber.isNotEmpty() && currentOperation.isNotEmpty()) {
                    try {
                        val calcResult = calculator.calculate(
                            firstNumber.toDouble(),
                            secondNumber.toDouble(),
                            currentOperation
                        )

                        // Formatear resultado para quitar decimales innecesarios
                        result = if (calcResult % 1.0 == 0.0) {
                            calcResult.toInt().toString()
                        } else {
                            calcResult.toString()
                        }

                        // Mantener la operación visible
                        firstNumber = result
                        currentOperation = ""
                        secondNumber = ""
                        isNewNumber = true

                    } catch (e: Exception) {
                        result = "Error"
                    }
                }
            }
        }
    }
}