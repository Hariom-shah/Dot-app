package com.example.ui.screens

import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import com.example.ui.components.CheckInDialog
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.components.DotGrid

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineDetailScreen(
    routineId: Int,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val routines by viewModel.routinesWithProgress.collectAsState()
    val routineWithProgress = routines.find { it.routine.id == routineId }
    val context = LocalContext.current
    
    if (routineWithProgress == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    
    val item = routineWithProgress!!
    val routine = item.routine
    val color = Color(routine.colorPrimary)
    val percentage = 100 - (item.progressPercentage * 100).toInt()
    
    val currentDayOffset = viewModel.getCurrentDayOffset(routine)
    val isTodayCompleted = item.checkIns.any { it.dayOffset == currentDayOffset }
    
    var showCheckInDialog by remember { mutableStateOf(false) }
    var selectedDayOffset by remember { mutableStateOf(-1) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showEditNameDialog by remember { mutableStateOf(false) }
    var editNameInput by remember { mutableStateOf("") }
    
    fun triggerVibration() {
        val vibrator = context.getSystemService(Vibrator::class.java)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(50)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { 
                        editNameInput = routine.name
                        showEditNameDialog = true 
                    }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Routine")
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Routine")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = routine.name.uppercase(),
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = color,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    androidx.compose.animation.AnimatedContent(targetState = item.completedDays, label = "completedDays") { target ->
                        Text(text = "$target", fontWeight = FontWeight.Bold, fontSize = 24.sp)
                    }
                    Text(text = "Completed", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    androidx.compose.animation.AnimatedContent(targetState = percentage, label = "percentage") { target ->
                        Text(text = "$target%", fontWeight = FontWeight.Bold, fontSize = 24.sp)
                    }
                    Text(text = "Left %", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    androidx.compose.animation.AnimatedContent(targetState = item.remainingDays, label = "remainingDays") { target ->
                        Text(text = "$target", fontWeight = FontWeight.Bold, fontSize = 24.sp)
                    }
                    Text(text = "Remaining", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                com.example.ui.components.DotGrid(
                    totalDays = routine.durationDays,
                    completedDaysList = item.checkIns.map { it.dayOffset },
                    accentColor = color,
                    currentDayOffset = currentDayOffset,
                    onDotClick = { offset ->
                        if (offset <= currentDayOffset) {
                            selectedDayOffset = offset
                            showCheckInDialog = true
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (currentDayOffset in 0 until routine.durationDays) {
                val btnBgColor by androidx.compose.animation.animateColorAsState(
                    targetValue = if (isTodayCompleted) MaterialTheme.colorScheme.surfaceVariant else color,
                    label = "btnBgColor"
                )
                val btnContentColor by androidx.compose.animation.animateColorAsState(
                    targetValue = if (isTodayCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.background,
                    label = "btnContentColor"
                )
                Button(
                    onClick = {
                        selectedDayOffset = currentDayOffset
                        showCheckInDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = btnBgColor,
                        contentColor = btnContentColor
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    androidx.compose.animation.AnimatedContent(targetState = isTodayCompleted, label = "btnState") { completed ->
                        Text(
                            text = if (completed) "COMPLETED TODAY" else "COMPLETE TODAY",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            letterSpacing = 2.sp
                        )
                    }
                }
            } else if (currentDayOffset >= routine.durationDays) {
                Text(
                    text = "ROUTINE COMPLETED",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = color,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                Text(
                    text = "ROUTINE HASN'T STARTED YET",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }

        if (showDeleteConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                title = { Text("Delete Routine") },
                text = { Text("Are you sure you want to permanently delete this routine and all its historical check-ins?") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.deleteRoutine(routineId)
                        onBack()
                    }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
                }
            )
        }

        if (showEditNameDialog) {
            AlertDialog(
                onDismissRequest = { showEditNameDialog = false },
                title = { Text("Edit Routine Name") },
                text = {
                    OutlinedTextField(
                        value = editNameInput,
                        onValueChange = { editNameInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (editNameInput.isNotBlank() && editNameInput.trim() != routine.name) {
                            viewModel.updateRoutineName(routine.id, editNameInput.trim())
                        }
                        showEditNameDialog = false
                    }) { Text("Save") }
                },
                dismissButton = {
                    TextButton(onClick = { showEditNameDialog = false }) { Text("Cancel") }
                }
            )
        }

        if (showCheckInDialog) {
            val existingCheckIn = item.checkIns.find { it.dayOffset == selectedDayOffset }
            val existingPhotos = existingCheckIn?.photoUris?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
            
            CheckInDialog(
                initialText = existingCheckIn?.text ?: "",
                initialPhotos = existingPhotos,
                isReadOnly = existingCheckIn != null,
                color = color,
                onDismiss = { showCheckInDialog = false },
                onSave = { text, photos ->
                    viewModel.completeDay(routine.id, selectedDayOffset, text, photos.joinToString(","))
                    showCheckInDialog = false
                    triggerVibration()
                }
            )
        }
    }
}
