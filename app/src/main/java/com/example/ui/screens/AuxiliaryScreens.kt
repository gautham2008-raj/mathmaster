package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.FavoriteEntity
import com.example.data.database.HistoryEntity
import com.example.ui.MathViewModel

data class FormulaItem(
    val title: String,
    val formula: String,
    val description: String,
    val example: String,
    val category: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormulaLibraryScreen(
    viewModel: MathViewModel,
    onNavigateBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    
    val favs by viewModel.allFavorites.collectAsState()

    val formulas = listOf(
        FormulaItem("Power Rule of Derivatives", "d/dx(x^n) = n * x^(n-1)", "Derivative of variable x raised to rational power n", "d/dx(x^3) = 3x^2", "Calculus"),
        FormulaItem("Integration of x^n", "∫ x^n dx = [x^(n+1) / (n+1)] + C", "Indefinite integral rule for polynomials when n != -1", "∫ x^2 dx = x^3/3 + C", "Calculus"),
        FormulaItem("First-Order Linear Differential Equations", "dy/dx + P(x)y = Q(x)", "Solved using Integrating Factor I.F. = e^(∫P(x)dx)", "dy/dx + 2y = e^x", "Differential Equations"),
        FormulaItem("Newton's Cooling Model", "dT/dt = -k(T - T_m)", "Rate of cooling proportional to temp difference", "dT/dt = -0.5*(T - 20) with T_m=20", "Differential Equations"),
        FormulaItem("Laplace Transform of t^n", "L{t^n} = n! / s^(n+1)", "Maps polynomial time functions directly to s domains", "L{t^2} = 2! / s^3", "Laplace Transforms"),
        FormulaItem("Convolution Theorem", "L{f * g} = F(s) * G(s)", "Equates time Domain convolution to standard S multiplications", "∫ f(t-u)*g(u) du", "Laplace Transforms"),
        FormulaItem("Quadratic Formula", "x = [-b ± √(b^2 - 4ac)] / 2a", "Exact real or imaginary solutions to quadratic equations", "3x^2 - 5x + 2 = 0", "Algebra"),
        FormulaItem("Euler's Form Complex", "e^(i*θ) = cos(θ) + i*sin(θ)", "Connects trigonometry matrices and exponential complex values", "e^(i*pi) = -1", "Algebra"),
        FormulaItem("Vector Dot Product", "A • B = AxBx + AyBy + AzBz = |A||B|cos(θ)", "Calculates projected vector magnitudes and angles", "[2,3] • [1,4] = 2+12 = 14", "Vectors"),
        FormulaItem("Standard Trig Identity", "sin^2(θ) + cos^2(θ) = 1", "Fundamental Pythagorean Trigonometric trig simplify identity", "sin^2(x) + cos^2(x) = 1 for any arguments", "Trigonometry"),
        FormulaItem("Bayes' Theorem probability", "P(A|B) = [P(B|A)*P(A)] / P(B)", "Computes conditional statistics from likelihood weights", "Used in Bayesian inferences", "Statistics & Probability")
    )

    val categories = listOf("All", "Calculus", "Differential Equations", "Laplace Transforms", "Algebra", "Vectors", "Trigonometry", "Statistics & Probability")

    val filteredList = formulas.filter {
        (selectedCategory == "All" || it.category == selectedCategory) &&
        (it.title.contains(searchQuery, ignoreCase = true) || it.formula.contains(searchQuery, ignoreCase = true) || it.description.contains(searchQuery, ignoreCase = true))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Formula References") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Search field input box
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().testTag("formula_search"),
                label = { Text("Search Formulas") },
                leadingIcon = { Icon(Icons.Default.Search, "search") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Clear, "clear") }
                    }
                },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Scrollable categories chip selector row
            ScrollableTabRow(
                selectedTabIndex = categories.indexOf(selectedCategory),
                edgePadding = 0.dp,
                divider = {}
            ) {
                categories.forEach { cat ->
                    Tab(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        text = { Text(cat, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No formulas match that active search query.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredList) { item ->
                        val isBookmarked = favs.any { it.expressionOrFormula == item.formula }
                        FormulaCardItem(
                            item = item,
                            isBookmarked = isBookmarked,
                            onBookmarkToggle = {
                                viewModel.toggleFavorite(item.formula, item.title, item.description, item.category)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FormulaCardItem(
    item: FormulaItem,
    isBookmarked: Boolean,
    onBookmarkToggle: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("formula_card_${item.title}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(item.category, style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.primary)
                }
                
                IconButton(onClick = onBookmarkToggle) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "star",
                        tint = if (isBookmarked) Color.Red else Color.LightGray
                    )
                }
            }

            Text(item.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            Spacer(modifier = Modifier.height(4.dp))
            
            // Highlighted actual math equation block
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.04f))
                    .padding(12.dp)
            ) {
                Text(
                    text = item.formula,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(item.description, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            
            Spacer(modifier = Modifier.height(4.dp))
            Row {
                Text("Example: ", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                Text(item.example, style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: MathViewModel,
    onNavigateBack: () -> Unit
) {
    val historyList by viewModel.filteredHistory.collectAsState()
    val searchQuery by viewModel.historySearchQuery.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recent Calculations") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "back")
                    }
                },
                actions = {
                    if (historyList.isNotEmpty()) {
                        IconButton(onClick = { viewModel.clearHistoryAll() }, modifier = Modifier.testTag("clear_all_history_button")) {
                            Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = "clear all", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateHistoryQuery(it) },
                modifier = Modifier.fillMaxWidth().testTag("history_search"),
                label = { Text("Search logs") },
                leadingIcon = { Icon(Icons.Default.Search, "search") },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (historyList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No calculations or history logs found.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(historyList) { item ->
                        HistoryRowItem(
                            item = item,
                            onDelete = { viewModel.deleteHistory(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryRowItem(
    item: HistoryEntity,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("history_item_${item.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1.0f)) {
                Text(item.category, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(item.expression, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Result: ", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                    Text(item.result, style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.secondary))
                }
            }
            
            IconButton(onClick = onDelete) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "delete single logging", tint = Color.LightGray)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    viewModel: MathViewModel,
    onNavigateBack: () -> Unit
) {
    val favorites by viewModel.allFavorites.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favorites & Bookmarks") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            if (favorites.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No bookmarked formulas or solutions yet.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(favorites) { fav ->
                        FavoriteCardItem(fav = fav) {
                            viewModel.removeFavoriteById(fav.id)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FavoriteCardItem(
    fav: FavoriteEntity,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("fav_item_${fav.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1.0f)) {
                Text(fav.category, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(fav.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.04f))
                        .padding(8.dp)
                ) {
                    Text(fav.expressionOrFormula, style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold))
                }
                if (fav.description.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(fav.description, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
            
            IconButton(onClick = onRemove) {
                Icon(imageVector = Icons.Default.Favorite, contentDescription = "unfav", tint = Color.Red)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MathViewModel,
    onNavigateBack: () -> Unit
) {
    val user by viewModel.activeUser.collectAsState()

    var showThemeDialog by remember { mutableStateOf(false) }
    var showPrecisionDialog by remember { mutableStateOf(false) }
    var showFormatDialog by remember { mutableStateOf(false) }

    val rawTheme = user?.theme ?: "system"
    val showThemeName = when (rawTheme) {
        "light" -> "Light Blue Theme"
        "dark" -> "Dark Cyan Theme"
        "contrast" -> "High Contrast Theme"
        else -> "System Mode Defaults"
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("Choose Application Theme") },
            text = {
                Column {
                    val opts = listOf("system" to "System Defaults", "light" to "Light Blue", "dark" to "Dark Cyan", "contrast" to "High Contrast")
                    opts.forEach { (key, name) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.updateTheme(key)
                                    showThemeDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = rawTheme == key, onClick = {
                                viewModel.updateTheme(key)
                                showThemeDialog = false
                            })
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(name)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showPrecisionDialog) {
        val currentPrecision = user?.precision ?: 4
        AlertDialog(
            onDismissRequest = { showPrecisionDialog = false },
            title = { Text("Decimal Rounding Accuracy") },
            text = {
                Column {
                    val opts = listOf(2, 4, 6, 8)
                    opts.forEach { value ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.updatePrecision(value)
                                    showPrecisionDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = currentPrecision == value, onClick = {
                                viewModel.updatePrecision(value)
                                showPrecisionDialog = false
                            })
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("$value Decimal Digits")
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showFormatDialog) {
        val currentFormat = user?.outputFormat ?: "decimal"
        AlertDialog(
            onDismissRequest = { showFormatDialog = false },
            title = { Text("Output Mathematics Format") },
            text = {
                Column {
                    val opts = listOf("decimal" to "Decimal Mode", "fraction" to "Fraction Mode", "scientific" to "Scientific Notation")
                    opts.forEach { (key, name) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.updateOutputFormat(key)
                                    showFormatDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = currentFormat == key, onClick = {
                                viewModel.updateOutputFormat(key)
                                showFormatDialog = false
                            })
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(name)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Application Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // General Settings Card Block
            Text("Visual & Theming Styles", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    ListItem(
                        headlineContent = { Text("App Visual Scheme") },
                        supportingContent = { Text(showThemeName) },
                        leadingContent = { Icon(Icons.Default.Palette, "palette") },
                        modifier = Modifier
                            .clickable { showThemeDialog = true }
                            .testTag("settings_theme_item")
                    )
                    HorizontalDivider()
                    
                    ListItem(
                        headlineContent = { Text("High Contrast Text scaling") },
                        supportingContent = { Text("Enable larger, bold accessibility text weights") },
                        leadingContent = { Icon(Icons.Default.TextFields, "text size") },
                        trailingContent = {
                            Switch(
                                checked = user?.isLargeText ?: false,
                                onCheckedChange = { viewModel.setLargeText(it) },
                                modifier = Modifier.testTag("settings_large_text_switch")
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Symbolic Math Rules Preferences", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    ListItem(
                        headlineContent = { Text("Number Rounding Precision") },
                        supportingContent = { Text("${user?.precision ?: 4} Decimal decimal places limit") },
                        leadingContent = { Icon(Icons.Default.OfflineBolt, "precision dial") },
                        modifier = Modifier.clickable { showPrecisionDialog = true }
                    )
                    HorizontalDivider()
                    
                    ListItem(
                        headlineContent = { Text("Answers Formatting choice") },
                        supportingContent = { Text("Preference: ${(user?.outputFormat ?: "decimal").uppercase()}") },
                        leadingContent = { Icon(Icons.Default.WrapText, "formatting values") },
                        modifier = Modifier.clickable { showFormatDialog = true }
                    )
                    HorizontalDivider()

                    ListItem(
                        headlineContent = { Text("Log Recent Calculations") },
                        supportingContent = { Text("Automatically cache solving steps locally") },
                        leadingContent = { Icon(Icons.Default.HistoryToggleOff, "history toggle") },
                        trailingContent = {
                            Switch(
                                checked = user?.autoSave ?: true,
                                onCheckedChange = { viewModel.setAutoSave(it) },
                                modifier = Modifier.testTag("settings_auto_save_switch")
                            )
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpCenterScreen(
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Help Center & Syntax Guide") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Help, contentDescription = "help logo", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Expected Syntax & Inputs GUIDE", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "MathMaster Pro contains advanced CAS symbolics tools. To receive optimal parsing results, follow our system syntax instructions.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Text("Category Cheat Sheet Pointers", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)

            Text("1. Differential Equations", fontWeight = FontWeight.Bold)
            Text(
                text = "• Accepted format: dy/dx + P(x)y = Q(x)\n• Linear examples: dy/dx + 2*y = e^x\n• Bernoulli form: dy/dx + P(x)y = Q(x)y^n\n• Growth & Decay: dP/dt = k*P",
                fontSize = 13.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(start = 8.dp)
            )

            Text("2. Matrices (Algebra Mode)", fontWeight = FontWeight.Bold)
            Text(
                text = "• Explicit double arrays: [[a,b], [c,d]].\n• Supports determinants, characteristic equation eigenvalues mapping.",
                fontSize = 13.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(start = 8.dp)
            )

            Text("3. Calculus integration limits", fontWeight = FontWeight.Bold)
            Text(
                text = "• Indefinite integrals syntax: ∫ x^2 dx or int x^2 dx\n• Definite integrals limits: specify values a and b inside the limit forms dialogs.",
                fontSize = 13.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(start = 8.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Common Mistakes to Avoid:", fontWeight = FontWeight.Bold, color = Color.Red)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("1. Forgetting standard multiplication signs ('*'). Always represent 2y as `2*y`.\n" +
                         "2. Variable mismatch! Ensure variables are named strictly e.g. using 'x' for integration bases and 't' for Laplace domains.", fontSize = 12.sp)
                }
            }
        }
    }
}
