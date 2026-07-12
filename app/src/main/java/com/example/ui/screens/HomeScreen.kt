package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RoutineWithProgress
import com.example.ui.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToCreate: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToStats: () -> Unit
) {
    val routines by viewModel.routinesWithProgress.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("OVERVIEW", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = MaterialTheme.colorScheme.primary)
                        Text("DOTS", fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp) 
                    }
                },
                actions = {
                    Row(
                        modifier = Modifier.padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val totalCheckIns = routines.sumOf { it.completedDays }
                        val level = (totalCheckIns * 50 / 1000) + 1
                        Row(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(modifier = Modifier.size(8.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
                            Text("LVL $level", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                        IconButton(onClick = onNavigateToStats) {
                            Icon(Icons.Default.BarChart, contentDescription = "Statistics", tint = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreate,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Routine", modifier = Modifier.size(28.dp))
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }
            if (routines.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No routines yet. Create one to get started.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(routines) { item ->
                    RoutineCard(
                        item = item,
                        currentDayOffset = viewModel.getCurrentDayOffset(item.routine),
                        onClick = { onNavigateToDetail(item.routine.id) }
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(88.dp)) }
        }
    }
}

@Composable
fun RoutineCard(
    item: RoutineWithProgress,
    currentDayOffset: Int,
    onClick: () -> Unit
) {
    val routine = item.routine
    val color = Color(routine.colorPrimary)
    val completed = item.completedDays
    val total = routine.durationDays
    val percentage = 100 - (item.progressPercentage * 100).toInt()
    
    val endDateMillis = routine.startDateMillis + (routine.durationDays * 24L * 60 * 60 * 1000)
    val sdf = SimpleDateFormat("MMM dd", Locale.getDefault())
    val startDateStr = sdf.format(Date(routine.startDateMillis))
    val endDateStr = sdf.format(Date(endDateMillis))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(32.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = routine.name.uppercase(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = color,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Started $startDateStr • Ends $endDateStr",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    AnimatedContent(targetState = percentage, label = "percentage") { target ->
                        Text(text = "$target%", fontWeight = FontWeight.Light, fontSize = 28.sp, color = color)
                    }
                    Text(text = "LEFT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Mini dot preview using custom drawing row
            val previewDots = minOf(total, 60)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val chunkSize = 15
                val chunks = (previewDots + chunkSize - 1) / chunkSize
                
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (c in 0 until chunks) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (i in (c * chunkSize) until minOf((c + 1) * chunkSize, previewDots)) {
                                val isComplete = item.checkIns.any { it.dayOffset == i }
                                val isCurrentDay = i == currentDayOffset
                                
                                val dotScale by animateFloatAsState(
                                    targetValue = if (isComplete) 1f else 0.85f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessLow
                                    ),
                                    label = "miniDotScale"
                                )
                                val dotColor by animateColorAsState(
                                    targetValue = when {
                                        isComplete -> color
                                        isCurrentDay -> color.copy(alpha = 0.3f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    label = "miniDotColor"
                                )

                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .scale(dotScale)
                                        .clip(CircleShape)
                                        .background(dotColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isCurrentDay && !isComplete) {
                                        Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(color))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            if (total > previewDots) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("... + ${total - previewDots} more days", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column {
                    Text(text = "DAYS LEFT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
                    AnimatedContent(targetState = item.remainingDays, label = "rem") { target ->
                        Text(text = "$target", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    }
                }
                Column {
                    Text(text = "COMPLETED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
                    AnimatedContent(targetState = completed, label = "comp") { target ->
                        Text(text = "$target", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    }
                }
                Column {
                    Text(text = "TOTAL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
                    Text(text = "$total", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                }
            }
        }
    }
}
