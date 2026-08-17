package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.entity.Subject
import com.example.data.entity.TimetableEntry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableDialog(
    entry: TimetableEntry?,
    subjects: List<Subject>,
    defaultDayOfWeek: Int = 1,
    onDismiss: () -> Unit,
    onSave: (TimetableEntry) -> Unit,
    onDelete: ((TimetableEntry) -> Unit)? = null
) {
    var selectedSubjectId by remember { mutableStateOf(entry?.subjectId ?: subjects.firstOrNull()?.id ?: 0L) }
    var dayOfWeek by remember { mutableStateOf(entry?.dayOfWeek ?: defaultDayOfWeek) }
    var startTime by remember { mutableStateOf(entry?.startTime ?: "09:00") }
    var endTime by remember { mutableStateOf(entry?.endTime ?: "10:00") }
    var room by remember { mutableStateOf(entry?.room ?: "") }
    var faculty by remember { mutableStateOf(entry?.faculty ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val daysOfWeek = listOf(
        1 to "Monday",
        2 to "Tuesday",
        3 to "Wednesday",
        4 to "Thursday",
        5 to "Friday",
        6 to "Saturday",
        7 to "Sunday"
    )

    var isDayDropdownExpanded by remember { mutableStateOf(false) }
    var isSubjectDropdownExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("timetable_dialog"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = if (entry == null) "Add Class to Timetable" else "Edit Timetable Class",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                // Subject Picker
                ExposedDropdownMenuBox(
                    expanded = isSubjectDropdownExpanded,
                    onExpandedChange = { isSubjectDropdownExpanded = it }
                ) {
                    val currentSub = subjects.find { it.id == selectedSubjectId }
                    val currentSubName = if (currentSub != null) "${currentSub.name} (${currentSub.code})" else "Select a subject *"
                    OutlinedTextField(
                        value = currentSubName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Subject *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isSubjectDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("timetable_subject_dropdown"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = isSubjectDropdownExpanded,
                        onDismissRequest = { isSubjectDropdownExpanded = false }
                    ) {
                        subjects.forEach { sub ->
                            DropdownMenuItem(
                                text = { Text("${sub.name} (${sub.code})") },
                                onClick = {
                                    selectedSubjectId = sub.id
                                    if (room.isBlank() && sub.room.isNotBlank()) room = sub.room
                                    if (faculty.isBlank() && sub.faculty.isNotBlank()) faculty = sub.faculty
                                    isSubjectDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Day of Week Picker
                ExposedDropdownMenuBox(
                    expanded = isDayDropdownExpanded,
                    onExpandedChange = { isDayDropdownExpanded = it }
                ) {
                    val dayName = daysOfWeek.find { it.first == dayOfWeek }?.second ?: "Monday"
                    OutlinedTextField(
                        value = dayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Day of Week *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDayDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("timetable_day_dropdown"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = isDayDropdownExpanded,
                        onDismissRequest = { isDayDropdownExpanded = false }
                    ) {
                        daysOfWeek.forEach { (num, name) ->
                            DropdownMenuItem(
                                text = { Text(name) },
                                onClick = {
                                    dayOfWeek = num
                                    isDayDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Time Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("Start (HH:MM)") },
                        modifier = Modifier.weight(1f).testTag("timetable_start_time_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("End (HH:MM)") },
                        modifier = Modifier.weight(1f).testTag("timetable_end_time_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                // Room & Faculty
                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text("Room / Lab") },
                    placeholder = { Text("e.g. B204 or Lab 3") },
                    modifier = Modifier.fillMaxWidth().testTag("timetable_room_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = faculty,
                    onValueChange = { faculty = it },
                    label = { Text("Faculty / Professor (Optional)") },
                    placeholder = { Text("e.g. Dr. Kumar") },
                    modifier = Modifier.fillMaxWidth().testTag("timetable_faculty_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (entry != null && onDelete != null) {
                        TextButton(
                            onClick = { onDelete(entry) },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.testTag("delete_timetable_button")
                        ) {
                            Text("Delete")
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("cancel_timetable_button")
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                if (selectedSubjectId == 0L) {
                                    errorMessage = "Please select or create a subject first"
                                    return@Button
                                }
                                if (startTime >= endTime && startTime.isNotBlank() && endTime.isNotBlank()) {
                                    errorMessage = "Class end time must be after start time"
                                    return@Button
                                }
                                onSave(
                                    TimetableEntry(
                                        id = entry?.id ?: 0L,
                                        userId = 1L,
                                        subjectId = selectedSubjectId,
                                        dayOfWeek = dayOfWeek,
                                        startTime = startTime.trim(),
                                        endTime = endTime.trim(),
                                        room = room.trim(),
                                        faculty = faculty.trim()
                                    )
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("save_timetable_button")
                        ) {
                            Text("Save Class")
                        }
                    }
                }
            }
        }
    }
}
