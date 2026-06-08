package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CalculationEntity
import kotlinx.coroutines.launch

// Beautiful Light Color Scheme: Professional Polish Designed strictly matching Material 3 Specs
private val CarbonBg = Color(0xFFF7F9FB)      // Clean light background
private val BoardBg = Color(0xFFF2F4F7)       // Keypad container plate
private val DisplayBg = Color(0xFFF7F9FB)     // Clear display surface
private val KeyNumberBg = Color(0xFFE1E3E1)   // Soft gray digits key
private val KeyNumberText = Color(0xFF1C1B1F) // Charcoal text
private val KeyOperatorBg = Color(0xFFD3E3FD) // Light blue operator key
private val KeyOperatorText = Color(0xFF041E49)// Navy operator text
private val KeyFunctionBg = Color(0xFFF9D9D9) // Warm rose special operator key
private val KeyFunctionText = Color(0xFF410002)// Dark maroon special text
private val KeyEqualsBg = Color(0xFF005FAF)   // Active branding deep blue
private val KeyEqualsText = Color(0xFFFFFFFF) // White symbol for equals

private val TextPrimary = Color(0xFF1C1B1F)   // High-contrast primary text
private val TextMuted = Color(0xFF444746)     // Soft medium gray
private val TextError = Color(0xFFBA1A1A)     // Premium error red

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val expression by viewModel.expression.collectAsStateWithLifecycle()
    val previewResult by viewModel.previewResult.collectAsStateWithLifecycle()
    val finalResult by viewModel.finalResult.collectAsStateWithLifecycle()
    val isDegrees by viewModel.isDegrees.collectAsStateWithLifecycle()
    val isScientific by viewModel.isScientific.collectAsStateWithLifecycle()
    val history by viewModel.historyList.collectAsStateWithLifecycle()

    var showHistorySheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val displayScrollState = rememberScrollState()

    // Keep expression display scrolled to the end as user types
    LaunchedEffect(expression) {
        if (expression.isNotEmpty()) {
            displayScrollState.animateScrollTo(displayScrollState.maxValue)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(CarbonBg),
        containerColor = CarbonBg,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Kalkulator Pintar",
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.toggleDegrees() },
                        modifier = Modifier.testTag("mode_toggle")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = KeyOperatorBg,
                            contentColor = KeyOperatorText,
                        ) {
                            Text(
                                text = if (isDegrees) "DEG" else "RAD",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showHistorySheet = true },
                        modifier = Modifier.testTag("history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = "Buka Riwayat",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = CarbonBg,
                    titleContentColor = TextPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // DISPLAY SECTION
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                // Formula row (Scrollable horizontally)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(displayScrollState),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = expression.ifEmpty { "0" },
                        style = androidx.compose.ui.text.TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium,
                            fontSize = 32.sp,
                            color = if (expression.isEmpty()) TextMuted else TextPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.testTag("display_expr")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Intermediate real-time preview OR final calculated result
                if (finalResult.isNotEmpty()) {
                    // Final Result Animation (Fade and slide upward slightly)
                    AnimatedContent(
                        targetState = finalResult,
                        transitionSpec = {
                            (slideInVertically { it / 2 } + fadeIn(animationSpec = spring())) togetherWith
                                    (slideOutVertically { -it / 2 } + fadeOut())
                        },
                        label = "FinalResultAnimation"
                    ) { text ->
                        // Calculate font size depending on direct character count
                        val fontSize = when {
                            text.length > 15 -> 28.sp
                            text.length > 10 -> 36.sp
                            else -> 48.sp
                        }
                        Text(
                            text = text,
                            style = androidx.compose.ui.text.TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = fontSize,
                                color = if (text.startsWith("Format") || text.contains("tidak") || text.contains("Pecahan") || text.contains("kurung") || text.contains("Kesalahan")) TextError else TextPrimary
                            ),
                            textAlign = TextAlign.End,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("display_result")
                        )
                    }
                } else if (previewResult.isNotEmpty()) {
                    Text(
                        text = previewResult,
                        style = androidx.compose.ui.text.TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium,
                            fontSize = 24.sp,
                            color = TextMuted
                        ),
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }

            // KEYBOARD SECTION
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                color = BoardBg,
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Quick Scientific Mode Toggle and Clean bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isScientific) "Sains Aktif" else "Standar",
                            fontSize = 12.sp,
                            color = TextMuted,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                        IconButton(
                            onClick = { viewModel.toggleScientific() },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("sci_toggle")
                        ) {
                            Icon(
                                imageVector = if (isScientific) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                                contentDescription = "Buka Kalkulator Ilmiah",
                                tint = if (isScientific) KeyOperatorText else TextMuted
                            )
                        }
                    }

                    // Dynamic layout swapping depending on scientific mode
                    AnimatedVisibility(
                        visible = isScientific,
                        enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
                        exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Row 1 of Sci Keys: sin, cos, tan, log, ln
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                KeyButton(text = "sin", onClick = { viewModel.onKeyClick("sin") }, modifier = Modifier.weight(1f), isSci = true)
                                KeyButton(text = "cos", onClick = { viewModel.onKeyClick("cos") }, modifier = Modifier.weight(1f), isSci = true)
                                KeyButton(text = "tan", onClick = { viewModel.onKeyClick("tan") }, modifier = Modifier.weight(1f), isSci = true)
                                KeyButton(text = "log", onClick = { viewModel.onKeyClick("log") }, modifier = Modifier.weight(1f), isSci = true)
                                KeyButton(text = "ln", onClick = { viewModel.onKeyClick("ln") }, modifier = Modifier.weight(1f), isSci = true)
                            }
                            // Row 2 of Sci Keys: √, ^, π, e, ( , )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                KeyButton(text = "√", onClick = { viewModel.onKeyClick("√") }, modifier = Modifier.weight(1f), isSci = true)
                                KeyButton(text = "^", onClick = { viewModel.onKeyClick("^") }, modifier = Modifier.weight(1f), isSci = true)
                                KeyButton(text = "π", onClick = { viewModel.onKeyClick("π") }, modifier = Modifier.weight(1f), isSci = true)
                                KeyButton(text = "e", onClick = { viewModel.onKeyClick("e") }, modifier = Modifier.weight(1f), isSci = true)
                                KeyButton(text = "(", onClick = { viewModel.onKeyClick("(") }, modifier = Modifier.weight(1f), isSci = true)
                                KeyButton(text = ")", onClick = { viewModel.onKeyClick(")") }, modifier = Modifier.weight(1f), isSci = true)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }

                    // STANDARD GRID: 5 Rows of Standard Keyboards
                    // Row 1: AC, (), %, ÷
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KeyButton(text = "AC", onClick = { viewModel.onClear() }, modifier = Modifier.weight(1f), colorType = "action", tag = "btn_clear")
                        KeyButton(text = "( )", onClick = { 
                            // Quick insertion smart-parentheses
                            val openCount = expression.count { it == '(' }
                            val closeCount = expression.count { it == ')' }
                            if (openCount > closeCount && expression.last() !in listOf('+', '-', '×', '÷', '(')) {
                                viewModel.onKeyClick(")")
                            } else {
                                viewModel.onKeyClick("(")
                            }
                        }, modifier = Modifier.weight(1f), colorType = "action")
                        KeyButton(text = "%", onClick = { viewModel.onKeyClick("%") }, modifier = Modifier.weight(1f), colorType = "action")
                        KeyButton(text = "÷", onClick = { viewModel.onKeyClick("÷") }, modifier = Modifier.weight(1f), colorType = "operator")
                    }

                    // Row 2: 7, 8, 9, ×
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KeyButton(text = "7", onClick = { viewModel.onKeyClick("7") }, modifier = Modifier.weight(1f))
                        KeyButton(text = "8", onClick = { viewModel.onKeyClick("8") }, modifier = Modifier.weight(1f))
                        KeyButton(text = "9", onClick = { viewModel.onKeyClick("9") }, modifier = Modifier.weight(1f))
                        KeyButton(text = "×", onClick = { viewModel.onKeyClick("×") }, modifier = Modifier.weight(1f), colorType = "operator")
                    }

                    // Row 3: 4, 5, 6, -
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KeyButton(text = "4", onClick = { viewModel.onKeyClick("4") }, modifier = Modifier.weight(1f))
                        KeyButton(text = "5", onClick = { viewModel.onKeyClick("5") }, modifier = Modifier.weight(1f))
                        KeyButton(text = "6", onClick = { viewModel.onKeyClick("6") }, modifier = Modifier.weight(1f))
                        KeyButton(text = "-", onClick = { viewModel.onKeyClick("-") }, modifier = Modifier.weight(1f), colorType = "operator")
                    }

                    // Row 4: 1, 2, 3, +
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KeyButton(text = "1", onClick = { viewModel.onKeyClick("1") }, modifier = Modifier.weight(1f))
                        KeyButton(text = "2", onClick = { viewModel.onKeyClick("2") }, modifier = Modifier.weight(1f))
                        KeyButton(text = "3", onClick = { viewModel.onKeyClick("3") }, modifier = Modifier.weight(1f))
                        KeyButton(text = "+", onClick = { viewModel.onKeyClick("+") }, modifier = Modifier.weight(1f), colorType = "operator")
                    }

                    // Row 5: ⌫ (Backspace), 0, . , =
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KeyButton(
                            text = "⌫",
                            onClick = { viewModel.onBackspace() },
                            modifier = Modifier.weight(1f),
                            colorType = "action",
                            isBackspace = true,
                            tag = "btn_backspace"
                        )
                        KeyButton(text = "0", onClick = { viewModel.onKeyClick("0") }, modifier = Modifier.weight(1f))
                        KeyButton(text = ".", onClick = { viewModel.onKeyClick(".") }, modifier = Modifier.weight(1f))
                        KeyButton(text = "=", onClick = { viewModel.onEvaluate() }, modifier = Modifier.weight(1f), colorType = "equals", tag = "btn_equals")
                    }
                }
            }
        }
    }

    // HISTORY BOTTOM SHEET
    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = sheetState,
            containerColor = BoardBg,
            contentColor = TextPrimary,
            dragHandle = { BottomSheetDefaults.DragHandle(color = TextMuted) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                // Sheet title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Riwayat Perhitungan",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = TextPrimary
                    )
                    if (history.isNotEmpty()) {
                        TextButton(
                            onClick = { viewModel.onClearHistory() }
                        ) {
                            Text("Hapus Semua", color = Color.Red, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (history.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = TextMuted.copy(alpha = 0.5f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Belum ada riwayat",
                                color = TextMuted,
                                fontSize = 14.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.6f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(history, key = { it.id }) { item ->
                            HistoryItem(
                                item = item,
                                onClick = {
                                    viewModel.onSelectHistory(item.expression, item.result)
                                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                                        if (!sheetState.isVisible) showHistorySheet = false
                                    }
                                },
                                onDelete = { viewModel.onDeleteHistory(item.id) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KeyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colorType: String = "number", // action, operator, number, equals
    isSci: Boolean = false,
    isBackspace: Boolean = false,
    tag: String = ""
) {
    // Dynamic styles based on button classification
    val backgroundColor = when {
        text == "AC" || text == "C" -> KeyFunctionBg
        colorType == "equals" -> KeyEqualsBg
        colorType == "operator" || colorType == "action" -> KeyOperatorBg
        else -> KeyNumberBg
    }

    val contentColor = when {
        text == "AC" || text == "C" -> KeyFunctionText
        colorType == "equals" -> KeyEqualsText
        colorType == "operator" || colorType == "action" -> KeyOperatorText
        else -> KeyNumberText
    }

    val textStyle = if (colorType == "equals") {
        androidx.compose.ui.text.TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp
        )
    } else {
        androidx.compose.ui.text.TextStyle(
            fontWeight = FontWeight.SemiBold,
            fontSize = if (isSci) 16.sp else 20.sp
        )
    }

    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "ButtonScale"
    )

    val buttonShape = if (isSci) RoundedCornerShape(20.dp) else RoundedCornerShape(28.dp)

    Box(
        modifier = modifier
            .height(if (isSci) 44.dp else 68.dp)
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .shadow(
                elevation = if (isPressed) 1.dp else 4.dp,
                shape = buttonShape
            )
            .clip(buttonShape)
            .background(backgroundColor)
            .combinedClickable(
                onClick = {
                    onClick()
                },
                onLongClick = {
                    onClick()
                }
            )
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (isBackspace) {
            Text(
                text = "⌫",
                color = contentColor,
                style = textStyle,
                textAlign = TextAlign.Center
            )
        } else {
            Text(
                text = text,
                color = contentColor,
                style = textStyle,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun HistoryItem(
    item: CalculationEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = KeyNumberBg.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.expression,
                    color = TextMuted,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.result,
                    color = KeyEqualsBg,
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Hapus Item",
                    tint = Color.Red.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
