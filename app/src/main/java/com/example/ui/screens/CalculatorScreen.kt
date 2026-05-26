package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
fun CalculatorScreen(
    viewModel: MathViewModel,
    onNavigateBack: () -> Unit
) {
    val expr by viewModel.calcExpression.collectAsState()
    val result by viewModel.calcResult.collectAsState()
    val user by viewModel.activeUser.collectAsState()
    val isDark = isSystemInDarkTheme() || user?.theme == "dark" || user?.theme == "contrast"

    var showSciKeys by remember { mutableStateOf(true) }

    val standardKeys = listOf(
        "MC", "MR", "M+", "M-",
        "AC", "DEL", "%", "/",
        "7", "8", "9", "*",
        "4", "5", "6", "-",
        "1", "2", "3", "+",
        "0", ".", "ANS", "="
    )

    val scientificKeys = listOf(
        "sin", "cos", "tan", "cot",
        "sec", "cosec", "arcsin", "arccos",
        "arctan", "ln", "log", "^",
        "sqrt", "pi", "e", "!"
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                title = { Text("Scientific Calculator", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "back", tint = MaterialTheme.colorScheme.onBackground)
                    }
                },
                actions = {
                    Row(
                        modifier = Modifier.padding(end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Scientific", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f))
                        Spacer(modifier = Modifier.width(4.dp))
                        Switch(
                            checked = showSciKeys,
                            onCheckedChange = { showSciKeys = it },
                            modifier = Modifier.scale(0.75f)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Visual Displays section matching clean minimalist bordered containers
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.0f)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        width = 1.dp,
                        color = if (isDark) Color(0xFF2C313E) else Color(0xFFDDE2EE),
                        shape = RoundedCornerShape(24.dp)
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.End
                ) {
                    // Raw input formula string
                    Text(
                        text = expr.ifEmpty { "0" },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Normal,
                            textAlign = TextAlign.End
                        ),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        maxLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calc_expression_text")
                    )
                    
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    // Final Result indicator
                    Text(
                        text = result,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calc_result_text")
                    )
                }
            }

            // Optional scientific toggle panels
            if (showSciKeys) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(scientificKeys) { key ->
                        CalculatorKey(
                            label = key,
                            isScientific = true,
                            isDark = isDark,
                            onClick = {
                                when (key) {
                                    "pi" -> viewModel.onCalcInput("pi")
                                    "e" -> viewModel.onCalcInput("e")
                                    "^" -> viewModel.onCalcInput("^")
                                    "!" -> viewModel.onCalcInput("!")
                                    else -> viewModel.onCalcInput("$key(")
                                }
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Keyboard segment standard layout
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(2.6f)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(standardKeys) { key ->
                    CalculatorKey(
                        label = key,
                        isScientific = false,
                        isDark = isDark,
                        onClick = {
                            viewModel.onCalcInput(key)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorKey(
    label: String,
    isScientific: Boolean,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val isOperator = label in listOf("/", "*", "-", "+", "=", "%")
    val isAction = label in listOf("AC", "DEL", "ANS", "MC", "MR", "M+", "M-")
    
    val containerColor = when {
        label == "=" -> Color(0xFF0061A4)
        isOperator -> if (isDark) Color(0xFF1E2633) else Color(0xFFD1E4FF)
        isAction -> if (isDark) Color(0xFF222026) else Color(0xFFF2F0F4)
        isScientific -> if (isDark) Color(0xFF2D1F1F) else Color(0xFFF3E2E2)
        else -> if (isDark) Color(0xFF151821) else Color(0xFFFFFFFF)
    }

    val textColor = when {
        label == "=" -> Color.White
        isOperator -> if (isDark) Color(0xFFD1E4FF) else Color(0xFF001D36)
        isAction -> if (isDark) Color(0xFFECEFF1) else Color(0xFF1C1B1F)
        isScientific -> if (isDark) Color(0xFFFFB4AC) else Color(0xFF904A42)
        else -> if (isDark) Color(0xFFECEFF1) else Color(0xFF1A1C1E)
    }

    // Number keys have thin modern borders in light mode for extra neat minimalism
    val modifier = Modifier
        .fillMaxWidth()
        .height(48.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(containerColor)
        .then(
            if (!isOperator && !isAction && !isScientific && !isDark && label != "=") {
                Modifier.border(1.dp, Color(0xFFDDE2EE), RoundedCornerShape(14.dp))
            } else {
                Modifier
            }
        )
        .clickable { onClick() }
        .testTag("calc_key_$label")

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                fontSize = if (label.length > 3) 11.sp else 15.sp
            ),
            color = textColor
        )
    }
}
