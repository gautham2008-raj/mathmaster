package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MathViewModel

data class DashboardItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val route: String,
    val tag: String
)

data class CardStyle(
    val containerColor: Color,
    val contentColor: Color,
    val iconBgColor: Color,
    val iconColor: Color,
    val badgeText: String,
    val symbolChar: String? = null
)

fun getCardStyle(tag: String, isDark: Boolean): CardStyle {
    return if (isDark) {
        // Sleek Minimalist Dark Palette
        when (tag) {
            "de_card" -> CardStyle(Color(0xFF1E2130), Color(0xFFF8F9FF), Color(0xFF4CA8FF), Color(0xFF001D36), "8 SOLVERS", "∫")
            "calculus_card" -> CardStyle(Color(0xFF1A2633), Color(0xFFF8F9FF), Color(0xFFD1E4FF), Color(0xFF0061A4), "STEP-BY-STEP", "dy")
            "laplace_card" -> CardStyle(Color(0xFF2D1F1F), Color(0xFFF8F9FF), Color(0xFFFFB4AC), Color(0xFF561E1A), "COMPLEX PLANE", "L")
            "algebra_card" -> CardStyle(Color(0xFF1C271E), Color(0xFFF8F9FF), Color(0xFFB4CCB6), Color(0xFF1A3820), "LINEAR SOLVER", "√x")
            "unit_card" -> CardStyle(Color(0xFF222026), Color(0xFFF8F9FF), Color(0xFFE6E1E9), Color(0xFF322F37), "24 MEASURES", "m/s")
            "calc_card" -> CardStyle(Color(0xFF33302E), Color(0xFFF8F9FF), Color(0xFFFFDDB3), Color(0xFF291800), "FULL MODE", "±")
            else -> CardStyle(Color(0xFF1C1E22), Color(0xFFECEFF1), Color(0xFF0061A4).copy(alpha = 0.35f), Color(0xFF4CA8FF), "MATH TOOL")
        }
    } else {
        // High Contrast, Clean Minimalism Light Palette matching HTML exactly
        when (tag) {
            "de_card" -> CardStyle(Color(0xFFE1E2EC), Color(0xFF1A1C1E), Color(0xFF0061A4), Color.White, "8 SOLVERS", "∫")
            "calculus_card" -> CardStyle(Color(0xFFD1E4FF), Color(0xFF1A1C1E), Color.White, Color(0xFF0061A4), "STEP-BY-STEP", "dy")
            "laplace_card" -> CardStyle(Color(0xFFF3E2E2), Color(0xFF1A1C1E), Color(0xFF904A42), Color.White, "COMPLEX PLANE", "L")
            "algebra_card" -> CardStyle(Color(0xFFE9F1E8), Color(0xFF1A1C1E), Color(0xFF406945), Color.White, "LINEAR SOLVER", "√x")
            "unit_card" -> CardStyle(Color(0xFFF2F0F4), Color(0xFF1A1C1E), Color.White, Color(0xFF1C1B1F), "24 MEASURES", "m/s")
            "calc_card" -> CardStyle(Color(0xFF2E3133), Color.White, Color(0xFFFFDDB3), Color(0xFF291800), "FULL MODE", "±")
            else -> CardStyle(Color(0xFFF2F0F4), Color(0xFF1A1C1E), Color(0xFFFFFFFF), Color(0xFF0061A4), "MATH TOOL")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MathViewModel,
    onNavigateToRoute: (String) -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val user by viewModel.activeUser.collectAsState()
    val rawName = user?.name ?: "Student"
    val isDark = isSystemInDarkTheme() || user?.theme == "dark" || user?.theme == "contrast"
    
    val items = listOf(
        DashboardItem("Differential Equations", "First-order & higher order step-by-step solutions", Icons.Default.Timeline, "solver/Differential Equations", "de_card"),
        DashboardItem("Laplace Transforms", "F(s) integrals, convolutions, inverse solvers", Icons.Default.Transform, "solver/Laplace Transforms", "laplace_card"),
        DashboardItem("Calculus", "Integration derivation limits and graphing properties", Icons.Default.Insights, "solver/Calculus", "calculus_card"),
        DashboardItem("Algebra", "Complex Numbers, Matrices, determinants & eigenvalues", Icons.Default.GridOn, "solver/Algebra", "algebra_card"),
        DashboardItem("Trigonometry", "Simplify identities & evaluate trig ratios step-by-step", Icons.Default.Details, "solver/Trigonometry", "trig_card"),
        DashboardItem("Vectors", "Dot product, dynamic cross and angles solver", Icons.Default.TurnRight, "solver/Vectors", "vectors_card"),
        DashboardItem("Scientific Calculator", "Trig, exponent basis logarithms math console", Icons.Default.Calculate, "calculator", "calc_card"),
        DashboardItem("Unit Converter", "Angle degrees, data lengths, areas metrics converter", Icons.Default.CompareArrows, "unit_converter", "unit_card"),
        DashboardItem("Formula Library", "Math equation cheat-sheets & worked-out examples", Icons.Default.MenuBook, "formulas", "formula_card"),
        DashboardItem("Saved History", "Review cached inputs, steps and graphs logs", Icons.Default.History, "history", "history_card"),
        DashboardItem("Favorites", "Bookmark equations, custom rules, references", Icons.Default.Favorite, "favorites", "favorites_card"),
        DashboardItem("Settings", "Change theme modes and decimal precision limits", Icons.Default.Settings, "settings", "settings_card"),
        DashboardItem("Help Center", "Accepted formats syntax guide & typical errors", Icons.Default.HelpOutline, "help_center", "help_card")
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        bottomBar = {
            // Elegant Dashboard Custom M3 styled Navigation Bar matching HTML precisely
            CustomBottomNavigationBar(
                activeRoute = "home",
                onNavigate = { route ->
                    if (route == "home") {
                        // Already on home
                    } else {
                        onNavigateToRoute(route)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                // Header Block corresponding to Custom HTML section
                item(span = { GridItemSpan(2) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ENGINEERING TOOLKIT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.2.sp,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                            Text(
                                text = "MathMaster Pro",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.5).sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        // Circular Profile with Border matching HTML
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (isDark) Color(0xFF1E2633) else Color(0xFFD1E4FF))
                                .border(
                                    width = 2.dp,
                                    color = if (isDark) Color(0xFF3A4B6E) else Color.White,
                                    shape = CircleShape
                                )
                                .clickable { onNavigateToProfile() }
                                .shadow(1.dp, CircleShape)
                                .testTag("dashboard_profile_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = rawName.take(2).uppercase(),
                                color = if (isDark) Color(0xFFD1E4FF) else Color(0xFF001D36),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // Interactive Quick Equation Search Bar matching HTML
                item(span = { GridItemSpan(2) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(
                                width = 1.dp,
                                color = if (isDark) Color(0xFF2C313E) else Color(0xFFDDE2EE),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onNavigateToRoute("calculator") }
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .border(
                                    width = 2.dp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .background(
                                        MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                                        CircleShape
                                    )
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Search formulas or enter equation...",
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                            fontSize = 13.sp
                        )
                    }
                }

                // Stats / Recent Card matching Bernoulli Equation block in HTML
                item(span = { GridItemSpan(2) }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF0061A4), Color(0xFF0D7EDE))
                                )
                            )
                            .clickable { onNavigateToRoute("solver/Calculus") }
                            .padding(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.align(Alignment.CenterStart)
                        ) {
                            Text(
                                text = "Recent Activity",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Bernoulli Equation",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Solved 14m ago • Step-by-step",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 11.sp,
                                fontStyle = FontStyle.Italic
                            )
                        }

                        // Arrow action card
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .align(Alignment.CenterEnd)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.18f))
                                .clickable { onNavigateToRoute("history") },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "→",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Header marker for Categories section
                item(span = { GridItemSpan(2) }) {
                    Text(
                        text = "Math Solvers & Utilities",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                // Grid Cells
                items(items) { item ->
                    val style = getCardStyle(item.tag, isDark)
                    DashboardCard(
                        title = item.title,
                        desc = item.description,
                        icon = item.icon,
                        style = style,
                        tag = item.tag,
                        onClick = { onNavigateToRoute(item.route) }
                    )
                }

                // Empty padding space block at bottom
                item(span = { GridItemSpan(2) }) {
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }
}

@Composable
fun DashboardCard(
    title: String,
    desc: String,
    icon: ImageVector,
    style: CardStyle,
    tag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(136.dp)
            .clickable { onClick() }
            .testTag(tag),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = style.containerColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Round visual icon box mirroring dy, L, ∫, or standard vector icon
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(style.iconBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    if (style.symbolChar != null) {
                        Text(
                            text = style.symbolChar,
                            color = style.iconColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (style.symbolChar.length > 2) 11.sp else 15.sp,
                            fontFamily = FontFamily.Serif
                        )
                    } else {
                        Icon(
                            imageVector = icon,
                            contentDescription = "$title logo icon",
                            tint = style.iconColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Miniature Pill Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(style.contentColor.copy(alpha = 0.08f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = style.badgeText,
                        color = style.contentColor.copy(alpha = 0.65f),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp
                    )
                }
            }

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp
                    ),
                    color = style.contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(1.dp))
                
                Text(
                    text = desc,
                    fontSize = 11.sp,
                    color = style.contentColor.copy(alpha = 0.6f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 13.sp
                )
            }
        }
    }
}

@Composable
fun CustomBottomNavigationBar(
    activeRoute: String,
    onNavigate: (String) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(if (isDark) Color(0xFF10141D) else Color(0xFFF3F4F9))
            .border(
                width = 1.dp,
                color = if (isDark) Color(0xFF202634) else Color(0xFFDDE2EE)
            )
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Tab 1: Home
        BottomNavItem(
            label = "Home",
            icon = Icons.Outlined.Home,
            activeIcon = Icons.Filled.Home,
            isActive = activeRoute == "home",
            onClick = { onNavigate("home") }
        )

        // Tab 2: Formulas
        BottomNavItem(
            label = "Formulas",
            icon = Icons.Outlined.MenuBook,
            activeIcon = Icons.Filled.MenuBook,
            isActive = activeRoute == "formulas",
            onClick = { onNavigate("formulas") }
        )

        // Tab 3: History
        BottomNavItem(
            label = "History",
            icon = Icons.Outlined.History,
            activeIcon = Icons.Filled.History,
            isActive = activeRoute == "history",
            onClick = { onNavigate("history") }
        )

        // Tab 4: Settings
        BottomNavItem(
            label = "Settings",
            icon = Icons.Outlined.Settings,
            activeIcon = Icons.Filled.Settings,
            isActive = activeRoute == "settings",
            onClick = { onNavigate("settings") }
        )
    }
}

@Composable
fun BottomNavItem(
    label: String,
    icon: ImageVector,
    activeIcon: ImageVector,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val activePillBg = if (isDark) Color(0xFF2C3E5A) else Color(0xFFD1E4FF)
    val activeLabelColor = if (isDark) Color(0xFFD1E4FF) else Color(0xFF001D36)
    val inactiveLabelColor = if (isDark) Color(0xFF8D94A5) else Color(0xFF1C1B1F)

    Column(
        modifier = Modifier
            .width(64.dp)
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .width(54.dp)
                .height(30.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (isActive) activePillBg else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isActive) activeIcon else icon,
                contentDescription = label,
                tint = if (isActive) activeLabelColor else inactiveLabelColor.copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            color = if (isActive) activeLabelColor else inactiveLabelColor.copy(alpha = 0.6f)
        )
    }
}
