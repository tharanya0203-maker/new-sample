package com.foodprep.readiness.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.foodprep.readiness.ui.theme.FreshGreenBright
import com.foodprep.readiness.ui.theme.StatusCritical
import com.foodprep.readiness.ui.theme.StatusExpired
import com.foodprep.readiness.ui.theme.StatusFresh
import com.foodprep.readiness.ui.theme.StatusRotate

@Composable
fun ReadinessGauge(
    score: Int,
    tierLabel: String,
    modifier: Modifier = Modifier,
    size: Dp = 156.dp,
    strokeWidth: Dp = 14.dp,
    onDarkSurface: Boolean = false
) {
    val clamped = score.coerceIn(0, 100)
    val animatedSweep by animateFloatAsState(
        targetValue = clamped * 2.4f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "gauge_sweep"
    )

    val trackColor = if (onDarkSurface) {
        Color.White.copy(alpha = 0.20f)
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    }
    val activeColor = when {
        onDarkSurface && clamped >= 60 -> FreshGreenBright
        clamped >= 80 -> StatusFresh
        clamped >= 60 -> MaterialTheme.colorScheme.secondary
        clamped >= 40 -> StatusRotate
        clamped >= 25 -> StatusCritical
        else -> StatusExpired
    }
    val scoreTextColor = if (onDarkSurface) Color.White else MaterialTheme.colorScheme.onSurface
    val tierTextColor = if (onDarkSurface) FreshGreenBright else activeColor

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = activeColor,
                startAngle = 150f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "$clamped",
                style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = scoreTextColor
            )
            Text(
                text = tierLabel.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = tierTextColor
            )
        }
    }
}
