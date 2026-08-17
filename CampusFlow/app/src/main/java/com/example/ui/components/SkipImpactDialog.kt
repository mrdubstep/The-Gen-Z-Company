package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.CheckCircle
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
import com.example.data.entity.Subject
import com.example.data.model.AttendanceCalculator
import com.example.data.model.AttendanceStatus
import com.example.data.model.SkipImpactCalculation
import com.example.ui.theme.*

@Composable
fun SkipImpactDialog(
    subject: Subject,
    skipImpact: SkipImpactCalculation,
    date: String,
    timetableId: Long? = null,
    onDismiss: () -> Unit,
    onConfirmAbsence: (reason: String, note: String) -> Unit
) {
    var selectedReason by remember { mutableStateOf("Personal") }
    var noteText by remember { mutableStateOf("") }

    val reasons = listOf(
        "Personal",
        "Health",
        "College activity",
        "Travel",
        "Other"
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("skip_impact_dialog"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Column {
                    Text(
                        text = "Record Absence",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${subject.name} • $date",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Skip Impact Live Calculator Card
                val impactBg = if (skipImpact.willBeSafe) StatusSafeGreenContainer else StatusCriticalRedContainer
                val impactContent = if (skipImpact.willBeSafe) OnStatusSafeGreen else OnStatusCriticalRed
                val impactBorder = if (skipImpact.willBeSafe) StatusSafeGreen else StatusCriticalRed

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, impactBorder.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = impactBg)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ATTENDANCE IMPACT",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = impactContent.copy(alpha = 0.8f)
                            )
                            if (skipImpact.willBeSafe) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = StatusSafeGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Safe",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OnStatusSafeGreen
                                    )
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = StatusCriticalRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Below Req",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OnStatusCriticalRed
                                    )
                                }
                            }
                        }

                        // Numbers comparison
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Current",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = impactContent.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "${skipImpact.currentPercentage}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = impactContent
                                )
                            }
                            Text(
                                text = "➔",
                                style = MaterialTheme.typography.titleMedium,
                                color = impactContent
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "If Missed",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = impactContent.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "${skipImpact.newPercentage}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = impactContent
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Min Required",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = impactContent.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "${skipImpact.requirement}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = impactContent
                                )
                            }
                        }

                        Text(
                            text = skipImpact.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = impactContent,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Reason Selection
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Why did you miss this class?",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        reasons.forEach { reason ->
                            val isSelected = selectedReason == reason
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedReason = reason }
                                    .padding(vertical = 4.dp, horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedReason = reason },
                                    modifier = Modifier.testTag("radio_reason_${reason.lowercase().replace(" ", "_")}")
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = reason,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Additional Note
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Additional Note (Optional)") },
                    placeholder = { Text("e.g. Attended entrepreneurship cell event") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("absence_note_input"),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 2,
                    maxLines = 3
                )

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("cancel_absence_button")
                    ) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirmAbsence(selectedReason, noteText) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("save_absence_button")
                    ) {
                        Text("Save Absence")
                    }
                }
            }
        }
    }
}
