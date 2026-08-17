package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AttendanceStatus
import com.example.ui.theme.*

@Composable
fun AttendanceStatusBadge(
    status: AttendanceStatus,
    modifier: Modifier = Modifier
) {
    val (bg, text, dotColor) = when (status) {
        AttendanceStatus.SAFE -> Triple(StatusSafeGreenContainer, OnStatusSafeGreen, StatusSafeGreen)
        AttendanceStatus.WARNING -> Triple(StatusWarningAmberContainer, OnStatusWarningAmber, StatusWarningAmber)
        AttendanceStatus.CRITICAL -> Triple(StatusCriticalRedContainer, OnStatusCriticalRed, StatusCriticalRed)
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = status.label,
            color = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun AttendanceProgressBar(
    percentage: Double,
    status: AttendanceStatus,
    modifier: Modifier = Modifier
) {
    val progress = (percentage / 100.0).toFloat().coerceIn(0f, 1f)
    val color = when (status) {
        AttendanceStatus.SAFE -> StatusSafeGreen
        AttendanceStatus.WARNING -> StatusWarningAmber
        AttendanceStatus.CRITICAL -> StatusCriticalRed
    }

    LinearProgressIndicator(
        progress = { progress },
        modifier = modifier
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp)),
        color = color,
        trackColor = color.copy(alpha = 0.15f)
    )
}

@Composable
fun CircularAttendanceIndicator(
    percentage: Double,
    status: AttendanceStatus,
    size: Int = 72,
    modifier: Modifier = Modifier
) {
    val progress = (percentage / 100.0).toFloat().coerceIn(0f, 1f)
    val color = when (status) {
        AttendanceStatus.SAFE -> StatusSafeGreen
        AttendanceStatus.WARNING -> StatusWarningAmber
        AttendanceStatus.CRITICAL -> StatusCriticalRed
    }

    Box(
        modifier = modifier.size(size.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxSize(),
            color = color,
            trackColor = color.copy(alpha = 0.15f),
            strokeWidth = 6.dp
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${percentage}%",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
