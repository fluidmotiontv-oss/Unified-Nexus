package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.D9Timer
import kotlinx.coroutines.delay

@Composable
fun D9ClockComponent(modifier: Modifier = Modifier) {
    var d9Time by remember { mutableStateOf(D9Timer.getCurrentD9Time()) }
    var progress by remember { mutableStateOf(D9Timer.getBlockProgress()) }

    LaunchedEffect(Unit) {
        while (true) {
            d9Time = D9Timer.getCurrentD9Time()
            progress = D9Timer.getBlockProgress()
            delay(1000)
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "clock_progress"
    )

    val surfaceColor = MaterialTheme.colorScheme.surface
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        Canvas(modifier = Modifier.size(200.dp)) {
            val strokeWidth = 12.dp.toPx()
            val innerStrokeWidth = 4.dp.toPx()
            
            // Background track
            drawArc(
                color = surfaceColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            
            // Progress arc (Iridescent Gradient)
            drawArc(
                brush = Brush.sweepGradient(
                    0.0f to primaryColor,
                    0.5f to secondaryColor,
                    1.0f to primaryColor
                ),
                startAngle = -90f,
                sweepAngle = animatedProgress * 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            
            // Inner decorative ring
            drawCircle(
                color = primaryColor.copy(alpha = 0.2f),
                radius = size.minDimension / 2 - 20.dp.toPx(),
                style = Stroke(width = innerStrokeWidth)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = d9Time,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = MaterialTheme.typography.displayLarge.fontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
            Text(
                text = "HARMONIC CADENCE",
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 4.sp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                )
            )
        }
    }
}
