package com.example.ui

import android.content.res.Configuration
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.ui.theme.PremiumTheme
import com.example.viewmodel.CalculatorViewModel

/**
 * Custom glass background blur modifier utilizing RenderEffect for API 31+ (Android 12/S+)
 */
fun Modifier.glassBlur(radius: Float = 25f): Modifier {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        this.graphicsLayer {
            val blur = RenderEffect.createBlurEffect(
                radius,
                radius,
                Shader.TileMode.DECAL
            )
            renderEffect = blur.asComposeRenderEffect()
        }
    } else {
        this
    }
}

/**
 * Ambient background orbs to create lush glowing shapes under the frosted sheets
 */
@Composable
fun BlurredGradientBackground(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF030510), // Dark space navy
                        Color(0xFF0A0C16), // Dark slate navy
                        Color(0xFF130E20)  // Deep purple
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Neon violet ambient orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF7E30E1).copy(alpha = 0.22f), Color.Transparent),
                    center = center.copy(x = size.width * 0.15f, y = size.height * 0.25f),
                    radius = size.width * 0.7f
                ),
                radius = size.width * 0.7f,
                center = center.copy(x = size.width * 0.15f, y = size.height * 0.25f)
            )
            // Electric indigo ambient orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF3F3B6C).copy(alpha = 0.24f), Color.Transparent),
                    center = center.copy(x = size.width * 0.85f, y = size.height * 0.65f),
                    radius = size.width * 0.8f
                ),
                radius = size.width * 0.8f,
                center = center.copy(x = size.width * 0.85f, y = size.height * 0.65f)
            )
            // Soft center blush
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFF28585).copy(alpha = 0.1f), Color.Transparent),
                    center = center.copy(x = size.width * 0.5f, y = size.height * 0.85f),
                    radius = size.width * 0.5f
                ),
                radius = size.width * 0.5f,
                center = center.copy(x = size.width * 0.5f, y = size.height * 0.85f)
            )
        }
    }
}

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

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Underlay: Neon aesthetic bokeh background
        BlurredGradientBackground(modifier = Modifier.fillMaxSize())

        if (showSideHistory) {
            // Adaptive horizontal design for landscape and tablets
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Left pane: Calculator glass console
                Card(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.12f)),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        DisplayPanel(
                            expr = expr,
                            previewResult = previewResult,
                            activeTheme = activeTheme,
                            onThemeToggle = { viewModel.onToggleTheme() },
                            onHistoryToggle = { showBottomHistorySheet = !showBottomHistorySheet },
                            showHistoryToggleBtn = false,
                            modifier = Modifier.weight(0.35f)
                        )

                        Keypad(
                            viewModel = viewModel,
                            activeTheme = activeTheme,
                            modifier = Modifier.weight(0.65f)
                        )
                    }
                }

                // Right pane: Persistent glass history drawer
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
            // Standard vertical phone layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Float glass panel wrapper enclosing both visual parts as a single device console
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.12f)),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Glossy top outputs screen
                        DisplayPanel(
                            expr = expr,
                            previewResult = previewResult,
                            activeTheme = activeTheme,
                            onThemeToggle = { viewModel.onToggleTheme() },
                            onHistoryToggle = { showBottomHistorySheet = !showBottomHistorySheet },
                            showHistoryToggleBtn = true,
                            modifier = Modifier.height(160.dp)
                        )

                        // Keypad grid featuring rounded buttons
                        Keypad(
                            viewModel = viewModel,
                            activeTheme = activeTheme,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(380.dp)
                        )
                    }
                }
            }

            // Slide-up logs sheet representing history calculations list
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
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(
                            BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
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
                                .background(Color.White.copy(alpha = 0.4f))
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
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )

                            IconButton(
                                onClick = { showBottomHistorySheet = false },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color.White.copy(alpha = 0.15f), CircleShape)
                            ) {
                                Text(
                                    text = "×",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                        }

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
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header: controls & details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.6f))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Glassmorphic OS",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color.White.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (showHistoryToggleBtn) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onHistoryToggle()
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                        ) {
                            Text(
                                "🪵",
                                fontSize = 14.sp
                            )
                        }
                    }

                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onThemeToggle()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.12f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("btn_theme_toggle")
                    ) {
                        Text(
                            text = "Aesthetic Settings",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Calculation fields
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = expr.ifEmpty { "0" },
                    fontSize = if (expr.length > 15) 20.sp else 28.sp,
                    color = Color.White.copy(alpha = 0.75f),
                    maxLines = 1,
                    textAlign = TextAlign.End,
                    fontWeight = FontWeight.Normal,
                    fontFamily = FontFamily.SansSerif,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expression_display")
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = previewResult,
                    fontSize = if (previewResult.length > 10) 32.sp else 40.sp,
                    color = Color.White,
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
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val buttonScale by animateFloatAsState(targetValue = if (isPressed) 0.92f else 1.0f)

    val isOperator = label in setOf("÷", "×", "-", "+")
    val isAction = label in setOf("AC", "⌫", "( )", "🎨")
    val isEqual = label == "="

    // Precise transparent opacity multipliers as requested
    val baseOpacity = when {
        isEqual -> 0.35f
        isOperator -> 0.25f
        isAction -> 0.16f
        else -> 0.12f
    }

    // "On press, slightly increase opacity to 0.3 (or 0.15 higher) for feedback"
    val glassOpacity = if (isPressed) {
        (baseOpacity + 0.15f).coerceAtMost(0.55f)
    } else {
        baseOpacity
    }

    // Pure white labeling
    val contentColor = Color.White

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .aspectRatio(1f)
            .scale(buttonScale)
            .clip(RoundedCornerShape(16.dp)) // rounded corners 16dp
            .background(Color.White.copy(alpha = glassOpacity))
            .border(
                BorderStroke(
                    width = 1.dp,
                    color = Color.White.copy(alpha = if (isPressed) 0.35f else 0.22f) // soft white border (alpha ~0.2)
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null // disable standard ripple to keep realistic glass tactile feel
            ) {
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
            fontSize = if (label.length > 2) 16.sp else 22.sp,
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
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.12f)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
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
                    text = "History Logs",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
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
                            tint = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (history.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "No historic operations",
                        tint = Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "History is empty",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Calculations are archived automatically after tapping '=' on the console.",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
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
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onItemClick(item)
                                },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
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
                                        color = Color.White.copy(alpha = 0.65f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "= ${item.result}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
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
                                        "×",
                                        color = Color.White.copy(alpha = 0.7f),
                                        fontSize = 20.sp,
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
