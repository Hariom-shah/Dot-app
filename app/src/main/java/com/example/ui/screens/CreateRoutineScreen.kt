package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRoutineScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("30") }
    
    val colors = listOf(AccentBlue, AccentGreen, AccentPurple, AccentOrange, AccentPink, Color.White)
    var selectedColor by remember { mutableStateOf(colors.first()) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Routine", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text("Routine Name", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("e.g. 75 Hard, 100 Days of Code") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            
            Text("Duration (Days)", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            OutlinedTextField(
                value = duration,
                onValueChange = { if (it.all { char -> char.isDigit() }) duration = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("e.g. 30, 75, 100") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            
            Text("Accent Color", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                items(colors) { color ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(color)
                            .clickable { selectedColor = color }
                    ) {
                        if (selectedColor == color) {
                            Box(modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.4f)))
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = {
                    if (name.isNotBlank() && duration.toIntOrNull() != null) {
                        viewModel.addRoutine(
                            name = name.trim(),
                            durationDays = duration.toInt(),
                            startDateMillis = System.currentTimeMillis(),
                            colorPrimary = selectedColor.toArgb().toLong(),
                            iconName = "default",
                            notes = "",
                            category = "Personal"
                        )
                        onBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = name.isNotBlank() && duration.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = selectedColor),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("CREATE ROUTINE", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.background)
            }
        }
    }
}
