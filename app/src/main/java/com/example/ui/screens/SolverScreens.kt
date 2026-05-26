package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.api.GraphPoint
import com.example.data.api.SolverResponse
import com.example.ui.MathViewModel
import com.example.ui.SolutionUIState
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolverScreen(
    category: String,
    viewModel: MathViewModel,
    onNavigateBack: () -> Unit
) {
    val user by viewModel.activeUser.collectAsState()
    val isDark = isSystemInDarkTheme() || user?.theme == "dark" || user?.theme == "contrast"
    var rawInput by remember { mutableStateOf("") }
    
    // Sub-compartment selections depending on the active solver
    var selectedSubCategory by remember { mutableStateOf("") }
    var calcLimitA by remember { mutableStateOf("") }
    var calcLimitB by remember { mutableStateOf("") }
    
    // Algebra specific Matrix values
    var m11 by remember { mutableStateOf("1") }
    var m12 by remember { mutableStateOf("2") }
    var m21 by remember { mutableStateOf("3") }
    var m22 by remember { mutableStateOf("4") }

    // Vector specific coordinates
    var vx1 by remember { mutableStateOf("1") }
    var vy1 by remember { mutableStateOf("2") }
    var vz1 by remember { mutableStateOf("3") }
    var vx2 by remember { mutableStateOf("4") }
    var vy2 by remember { mutableStateOf("5") }
    var vz2 by remember { mutableStateOf("6") }

    val solutionState by viewModel.solutionState.collectAsState()
    var isFavourite by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }

    // Synchronize defaults on enter
    LaunchedEffect(category) {
        when (category) {
            "Differential Equations" -> {
                selectedSubCategory = "Linear First-Order"
                rawInput = "dy/dx + 2y = e^x"
            }
            "Calculus" -> {
                selectedSubCategory = "Integration"
                rawInput = "∫ x^2 dx"
            }
            "Algebra" -> {
                selectedSubCategory = "Matrices"
                rawInput = "[[1, 2], [3, 4]] Matrix"
            }
            "Laplace Transforms" -> {
                selectedSubCategory = "Laplace"
                rawInput = "t^2"
            }
            "Vectors" -> {
                selectedSubCategory = "Dot Product"
                rawInput = "A = 1i+2j+3k, B = 4i+5j+6k"
            }
            "Trigonometry" -> {
                selectedSubCategory = "Simplification"
                rawInput = "sin^2(x) + cos^2(x)"
            }
        }
    }

    if (showHelpDialog) {
        SolverHelpDialog(category = category) { showHelpDialog = false }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(category, fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "back")
                    }
                },
                actions = {
                    IconButton(onClick = { showHelpDialog = true }) {
                        Icon(imageVector = Icons.Default.HelpOutline, contentDescription = "help guides")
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
            // Category specific layout parameters injection
            when (category) {
                "Differential Equations" -> {
                    Text("Select Equation Sub-Type", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    val subs = listOf("Linear First-Order", "Exact Check", "Bernoulli Forms", "Cooling & Decay", "Homogeneous")
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        subs.take(3).forEach { s ->
                            FilterChip(
                                selected = selectedSubCategory == s,
                                onClick = {
                                    selectedSubCategory = s
                                    rawInput = when (s) {
                                        "Linear First-Order" -> "dy/dx + 2y = e^x"
                                        "Exact Check" -> "(3x^2 + 2y^2)dx + 4x_y_dy = 0"
                                        else -> "dy/dx + y = y^2"
                                    }
                                },
                                label = { Text(s, fontSize = 11.sp) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        subs.takeLast(2).forEach { s ->
                            FilterChip(
                                selected = selectedSubCategory == s,
                                onClick = {
                                    selectedSubCategory = s
                                    rawInput = when (s) {
                                        "Cooling & Decay" -> "dP/dt = 0.5P"
                                        else -> "v_dy/dx = (x+y)/x"
                                    }
                                },
                                label = { Text(s, fontSize = 11.sp) }
                            )
                        }
                    }
                }
                "Calculus" -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedSubCategory == "Integration",
                            onClick = { selectedSubCategory = "Integration"; rawInput = "∫ x^2 dx" },
                            label = { Text("Indefinite Integral") }
                        )
                        FilterChip(
                            selected = selectedSubCategory == "Definite Integration",
                            onClick = { selectedSubCategory = "Definite Integration"; rawInput = "∫ x^2 dx" },
                            label = { Text("Definite Integral") }
                        )
                        FilterChip(
                            selected = selectedSubCategory == "Derivative",
                            onClick = { selectedSubCategory = "Derivative"; rawInput = "d/dx(x^2 + 3x)" },
                            label = { Text("Derivative") }
                        )
                    }
                    if (selectedSubCategory == "Definite Integration") {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = calcLimitA,
                                onValueChange = { calcLimitA = it },
                                modifier = Modifier.weight(1f).testTag("limit_a"),
                                label = { Text("Lower Limit (a)") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = calcLimitB,
                                onValueChange = { calcLimitB = it },
                                modifier = Modifier.weight(1f).testTag("limit_b"),
                                label = { Text("Upper Limit (b)") },
                                singleLine = true
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                "Algebra" -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = selectedSubCategory == "Matrices", onClick = { selectedSubCategory = "Matrices" }, label = { Text("Matrix Operations") })
                        FilterChip(selected = selectedSubCategory == "Equations", onClick = { selectedSubCategory = "Equations"; rawInput = "3x^2 - 5x + 2 = 0" }, label = { Text("Quadratics/Polynomial") })
                        FilterChip(selected = selectedSubCategory == "Complex Numbers", onClick = { selectedSubCategory = "Complex Numbers"; rawInput = "(3 + 2i) * (1 - i)" }, label = { Text("Complex") })
                    }
                    if (selectedSubCategory == "Matrices") {
                        Text("Input 2x2 Matrix Cells", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(vertical = 6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = m11, onValueChange = { m11 = it }, modifier = Modifier.weight(1f), label = { Text("M11") })
                            OutlinedTextField(value = m12, onValueChange = { m12 = it }, modifier = Modifier.weight(1f), label = { Text("M12") })
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = m21, onValueChange = { m21 = it }, modifier = Modifier.weight(1f), label = { Text("M21") })
                            OutlinedTextField(value = m22, onValueChange = { m22 = it }, modifier = Modifier.weight(1f), label = { Text("M22") })
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
                "Vectors" -> {
                    Text("Define Vectors Coordinates", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Row(modifier = Modifier.padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = vx1, onValueChange = { vx1 = it }, modifier = Modifier.weight(1f), label = { Text("Ax") })
                        OutlinedTextField(value = vy1, onValueChange = { vy1 = it }, modifier = Modifier.weight(1f), label = { Text("Ay") })
                        OutlinedTextField(value = vz1, onValueChange = { vz1 = it }, modifier = Modifier.weight(1f), label = { Text("Az") })
                    }
                    Row(modifier = Modifier.padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = vx2, onValueChange = { vx2 = it }, modifier = Modifier.weight(1f), label = { Text("Bx") })
                        OutlinedTextField(value = vy2, onValueChange = { vy2 = it }, modifier = Modifier.weight(1f), label = { Text("By") })
                        OutlinedTextField(value = vz2, onValueChange = { vz2 = it }, modifier = Modifier.weight(1f), label = { Text("Bz") })
                    }
                }
            }

            // Core Formula Prompt Field
            OutlinedTextField(
                value = rawInput,
                onValueChange = { rawInput = it },
                modifier = Modifier.fillMaxWidth().testTag("solver_input_field"),
                label = { Text("Equation Prompt") },
                placeholder = { Text("Type mathematical problem here...") },
                supportingText = { Text("Use clear variables. E.g. dy/dx+2y=e^x or matrix parameters.") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Solve Button
            Button(
                onClick = {
                    val actualPrompt = if (category == "Algebra" && selectedSubCategory == "Matrices") {
                        "Matrix [[$m11, $m12], [$m21, $m22]] operations: Add, multiply, find determinant & characteristic eigenvalues."
                    } else if (category == "Vectors") {
                        "Vector A = [$vx1, $vy1, $vz1], Vector B = [$vx2, $vy2, $vz2]. Find addition, cross product, dot product, magnitude and angle between."
                    } else if (selectedSubCategory == "Definite Integration") {
                        "$rawInput from a=$calcLimitA to b=$calcLimitB step-by-step"
                    } else {
                        rawInput
                    }
                    viewModel.solveProblem(actualPrompt, category)
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("solver_solve_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Biotech, contentDescription = "compute logo")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Symbolic Run solver", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Loading / Parsing / Results Rendering States
            when (solutionState) {
                is SolutionUIState.Idle -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Input expression above and press run to compute accurate solutions.",
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                is SolutionUIState.Loading -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Solving... running symbolic algebra engines & compiling steps.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                is SolutionUIState.Error -> {
                    val err = (solutionState as SolutionUIState.Error).msg
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.errorContainer).padding(16.dp)
                    ) {
                        Text("Error: $err", color = MaterialTheme.colorScheme.onErrorContainer, fontWeight = FontWeight.Bold)
                    }
                }
                is SolutionUIState.Success -> {
                    val solution = (solutionState as SolutionUIState.Success).solved
                    
                    // Trigger Favorite check
                    viewModel.isFavoriteItem(rawInput) { isFavourite = it }

                    // Result card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = if (isDark) Color(0xFF2C313E) else Color(0xFFDDE2EE),
                                shape = RoundedCornerShape(16.dp)
                            ),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Final Symbolic Answer", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
                                IconButton(
                                    onClick = {
                                        viewModel.toggleFavorite(rawInput, "Equation Solution", solution.result, category)
                                        isFavourite = !isFavourite
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isFavourite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "fav star",
                                        tint = if (isFavourite) Color.Red else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(
                                text = solution.result,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(vertical = 4.dp).testTag("solution_result_text")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Dynamic graph rendering
                    solution.graphPoints?.let { points ->
                        if (points.isNotEmpty()) {
                            Text("Interactive Plot Visualization", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            GraphPlotterCanvas(points = points)
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    // Detailed breakdown steps
                    Text("Analytical Derivations & Steps", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = if (isDark) Color(0xFF2C313E) else Color(0xFFDDE2EE),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            solution.steps.split("\n").forEach { step ->
                                if (step.isNotBlank()) {
                                    Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                        Icon(
                                            imageVector = Icons.Default.SubdirectoryArrowRight,
                                            contentDescription = "bullet",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp).padding(top = 2.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = step.trim(),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GraphPlotterCanvas(points: List<GraphPoint>) {
    var scale by remember { mutableStateOf(1.0f) }
    var translationOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black)
            .border(1.dp, Color.DarkGray, RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(0.5f, 5.0f)
                    translationOffset += pan
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Calculate min max boundaries for scale fitting
            val minX = points.minOfOrNull { it.x } ?: -10.0
            val maxX = points.maxOfOrNull { it.x } ?: 10.0
            val minY = points.minOfOrNull { it.y } ?: -10.0
            val maxY = points.maxOfOrNull { it.y } ?: 10.0

            val rx = maxX - minX
            val ry = maxY - minY
            val rangeX = if (rx == 0.0) 1.0 else rx
            val rangeY = if (ry == 0.0) 1.0 else ry

            // Transform mappings to screen coordinate spaces
            fun toScreenOffset(point: GraphPoint): Offset {
                val normX = (point.x - minX) / rangeX
                val normY = (point.y - minY) / rangeY
                val px = (normX * width).toFloat()
                val py = (height - (normY * height)).toFloat() // Invert Y coordinates for graph space
                
                // Adjust for scale zoom and panning translations
                val cx = width / 2f
                val cy = height / 2f
                val sx = (px - cx) * scale + cx + translationOffset.x
                val sy = (py - cy) * scale + cy + translationOffset.y
                return Offset(sx, sy)
            }

            // Draw cartesian background helper grids
            val stepsCount = 10
            for (i in 0..stepsCount) {
                val gridX = (i.toFloat() / stepsCount) * width
                val gridY = (i.toFloat() / stepsCount) * height
                
                // Grid vertical
                drawLine(
                    color = Color.DarkGray.copy(alpha = 0.5f),
                    start = Offset(gridX, 0f),
                    end = Offset(gridX, height),
                    strokeWidth = 0.8f
                )
                
                // Grid horizontal
                drawLine(
                    color = Color.DarkGray.copy(alpha = 0.5f),
                    start = Offset(0f, gridY),
                    end = Offset(width, gridY),
                    strokeWidth = 0.8f
                )
            }

            // Draw middle Axis lines
            val midYOffset = toScreenOffset(GraphPoint(0.0, 0.0))
            if (midYOffset.y in 0f..height) {
                drawLine(
                    color = Color.Gray,
                    start = Offset(0f, midYOffset.y),
                    end = Offset(width, midYOffset.y),
                    strokeWidth = 1.5f
                )
            }
            if (midYOffset.x in 0f..width) {
                drawLine(
                    color = Color.Gray,
                    start = Offset(midYOffset.x, 0f),
                    end = Offset(midYOffset.x, height),
                    strokeWidth = 1.5f
                )
            }

            // Connecting points using Path curves
            val path = Path()
            points.forEachIndexed { idx, point ->
                val fScreen = toScreenOffset(point)
                if (idx == 0) {
                    path.moveTo(fScreen.x, fScreen.y)
                } else {
                    path.lineTo(fScreen.x, fScreen.y)
                }
            }

            // Draw line curve
            drawPath(
                path = path,
                color = Color.Cyan,
                style = Stroke(width = 4f)
            )

            // Draw circle points dots
            points.forEach { point ->
                val pointScreen = toScreenOffset(point)
                drawCircle(
                    color = Color(0xFFFFD600),
                    radius = 5f,
                    center = pointScreen
                )
            }
        }

        // Overlay Interactive Floating Markers
        Column(
            modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp).background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(6.dp)).padding(6.dp)
        ) {
            Text("Pinch to Zoom: ${String.format("%.1fx", scale)}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("Drag to Pan graph Canvas", color = Color.White, fontSize = 10.sp)
        }
    }
}

@Composable
fun SolverHelpDialog(category: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("$category Help Guide", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("Accepted Formats:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                val formatText = when (category) {
                    "Differential Equations" -> "Linear syntax: dy/dx + P(x)y = Q(x). \nExample: dy/dx + 2y = e^x\nGrowth/decay: dP/dt = kP"
                    "Calculus" -> "Integration: ∫ x^n dx or int x^2\nDerivative: d/dx(sin(x)) or diff(x^3)"
                    "Algebra" -> "Matrices: [[1, 2], [3, 4]]\nQuadratic: ax^2 + bx + c = 0"
                    "Laplace Transforms" -> "Functions: f(t) = t^2 or s-domain transformations"
                    "Vectors" -> "Define parameters like A = [1, 2, 3], B = [4, 5, 6]"
                    else -> "Type simple parameters clearly. Standard math expressions apply."
                }
                Text(formatText, fontSize = 13.sp, modifier = Modifier.padding(vertical = 4.dp))
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text("Typical Mistakes to Avoid:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Red)
                Text("- Omitting explicit multiplications. Use '*' sign. Don't write 2y, prefer 2*y.\n- Missing matching closing parentheses.\n- Utilizing undefined variable registers.", fontSize = 12.sp)
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Dismiss guidance") }
        }
    )
}
