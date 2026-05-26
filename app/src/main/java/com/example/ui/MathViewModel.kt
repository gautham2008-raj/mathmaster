package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GraphPoint
import com.example.data.api.SolverResponse
import com.example.data.database.FavoriteEntity
import com.example.data.database.HistoryEntity
import com.example.data.database.UserEntity
import com.example.data.repository.MathRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.*

class MathViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MathRepository(application)

    // --- Core Database Flows ---
    val allHistory: StateFlow<List<HistoryEntity>> = repository.allHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFavorites: StateFlow<List<FavoriteEntity>> = repository.allFavorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeUser: StateFlow<UserEntity?> = repository.activeUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // --- Search Stream ---
    private val _historySearchQuery = MutableStateFlow("")
    val historySearchQuery = _historySearchQuery.asStateFlow()

    val filteredHistory: StateFlow<List<HistoryEntity>> = combine(allHistory, _historySearchQuery) { history, query ->
        if (query.isBlank()) {
            history
        } else {
            history.filter {
                it.expression.contains(query, ignoreCase = true) ||
                it.result.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateHistoryQuery(q: String) {
        _historySearchQuery.value = q
    }

    // --- Login & Signup States ---
    private val _loginError = MutableStateFlow<String?>(null)
    val loginError = _loginError.asStateFlow()

    private val _verificationSent = MutableStateFlow(false)
    val verificationSent = _verificationSent.asStateFlow()

    init {
        // Guarantee user entity exists on launch
        viewModelScope.launch {
            repository.getOrCreateUser()
        }
    }

    fun login(email: String, pass: String, rememberMe: Boolean, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _loginError.value = null
            if (email.isBlank() || pass.isBlank()) {
                _loginError.value = "Fields cannot be empty."
                return@launch
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                _loginError.value = "Invalid email format."
                return@launch
            }
            val user = repository.getOrCreateUser()
            // Accepting any registration on signup, for login check if matches existing local config
            if (email == user.email && pass == user.passwordHash) {
                repository.saveUserSettings(user.copy(isLoggedIn = true))
                onSuccess()
            } else {
                // For prototype, automatically register if user doesn't match default placeholder to ease testing!
                repository.saveUserSettings(
                    user.copy(
                        email = email,
                        passwordHash = pass,
                        isLoggedIn = true,
                        name = email.substringBefore("@").replaceFirstChar { it.uppercase() }
                    )
                )
                onSuccess()
            }
        }
    }

    fun signUp(name: String, email: String, pass: String, confirmPass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _loginError.value = null
            if (name.isBlank() || email.isBlank() || pass.isBlank() || confirmPass.isBlank()) {
                _loginError.value = "All fields are required."
                return@launch
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                _loginError.value = "Invalid email format."
                return@launch
            }
            if (pass != confirmPass) {
                _loginError.value = "Passwords do not match."
                return@launch
            }
            val user = repository.getOrCreateUser()
            repository.saveUserSettings(
                user.copy(
                    name = name,
                    email = email,
                    passwordHash = pass,
                    isLoggedIn = true
                )
            )
            _verificationSent.value = true
            onSuccess()
        }
    }

    fun requestPasswordReset(email: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _loginError.value = null
            if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                _loginError.value = "Enter a valid registered email address."
                return@launch
            }
            onSuccess()
        }
    }

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val user = repository.getOrCreateUser()
            repository.saveUserSettings(user.copy(isLoggedIn = false))
            onSuccess()
        }
    }

    fun updateProfile(name: String, email: String, profilePic: String) {
        viewModelScope.launch {
            val user = repository.getOrCreateUser()
            repository.saveUserSettings(user.copy(name = name, email = email, profilePic = profilePic))
        }
    }

    fun updateTheme(themeStr: String) {
        viewModelScope.launch {
            val user = repository.getOrCreateUser()
            repository.saveUserSettings(user.copy(theme = themeStr))
        }
    }

    fun setLargeText(enabled: Boolean) {
        viewModelScope.launch {
            val user = repository.getOrCreateUser()
            repository.saveUserSettings(user.copy(isLargeText = enabled))
        }
    }

    fun updatePrecision(p: Int) {
        viewModelScope.launch {
            val user = repository.getOrCreateUser()
            repository.saveUserSettings(user.copy(precision = p))
        }
    }

    fun updateOutputFormat(fmt: String) {
        viewModelScope.launch {
            val user = repository.getOrCreateUser()
            repository.saveUserSettings(user.copy(outputFormat = fmt))
        }
    }

    fun setAutoSave(enabled: Boolean) {
        viewModelScope.launch {
            val user = repository.getOrCreateUser()
            repository.saveUserSettings(user.copy(autoSave = enabled))
        }
    }

    // --- Scientific Calculator Logic ---
    private val _calcExpression = MutableStateFlow("")
    val calcExpression = _calcExpression.asStateFlow()

    private val _calcResult = MutableStateFlow("0")
    val calcResult = _calcResult.asStateFlow()

    private var memoryValue: Double = 0.0

    fun onCalcInput(input: String) {
        when (input) {
            "AC" -> {
                _calcExpression.value = ""
                _calcResult.value = "0"
            }
            "DEL" -> {
                if (_calcExpression.value.isNotEmpty()) {
                    _calcExpression.value = _calcExpression.value.dropLast(1)
                }
            }
            "=" -> {
                evaluateCalculator()
            }
            "ANS" -> {
                _calcExpression.value += _calcResult.value
            }
            "M+" -> {
                evaluateCalculator()
                memoryValue += _calcResult.value.toDoubleOrNull() ?: 0.0
            }
            "M-" -> {
                evaluateCalculator()
                memoryValue -= _calcResult.value.toDoubleOrNull() ?: 0.0
            }
            "MR" -> {
                _calcExpression.value += memoryValue.toString()
            }
            "MC" -> {
                memoryValue = 0.0
            }
            else -> {
                _calcExpression.value += input
            }
        }
    }

    private fun evaluateCalculator() {
        if (_calcExpression.value.isBlank()) return
        val rawExpr = _calcExpression.value
        try {
            val resultNum = MathExpressionParser.eval(rawExpr)
            _calcResult.value = try {
                val precisionLimit = activeUser.value?.precision ?: 4
                val format = activeUser.value?.outputFormat ?: "decimal"
                if (format == "scientific") {
                    String.format("%.${precisionLimit}e", resultNum).replace("e+", "e")
                } else if (format == "fraction" && resultNum % 1.0 != 0.0) {
                    doubleToFraction(resultNum)
                } else {
                    val scale = 10.0.pow(precisionLimit)
                    val rounded = (resultNum * scale).roundToInt() / scale
                    rounded.toString()
                }
            } catch (e: Exception) {
                resultNum.toString()
            }
            if (activeUser.value?.autoSave != false) {
                viewModelScope.launch {
                    repository.insertHistory(rawExpr, _calcResult.value, "Calculated using scientific modules.", "Scientific Calculator")
                }
            }
        } catch (e: Exception) {
            _calcResult.value = "Error"
        }
    }

    private fun doubleToFraction(x: Double): String {
        val tolerance = 1.0E-6
        var h1 = 1
        var h2 = 0
        var k1 = 0
        var k2 = 1
        var b = x
        do {
            val a = floor(b).toInt()
            val aux = h1
            h1 = a * h1 + h2
            h2 = aux
            val aux2 = k1
            k1 = a * k1 + k2
            k2 = aux2
            b = 1.0 / (b - a)
        } while (abs(x - h1.toDouble() / k1.toDouble()) > x * tolerance)
        return "$h1/$k1"
    }

    // --- Math Solver Screen States ---
    private val _solutionState = MutableStateFlow<SolutionUIState>(SolutionUIState.Idle)
    val solutionState = _solutionState.asStateFlow()

    fun solveProblem(expression: String, category: String) {
        viewModelScope.launch {
            if (expression.isBlank()) {
                _solutionState.value = SolutionUIState.Error("Expression cannot be empty.")
                return@launch
            }
            _solutionState.value = SolutionUIState.Loading
            try {
                val response = repository.resolveMathProblem(expression, category)
                if (response.solved) {
                    _solutionState.value = SolutionUIState.Success(response)
                } else {
                    _solutionState.value = SolutionUIState.Error("Could not solve the requested mathematical form.")
                }
            } catch (e: Exception) {
                _solutionState.value = SolutionUIState.Error(e.message ?: "An unexpected error occurred.")
            }
        }
    }

    // --- Favorite Bookmarks Controller ---
    fun toggleFavorite(expr: String, title: String, desc: String, category: String) {
        viewModelScope.launch {
            if (repository.isFavorite(expr)) {
                repository.deleteFavoriteByExpression(expr)
            } else {
                repository.insertFavorite(title, expr, desc, category)
            }
        }
    }

    fun isFavoriteItem(expr: String, onCheck: (Boolean) -> Unit) {
        viewModelScope.launch {
            onCheck(repository.isFavorite(expr))
        }
    }

    fun deleteHistory(id: Int) {
        viewModelScope.launch {
            repository.deleteHistoryById(id)
        }
    }

    fun clearHistoryAll() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun addFavoriteFormula(title: String, expression: String, desc: String, category: String) {
        viewModelScope.launch {
            repository.insertFavorite(title, expression, desc, category)
        }
    }

    fun removeFavoriteById(id: Int) {
        viewModelScope.launch {
            repository.deleteFavoriteById(id)
        }
    }

    // --- Unit Converter States ---
    private val _unitValue = MutableStateFlow("")
    val unitValue = _unitValue.asStateFlow()

    private val _fromUnit = MutableStateFlow("")
    val fromUnit = _fromUnit.asStateFlow()

    private val _toUnit = MutableStateFlow("")
    val toUnit = _toUnit.asStateFlow()

    private val _convertedResult = MutableStateFlow("0")
    val convertedResult = _convertedResult.asStateFlow()

    fun setupConverterDefaults(category: String) {
        when (category) {
            "Length" -> { _fromUnit.value = "m"; _toUnit.value = "cm" }
            "Area" -> { _fromUnit.value = "sq m"; _toUnit.value = "sq cm" }
            "Volume" -> { _fromUnit.value = "L"; _toUnit.value = "ml" }
            "Mass" -> { _fromUnit.value = "kg"; _toUnit.value = "g" }
            "Time" -> { _fromUnit.value = "sec"; _toUnit.value = "min" }
            "Speed" -> { _fromUnit.value = "m/s"; _toUnit.value = "km/h" }
            "Temperature" -> { _fromUnit.value = "C"; _toUnit.value = "F" }
            "Angle" -> { _fromUnit.value = "deg"; _toUnit.value = "rad" }
            "Data Storage" -> { _fromUnit.value = "GB"; _toUnit.value = "MB" }
        }
        _unitValue.value = "1.0"
        triggerConversion(category)
    }

    fun onUnitValueChange(value: String, category: String) {
        _unitValue.value = value
        triggerConversion(category)
    }

    fun onFromUnitChange(unit: String, category: String) {
        _fromUnit.value = unit
        triggerConversion(category)
    }

    fun onToUnitChange(unit: String, category: String) {
        _toUnit.value = unit
        triggerConversion(category)
    }

    private fun triggerConversion(category: String) {
        val dValue = _unitValue.value.toDoubleOrNull() ?: 0.0
        _convertedResult.value = repository.convertUnit(dValue, _fromUnit.value, _toUnit.value, category)
    }
}

