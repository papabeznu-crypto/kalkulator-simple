package com.example

import com.example.calculator.CalculatorParser
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun standardArithmetic_isCorrect() {
        assertEquals(4.0, CalculatorParser.evaluate("2 + 2"), 1e-9)
        assertEquals(10.0, CalculatorParser.evaluate("15 - 5"), 1e-9)
        assertEquals(30.0, CalculatorParser.evaluate("5 × 6"), 1e-9)
        assertEquals(4.0, CalculatorParser.evaluate("12 ÷ 3"), 1e-9)
    }

    @Test
    fun operatorPrecedence_isCorrect() {
        assertEquals(14.0, CalculatorParser.evaluate("2 + 3 × 4"), 1e-9)
        assertEquals(10.0, CalculatorParser.evaluate("(2 + 3) × 2"), 1e-9)
    }

    @Test
    fun implicitMultiplication_isCorrect() {
        // "2(3+4)" -> "2*(3+4)" -> 14
        assertEquals(14.0, CalculatorParser.evaluate("2(3+4)"), 1e-9)
        // "(2+3)5" -> "(2+3)*5" -> 25
        assertEquals(25.0, CalculatorParser.evaluate("(2+3)5"), 1e-9)
    }

    @Test
    fun percentageCalculation_isCorrect() {
        // "500 × 10%" -> "500 * 10 / 100" -> 50
        assertEquals(50.0, CalculatorParser.evaluate("500 × 10%"), 1e-9)
    }

    @Test
    fun trigonometryDegrees_isCorrect() {
        // sin(30 degrees) = 0.5
        assertEquals(0.5, CalculatorParser.evaluate("sin(30)", isDegrees = true), 1e-9)
        // cos(60 degrees) = 0.5
        assertEquals(0.5, CalculatorParser.evaluate("cos(60)", isDegrees = true), 1e-9)
    }
}
