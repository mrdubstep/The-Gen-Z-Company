package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.entity.AttendanceRecord
import com.example.data.entity.Subject
import com.example.data.model.*
import com.example.ui.components.AttendanceProgressBar
import com.example.ui.components.AttendanceStatusBadge
import com.example.ui.components.CircularAttendanceIndicator
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    subjectStats: List<SubjectAttendanceStats>,
    overallStats: OverallAttendanceStats,
    attendanceRecords: List<AttendanceRecord>,
    minimumRequirement: Double,
    selectedSubjectForDetail: Subject?,
    onOpenSubjectDetail: (Subject) -> Unit,
    onCloseSubjectDetail: () -> Unit,
    onUpdateAttendanceStatus: (record: AttendanceRecord, newStatus: String) -> Unit,
    onDeleteAttendanceRecord: (AttendanceRecord) -> Unit,
    onNavigateToTimetable: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("attendance_screen_content"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title
        item {
            Column {
                Text(
                    text = "Attendance Tracker",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Mathematical tracking & skip-impact forecast (Req: ${minimumRequirement.toInt()}%)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Overall Attendance Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("attendance_overall_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                                    MaterialTheme.colorScheme.surface
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ACADEMIC STANDING",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${overallStats.overallPercentage}%",
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                AttendanceStatusBadge(status = overallStats.status)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${overallStats.totalPresent} attended • ${overallStats.totalAbsent} missed (${overallStats.totalConducted} total classes)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusCountPill(count = overallStats.safeSubjectsCount, label = "Safe", color = StatusSafeGreen, container = StatusSafeGreenContainer)
                                StatusCountPill(count = overallStats.warningSubjectsCount, label = "Warning", color = StatusWarningAmber, container = StatusWarningAmberContainer)
                                StatusCountPill(count = overallStats.criticalSubjectsCount, label = "Critical", color = StatusCriticalRed, container = StatusCriticalRedContainer)
                            }
                        }

                        CircularAttendanceIndicator(
                            percentage = overallStats.overallPercentage,
                            status = overallStats.status,
                            size = 80
                        )
                    }
                }
            }
        }

        // Subjects Section Header
        item {
            Text(
                text = "SUBJECT BREAKDOWN (${subjectStats.size})",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (subjectStats.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.BarChart, contentDescription = null, modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.outline)
                        Text(
                            text = "Attendance hasn't been recorded yet.",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Button(
                            onClick = onNavigateToTimetable,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Set Up Timetable & Subjects")
                        }
                    }
                }
            }
        } else {
            items(subjectStats, key = { it.subject.id }) { stat ->
                SubjectAttendanceCard(
                    stat = stat,
                    minRequirement = minimumRequirement,
                    onClick = { onOpenSubjectDetail(stat.subject) }
                )
            }
        }
    }

    // Detailed Subject Attendance Modal
    if (selectedSubjectForDetail != null) {
        val stat = subjectStats.find { it.subject.id == selectedSubjectForDetail.id }
        if (stat != null) {
            SubjectDetailDialog(
                stat = stat,
                records = attendanceRecords.filter { it.subjectId == selectedSubjectForDetail.id },
                minRequirement = minimumRequirement,
                onDismiss = onCloseSubjectDetail,
                onUpdateStatus = onUpdateAttendanceStatus,
                onDeleteRecord = onDeleteAttendanceRecord
            )
        }
    }
}

