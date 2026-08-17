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
import com.example.data.entity.AcademicEvent
import com.example.data.entity.Subject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDialog(
    event: AcademicEvent?,
    subjects: List<Subject>,
    defaultDate: String,
    onDismiss: () -> Unit,
    onSave: (AcademicEvent) -> Unit,
    onDelete: ((AcademicEvent) -> Unit)? = null
) {
    var title by remember { mutableStateOf(event?.title ?: "") }
    var eventType by remember { mutableStateOf(event?.eventType ?: "Exam") }
    var selectedSubjectId by remember { mutableStateOf(event?.subjectId) }
    var date by remember { mutableStateOf(event?.date ?: defaultDate) }
    var startTime by remember { mutableStateOf(event?.startTime ?: "09:00") }
    var endTime by remember { mutableStateOf(event?.endTime ?: "12:00") }
    var description by remember { mutableStateOf(event?.description ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val eventTypes = listOf("Exam", "Assignment deadline", "Project", "College event", "Personal academic event")
    var isEventTypeDropdownExpanded by remember { mutableStateOf(false) }
    var isSubjectDropdownExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("event_dialog"),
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
                    text = if (event == null) "New Academic Event / Exam" else "Edit Academic Event",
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

                // Title
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        errorMessage = null
                    },
                    label = { Text("Event / Exam Title *") },
                    placeholder = { Text("e.g. Physiology Mid-Term Exam") },
                    modifier = Modifier.fillMaxWidth().testTag("event_title_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Event Type
                ExposedDropdownMenuBox(
                    expanded = isEventTypeDropdownExpanded,
                    onExpandedChange = { isEventTypeDropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = eventType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Event Type *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isEventTypeDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("event_type_dropdown"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = isEventTypeDropdownExpanded,
                        onDismissRequest = { isEventTypeDropdownExpanded = false }
                    ) {
                        eventTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type) },
                                onClick = {
                                    eventType = type
                                    isEventTypeDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Subject
                ExposedDropdownMenuBox(
                    expanded = isSubjectDropdownExpanded,
                    onExpandedChange = { isSubjectDropdownExpanded = it }
                ) {
                    val subjectName = subjects.find { it.id == selectedSubjectId }?.name ?: "None / General College Event"
                    OutlinedTextField(
                        value = subjectName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Associated Subject") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isSubjectDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("event_subject_dropdown"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = isSubjectDropdownExpanded,
                        onDismissRequest = { isSubjectDropdownExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("None / General College Event") },
                            onClick = {
                                selectedSubjectId = null
                                isSubjectDropdownExpanded = false
                            }
                        )
                        subjects.forEach { sub ->
                            DropdownMenuItem(
                                text = { Text("${sub.name} (${sub.code})") },
                                onClick = {
                                    selectedSubjectId = sub.id
                                    isSubjectDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Date
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Date (YYYY-MM-DD) *") },
                    placeholder = { Text("2026-08-21") },
                    modifier = Modifier.fillMaxWidth().testTag("event_date_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Times Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("Start (HH:MM)") },
                        modifier = Modifier.weight(1f).testTag("event_start_time_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("End (HH:MM)") },
                        modifier = Modifier.weight(1f).testTag("event_end_time_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description / Syllabus / Hall") },
                    placeholder = { Text("Modules 1-4, Hall A, bring scientific calculator") },
                    modifier = Modifier.fillMaxWidth().testTag("event_description_input"),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 2,
                    maxLines = 3
                )

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (event != null && onDelete != null) {
                        TextButton(
                            onClick = { onDelete(event) },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.testTag("delete_event_button")
                        ) {
                            Text("Delete")
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("cancel_event_button")
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                if (title.isBlank()) {
                                    errorMessage = "Please enter an event/exam title"
                                    return@Button
                                }
                                if (date.isBlank()) {
                                    errorMessage = "Please enter a valid date"
                                    return@Button
                                }
                                if (startTime >= endTime && startTime.isNotBlank() && endTime.isNotBlank()) {
                                    errorMessage = "End time must be after start time"
                                    return@Button
                                }
                                onSave(
                                    AcademicEvent(
                                        id = event?.id ?: 0L,
                                        userId = 1L,
                                        subjectId = selectedSubjectId,
                                        title = title.trim(),
                                        eventType = eventType,
                                        date = date.trim(),
                                        startTime = startTime.trim(),
                                        endTime = endTime.trim(),
                                        description = description.trim()
                                    )
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("save_event_button")
                        ) {
                            Text("Save Event")
                        }
                    }
                }
            }
        }
    }
}