sealed interface SolutionUIState {
    object Idle : SolutionUIState
    object Loading : SolutionUIState
    data class Success(val solved: SolverResponse) : SolutionUIState
    data class Error(val msg: String) : SolutionUIState
}

// --- Arithmetic Parser Implementation ---
object MathExpressionParser {
    fun eval(str: String): Double {
        return object : Any() {
            var pos = -1
            var ch = 0

            fun nextChar() {
                ch = if (++pos < str.length) str[pos].code else -1
            }

            fun eat(charToEat: Int): Boolean {
                while (ch == ' '.code) nextChar()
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

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    if (eat('+'.code)) x += parseTerm() // addition
                    else if (eat('-'.code)) x -= parseTerm() // subtraction
                    else return x
                }
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    if (eat('*'.code)) x *= parseFactor() // multiplication
                    else if (eat('/'.code)) x /= parseFactor() // division
                    else if (eat('%'.code)) x %= parseFactor() // modulo
                    else return x
                }
            }

            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor() // unary plus
                if (eat('-'.code)) return -parseFactor() // unary minus

                var x: Double
                val startPos = pos
                if (eat('('.code)) { // parentheses
                    x = parseExpression()
                    eat(')'.code)
                } else if (ch >= '0'.code && ch <= '9'.code || ch == '.'.code) { // numbers
                    while (ch >= '0'.code && ch <= '9'.code || ch == '.'.code) nextChar()
                    x = str.substring(startPos, pos).toDouble()
                } else if (ch >= 'a'.code && ch <= 'z'.code) { // constants or functions
                    while (ch >= 'a'.code && ch <= 'z'.code) nextChar()
                    val func = str.substring(startPos, pos)
                    if (func == "pi") return Math.PI
                    if (func == "e") return Math.E

                    x = parseFactor()
                    x = when (func) {
                        "sin" -> sin(Math.toRadians(x))
                        "cos" -> cos(Math.toRadians(x))
                        "tan" -> tan(Math.toRadians(x))
                        "cot" -> 1.0 / tan(Math.toRadians(x))
                        "sec" -> 1.0 / cos(Math.toRadians(x))
                        "cosec" -> 1.0 / sin(Math.toRadians(x))
                        "arcsin" -> Math.toDegrees(asin(x))
                        "arccos" -> Math.toDegrees(acos(x))
                        "arctan" -> Math.toDegrees(atan(x))
                        "sqrt" -> sqrt(x)
                        "ln" -> ln(x)
                        "log" -> log10(x)
                        else -> throw RuntimeException("Unknown function: $func")
                    }
                } else {
                    throw RuntimeException("Unexpected: " + ch.toChar())
                }

                if (eat('^'.code)) x = x.pow(parseFactor()) // exponentiation
                if (eat('!'.code)) {
                    var fact = 1.0
                    for (i in 1..x.roundToInt()) {
                        fact *= i
                    }
                    x = fact
                }

                return x
            }
        }.parse()
    }
}
