package com.example.mycalculadora


class CalculatorLogic {

    fun calculate(
        num1: Double,
        num2: Double,
        operation: String
    ): Double {
        return when (operation) {
            "+" -> num1 + num2
            "-" -> num1 - num2
            "*" -> num1 * num2
            "/" -> if (num2 != 0.0) num1 / num2 else 0.0
            else -> 0.0
        }
    }
}