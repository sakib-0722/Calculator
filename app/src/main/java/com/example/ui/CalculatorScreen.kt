package com.example.ui

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalculationHistory
import com.example.ui.theme.CalculatorThemes
import com.example.ui.theme.PremiumTheme
import com.example.viewmodel.CalculatorViewModel

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val expr by viewModel.expression.collectAsState()
    val previewResult by viewModel.previewResult.collectAsState()
    val activeTheme by viewModel.activeTheme.collectAsState()
    val history by viewModel.historyList.collectAsState()

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isTablet = configuration.screenWidthDp >= 600
    val showSideHistory = isLandscape || isTablet

    var showBottomHistorySheet by remember { mutableStateOf(false) }

    // Dynamic gradient background matching the active theme
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.linearGradient(activeTheme.backgroundGradient))
    ) {
        if (showSideHistory) {
            // Adaptive design layout: Tablet and Landscape side-by-side
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Calculator Core (left pane)
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    DisplayPanel(
                        expr = expr,
                        previewResult = previewResult,
                        activeTheme = activeTheme,
                        onThemeToggle = { viewModel.onToggleTheme() },
                        onHistoryToggle = { showBottomHistorySheet = !showBottomHistorySheet },
                        showHistoryToggleBtn = false,
                        modifier = Modifier.weight(0.4f)
                    )

                    Keypad(
                        viewModel = viewModel,
                        activeTheme = activeTheme,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Persistent History Side Panel (right pane)
                HistoryPanel(
                    history = history,
                    activeTheme = activeTheme,
                    onItemClick = { viewModel.onHistoryItemClicked(it) },
                    onDeleteItem = { viewModel.onDeleteHistoryItem(it) },
                    onClearAll = { viewModel.onClearHistory() },
                    modifier = Modifier
                        .weight(0.9f)
                        .fillMaxHeight()
                )
            }
        } else {
            // Standard compact screen (Phone Portrait)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Large visual display area for typing formula + dynamic evaluation preview
                DisplayPanel(
                    expr = expr,
                    previewResult = previewResult,
                    activeTheme = activeTheme,
                    onThemeToggle = { viewModel.onToggleTheme() },
                    onHistoryToggle = { showBottomHistorySheet = !showBottomHistorySheet },
                    showHistoryToggleBtn = true,
                    modifier = Modifier.weight(0.35f)
                )

                // Complete customizable rounded mathematical keyboard grid
                Keypad(
                    viewModel = viewModel,
                    activeTheme = activeTheme,
                    modifier = Modifier.weight(0.65f)
                )
            }

            // Beautiful slide-up historical calculation log drawer
            AnimatedVisibility(
                visible = showBottomHistorySheet,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it }),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.7f)
                        .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                        .background(activeTheme.keypadBg)
                        .border(
                            BorderStroke(1.dp, activeTheme.glassBorderColor),
                            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 12.dp)
                    ) {
                        // Slider handle bar
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(5.dp)
                                .clip(RoundedCornerShape(2.5.dp))
                                .background(activeTheme.actionBtnText.copy(alpha = 0.3f))
                                .align(Alignment.CenterHorizontally)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Calculation Logs",
                                color = activeTheme.numberBtnText,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )

                            IconButton(
                                onClick = { showBottomHistorySheet = false },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(activeTheme.numberBtnBg, CircleShape)
                            ) {
                                Text(
                                    text = "×",
                                    color = activeTheme.numberBtnText,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                        }

                        // Reusing list component
                        HistoryPanel(
                            history = history,
                            activeTheme = activeTheme,
                            onItemClick = {
                                viewModel.onHistoryItemClicked(it)
                                showBottomHistorySheet = false
                            },
                            onDeleteItem = { viewModel.onDeleteHistoryItem(it) },
                            onClearAll = { viewModel.onClearHistory() },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DisplayPanel(
    expr: String,
    previewResult: String,
    activeTheme: PremiumTheme,
    onThemeToggle: () -> Unit,
    onHistoryToggle: () -> Unit,
    showHistoryToggleBtn: Boolean,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Card(
        modifier = modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = activeTheme.displayBg),
        border = BorderStroke(1.dp, activeTheme.glassBorderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Action Controls Top Panel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // App Title
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(activeTheme.equalsBtnBg)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Vibrant Calc",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = activeTheme.expressionColor.copy(alpha = 0.8f),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    )
                }

                // Quick buttons
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (showHistoryToggleBtn) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onHistoryToggle()
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .background(activeTheme.numberBtnBg, RoundedCornerShape(12.dp))
                        ) {
                            Text(
                                "🪵",
                                fontSize = 16.sp
                            )
                        }
                    }

                    // Theme selector
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onThemeToggle()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = activeTheme.numberBtnBg),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("btn_theme_toggle")
                    ) {
                        Text(
                            text = "Theme: ${activeTheme.name}",
                            color = activeTheme.numberBtnText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Calculation Outputs Area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.End
            ) {
                // Expression string typing visualizer
                Text(
                    text = expr.ifEmpty { "0" },
                    fontSize = if (expr.length > 15) 24.sp else 32.sp,
                    color = activeTheme.expressionColor,
                    maxLines = 2,
                    textAlign = TextAlign.End,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.SansSerif,
                    lineHeight = 36.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expression_display")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Evaluated preview or error results
                Text(
                    text = previewResult,
                    fontSize = if (previewResult.length > 10) 36.sp else 46.sp,
                    color = activeTheme.resultColor,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("result_display")
                )
            }
        }
    }
}

