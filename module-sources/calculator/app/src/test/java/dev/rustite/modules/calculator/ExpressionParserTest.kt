package dev.rustite.modules.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.math.BigDecimal

class ExpressionParserTest {
    private fun evaluate(source: String): String =
        MainActivity.ExpressionParser(source).parse().stripTrailingZeros().toPlainString()

    @Test
    fun preservesExactDecimalArithmetic() {
        assertEquals("0.3", evaluate("0.1+0.2"))
    }

    @Test
    fun respectsOperatorPrecedenceAndParentheses() {
        assertEquals("14", evaluate("2+3*4"))
        assertEquals("20", evaluate("(2+3)*4"))
    }

    @Test
    fun supportsUnarySignsAndPercentages() {
        assertEquals("-2", evaluate("-(1+1)"))
        assertEquals("0.1", evaluate("10%"))
    }

    @Test
    fun divisionUsesPredictableDecimalPrecision() {
        assertEquals("0.3333333333333333333333333333333333", evaluate("1/3"))
    }

    @Test
    fun rejectsDivisionByZeroAndMalformedExpressions() {
        assertThrows(IllegalStateException::class.java) {
            MainActivity.ExpressionParser("1/0").parse()
        }
        assertThrows(IllegalStateException::class.java) {
            MainActivity.ExpressionParser("1+").parse()
        }
    }
}
