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
import com.example.data.entity.Holiday

@Composable
fun HolidayDialog(
    holiday: Holiday?,
    defaultDate: String,
    onDismiss: () -> Unit,
    onSave: (Holiday) -> Unit,
    onDelete: ((Holiday) -> Unit)? = null
) {
    var name by remember { mutableStateOf(holiday?.name ?: "") }
    var date by remember { mutableStateOf(holiday?.date ?: defaultDate) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("holiday_dialog"),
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
                    text = if (holiday == null) "Add Holiday" else "Edit Holiday",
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

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text("Holiday Name *") },
                    placeholder = { Text("e.g. Independence Day") },
                    modifier = Modifier.fillMaxWidth().testTag("holiday_name_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Date (YYYY-MM-DD) *") },
                    placeholder = { Text("2026-08-15") },
                    modifier = Modifier.fillMaxWidth().testTag("holiday_date_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Text(
                    text = "Classes on holidays will automatically be excluded from conducting schedule & attendance totals.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (holiday != null && onDelete != null) {
                        TextButton(
                            onClick = { onDelete(holiday) },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.testTag("delete_holiday_button")
                        ) {
                            Text("Delete")
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("cancel_holiday_button")
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                if (name.isBlank()) {
                                    errorMessage = "Please enter a holiday name"
                                    return@Button
                                }
                                if (date.isBlank()) {
                                    errorMessage = "Please enter a valid date"
                                    return@Button
                                }
                                onSave(
                                    Holiday(
                                        id = holiday?.id ?: 0L,
                                        userId = 1L,
                                        date = date.trim(),
                                        name = name.trim()
                                    )
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("save_holiday_button")
                        ) {
                            Text("Save Holiday")
                        }
                    }
                }
            }
        }
    }
}
