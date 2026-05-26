package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.SwapHoriz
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
import com.example.ui.MathViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterScreen(
    viewModel: MathViewModel,
    onNavigateBack: () -> Unit
) {
    val user by viewModel.activeUser.collectAsState()
    val isDark = isSystemInDarkTheme() || user?.theme == "dark" || user?.theme == "contrast"

    var selectedCategory by remember { mutableStateOf("Length") }
    val categoriesList = listOf("Length", "Area", "Volume", "Mass", "Time", "Temperature", "Speed", "Angle", "Data Storage")

    val valInput by viewModel.unitValue.collectAsState()
    val fromUnit by viewModel.fromUnit.collectAsState()
    val toUnit by viewModel.toUnit.collectAsState()
    val resultStr by viewModel.convertedResult.collectAsState()

    var showFromDropdown by remember { mutableStateOf(false) }
    var showToDropdown by remember { mutableStateOf(false) }

    // Fetch units belonging to selected categorization
    val unitOptions = when (selectedCategory) {
        "Length" -> listOf("mm", "cm", "m", "km", "inch", "foot", "yard", "mile")
        "Area" -> listOf("sq mm", "sq cm", "sq m", "sq km", "sq inch", "sq foot", "acre", "hectare")
        "Volume" -> listOf("ml", "L", "cubic m", "gallon", "quart", "cup", "fluid oz")
        "Mass" -> listOf("mg", "g", "kg", "oz", "lb", "ton")
        "Time" -> listOf("ms", "sec", "min", "hour", "day", "week", "year")
        "Temperature" -> listOf("C", "F", "K")
        "Speed" -> listOf("m/s", "km/h", "mph", "knot", "mach")
        "Angle" -> listOf("deg", "rad")
        "Data Storage" -> listOf("KB", "MB", "GB", "TB")
        else -> emptyList()
    }

    // Standard default trigger on category changes
    LaunchedEffect(selectedCategory) {
        viewModel.setupConverterDefaults(selectedCategory)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Multi-Unit Converter", fontWeight = FontWeight.Bold) },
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
            // Horizontal scroll Category Selector
            Text("Select Measurement Category", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            
            ScrollableTabRow(
                selectedTabIndex = categoriesList.indexOf(selectedCategory),
                edgePadding = 0.dp,
                divider = {}
            ) {
                categoriesList.forEachIndexed { index, cat ->
                    Tab(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        text = { Text(cat, fontSize = 13.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Conversion Panel
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (isDark) Color(0xFF2C313E) else Color(0xFFDDE2EE),
                        shape = RoundedCornerShape(20.dp)
                    ),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Real-time Conversion",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Input Values Field
                    OutlinedTextField(
                        value = valInput,
                        onValueChange = { viewModel.onUnitValueChange(it, selectedCategory) },
                        modifier = Modifier.fillMaxWidth().testTag("converter_input_field"),
                        label = { Text("Enter Value") },
                        placeholder = { Text("e.g. 1.0") },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Choose origin + destination selectors
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // From Unit Choice card
                        Box(modifier = Modifier.weight(1.0f)) {
                            OutlinedCard(
                                onClick = { showFromDropdown = true },
                                modifier = Modifier.fillMaxWidth().testTag("converter_from_dropdown")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("From unit:", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    Text(fromUnit, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }
                            DropdownMenu(expanded = showFromDropdown, onDismissRequest = { showFromDropdown = false }) {
                                unitOptions.forEach { unit ->
                                    DropdownMenuItem(
                                        text = { Text(unit) },
                                        onClick = {
                                            viewModel.onFromUnitChange(unit, selectedCategory)
                                            showFromDropdown = false
                                        }
                                    )
                                }
                            }
                        }

                        // Swapper Spacer button
                        IconButton(
                            onClick = {
                                val originalFrom = fromUnit
                                viewModel.onFromUnitChange(toUnit, selectedCategory)
                                viewModel.onToUnitChange(originalFrom, selectedCategory)
                            },
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.SwapHoriz, contentDescription = "swap", tint = MaterialTheme.colorScheme.primary)
                        }

                        // To Unit Choice card
                        Box(modifier = Modifier.weight(1.0f)) {
                            OutlinedCard(
                                onClick = { showToDropdown = true },
                                modifier = Modifier.fillMaxWidth().testTag("converter_to_dropdown")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("To unit:", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    Text(toUnit, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }
                            DropdownMenu(expanded = showToDropdown, onDismissRequest = { showToDropdown = false }) {
                                unitOptions.forEach { unit ->
                                    DropdownMenuItem(
                                        text = { Text(unit) },
                                        onClick = {
                                            viewModel.onToUnitChange(unit, selectedCategory)
                                            showToDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Conversion Result Box block
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = 1.dp,
                                color = if (isDark) Color(0xFF2C3E5A) else Color(0xFF85A7E0),
                                shape = RoundedCornerShape(14.dp)
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDark) Color(0xFF1E2633) else Color(0xFFD1E4FF)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Equivalent Value", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$resultStr $toUnit",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.primary
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("converter_result_text")
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Hard requirements details regarding Degree to Radian conversion
            if (selectedCategory == "Angle") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = if (isDark) Color(0xFF561E1A) else Color(0xFFE9B4AE),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) Color(0xFF2D1F1F) else Color(0xFFF3E2E2)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Mathematic Angle Formula Guide:",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "• Radians = Degrees × (π / 180)\n• Degrees = Radians × (180 / π)",
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.82f)
                        )
                    }
                }
            }
        }
    }
}
