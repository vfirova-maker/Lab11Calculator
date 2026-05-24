package com.example.lab11calculator


/**
 * Перерахування доступних математичних операцій
 */
enum class CalculatorOperation(val symbol: String) {
    ADD("+"),
    SUBTRACT("-"),
    MULTIPLY("×"),
    DIVIDE("÷")
}

/**
 * Клас для збереження поточного стану екрана калькулятора
 */
data class CalculatorState(
    val number1: String = "",       // Перше введене число
    val number2: String = "",       // Друге введене число
    val operation: CalculatorOperation? = null, // Обрана операція
    val displayText: String = "0"   // Те, що користувач бачить на екрані
)

/**
 * Обробка натискань на кнопки та математичні обчислення
 */
fun calculateAction(action: String, state: CalculatorState): CalculatorState {
    return when (action) {
        "C" -> CalculatorState() // Повне очищення поля

        "=" -> {
            if (state.number1.isEmpty() || state.number2.isEmpty() || state.operation == null) {
                return state
            }
            val num1 = state.number1.toDoubleOrNull() ?: 0.0
            val num2 = state.number2.toDoubleOrNull() ?: 0.0

            val result = when (state.operation) {
                CalculatorOperation.ADD -> num1 + num2
                CalculatorOperation.SUBTRACT -> num1 - num2
                CalculatorOperation.MULTIPLY -> num1 * num2
                CalculatorOperation.DIVIDE -> {
                    // ОБРОБКА ДІЛЕННЯ НА НУЛЬ
                    if (num2 == 0.0) {
                        return CalculatorState(displayText = "Помилка: / за 0")
                    }
                    num1 / num2
                }
            }

            // Форматуємо результат (прибираємо .0, якщо число ціле)
            val formattedResult = if (result % 1 == 0.0) {
                result.toInt().toString()
            } else {
                result.toString()
            }

            CalculatorState(displayText = formattedResult, number1 = formattedResult)
        }

        "+", "-", "×", "÷" -> {
            val op = when (action) {
                "+" -> CalculatorOperation.ADD
                "-" -> CalculatorOperation.SUBTRACT
                "×" -> CalculatorOperation.MULTIPLY
                else -> CalculatorOperation.DIVIDE
            }
            if (state.number1.isNotEmpty() && state.operation == null) {
                CalculatorState(
                    number1 = state.number1,
                    operation = op,
                    displayText = state.number1 + " " + op.symbol
                )
            } else state
        }

        else -> { // Якщо натиснуто цифру (0-9) або крапку
            if (state.operation == null) {
                val newNum = if (state.displayText == "0" && action != ".") action else state.number1 + action
                CalculatorState(number1 = newNum, displayText = newNum)
            } else {
                val newNum2 = state.number2 + action
                CalculatorState(
                    number1 = state.number1,
                    operation = state.operation,
                    number2 = newNum2,
                    displayText = state.number1 + " " + state.operation.symbol + " " + newNum2
                )
            }
        }
    }
}