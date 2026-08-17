package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.*
import com.example.data.model.TodayClassItem
import com.example.ui.theme.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    selectedDate: LocalDate,
    viewMode: String, // "MONTH", "WEEK", "DAY"
    subjects: List<Subject>,
    timetableEntries: List<TimetableEntry>,
    attendanceRecords: List<AttendanceRecord>,
    tasks: List<TaskItem>,
    events: List<AcademicEvent>,
    holidays: List<Holiday>,
    classNotes: List<ClassNote>,
    workingDays: String,
    onSelectDate: (LocalDate) -> Unit,
    onChangeViewMode: (String) -> Unit,
    onClassClick: (TodayClassItem) -> Unit,
    onOpenAddEventDialog: () -> Unit,
    onOpenAddTaskDialog: () -> Unit,
    onOpenAddHolidayDialog: () -> Unit,
    onToggleTask: (taskId: Long, completed: Boolean) -> Unit
) {
    val dtf = DateTimeFormatter.ISO_LOCAL_DATE
    var displayedMonth by remember { mutableStateOf(YearMonth.from(selectedDate)) }

    val selectedDateStr = selectedDate.format(dtf)
    val isHoliday = holidays.find { it.date == selectedDateStr }
    val workingDaysList = workingDays.split(",").map { it.trim().uppercase() }
    val isWorkingDay = workingDaysList.contains(selectedDate.dayOfWeek.name.uppercase())

    // Get classes for selected date
    val dayOfWeek = selectedDate.dayOfWeek.value
    val dayClasses = if (isHoliday == null && isWorkingDay) {
        timetableEntries.filter { it.dayOfWeek == dayOfWeek }
            .sortedBy { it.startTime }
            .mapNotNull { entry ->
                val subject = subjects.find { it.id == entry.subjectId } ?: return@mapNotNull null
                val record = attendanceRecords.find { it.subjectId == subject.id && it.date == selectedDateStr }
                val note = classNotes.find { it.subjectId == subject.id && it.date == selectedDateStr }
                TodayClassItem(
                    timetableEntry = entry,
                    subject = subject,
                    date = selectedDateStr,
                    attendanceRecord = record,
                    status = record?.status ?: "NOT_MARKED",
                    classNote = note
                )
            }
    } else emptyList()

    val dayTasks = tasks.filter { it.dueDate == selectedDateStr }
    val dayEvents = events.filter { it.date == selectedDateStr }.sortedBy { it.startTime }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("calendar_screen_content"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // View Mode Selector (Month / Week / Day)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Academic Calendar",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                SingleChoiceSegmentedButtonRow(modifier = Modifier.testTag("calendar_view_mode_row")) {
                    SegmentedButton(
                        selected = viewMode == "MONTH",
                        onClick = { onChangeViewMode("MONTH") },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3)
                    ) {
                        Text("Month", style = MaterialTheme.typography.labelSmall)
                    }
                    SegmentedButton(
                        selected = viewMode == "WEEK",
                        onClick = { onChangeViewMode("WEEK") },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3)
                    ) {
                        Text("Week", style = MaterialTheme.typography.labelSmall)
                    }
                    SegmentedButton(
                        selected = viewMode == "DAY",
                        onClick = { onChangeViewMode("DAY") },
                        shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3)
                    ) {
                        Text("Day", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Calendar Component based on ViewMode
        if (viewMode == "MONTH") {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        // Month Navigation Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${displayedMonth.month.getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault())} ${displayedMonth.year}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Row {
                                IconButton(
                                    onClick = { displayedMonth = displayedMonth.minusMonths(1) },
                                    modifier = Modifier.testTag("prev_month_button")
                                ) {
                                    Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Month")
                                }
                                IconButton(
                                    onClick = { displayedMonth = displayedMonth.plusMonths(1) },
                                    modifier = Modifier.testTag("next_month_button")
                                ) {
                                    Icon(Icons.Default.ChevronRight, contentDescription = "Next Month")
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Day headers
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("M", "T", "W", "T", "F", "S", "S").forEach { dayLabel ->
                                Text(
                                    text = dayLabel,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Month Grid Days
                        val firstDayOfMonth = displayedMonth.atDay(1)
                        val daysInMonth = displayedMonth.lengthOfMonth()
                        val startDayOfWeek = firstDayOfMonth.dayOfWeek.value // 1 (Mon) to 7 (Sun)
                        val totalCells = ((startDayOfWeek - 1 + daysInMonth + 6) / 7) * 7

                        val cellDates = (0 until totalCells).map { index ->
                            val dayNum = index - (startDayOfWeek - 1) + 1
                            if (dayNum in 1..daysInMonth) displayedMonth.atDay(dayNum) else null
                        }

                        // Chunk into weeks
                        cellDates.chunked(7).forEach { week ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                week.forEach { date ->
                                    if (date != null) {
                                        val isSelected = date == selectedDate
                                        val isToday = date == LocalDate.of(2026, 8, 17)
                                        val dateStr = date.format(dtf)
                                        val hasHoliday = holidays.any { it.date == dateStr }
                                        val hasExam = events.any { it.date == dateStr && it.eventType == "Exam" }
                                        val hasTask = tasks.any { it.dueDate == dateStr && !it.completed }
                                        val hasClass = workingDaysList.contains(date.dayOfWeek.name.uppercase()) && !hasHoliday && timetableEntries.any { it.dayOfWeek == date.dayOfWeek.value }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .padding(2.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        isSelected -> MaterialTheme.colorScheme.primary
                                                        isToday -> MaterialTheme.colorScheme.primaryContainer
                                                        else -> Color.Transparent
                                                    }
                                                )
                                                .clickable { onSelectDate(date) }
                                                .testTag("calendar_date_${date.dayOfMonth}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = "${date.dayOfMonth}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                                    color = when {
                                                        isSelected -> Color.White
                                                        isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                                                        else -> MaterialTheme.colorScheme.onSurface
                                                    }
                                                )
                                                // Marker dots
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(1.dp),
                                                    modifier = Modifier.padding(top = 1.dp)
                                                ) {
                                                    if (hasHoliday) {
                                                        Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(if (isSelected) Color.White else AmberTertiary))
                                                    }
                                                    if (hasExam) {
                                                        Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(if (isSelected) Color.White else StatusCriticalRed))
                                                    }
                                                    if (hasTask) {
                                                        Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(if (isSelected) Color.White else TealSecondary))
                                                    }
                                                    if (hasClass && !hasExam && !hasHoliday) {
                                                        Box(modifier = Modifier.size(3.dp).clip(CircleShape).background(if (isSelected) Color.White else IndigoPrimaryLight))
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (viewMode == "WEEK") {
            // Week Slider
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        val mondayOfWeek = selectedDate.minusDays((selectedDate.dayOfWeek.value - 1).toLong())
                        val weekDays = (0..6).map { mondayOfWeek.plusDays(it.toLong()) }

                        Text(
                            text = "${mondayOfWeek.month.name.take(3)} ${mondayOfWeek.dayOfMonth} – ${weekDays.last().month.name.take(3)} ${weekDays.last().dayOfMonth}, ${selectedDate.year}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            weekDays.forEach { date ->
                                val isSelected = date == selectedDate
                                val isToday = date == LocalDate.of(2026, 8, 17)
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) MaterialTheme.colorScheme.primary else if (isToday) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                        .clickable { onSelectDate(date) }
                                        .padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = date.dayOfWeek.name.take(3),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${date.dayOfMonth}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected Date Details & Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${selectedDate.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }}, ${selectedDate.dayOfMonth} ${selectedDate.month.name.lowercase().replaceFirstChar { it.uppercase() }}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Unified Academic Schedule",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onOpenAddEventDialog,
                        modifier = Modifier.testTag("calendar_add_event_button")
                    ) {
                        Icon(Icons.Default.Event, contentDescription = "Add Event/Exam", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(
                        onClick = onOpenAddTaskDialog,
                        modifier = Modifier.testTag("calendar_add_task_button")
                    ) {
                        Icon(Icons.Default.AddTask, contentDescription = "Add Task", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(
                        onClick = onOpenAddHolidayDialog,
                        modifier = Modifier.testTag("calendar_add_holiday_button")
                    ) {
                        Icon(Icons.Default.BeachAccess, contentDescription = "Add Holiday", tint = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }

        // Holiday Banner if applicable
        if (isHoliday != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = AmberTertiaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.BeachAccess, contentDescription = null, tint = OnAmberTertiaryContainer)
                        Column {
                            Text(
                                text = "Holiday: ${isHoliday.name}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnAmberTertiaryContainer
                            )
                            Text(
                                text = "College is closed. Recurring classes are paused for attendance calculations.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnAmberTertiaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        } else if (!isWorkingDay) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Weekend, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "Non-working day (${selectedDate.dayOfWeek.name}). No recurring classes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Academic Events & Exams on this date
        if (dayEvents.isNotEmpty()) {
            item {
                Text(
                    text = "EXAMS & EVENTS (${dayEvents.size})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(dayEvents, key = { it.id }) { event ->
                AcademicEventCard(event = event, subjects = subjects)
            }
        }

        // Tasks due on this date
        if (dayTasks.isNotEmpty()) {
            item {
                Text(
                    text = "TASKS DUE (${dayTasks.size})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = TealSecondary
                )
            }
            items(dayTasks, key = { it.id }) { task ->
                HomeTaskItemCard(
                    task = task,
                    currentDate = selectedDate,
                    onToggle = { onToggleTask(task.id, !task.completed) }
                )
            }
        }

        // Classes on this date
        if (dayClasses.isNotEmpty()) {
            item {
                Text(
                    text = "CLASSES (${dayClasses.size})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(dayClasses, key = { "${it.timetableEntry.id}_$selectedDateStr" }) { classItem ->
                TodayClassCard(
                    item = classItem,
                    onClick = { onClassClick(classItem) },
                    onMarkPresent = { /* Handled in ClassDetailsDialog or Quick */ },
                    onMarkAbsent = { /* Handled in ClassDetailsDialog or Quick */ }
                )
            }
        }

        // Empty Timeline state
        if (isHoliday == null && isWorkingDay && dayEvents.isEmpty() && dayTasks.isEmpty() && dayClasses.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Outlined.EventAvailable, contentDescription = null, modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.outline)
                        Text(
                            text = "No events or classes for this date",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Tap the icons above to add exams, tasks, or holidays.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AcademicEventCard(
    event: AcademicEvent,
    subjects: List<Subject>
) {
    val isExam = event.eventType == "Exam"
    val subject = subjects.find { it.id == event.subjectId }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("event_card_${event.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isExam) StatusCriticalRedContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(
                listOf(
                    (if (isExam) StatusCriticalRed else MaterialTheme.colorScheme.primary).copy(alpha = 0.4f),
                    Color.Transparent
                )
            )
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isExam) Icons.Default.AssignmentLate else Icons.Default.Event,
                        contentDescription = null,
                        tint = if (isExam) OnStatusCriticalRed else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = event.eventType.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isExam) OnStatusCriticalRed else MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = "${event.startTime} – ${event.endTime}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = event.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (subject != null) {
                Text(
                    text = "${subject.name} (${subject.code})",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (event.description.isNotBlank()) {
                Text(
                    text = event.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
