package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.entity.ClassNote
import com.example.data.model.TodayClassItem
import com.example.ui.theme.*

@Composable
fun ClassDetailsDialog(
    item: TodayClassItem,
    onDismiss: () -> Unit,
    onMarkPresent: () -> Unit,
    onOpenAbsentDialog: () -> Unit,
    onMarkCancelled: () -> Unit,
    onClearAttendance: () -> Unit,
    onSaveNotes: (topics: String, study: String, note: String) -> Unit
) {
    var topicsCovered by remember(item.classNote) { mutableStateOf(item.classNote?.topicsCovered ?: "") }
    var thingsToStudy by remember(item.classNote) { mutableStateOf(item.classNote?.thingsToStudy ?: "") }
    var personalNote by remember(item.classNote) { mutableStateOf(item.classNote?.personalNote ?: "") }
    var isNotesSaved by remember { mutableStateOf(false) }

    val subjectColor = try {
        Color(android.graphics.Color.parseColor(item.subject.colorHex))
    } catch (e: Exception) {
        IndigoPrimary
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .padding(vertical = 12.dp)
                .testTag("class_details_dialog"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header with Subject bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(subjectColor)
                        )
                        Column {
                            Text(
                                text = item.subject.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${item.subject.code} • ${item.date}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_class_details_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                // Schedule Details Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Schedule,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${item.timetableEntry.startTime} – ${item.timetableEntry.endTime}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        if (item.timetableEntry.room.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Room,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Room: ${item.timetableEntry.room}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                        if (item.timetableEntry.faculty.isNotBlank() || item.subject.faculty.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Faculty: ${item.timetableEntry.faculty.ifBlank { item.subject.faculty }}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                // Attendance Status Section
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Attendance Status",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = item.status == "PRESENT",
                            onClick = onMarkPresent,
                            label = { Text("Present") },
                            leadingIcon = {
                                if (item.status == "PRESENT") Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StatusSafeGreenContainer,
                                selectedLabelColor = OnStatusSafeGreen
                            ),
                            modifier = Modifier.weight(1f).testTag("chip_mark_present")
                        )

                        FilterChip(
                            selected = item.status == "ABSENT",
                            onClick = onOpenAbsentDialog,
                            label = { Text("Absent") },
                            leadingIcon = {
                                if (item.status == "ABSENT") Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StatusCriticalRedContainer,
                                selectedLabelColor = OnStatusCriticalRed
                            ),
                            modifier = Modifier.weight(1f).testTag("chip_mark_absent")
                        )

                        FilterChip(
                            selected = item.status == "CANCELLED",
                            onClick = onMarkCancelled,
                            label = { Text("Cancelled") },
                            modifier = Modifier.weight(1f).testTag("chip_mark_cancelled")
                        )
                    }

                    if (item.status != "NOT_MARKED") {
                        TextButton(
                            onClick = onClearAttendance,
                            modifier = Modifier.align(Alignment.End).testTag("clear_attendance_button")
                        ) {
                            Text("Reset to Not Marked", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    // Show Reason if Absent
                    if (item.status == "ABSENT" && item.attendanceRecord != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = StatusCriticalRedContainer.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "Absence Reason: ${item.attendanceRecord.absenceReason ?: "Unspecified"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OnStatusCriticalRed
                                )
                                if (!item.attendanceRecord.note.isNullOrBlank()) {
                                    Text(
                                        text = "Note: ${item.attendanceRecord.note}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnStatusCriticalRed
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()

                // Class Notes Section (Section 16)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Class Notes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (isNotesSaved) {
                            Text(
                                text = "Saved!",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusSafeGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    OutlinedTextField(
                        value = topicsCovered,
                        onValueChange = {
                            topicsCovered = it
                            isNotesSaved = false
                        },
                        label = { Text("Topics Covered") },
                        placeholder = { Text("e.g. Michaelis-Menten kinetics, Enzyme inhibition") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("notes_topics_input"),
                        shape = RoundedCornerShape(12.dp),
                        minLines = 2,
                        maxLines = 4
                    )

                    OutlinedTextField(
                        value = thingsToStudy,
                        onValueChange = {
                            thingsToStudy = it
                            isNotesSaved = false
                        },
                        label = { Text("Things to Study / Revise") },
                        placeholder = { Text("e.g. Competitive vs non-competitive inhibition") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("notes_study_input"),
                        shape = RoundedCornerShape(12.dp),
                        minLines = 2,
                        maxLines = 4
                    )

                    OutlinedTextField(
                        value = personalNote,
                        onValueChange = {
                            personalNote = it
                            isNotesSaved = false
                        },
                        label = { Text("Personal Note") },
                        placeholder = { Text("e.g. Ask professor about assignment submission") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("notes_personal_input"),
                        shape = RoundedCornerShape(12.dp),
                        minLines = 2,
                        maxLines = 3
                    )

                    Button(
                        onClick = {
                            onSaveNotes(topicsCovered, thingsToStudy, personalNote)
                            isNotesSaved = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_notes_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save Class Notes")
                    }
                }
            }
        }
    }
}
