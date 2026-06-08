package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.calculator.CalculatorParser
import com.example.data.CalculationEntity
import com.example.data.CalculatorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class CalculatorViewModel(private val repository: CalculatorRepository) : ViewModel() {

    private val _expression = MutableStateFlow("")
    val expression: StateFlow<String> = _expression.asStateFlow()

    private val _previewResult = MutableStateFlow("")
    val previewResult: StateFlow<String> = _previewResult.asStateFlow()

    private val _finalResult = MutableStateFlow("")
    val finalResult: StateFlow<String> = _finalResult.asStateFlow()

    private val _isDegrees = MutableStateFlow(true)
    val isDegrees: StateFlow<Boolean> = _isDegrees.asStateFlow()

    private val _isScientific = MutableStateFlow(false)
    val isScientific: StateFlow<Boolean> = _isScientific.asStateFlow()

    // Retrieve history directly from Room Repository
    val historyList: StateFlow<List<CalculationEntity>> = repository.allCalculations
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val formatSymbols = DecimalFormatSymbols(Locale.US)
    private val decimalFormatter = DecimalFormat("0.#########", formatSymbols)

    fun toggleDegrees() {
        _isDegrees.value = !_isDegrees.value
        refreshPreview()
    }

    fun toggleScientific() {
        _isScientific.value = !_isScientific.value
    }

    fun onKeyClick(key: String) {
        // Limit total length to prevent overflow in UI
        if (_expression.value.length >= 80) return

        val current = _expression.value
        
        // Custom smart behaviors for inputs
        when (key) {
            "sin", "cos", "tan", "log", "ln" -> {
                _expression.value = current + "$key("
            }
            "√" -> {
                _expression.value = current + "√("
            }
            "π" -> {
                _expression.value = current + "π"
            }
            "e" -> {
                _expression.value = current + "e"
            }
            else -> {
                // Prevent double operators adjoining inconsistently if desired
                _expression.value = current + key
            }
        }
        
        // Reset finalResult when user is editing, so they see the formula editing cleanly
        _finalResult.value = ""
        refreshPreview()
    }

    fun onClear() {
        _expression.value = ""
        _previewResult.value = ""
        _finalResult.value = ""
    }

    fun onBackspace() {
        val current = _expression.value
        if (current.isEmpty()) return

        // If backspacing a function word, backspace the entire word
        val words = listOf("sin(", "cos(", "tan(", "log(", "ln(", "√(")
        var removed = false
        for (word in words) {
            if (current.endsWith(word)) {
                _expression.value = current.substring(0, current.length - word.length)
                removed = true
                break
            }
        }

        if (!removed) {
            _expression.value = current.substring(0, current.length - 1)
        }

        _finalResult.value = ""
        refreshPreview()
    }

    fun onEvaluate() {
        val expr = _expression.value.trim()
        if (expr.isEmpty()) return

        try {
            val resultValue = CalculatorParser.evaluate(expr, _isDegrees.value)
            val formatted = formatValue(resultValue)
            _finalResult.value = formatted
            _previewResult.value = ""

            // Save to local database
            viewModelScope.launch {
                repository.insert(
                    CalculationEntity(
                        expression = expr,
                        result = formatted
                    )
                )
            }
        } catch (e: Exception) {
            _finalResult.value = e.localizedMessage ?: "Kesalahan Ekspresi"
            _previewResult.value = ""
        }
    }

    fun onSelectHistory(expr: String, res: String) {
        _expression.value = expr
        _finalResult.value = res
        _previewResult.value = ""
    }

    fun onDeleteHistory(id: Long) {
        viewModelScope.launch {
            repository.delete(id)
        }
    }

    fun onClearHistory() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    private fun refreshPreview() {
        val expr = _expression.value.trim()
        if (expr.isEmpty()) {
            _previewResult.value = ""
            return
        }

        // Try evaluating live
        try {
            // Clean trail operators temporarily so expression evaluator doesn't crash on incomplete statements
            var tempExpr = expr
            while (tempExpr.isNotEmpty() && isTrailingOperator(tempExpr.last())) {
                tempExpr = tempExpr.substring(0, tempExpr.length - 1)
            }
            
            // Balance parentheses if typing is half-way
            val openCount = tempExpr.count { it == '(' }
            val closeCount = tempExpr.count { it == ')' }
            if (openCount > closeCount) {
                tempExpr += ")".repeat(openCount - closeCount)
            }

            if (tempExpr.isNotEmpty()) {
                val res = CalculatorParser.evaluate(tempExpr, _isDegrees.value)
                if (!res.isNaN() && !res.isInfinite()) {
                    _previewResult.value = "= " + formatValue(res)
                } else {
                    _previewResult.value = ""
                }
            } else {
                _previewResult.value = ""
            }
        } catch (e: Exception) {
            // Silently swallow live preview exceptions (standard calculator behavior)
            _previewResult.value = ""
        }
    }

    private fun isTrailingOperator(c: Char): Boolean {
        return c == '+' || c == '-' || c == '×' || c == '÷' || c == '*' || c == '/' || c == '^' || c == '('
    }

    private fun formatValue(value: Double): String {
        if (value.isNaN()) return "Bukan Angka"
        if (value.isInfinite()) return "Tak Terhingga"
        if (value == value.toLong().toDouble()) {
            return value.toLong().toString()
        }
        return decimalFormatter.format(value)
    }
}

class CalculatorViewModelFactory(private val repository: CalculatorRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CalculatorViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CalculatorViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
