package com.foodprep.readiness.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.foodprep.readiness.domain.model.ExpiryStatus
import com.foodprep.readiness.ui.theme.StatusCritical
import com.foodprep.readiness.ui.theme.StatusExpired
import com.foodprep.readiness.ui.theme.StatusFresh
import com.foodprep.readiness.ui.theme.StatusRotate

@Composable
fun ExpiryBadge(
    status: ExpiryStatus,
    text: String = status.label,
    modifier: Modifier = Modifier
) {
    val accent = when (status) {
        ExpiryStatus.EXPIRED -> StatusExpired
        ExpiryStatus.CRITICAL -> StatusCritical
        ExpiryStatus.ROTATE -> StatusRotate
        ExpiryStatus.FRESH -> StatusFresh
    }
    StatusPill(text = text, accent = accent, modifier = modifier)
}

@Composable
fun StatusPill(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = accent.copy(alpha = 0.14f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = accent
        )
    }
}
