package com.nezih.kmpgameoflife

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun App() {
    MaterialTheme(
        colorScheme = darkColorScheme()
    ) {
        GameScreen()
    }
}

@Composable
fun GameScreen() {
    val engine = remember { GameEngine() }
    
    // Game State
    var isRunning by remember { mutableStateOf(false) }
    var generationCount by remember { mutableStateOf(0L) }
    var populationCount by remember { mutableStateOf(0) }
    
    // Viewport State
    // offset represents the World Coordinate of the top-left corner of the screen (in pixels)
    // We start centered-ish locally, but world is infinite.
    var viewportOffset by remember { mutableStateOf(Offset.Zero) }
    val cellSize = 20f
    
    // Buffers for retrieving cells (reuse to avoid allocation)
    val maxCellsToRender = 10000
    val xBuffer = remember { LongArray(maxCellsToRender) }
    val yBuffer = remember { LongArray(maxCellsToRender) }
    
    // Refresh trigger to redraw canvas
    var refreshTrigger by remember { mutableStateOf(0) }
    
    // UI State
    var showInputDialog by remember { mutableStateOf(false) }
    var showResultDialog by remember { mutableStateOf(false) }
    var resultText by remember { mutableStateOf("") }
    var isGameReady by remember { mutableStateOf(false) } // Controls Play button
    var inputText by remember { mutableStateOf("") }

    DisposableEffect(Unit) {
        refreshTrigger++
        onDispose { engine.destroy() }
    }

    // Game Loop
    LaunchedEffect(isRunning) {
        // Set max generations in C++ just to be sure (though default matches)
        engine.setMaxGenerations(10)
        
        while (isRunning && isActive) {
            // Check if C++ says we are done
            if (engine.isMaxGenerationsReached()) {
                isRunning = false
                resultText = engine.saveToString()
                showResultDialog = true
            } else {
                engine.tick()
                // Update local stats from engine
                generationCount = engine.getGeneration().toLong()
                refreshTrigger++
                delay(100) // 10 FPS roughly
            }
        }
    }
    
    // Update stats occasionally
    LaunchedEffect(refreshTrigger) {
        populationCount = engine.getCellCount()
        // Ensure generation count is consistent even if step button used
        generationCount = engine.getGeneration().toLong()
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        // Dragging moves the viewport in opposite direction
                        viewportOffset -= dragAmount
                    }
                }
        ) {
            val visibleWidth = size.width
            val visibleHeight = size.height

            // Draw Grid
            val startCol = kotlin.math.floor(viewportOffset.x / cellSize).toInt()
            val endCol = kotlin.math.ceil((viewportOffset.x + visibleWidth) / cellSize).toInt()
            
            for (c in startCol..endCol) {
                val x = c * cellSize - viewportOffset.x
                drawLine(
                    color = Color.LightGray,
                    start = Offset(x, 0f),
                    end = Offset(x, visibleHeight),
                    strokeWidth = 1f
                )
            }
            
            val startRow = kotlin.math.floor(viewportOffset.y / cellSize).toInt()
            val endRow = kotlin.math.ceil((viewportOffset.y + visibleHeight) / cellSize).toInt()
            
            for (r in startRow..endRow) {
                val y = r * cellSize - viewportOffset.y
                drawLine(
                    color = Color.LightGray,
                    start = Offset(0f, y),
                    end = Offset(visibleWidth, y),
                    strokeWidth = 1f
                )
            }

            // Draw Cells
            val count = engine.getCells(xBuffer, yBuffer, maxCellsToRender)
            
            // Loop and draw if visible
            for (i in 0 until count) {
                val gx = xBuffer[i]
                val gy = yBuffer[i]
                
                val px = gx * cellSize - viewportOffset.x
                val py = gy * cellSize - viewportOffset.y
                
                // Frustum Culling
                if (px + cellSize > 0 && px < visibleWidth &&
                    py + cellSize > 0 && py < visibleHeight) {
                    drawRect(
                        color = Color.Black, // High contrast on white
                        topLeft = Offset(px, py),
                        size = Size(cellSize - 1, cellSize - 1) // -1 for grid gap effect
                    )
                }
            }
            
            // Draw 'far away' indicator
            if (count >= maxCellsToRender) {
                // Warning indicator
            }
        }
        
        // HUD
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp)
        ) {
            Text("Generation: $generationCount", color = Color.Black)
            Text("Population: $populationCount", color = Color.Black)
            Text("Offset: ${viewportOffset.x.toInt()}, ${viewportOffset.y.toInt()}", color = Color.Black)
        }
        
        // Controls
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(32.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = { isRunning = !isRunning },
                enabled = isGameReady && generationCount < 10,
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = Color.LightGray,
                    disabledContentColor = Color.DarkGray
                )
            ) {
                Text(if (isRunning) "Pause" else "Play")
            }
            Button(
                onClick = { 
                    if (!engine.isMaxGenerationsReached()) {
                        engine.tick()
                        generationCount = engine.getGeneration().toLong()
                        refreshTrigger++
                        
                        // Check if we hit limit after step
                        if (engine.isMaxGenerationsReached()) {
                             // Same output logic as loop
                            resultText = engine.saveToString()
                            showResultDialog = true
                        }
                    }
                },
                enabled = isGameReady && generationCount < 10,
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = Color.LightGray,
                    disabledContentColor = Color.DarkGray
                )
            ) {
                Text("Step")
            }
            Button(onClick = { showInputDialog = true }) {
                Text("Load")
            }
        }
        
        if (showResultDialog) {
            AlertDialog(
                onDismissRequest = { showResultDialog = false },
                title = { Text("Simulation Complete (10 Generations)") },
                text = {
                    Column {
                        Text("Output (Life 1.06):")
                        TextField(
                            value = resultText,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.fillMaxWidth().height(200.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = { showResultDialog = false }) {
                        Text("Close")
                    }
                }
            )
        }

        if (showInputDialog) {
            // Quick local data class for the input form
            data class CoordinateInput(val id: Int, var x: String, var y: String)
            
            // We need a stable list container
            val inputList = remember { mutableStateListOf(CoordinateInput(0, "", "")) }
            var nextId by remember { mutableStateOf(1) }

            AlertDialog(
                onDismissRequest = { showInputDialog = false },
                title = { Text("Add Live Cells") },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 400.dp)
                    ) {
                        Text("Add individual coordinates:", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Column(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .verticalScroll(rememberScrollState())
                        ) {
                            inputList.forEachIndexed { index, item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    fun sanitizeAndRound(input: String): String {
                                        return try {
                                            val normalized = input.replace(",", ".")
                                            val number = normalized.toDoubleOrNull()
                                            if (number != null) {
                                                kotlin.math.round(number).toLong().toString()
                                            } else {
                                                input
                                            }
                                        } catch (e: Exception) {
                                            input
                                        }
                                    }

                                    OutlinedTextField(
                                        value = item.x,
                                        onValueChange = { 
                                            inputList[index] = item.copy(x = it)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .onFocusChanged { focusState ->
                                                if (!focusState.isFocused) {
                                                    val rounded = sanitizeAndRound(item.x)
                                                    if (rounded != item.x) {
                                                        inputList[index] = item.copy(x = rounded)
                                                    }
                                                }
                                            },
                                        label = { Text("X") },
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = item.y,
                                        onValueChange = { 
                                           inputList[index] = item.copy(y = it)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .onFocusChanged { focusState ->
                                                if (!focusState.isFocused) {
                                                    val rounded = sanitizeAndRound(item.y)
                                                    if (rounded != item.y) {
                                                        inputList[index] = item.copy(y = rounded)
                                                    }
                                                }
                                            },
                                        label = { Text("Y") },
                                        singleLine = true
                                    )
                                    Button(
                                        onClick = { inputList.removeAt(index) },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                    ) {
                                        Text("X")
                                    }
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Button(
                            onClick = { 
                                inputList.add(CoordinateInput(nextId++, "", "")) 
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text("+ Add Coordinate")
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        try {
                            // Reset game first
                            engine.clear()
                            isRunning = false
                            generationCount = 0
                            
                            val sb = StringBuilder()
                            sb.appendLine("#Life 1.06")
                            inputList.forEach { item ->
                                // Sanitize one last time
                                val xStr = item.x.replace(",", ".")
                                val yStr = item.y.replace(",", ".")
                                
                                val xDouble = xStr.toDoubleOrNull()
                                val yDouble = yStr.toDoubleOrNull()
                                
                                if (xDouble != null && yDouble != null) {
                                    val x = kotlin.math.round(xDouble).toLong()
                                    val y = kotlin.math.round(yDouble).toLong()
                                    sb.appendLine("$x $y")
                                }
                            }
                            
                            
                            val data = sb.toString()
                            engine.loadFromString(data)
                            
                            isGameReady = true
                            refreshTrigger++
                            populationCount = engine.getCellCount()
                        } catch (e: Exception) {
                            // Ignore
                        }
                        showInputDialog = false
                    }) {
                        Text("Confirm")
                    }
                },
                dismissButton = {
                    Button(onClick = { showInputDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}