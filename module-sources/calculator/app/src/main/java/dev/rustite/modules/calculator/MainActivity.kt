package dev.rustite.modules.calculator

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import java.math.BigDecimal
import java.math.MathContext

class MainActivity : Activity() {
    private val expression = StringBuilder()
    private lateinit var display: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(13, 16, 22)
        window.navigationBarColor = Color.rgb(13, 16, 22)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(18))
            setBackgroundColor(Color.rgb(13, 16, 22))
        }

        root.addView(TextView(this).apply {
            text = "RUSTITE  /  CALCULATOR"
            textSize = 13f
            letterSpacing = 0.12f
            setTextColor(Color.rgb(145, 157, 177))
            typeface = Typeface.DEFAULT_BOLD
        }, LinearLayout.LayoutParams(-1, dp(36)))

        display = TextView(this).apply {
            text = "0"
            textSize = 38f
            gravity = Gravity.CENTER_VERTICAL or Gravity.END
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            setPadding(dp(8), dp(10), dp(8), dp(18))
            maxLines = 2
        }
        root.addView(display, LinearLayout.LayoutParams(-1, 0, 1f))

        val grid = GridLayout(this).apply {
            columnCount = 4
            rowCount = 6
            useDefaultMargins = false
        }
        val labels = listOf(
            "C", "DEL", "(", ")",
            "7", "8", "9", "÷",
            "4", "5", "6", "×",
            "1", "2", "3", "−",
            "0", ".", "%", "+",
            "="
        )
        labels.forEachIndexed { index, label ->
            val button = Button(this).apply {
                text = label
                textSize = if (label.length > 1) 16f else 20f
                isAllCaps = false
                setTextColor(Color.WHITE)
                backgroundTintList = android.content.res.ColorStateList.valueOf(
                    when (label) {
                        "=", "+", "−", "×", "÷" -> Color.rgb(180, 55, 75)
                        "C", "DEL", "%", "(", ")" -> Color.rgb(48, 58, 73)
                        else -> Color.rgb(30, 38, 50)
                    }
                )
                setOnClickListener { onKey(label) }
            }
            val params = GridLayout.LayoutParams(
                GridLayout.spec(index / 4, 1, 1f),
                GridLayout.spec(index % 4, 1, 1f)
            ).apply {
                width = 0
                height = 0
                setMargins(dp(4), dp(4), dp(4), dp(4))
            }
            if (label == "=") {
                params.rowSpec = GridLayout.spec(5, 1, 1f)
                params.columnSpec = GridLayout.spec(0, 4, 1f)
            }
            grid.addView(button, params)
        }
        root.addView(grid, LinearLayout.LayoutParams(-1, 0, 2.2f))
        setContentView(root)
    }

    private fun onKey(key: String) {
        when (key) {
            "C" -> expression.clear()
            "DEL" -> if (expression.isNotEmpty()) expression.deleteCharAt(expression.lastIndex)
            "=" -> {
                if (expression.isEmpty()) return
                try {
                    val result = ExpressionParser(expression.toString()).parse()
                    expression.clear()
                    expression.append(format(result))
                } catch (_: Exception) {
                    display.text = "Invalid expression"
                    return
                }
            }
            else -> if (expression.length < 80) expression.append(key)
        }
        display.text = expression.toString().ifEmpty { "0" }
    }

    private fun format(value: BigDecimal): String {
        if (value.compareTo(BigDecimal.ZERO) == 0) return "0"
        return value.stripTrailingZeros().toPlainString()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    internal class ExpressionParser(source: String) {
        private val input = source
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
        private var position = 0

        fun parse(): BigDecimal {
            val result = expression()
            skipSpaces()
            if (position != input.length) error("Unexpected character")
            return result
        }

        private fun expression(): BigDecimal {
            var value = term()
            while (true) {
                skipSpaces()
                value = when {
                    take('+') -> value.add(term())
                    take('-') -> value.subtract(term())
                    else -> return value
                }
            }
        }

        private fun term(): BigDecimal {
            var value = unary()
            while (true) {
                skipSpaces()
                value = when {
                    take('*') -> value.multiply(unary())
                    take('/') -> {
                        val divisor = unary()
                        if (divisor.compareTo(BigDecimal.ZERO) == 0) error("Division by zero")
                        value.divide(divisor, MathContext.DECIMAL128)
                    }
                    else -> return value
                }
            }
        }

        private fun unary(): BigDecimal {
            skipSpaces()
            if (take('+')) return unary()
            if (take('-')) return unary().negate()
            var value = primary()
            skipSpaces()
            if (take('%')) value = value.divide(BigDecimal("100"), MathContext.DECIMAL128)
            return value
        }

        private fun primary(): BigDecimal {
            skipSpaces()
            if (take('(')) {
                val value = expression()
                skipSpaces()
                if (!take(')')) error("Missing closing parenthesis")
                return value
            }
            val start = position
            var dotSeen = false
            while (position < input.length) {
                val char = input[position]
                if (char.isDigit()) {
                    position++
                } else if (char == '.' && !dotSeen) {
                    dotSeen = true
                    position++
                } else {
                    break
                }
            }
            if (start == position || input.substring(start, position) == ".") {
                error("Number expected")
            }
            return BigDecimal(input.substring(start, position))
        }

        private fun take(char: Char): Boolean {
            if (position < input.length && input[position] == char) {
                position++
                return true
            }
            return false
        }

        private fun skipSpaces() {
            while (position < input.length && input[position].isWhitespace()) position++
        }
    }
}