@Composable
fun SubjectAttendanceCard(
    stat: SubjectAttendanceStats,
    minRequirement: Double,
    onClick: () -> Unit
) {
    val subjectColor = try {
        Color(android.graphics.Color.parseColor(stat.subject.colorHex))
    } catch (e: Exception) {
        IndigoPrimary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("attendance_card_${stat.subject.code.lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(subjectColor)
                    )
                    Column {
                        Text(
                            text = stat.subject.name.uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${stat.subject.code} • ${stat.subject.faculty.ifBlank { "Faculty Assigned" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${stat.attendancePercentage}%",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    AttendanceStatusBadge(status = stat.status)
                }
            }

            AttendanceProgressBar(
                percentage = stat.attendancePercentage,
                status = stat.status,
                modifier = Modifier.fillMaxWidth()
            )

            // Counts Row (Present, Absent, Total Conducted, Min Required)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Present", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = "${stat.presentCount}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = OnStatusSafeGreen)
                }
                Column {
                    Text(text = "Absent", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = "${stat.absentCount}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = OnStatusCriticalRed)
                }
                Column {
                    Text(text = "Total Conducted", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = "${stat.totalConducted}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text(text = "Min Required", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = "${minRequirement.toInt()}%", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
            }

            // Skip / Attend Forecast preview
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "If attend next: ${stat.ifAttendNextPercentage}% • If miss: ${stat.ifMissNextPercentage}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Details ➔",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun StatusCountPill(count: Int, label: String, color: Color, container: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(container)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = "$count $label",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectDetailDialog(
    stat: SubjectAttendanceStats,
    records: List<AttendanceRecord>,
    minRequirement: Double,
    onDismiss: () -> Unit,
    onUpdateStatus: (AttendanceRecord, String) -> Unit,
    onDeleteRecord: (AttendanceRecord) -> Unit
) {
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Present", "Absent", "Cancelled")

    // Interactive simulator slider (simulate missing 1..5 upcoming classes)
    var simulatedMissCount by remember { mutableIntStateOf(1) }

    val simConducted = stat.totalConducted + simulatedMissCount
    val simPresent = stat.presentCount
    val simPercentage = if (simConducted == 0) 100.0 else Math.round((simPresent.toDouble() / simConducted.toDouble() * 100.0) * 10.0) / 10.0
    val simStatus = AttendanceCalculator.getStatus(simPercentage, minRequirement)

    val filteredRecords = when (selectedFilter) {
        "Present" -> records.filter { it.status == "PRESENT" }
        "Absent" -> records.filter { it.status == "ABSENT" }
        "Cancelled" -> records.filter { it.status == "CANCELLED" }
        else -> records
    }.sortedByDescending { it.date }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(vertical = 10.dp)
                .testTag("subject_attendance_detail_dialog"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stat.subject.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${stat.subject.code} • Room ${stat.subject.room}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                }

                // Current Standing Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "CURRENT ATTENDANCE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                AttendanceStatusBadge(status = stat.status)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${stat.attendancePercentage}%",
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "(${stat.presentCount}/${stat.totalConducted} classes attended)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            AttendanceProgressBar(percentage = stat.attendancePercentage, status = stat.status, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }

                // SECTION 13 — ATTENDANCE FORECAST & ADVICE
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "ATTENDANCE FORECAST",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Attend Next Class", style = MaterialTheme.typography.labelSmall, color = OnStatusSafeGreen)
                                    Text("${stat.ifAttendNextPercentage}%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OnStatusSafeGreen)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Miss Next Class", style = MaterialTheme.typography.labelSmall, color = OnStatusCriticalRed)
                                    Text("${stat.ifMissNextPercentage}%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OnStatusCriticalRed)
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                            // Consecutive classes needed rule
                            if (stat.classesNeededForRequirement > 0) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = StatusWarningAmber, modifier = Modifier.size(20.dp))
                                    Text(
                                        text = "You need to attend ${stat.classesNeededForRequirement} consecutive classes to reach your ${minRequirement.toInt()}% minimum requirement.",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = OnStatusWarningAmber
                                    )
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusSafeGreen, modifier = Modifier.size(20.dp))
                                    Text(
                                        text = if (stat.classesCanMissSafely > 0)
                                            "Safe Margin: You can miss up to ${stat.classesCanMissSafely} class(es) and remain above ${minRequirement.toInt()}%."
                                        else "You are meeting the minimum requirement. Maintain consistency!",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = OnStatusSafeGreen
                                    )
                                }
                            }
                        }
                    }
                }

                // Interactive Simulator
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "SKIP IMPACT SIMULATOR",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Simulate missing $simulatedMissCount future class(es):",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "➔ $simPercentage%",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (simStatus == AttendanceStatus.SAFE) OnStatusSafeGreen else OnStatusCriticalRed
                                )
                            }
                            Slider(
                                value = simulatedMissCount.toFloat(),
                                onValueChange = { simulatedMissCount = it.toInt() },
                                valueRange = 1f..6f,
                                steps = 4
                            )
                        }
                    }
                }

                // SECTION 14 — ATTENDANCE HISTORY
                item {
                    Text(
                        text = "ATTENDANCE HISTORY (${records.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Filters
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filters.forEach { filter ->
                            FilterChip(
                                selected = selectedFilter == filter,
                                onClick = { selectedFilter = filter },
                                label = { Text(filter, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }

                if (filteredRecords.isEmpty()) {
                    item {
                        Text(
                            text = "No records found for filter '$selectedFilter'",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                } else {
                    items(filteredRecords, key = { it.id }) { record ->
                        HistoryRecordRow(
                            record = record,
                            onUpdateStatus = { newStatus -> onUpdateStatus(record, newStatus) },
                            onDelete = { onDeleteRecord(record) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryRecordRow(
    record: AttendanceRecord,
    onUpdateStatus: (String) -> Unit,
    onDelete: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val (icon, tint) = when (record.status) {
                        "PRESENT" -> Pair(Icons.Default.CheckCircle, StatusSafeGreen)
                        "ABSENT" -> Pair(Icons.Default.Cancel, StatusCriticalRed)
                        else -> Pair(Icons.Default.RemoveCircleOutline, MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                    Text(
                        text = record.date,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = record.status,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (record.status) {
                            "PRESENT" -> OnStatusSafeGreen
                            "ABSENT" -> OnStatusCriticalRed
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    IconButton(onClick = { isExpanded = !isExpanded }, modifier = Modifier.size(28.dp)) {
                        Icon(if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = "Edit record")
                    }
                }
            }

            if (record.status == "ABSENT" && !record.absenceReason.isNullOrBlank()) {
                Text(
                    text = "Reason: ${record.absenceReason}${if (!record.note.isNullOrBlank()) " • ${record.note}" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnStatusCriticalRed,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            if (isExpanded) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = { onUpdateStatus("PRESENT"); isExpanded = false }) {
                            Text("Mark Present", style = MaterialTheme.typography.labelSmall)
                        }
                        TextButton(onClick = { onUpdateStatus("ABSENT"); isExpanded = false }) {
                            Text("Mark Absent", style = MaterialTheme.typography.labelSmall)
                        }
                        TextButton(onClick = { onUpdateStatus("CANCELLED"); isExpanded = false }) {
                            Text("Cancel Class", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
