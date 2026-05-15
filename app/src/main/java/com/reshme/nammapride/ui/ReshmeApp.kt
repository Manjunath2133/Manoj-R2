package com.reshme.nammapride.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.reshme.nammapride.data.Batch
import com.reshme.nammapride.logic.ClimateAdvice
import com.reshme.nammapride.logic.ClimateStatus
import com.reshme.nammapride.logic.InstarStage
import com.reshme.nammapride.logic.SericultureLogic
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReshmeApp(viewModel: MainViewModel = viewModel()) {
    val activeBatch by viewModel.activeBatch.collectAsState()
    var currentScreen by remember { mutableStateOf("home") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reshme-Namma Pride") },
                actions = {
                    if (currentScreen != "history") {
                        TextButton(onClick = { currentScreen = "history" }) {
                            Text("History", color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                    if (activeBatch != null && currentScreen == "home") {
                        TextButton(onClick = { currentScreen = "new_batch" }) {
                            Text("New Batch", color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            if (activeBatch == null && currentScreen == "home") {
                FloatingActionButton(onClick = { currentScreen = "new_batch" }) {
                    Icon(Icons.Filled.Add, "Start New Batch")
                }
            } else if (activeBatch != null && currentScreen == "home") {
                FloatingActionButton(onClick = { currentScreen = "log_climate" }) {
                    Icon(Icons.Filled.Add, "Log Climate")
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            val allBatches by viewModel.allBatches.collectAsState()
            when (currentScreen) {
                "home" -> HomeScreen(
                    batch = activeBatch,
                    allBatches = allBatches,
                    onBatchSelected = { batchId -> currentScreen = "logs_$batchId" }
                )
                "new_batch" -> NewBatchScreen(
                    onBatchCreated = { breed ->
                        viewModel.startNewBatch(breed)
                        currentScreen = "home"
                    },
                    onCancel = { currentScreen = "home" }
                )
                "log_climate" -> activeBatch?.let { batch ->
                    LogClimateScreen(
                        batch = batch,
                        onLogSaved = { temp, hum, stage ->
                            viewModel.addClimateLog(batch.id, temp, hum, stage)
                            currentScreen = "home"
                        },
                        onCancel = { currentScreen = "home" }
                    )
                }
                "history" -> {
                    val allBatches by viewModel.allBatches.collectAsState()
                    HistoryScreen(
                        batches = allBatches,
                        onBatchSelected = { batchId -> currentScreen = "logs_$batchId" },
                        onBack = { currentScreen = "home" }
                    )
                }
                else -> if (currentScreen.startsWith("logs_")) {
                    val batchId = currentScreen.removePrefix("logs_").toLong()
                    val logs by viewModel.getLogsForBatch(batchId).collectAsState(initial = emptyList())
                    BatchLogsScreen(logs = logs, onBack = { currentScreen = "history" })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(batch: Batch?, allBatches: List<Batch>, onBatchSelected: (Long) -> Unit) {
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = if (batch == null) Arrangement.Center else Arrangement.Top
    ) {
        if (batch == null) {
            Text("No active batch found.", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Tap the + button to start a new batch.")
        } else {
            val daysElapsed = ((System.currentTimeMillis() - batch.startDate) / (1000 * 60 * 60 * 24)).toInt()
            val currentStage = SericultureLogic.getCurrentStage(daysElapsed)
            val daysUntilHarvest = 28 - daysElapsed

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Current Batch", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text("Breed: ${batch.breed}")
                    Text("Day: $daysElapsed")
                    Text("Stage: ${currentStage.displayName}", color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (daysUntilHarvest <= 0) {
                        Text(
                            "Harvest Time!", 
                            style = MaterialTheme.typography.titleLarge, 
                            color = Color.Red,
                            fontWeight = FontWeight.Bold
                        )
                        Text("It's time to transfer to the spinning trays.")
                    } else {
                        Text("Cocoon Harvest Timer", style = MaterialTheme.typography.titleMedium)
                        Text("$daysUntilHarvest days remaining until spinning trays.")
                    }
                }
            }
        }

        val olderBatches = allBatches.filter { it.id != batch?.id }
        if (olderBatches.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            Text("Older Batches", style = MaterialTheme.typography.titleMedium, modifier = Modifier.align(Alignment.Start))
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn {
                items(olderBatches) { oldBatch ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        onClick = { onBatchSelected(oldBatch.id) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Batch ID: ${oldBatch.id}", fontWeight = FontWeight.Bold)
                            Text("Breed: ${oldBatch.breed}")
                            Text("Started: ${dateFormat.format(Date(oldBatch.startDate))}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NewBatchScreen(onBatchCreated: (String) -> Unit, onCancel: () -> Unit) {
    var breed by remember { mutableStateOf("Bivoltine") }
    val breeds = listOf("Bivoltine", "Crossbreed", "Multivoltine")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Start a New Batch", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        breeds.forEach { selectedBreed ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = (breed == selectedBreed),
                    onClick = { breed = selectedBreed }
                )
                Text(text = selectedBreed)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Row {
            OutlinedButton(onClick = onCancel) { Text("Cancel") }
            Spacer(modifier = Modifier.width(16.dp))
            Button(onClick = { onBatchCreated(breed) }) { Text("Start") }
        }
    }
}

@Composable
fun LogClimateScreen(batch: Batch, onLogSaved: (Float, Float, InstarStage) -> Unit, onCancel: () -> Unit) {
    var tempInput by remember { mutableStateOf("") }
    var humInput by remember { mutableStateOf("") }

    val daysElapsed = ((System.currentTimeMillis() - batch.startDate) / (1000 * 60 * 60 * 24)).toInt()
    val currentStage = SericultureLogic.getCurrentStage(daysElapsed)

    var advice by remember { mutableStateOf<ClimateAdvice?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Log Climate Entry", style = MaterialTheme.typography.headlineSmall)
        Text("Stage: ${currentStage.displayName}", color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = tempInput,
            onValueChange = { 
                if (it.isEmpty() || it.toFloatOrNull() != null) tempInput = it 
            },
            label = { Text("Temperature (°C) [10 - 45]") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            isError = tempInput.isNotEmpty() && (tempInput.toFloatOrNull()?.let { it !in 10f..45f } ?: true)
        )
        if (tempInput.isNotEmpty() && (tempInput.toFloatOrNull()?.let { it !in 10f..45f } ?: true)) {
            Text("Temperature must be between 10 and 45 °C", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = humInput,
            onValueChange = { 
                if (it.isEmpty() || it.toFloatOrNull() != null) humInput = it 
            },
            label = { Text("Humidity (%) [0 - 100]") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                val t = tempInput.toFloatOrNull() ?: return@Button
                val h = humInput.toFloatOrNull() ?: return@Button
                if (t in 10f..45f && h in 0f..100f) {
                    advice = SericultureLogic.analyzeClimate(t, h, currentStage)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Analyze")
        }

        advice?.let { currentAdvice ->
            Spacer(modifier = Modifier.height(24.dp))
            ClimateDial(currentAdvice.status)
            Spacer(modifier = Modifier.height(16.dp))
            
            val containerColor = when (currentAdvice.status) {
                ClimateStatus.SAFE -> Color(0xFFE8F5E9)
                ClimateStatus.CAUTION -> Color(0xFFFFF3E0)
                ClimateStatus.DANGER -> Color(0xFFFFEBEE)
            }
            
            val contentColor = when (currentAdvice.status) {
                ClimateStatus.SAFE -> Color(0xFF2E7D32)
                ClimateStatus.CAUTION -> Color(0xFFE65100)
                ClimateStatus.DANGER -> Color(0xFFC62828)
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = containerColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Smart Advice", fontWeight = FontWeight.Bold, color = contentColor)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(currentAdvice.message, color = contentColor)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(onClick = onCancel) { Text("Cancel") }
                Spacer(modifier = Modifier.width(16.dp))
                Button(onClick = {
                    onLogSaved(tempInput.toFloat(), humInput.toFloat(), currentStage)
                }) { Text("Save Log") }
            }
        }
    }
}

@Composable
fun ClimateDial(status: ClimateStatus) {
    val dialColor = when (status) {
        ClimateStatus.SAFE -> Color(0xFF4CAF50)
        ClimateStatus.CAUTION -> Color(0xFFFF9800)
        ClimateStatus.DANGER -> Color(0xFFF44336)
    }

    Box(
        modifier = Modifier
            .size(150.dp)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArc(
                color = Color.LightGray,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            )
            
            val sweep = when (status) {
                ClimateStatus.SAFE -> 90f
                ClimateStatus.CAUTION -> 180f
                ClimateStatus.DANGER -> 270f
            }

            drawArc(
                color = dialColor,
                startAngle = 135f,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Text(
            text = status.name,
            fontWeight = FontWeight.Bold,
            color = dialColor,
            fontSize = 20.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(batches: List<Batch>, onBatchSelected: (Long) -> Unit, onBack: () -> Unit) {
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("< Back") }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Past Batches", style = MaterialTheme.typography.headlineSmall)
        }
        Spacer(modifier = Modifier.height(16.dp))
        
        if (batches.isEmpty()) {
            Text("No batches found.")
        } else {
            LazyColumn {
                items(batches) { batch ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        onClick = { onBatchSelected(batch.id) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Batch ID: ${batch.id}", fontWeight = FontWeight.Bold)
                            Text("Breed: ${batch.breed}")
                            Text("Started: ${dateFormat.format(Date(batch.startDate))}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BatchLogsScreen(logs: List<com.reshme.nammapride.data.ClimateLog>, onBack: () -> Unit) {
    val dateFormat = remember { SimpleDateFormat("MMM dd HH:mm", Locale.getDefault()) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("< Back") }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Climate Logs", style = MaterialTheme.typography.headlineSmall)
        }
        Spacer(modifier = Modifier.height(16.dp))
        
        if (logs.isEmpty()) {
            Text("No climate logs for this batch.")
        } else {
            LazyColumn {
                items(logs) { log ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(dateFormat.format(Date(log.timestamp)), style = MaterialTheme.typography.labelSmall)
                            Text("Stage: ${log.instarStage}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Temp: ${log.temperature}°C  |  Hum: ${log.humidity}%")
                        }
                    }
                }
            }
        }
    }
}

