package com.example.expertcalc

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var tvExpression: TextView
    private lateinit var tvResult: TextView
    private lateinit var basicGrid: GridLayout
    private lateinit var scientificGrid: GridLayout
    private lateinit var btnToggleMode: MaterialButton
    
    private var expression = ""
    private var isScientificMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvExpression = findViewById(R.id.tv_expression)
        tvResult = findViewById(R.id.tv_result)
        basicGrid = findViewById(R.id.basic_grid)
        scientificGrid = findViewById(R.id.scientific_grid)
        btnToggleMode = findViewById(R.id.btn_toggle_mode)

        setupButtons()
        setupModeToggle()
    }

    private fun setupModeToggle() {
        btnToggleMode.setOnClickListener {
            isScientificMode = !isScientificMode
            if (isScientificMode) {
                basicGrid.visibility = View.GONE
                scientificGrid.visibility = View.VISIBLE
                btnToggleMode.text = "Show Basic"
            } else {
                basicGrid.visibility = View.VISIBLE
                scientificGrid.visibility = View.GONE
                btnToggleMode.text = "Show Scientific"
            }
        }
    }

    private fun setupButtons() {
        // IDs for basic buttons
        val basicIds = listOf(
            R.id.btn_0_basic, R.id.btn_1_basic, R.id.btn_2_basic, R.id.btn_3_basic,
            R.id.btn_4_basic, R.id.btn_5_basic, R.id.btn_6_basic, R.id.btn_7_basic,
            R.id.btn_8_basic, R.id.btn_9_basic, R.id.btn_dot_basic, R.id.btn_plus_basic,
            R.id.btn_minus_basic, R.id.btn_multiply_basic, R.id.btn_divide_basic,
            R.id.btn_percent_basic
        )

        // IDs for scientific buttons
        val scientificIds = listOf(
            R.id.btn_sin, R.id.btn_cos, R.id.btn_tan, R.id.btn_log, R.id.btn_ln,
            R.id.btn_sqrt, R.id.btn_pi, R.id.btn_e, R.id.btn_power,
            R.id.btn_open_bracket, R.id.btn_close_bracket,
            R.id.btn_7_sci, R.id.btn_8_sci, R.id.btn_9_sci,
            R.id.btn_4_sci, R.id.btn_5_sci, R.id.btn_6_sci,
            R.id.btn_1_sci, R.id.btn_2_sci, R.id.btn_3_sci
        )

        for (id in basicIds) {
            findViewById<Button>(id).setOnClickListener { onButtonClick(it) }
        }
        for (id in scientificIds) {
            findViewById<Button>(id).setOnClickListener { onButtonClick(it) }
        }

        // AC and DEL for both modes
        findViewById<Button>(R.id.btn_ac_basic).setOnClickListener { clear() }
        findViewById<Button>(R.id.btn_ac_sci).setOnClickListener { clear() }
        findViewById<Button>(R.id.btn_del_basic).setOnClickListener { delete() }
        findViewById<Button>(R.id.btn_del_sci).setOnClickListener { delete() }
        
        // Equals for both modes
        findViewById<Button>(R.id.btn_equal_basic).setOnClickListener { evaluate() }
        findViewById<Button>(R.id.btn_equal_sci).setOnClickListener { evaluate() }
    }

    private fun clear() {
        expression = ""
        tvResult.text = "0"
        updateDisplay()
    }

    private fun delete() {
        if (expression.isNotEmpty()) {
            if (expression.endsWith("(")) {
                val funcs = listOf("sin", "cos", "tan", "log", "ln", "√")
                var deleted = false
                for (f in funcs) {
                    if (expression.endsWith("$f(")) {
                        expression = expression.substring(0, expression.length - (f.length + 1))
                        deleted = true
                        break
                    }
                }
                if (!deleted) expression = expression.substring(0, expression.length - 1)
            } else {
                expression = expression.substring(0, expression.length - 1)
            }
            updateDisplay()
        }
    }

    private fun onButtonClick(view: View) {
        val button = view as Button
        val text = button.text.toString()

        when (text) {
            "sin", "cos", "tan", "log", "ln" -> expression += "$text("
            "√" -> expression += "√("
            "×" -> expression += "×"
            "÷" -> expression += "÷"
            else -> expression += text
        }
        updateDisplay()
    }

    private fun updateDisplay() {
        tvExpression.text = expression
    }

    private fun evaluate() {
        if (expression.isEmpty()) return
        try {
            val evaluableExpression = expression
                .replace("×", "*")
                .replace("÷", "/")
                .replace("π", "pi")
                .replace("√(", "sqrt(")
            
            val result = MathEvaluator(evaluableExpression).parse()
            val df = DecimalFormat("#.##########")
            tvResult.text = df.format(result)
        } catch (e: Exception) {
            tvResult.text = "Error"
        }
    }

    class MathEvaluator(private val str: String) {
        private var pos = -1
        private var ch = 0

        private fun nextChar() {
            ch = if (++pos < str.length) str[pos].toInt() else -1
        }

        private fun eat(charToEat: Int): Boolean {
            while (ch == ' '.toInt()) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        fun parse(): Double {
            nextChar()
            val x = parseExpression()
            if (pos < str.length) throw RuntimeException("Unexpected: " + ch.toChar())
            return x
        }

        private fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                if (eat('+'.toInt())) x += parseTerm()
                else if (eat('-'.toInt())) x -= parseTerm()
                else return x
            }
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                if (eat('*'.toInt())) x *= parseFactor()
                else if (eat('/'.toInt())) x /= parseFactor()
                else return x
            }
        }

        private fun parseFactor(): Double {
            if (eat('+'.toInt())) return parseFactor()
            if (eat('-'.toInt())) return -parseFactor()

            var x: Double
            val startPos = pos
            if (eat('('.toInt())) {
                x = parseExpression()
                eat(')'.toInt())
            } else if (ch >= '0'.toInt() && ch <= '9'.toInt() || ch == '.'.toInt()) {
                while (ch >= '0'.toInt() && ch <= '9'.toInt() || ch == '.'.toInt()) nextChar()
                x = str.substring(startPos, pos).toDouble()
            } else if (ch >= 'a'.toInt() && ch <= 'z'.toInt()) {
                while (ch >= 'a'.toInt() && ch <= 'z'.toInt()) nextChar()
                val func = str.substring(startPos, pos)
                if (func == "pi") {
                    x = Math.PI
                } else if (func == "e") {
                    x = Math.E
                } else {
                    if (eat('('.toInt())) {
                        x = parseExpression()
                        eat(')'.toInt())
                    } else {
                        x = parseFactor()
                    }
                    x = when (func) {
                        "sqrt" -> Math.sqrt(x)
                        "sin" -> Math.sin(Math.toRadians(x))
                        "cos" -> Math.cos(Math.toRadians(x))
                        "tan" -> Math.tan(Math.toRadians(x))
                        "log" -> Math.log10(x)
                        "ln" -> Math.log(x)
                        else -> throw RuntimeException("Unknown function: $func")
                    }
                }
            } else {
                throw RuntimeException("Unexpected: " + ch.toChar())
            }

            if (eat('^'.toInt())) x = Math.pow(x, parseFactor())
            if (eat('%'.toInt())) x /= 100.0

            return x
        }
    }
}