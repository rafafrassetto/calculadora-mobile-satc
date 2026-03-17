package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculadoraScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun CalculadoraScreen(modifier: Modifier = Modifier) {
    var display by remember { mutableStateOf("0") }
    var history by remember { mutableStateOf("") }
    var operand by remember { mutableStateOf("") }
    var operator by remember { mutableStateOf("") }
    var isNewOperand by remember { mutableStateOf(true) }

    fun onAction(action: String) {
        when (action) {
            "C" -> {
                display = "0"
                history = ""
                operand = ""
                operator = ""
                isNewOperand = true
            }
            "+", "-", "*", "/" -> {
                if (operand.isNotEmpty() && !isNewOperand) {
                    val result = calculate(operand.toDoubleOrNull() ?: 0.0, display.toDoubleOrNull() ?: 0.0, operator)
                    display = formatResult(result)
                }
                operand = display
                operator = action
                history = "$operand $operator"
                isNewOperand = true
            }
            "=" -> {
                if (operand.isNotEmpty() && operator.isNotEmpty() && !isNewOperand) {
                    val result = calculate(operand.toDoubleOrNull() ?: 0.0, display.toDoubleOrNull() ?: 0.0, operator)
                    history = "$operand $operator $display ="
                    display = formatResult(result)
                    operand = display
                    operator = ""
                    isNewOperand = true
                }
            }
            else -> {
                if (isNewOperand) {
                    display = action
                    isNewOperand = false
                } else {
                    display = if (display == "0") action else display + action
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF333333))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.35f)
                .background(Color.Black)
                .padding(24.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = history,
                color = Color.Gray,
                fontSize = 24.sp,
                maxLines = 1,
                textAlign = TextAlign.End
            )
            Text(
                text = display,
                color = Color.White,
                fontSize = 64.sp,
                fontWeight = FontWeight.Light,
                maxLines = 1,
                textAlign = TextAlign.End
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.65f)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val buttons = listOf(
                listOf("7", "8", "9", "/"),
                listOf("4", "5", "6", "*"),
                listOf("1", "2", "3", "-"),
                listOf("0", "C", "=", "+")
            )

            buttons.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { text ->
                        CalculatorButton(
                            text = text,
                            modifier = Modifier.weight(1f),
                            onClick = { onAction(text) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(50.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A629B))
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

fun calculate(op1: Double, op2: Double, operator: String): Double {
    return when (operator) {
        "+" -> op1 + op2
        "-" -> op1 - op2
        "*" -> op1 * op2
        "/" -> if (op2 != 0.0) op1 / op2 else Double.NaN
        else -> op2
    }
}

fun formatResult(result: Double): String {
    return if (result.isNaN()) "Erro"
    else if (result % 1 == 0.0) result.toLong().toString()
    else result.toString()
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewCalculadora() {
    MyApplicationTheme {
        CalculadoraScreen()
    }
}