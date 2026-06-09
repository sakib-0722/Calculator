package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CalculationHistory
import com.example.data.HistoryRepository
import com.example.ui.theme.CalculatorThemes
import com.example.ui.theme.PremiumTheme
import com.example.util.ExpressionEvaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CalculatorViewModel(private val repository: HistoryRepository) : ViewModel() {

    private val _expression = MutableStateFlow("")
    val expression: StateFlow<String> = _expression.asStateFlow()

    private val _previewResult = MutableStateFlow("")
    val previewResult: StateFlow<String> = _previewResult.asStateFlow()

    private val _activeTheme = MutableStateFlow(CalculatorThemes.iOSGlassmorphism)
    val activeTheme: StateFlow<PremiumTheme> = _activeTheme.asStateFlow()

    val historyList: StateFlow<List<CalculationHistory>> = repository.allHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var themeIndex = 0

    // Apppend a digit or a decimal point
    fun onDigitClicked(digit: String) {
        val current = _expression.value
        
        if (digit == ".") {
            if (current.isEmpty()) {
                _expression.value = "0."
                updatePreview()
                return
            }
            // Find the last token to see if it already contains a decimal
            val lastToken = current.split('+', '-', '×', '÷', '%', '(', ')').lastOrNull() ?: ""
            if (lastToken.contains(".")) {
                return // Prevent multiple dots in a single number
            }
        }
        
        _expression.value = current + digit
        updatePreview()
    }

    // Append an operator
    fun onOperatorClicked(op: String) {
        val current = _expression.value
        if (current.isEmpty()) {
            if (op == "-") {
                _expression.value = "-"
            }
            return
        }

        val lastChar = current.last()
        val operators = setOf('+', '-', '×', '÷', '%')
        
        if (lastChar in operators) {
            // Replace the last operator with the new one
            _expression.value = current.dropLast(1) + op
        } else {
            _expression.value = current + op
        }
    }

    // Smart parenthesis handler inside expression
    fun onParenthesisClicked() {
        val current = _expression.value
        if (current.isEmpty()) {
            _expression.value = "("
            return
        }

        val openCount = current.count { it == '(' }
        val closeCount = current.count { it == ')' }
        val lastChar = current.last()

        if (openCount > closeCount && (lastChar.isDigit() || lastChar == ')' || lastChar == '%')) {
            _expression.value = current + ")"
        } else {
            _expression.value = current + "("
        }
        updatePreview()
    }

    // Clear operation (AC)
    fun onClearClicked() {
        _expression.value = ""
        _previewResult.value = ""
    }

    // Backspace operation (⌫)
    fun onBackspaceClicked() {
        val current = _expression.value
        if (current.isNotEmpty()) {
            _expression.value = current.dropLast(1)
            updatePreview()
        }
    }

    // Calculate final result (=)
    fun onEqualsClicked() {
        val currentExpr = _expression.value
        if (currentExpr.isEmpty()) return

        try {
            val rawResult = ExpressionEvaluator.evaluate(currentExpr)
            val resultString = ExpressionEvaluator.formatResult(rawResult)
            
            if (resultString != "Error") {
                // Save to historical records asynchronously
                viewModelScope.launch {
                    val historyItem = CalculationHistory(
                        expression = currentExpr,
                        result = resultString
                    )
                    repository.insert(historyItem)
                }
                
                // Set expression to contain the result for subsequent calculations
                _expression.value = resultString
                _previewResult.value = ""
            } else {
                _previewResult.value = "Error"
            }
        } catch (e: Exception) {
            _previewResult.value = "Error"
        }
    }

    // Dynamic dynamic theme selection
    fun onToggleTheme() {
        themeIndex = (themeIndex + 1) % CalculatorThemes.allThemes.size
        _activeTheme.value = CalculatorThemes.allThemes[themeIndex]
    }

    fun onSelectTheme(theme: PremiumTheme) {
        val idx = CalculatorThemes.allThemes.indexOf(theme)
        if (idx != -1) {
            themeIndex = idx
            _activeTheme.value = theme
        }
    }

    // Click on history item to load expression back to screen
    fun onHistoryItemClicked(historyItem: CalculationHistory) {
        _expression.value = historyItem.expression
        _previewResult.value = historyItem.result
    }

    // Delete single item from history list
    fun onDeleteHistoryItem(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    // Clear entire calculation history list
    fun onClearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    // Evaluates the current mathematical formulation silently without updating error status in main input
    private fun updatePreview() {
        val expr = _expression.value
        if (expr.isEmpty()) {
            _previewResult.value = ""
            return
        }

        // Avoid evaluating if it ends with standard open operator to keep clean UI
        val lastChar = expr.last()
        if (lastChar in setOf('+', '-', '×', '÷', '(', '%')) {
            return
        }

        try {
            val value = ExpressionEvaluator.evaluate(expr)
            _previewResult.value = ExpressionEvaluator.formatResult(value)
        } catch (e: Exception) {
            // Silently swallow errors during dynamic typing
        }
    }
}

class CalculatorViewModelFactory(private val repository: HistoryRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CalculatorViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CalculatorViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