@Composable
fun Keypad(
    viewModel: CalculatorViewModel,
    activeTheme: PremiumTheme,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val keys = listOf(
            listOf("AC", "⌫", "( )", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("🎨", "0", ".", "=")
        )

        keys.forEach { rowKeys ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowKeys.forEach { label ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                    ) {
                        CalculatorButton(
                            label = label,
                            activeTheme = activeTheme,
                            onClick = {
                                when (label) {
                                    "AC" -> viewModel.onClearClicked()
                                    "⌫" -> viewModel.onBackspaceClicked()
                                    "( )" -> viewModel.onParenthesisClicked()
                                    "÷", "×", "-", "+" -> viewModel.onOperatorClicked(label)
                                    "🎨" -> viewModel.onToggleTheme()
                                    "=" -> viewModel.onEqualsClicked()
                                    else -> viewModel.onDigitClicked(label)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(
    label: String,
    activeTheme: PremiumTheme,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    // Set button specific formatting colors
    val isOperator = label in setOf("÷", "×", "-", "+")
    val isAction = label in setOf("AC", "⌫", "( )", "🎨")
    val isEqual = label == "="

    val containerColor = when {
        isEqual -> activeTheme.equalsBtnBg
        isOperator -> activeTheme.operatorBtnBg
        isAction -> activeTheme.actionBtnBg
        else -> activeTheme.numberBtnBg
    }

    val contentColor = when {
        isEqual -> activeTheme.equalsBtnText
        isOperator -> activeTheme.operatorBtnText
        isAction -> activeTheme.actionBtnText
        else -> activeTheme.numberBtnText
    }

    var isPressed by remember { mutableStateOf(false) }
    val buttonScale by animateFloatAsState(targetValue = if (isPressed) 0.9f else 1.0f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .aspectRatio(1f)
            .scale(buttonScale)
            .clip(CircleShape)
            .background(containerColor)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .testTag(
                when (label) {
                    "AC" -> "btn_clear"
                    "⌫" -> "btn_backspace"
                    "( )" -> "btn_op_paren"
                    "÷" -> "btn_op_div"
                    "×" -> "btn_op_mul"
                    "-" -> "btn_op_sub"
                    "+" -> "btn_op_add"
                    "=" -> "btn_equals"
                    "." -> "btn_colordot"
                    "🎨" -> "btn_theme_toggle_accent"
                    else -> "btn_$label"
                }
            )
    ) {
        Text(
            text = label,
            fontSize = if (label.length > 2) 18.sp else 24.sp,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun HistoryPanel(
    history: List<CalculationHistory>,
    activeTheme: PremiumTheme,
    onItemClick: (CalculationHistory) -> Unit,
    onDeleteItem: (Int) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = activeTheme.displayBg.copy(alpha = 0.15f)),
        border = BorderStroke(1.dp, activeTheme.glassBorderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "History logs",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = activeTheme.expressionColor
                )

                if (history.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onClearAll()
                        },
                        modifier = Modifier.testTag("history_clear_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Clear History",
                            tint = activeTheme.resultColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (history.isEmpty()) {
                // Standard empty state placeholder layout matching guidelines
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Info, // Placeholder standard icon
                        contentDescription = "No historic operations",
                        tint = activeTheme.expressionColor.copy(alpha = 0.5f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Logs are empty",
                        color = activeTheme.expressionColor.copy(alpha = 0.7f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Run arithmetic calculations and tap '=' to track them automatically here.",
                        color = activeTheme.expressionColor.copy(alpha = 0.4f),
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("history_list"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(history) { item ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = activeTheme.scaffoldBg.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onItemClick(item)
                                },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, activeTheme.glassBorderColor.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.expression,
                                        fontSize = 14.sp,
                                        color = activeTheme.expressionColor.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "= ${item.result}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = activeTheme.resultColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onDeleteItem(item.id)
                                    }
                                ) {
                                    Text(
                                        "×", // Custom high contrast delete
                                        color = activeTheme.expressionColor.copy(alpha = 0.6f),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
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
