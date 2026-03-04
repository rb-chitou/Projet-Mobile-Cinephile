package com.example.app3_lab1

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit

class MainActivity : AppCompatActivity() {

    private lateinit var tvDisplay: TextView
    private lateinit var sharedPreferences: SharedPreferences

    private var currentNumber = ""
    private var previousNumber = ""
    private var currentOperation = ""
    private var result = 0.0

    companion object {
        private const val PREFS_NAME = "CalculatorPrefs"
        private const val KEY_DISPLAY = "display"
        private const val KEY_CURRENT_NUMBER = "currentNumber"
        private const val KEY_PREVIOUS_NUMBER = "previousNumber"
        private const val KEY_OPERATION = "operation"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Init SharedPreferences
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        // Init TextView d'affichage
        tvDisplay = findViewById(R.id.tvDisplay)

        // Restaurer l'état sauvegardé
        restoreState()

        // Init boutons numériques
        setupNumberButtons()

        // Init boutons d'opérations
        setupOperationButtons()

        // Init boutons spéciaux
        setupSpecialButtons()
    }

    private fun setupNumberButtons() {
        val numberButtons = listOf(
            R.id.btn0 to "0",
            R.id.btn1 to "1",
            R.id.btn2 to "2",
            R.id.btn3 to "3",
            R.id.btn4 to "4",
            R.id.btn5 to "5",
            R.id.btn6 to "6",
            R.id.btn7 to "7",
            R.id.btn8 to "8",
            R.id.btn9 to "9"
        )

        for ((buttonId, digit) in numberButtons) {
            findViewById<Button>(buttonId).setOnClickListener {
                onNumberPressed(digit)
            }
        }
    }

    private fun setupOperationButtons() {
        findViewById<Button>(R.id.btnPlus).setOnClickListener { onOperationPressed("+") }
        findViewById<Button>(R.id.btnMinus).setOnClickListener { onOperationPressed("-") }
        findViewById<Button>(R.id.btnMultiply).setOnClickListener { onOperationPressed("*") }
        findViewById<Button>(R.id.btnDivide).setOnClickListener { onOperationPressed("/") }
        findViewById<Button>(R.id.btnEquals).setOnClickListener { onEqualsPressed() }
    }

    private fun setupSpecialButtons() {
        // Bouton point décimal
        findViewById<Button>(R.id.btnDot).setOnClickListener {
            onDotPressed()
        }

        // Bouton Clear (C) - Efface tout
        findViewById<Button>(R.id.btnC).setOnClickListener {
            onClearPressed()
        }

        // Bouton Clear Entry (CE) - Efface seulement le nombre affiché
        findViewById<Button>(R.id.btnCE).setOnClickListener {
            onClearEntryPressed()
        }
    }


    private fun onNumberPressed(digit: String) {
        if (currentNumber == "0" && digit != ".") {
            currentNumber = digit
        } else {
            currentNumber += digit
        }
        updateDisplay(currentNumber)
    }


    private fun onOperationPressed(operation: String) {
        if (currentNumber.isNotEmpty()) {
            // S'il y a déjà une opération en cours, calculer d'abord
            if (previousNumber.isNotEmpty() && currentOperation.isNotEmpty()) {
                calculateResult()
                updateDisplay(result.toString())
                previousNumber = result.toString()
            } else {
                previousNumber = currentNumber
            }

            currentNumber = ""
            currentOperation = operation
        }
    }


    private fun onEqualsPressed() {
        if (previousNumber.isNotEmpty() && currentNumber.isNotEmpty() && currentOperation.isNotEmpty()) {
            calculateResult()
            updateDisplay(result.toString())

            // Réinitialiser pour le prochain calcul
            previousNumber = result.toString()
            currentNumber = ""
            currentOperation = ""
        }
    }


    private fun calculateResult() {
        val num1 = previousNumber.toDoubleOrNull() ?: 0.0
        val num2 = currentNumber.toDoubleOrNull() ?: 0.0

        result = when (currentOperation) {
            "+" -> num1 + num2
            "-" -> num1 - num2
            "*" -> num1 * num2
            "/" -> {
                if (num2 != 0.0) {
                    num1 / num2
                } else {
                    updateDisplay("Error")
                    0.0
                }
            }
            else -> 0.0
        }


        result = if (result == result.toLong().toDouble()) {
            result.toLong().toDouble()
        } else {
            result
        }
    }


    private fun onDotPressed() {
        if (currentNumber.isEmpty()) {
            currentNumber = "0."
        } else if (!currentNumber.contains(".")) {
            currentNumber += "."
        }
        updateDisplay(currentNumber)
    }


    private fun onClearPressed() {
        currentNumber = ""
        previousNumber = ""
        currentOperation = ""
        result = 0.0
        updateDisplay("0")
    }


    private fun onClearEntryPressed() {
        currentNumber = ""
        updateDisplay("0")
    }


    private fun updateDisplay(value: String) {
        tvDisplay.text = value.ifEmpty { "0" }
    }


     // Sauvegarde dans SharedPreferences

    private fun saveState() {
        sharedPreferences.edit {
            putString(KEY_DISPLAY, tvDisplay.text.toString())
            putString(KEY_CURRENT_NUMBER, currentNumber)
            putString(KEY_PREVIOUS_NUMBER, previousNumber)
            putString(KEY_OPERATION, currentOperation)
        }
    }


    // Restaure depuis SharedPreference
    private fun restoreState() {
        val savedDisplay = sharedPreferences.getString(KEY_DISPLAY, "0") ?: "0"
        currentNumber = sharedPreferences.getString(KEY_CURRENT_NUMBER, "") ?: ""
        previousNumber = sharedPreferences.getString(KEY_PREVIOUS_NUMBER, "") ?: ""
        currentOperation = sharedPreferences.getString(KEY_OPERATION, "") ?: ""

        updateDisplay(savedDisplay)
    }

    /**
     * Sauvegarde l'état quand l'application est mise en pause
     */
    override fun onPause() {
        super.onPause()
        saveState()
    }

    /**
     * Sauvegarde l'état quand l'application est arrêtée
     */
    override fun onStop() {
        super.onStop()
        saveState()
    }
}