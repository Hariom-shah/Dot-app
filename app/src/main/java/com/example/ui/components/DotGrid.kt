package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EmptyDotColor

@Composable
fun DotGrid(
    totalDays: Int,
    completedDaysList: List<Int>, // list of day offsets that are completed
    accentColor: Color,
    currentDayOffset: Int = -1, // highlight the current day if applicable
    onDotClick: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Determine the number of columns.
    // If totalDays is small, use fewer columns. E.g. < 20 days -> 7 cols. Max 14.
    val colCount = when {
        totalDays <= 14 -> 7
        totalDays <= 30 -> 10
        totalDays <= 100 -> 10
        else -> 14
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(colCount),
        modifier = modifier
    ) {
        items(totalDays) { index ->
            val isCompleted = completedDaysList.contains(index)
            val isToday = index == currentDayOffset
            
            val targetColor = when {
                isCompleted -> accentColor
                isToday -> accentColor.copy(alpha = 0.3f)
                else -> EmptyDotColor
            }
            
            val animatedColor by animateColorAsState(
                targetValue = targetColor,
                animationSpec = tween(durationMillis = 300),
                label = "dotColor"
            )

            val scale by animateFloatAsState(
                targetValue = if (isCompleted) 1f else 0.85f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                ),
                label = "dotScale"
            )

            Box(
                modifier = Modifier
                    .padding(4.dp)
                    .aspectRatio(1f)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(animatedColor)
                    .clickable(enabled = onDotClick != null) {
                        onDotClick?.invoke(index)
                    },
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                if (isToday && !isCompleted) {
                    // draw a smaller inner circle for today
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.5f)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                }
            }
        }
    }
}
