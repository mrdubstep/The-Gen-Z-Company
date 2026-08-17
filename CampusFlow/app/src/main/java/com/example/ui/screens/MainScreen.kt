package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.entity.Subject
import com.example.data.model.TodayClassItem
import com.example.ui.components.*
import com.example.viewmodel.CampusViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: CampusViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isProfileSetupVisible || uiState.userProfile == null) {
        OnboardingScreen(
            onCompleteProfile = { name, college, course, year, semester, academicYear, attendanceReq ->
                viewModel.saveProfile(name, college, course, year, semester, academicYear, attendanceReq)
            },
            onLoadDemoData = {
                viewModel.loadDemoData()
            }
        )
        return
    }

    val userProfile = uiState.userProfile!!
    val minReq = userProfile.attendanceRequirement

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (uiState.activeTab) {
                                "HOME" -> "CampusFlow"
                                "CALENDAR" -> "Academic Calendar"
                                "ATTENDANCE" -> "Attendance"
                                "TASKS" -> "Tasks & Assignments"
                                "TIMETABLE" -> "College Timetable"
                                "MORE" -> "Settings & Profile"
                                else -> "CampusFlow"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.testTag("bottom_navigation_bar"),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                NavigationBarItem(
                    selected = uiState.activeTab == "HOME",
                    onClick = { viewModel.setActiveTab("HOME") },
                    icon = { Icon(if (uiState.activeTab == "HOME") Icons.Filled.Home else Icons.Outlined.Home, contentDescription = "Home") },
                    label = { Text("Home", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("nav_home")
                )
                NavigationBarItem(
                    selected = uiState.activeTab == "CALENDAR",
                    onClick = { viewModel.setActiveTab("CALENDAR") },
                    icon = { Icon(if (uiState.activeTab == "CALENDAR") Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth, contentDescription = "Calendar") },
                    label = { Text("Calendar", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("nav_calendar")
                )
                NavigationBarItem(
                    selected = uiState.activeTab == "ATTENDANCE",
                    onClick = { viewModel.setActiveTab("ATTENDANCE") },
                    icon = { Icon(if (uiState.activeTab == "ATTENDANCE") Icons.Filled.PieChart else Icons.Outlined.PieChart, contentDescription = "Attendance") },
                    label = { Text("Attendance", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("nav_attendance")
                )
                NavigationBarItem(
                    selected = uiState.activeTab == "TASKS",
                    onClick = { viewModel.setActiveTab("TASKS") },
                    icon = { Icon(if (uiState.activeTab == "TASKS") Icons.Filled.Checklist else Icons.Outlined.Checklist, contentDescription = "Tasks") },
                    label = { Text("Tasks", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("nav_tasks")
                )
                NavigationBarItem(
                    selected = uiState.activeTab == "TIMETABLE",
                    onClick = { viewModel.setActiveTab("TIMETABLE") },
                    icon = { Icon(if (uiState.activeTab == "TIMETABLE") Icons.Filled.Schedule else Icons.Outlined.Schedule, contentDescription = "Timetable") },
                    label = { Text("Timetable", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("nav_timetable")
                )
                NavigationBarItem(
                    selected = uiState.activeTab == "MORE",
                    onClick = { viewModel.setActiveTab("MORE") },
                    icon = { Icon(if (uiState.activeTab == "MORE") Icons.Filled.MoreHoriz else Icons.Outlined.MoreHoriz, contentDescription = "More") },
                    label = { Text("More", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("nav_more")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.activeTab) {
                "HOME" -> {
                    HomeScreen(
                        studentName = userProfile.name,
                        college = userProfile.college,
                        course = userProfile.course,
                        semester = userProfile.semester,
                        currentDate = uiState.currentDate,
                        todayClasses = uiState.todayClasses,
                        subjectStats = uiState.subjectStats,
                        overallStats = uiState.overallStats,
                        tasks = uiState.tasks,
                        alerts = uiState.alerts,
                        onClassClick = { item -> viewModel.setSelectedClassForDetails(item) },
                        onMarkPresent = { subjectId, date, timetableId ->
                            viewModel.recordAttendance(subjectId, date, "PRESENT", timetableEntryId = timetableId)
                        },
                        onOpenAbsentDialog = { subject, date, timetableId ->
                            viewModel.openSkipImpactDialog(subject, date, timetableId)
                        },
                        onOpenSubjectDetail = { subject ->
                            viewModel.setSelectedSubjectForDetail(subject)
                            viewModel.setActiveTab("ATTENDANCE")
                        },
                        onToggleTask = { taskId, completed ->
                            viewModel.toggleTaskCompletion(taskId, completed)
                        },
                        onNavigateToTimetable = { viewModel.setActiveTab("TIMETABLE") },
                        onNavigateToTasks = { viewModel.setActiveTab("TASKS") },
                        onNavigateToAttendance = { viewModel.setActiveTab("ATTENDANCE") },
                        onNavigateToCalendar = { viewModel.setActiveTab("CALENDAR") }
                    )
                }

                "CALENDAR" -> {
                    CalendarScreen(
                        selectedDate = uiState.selectedCalendarDate,
                        viewMode = uiState.calendarViewMode,
                        subjects = uiState.subjects,
                        timetableEntries = uiState.timetableEntries,
                        attendanceRecords = uiState.attendanceRecords,
                        tasks = uiState.tasks,
                        events = uiState.events,
                        holidays = uiState.holidays,
                        classNotes = uiState.classNotes,
                        workingDays = userProfile.workingDays,
                        onSelectDate = { viewModel.setSelectedCalendarDate(it) },
                        onChangeViewMode = { viewModel.setCalendarViewMode(it) },
                        onClassClick = { item -> viewModel.setSelectedClassForDetails(item) },
                        onOpenAddEventDialog = { viewModel.setEditingEvent(null) },
                        onOpenAddTaskDialog = { viewModel.setEditingTask(null) },
                        onOpenAddHolidayDialog = { viewModel.setEditingHoliday(null) },
                        onToggleTask = { taskId, completed ->
                            viewModel.toggleTaskCompletion(taskId, completed)
                        }
                    )
                }

                "ATTENDANCE" -> {
                    AttendanceScreen(
                        subjectStats = uiState.subjectStats,
                        overallStats = uiState.overallStats,
                        attendanceRecords = uiState.attendanceRecords,
                        minimumRequirement = minReq,
                        selectedSubjectForDetail = uiState.selectedSubjectForDetail,
                        onOpenSubjectDetail = { viewModel.setSelectedSubjectForDetail(it) },
                        onCloseSubjectDetail = { viewModel.setSelectedSubjectForDetail(null) },
                        onUpdateAttendanceStatus = { record, newStatus ->
                            viewModel.updateAttendanceRecord(record.copy(status = newStatus))
                        },
                        onDeleteAttendanceRecord = { viewModel.deleteAttendanceRecord(it) },
                        onNavigateToTimetable = { viewModel.setActiveTab("TIMETABLE") }
                    )
                }

                "TASKS" -> {
                    TasksScreen(
                        tasks = uiState.tasks,
                        subjects = uiState.subjects,
                        currentDate = uiState.currentDate,
                        onToggleTask = { taskId, completed ->
                            viewModel.toggleTaskCompletion(taskId, completed)
                        },
                        onOpenTaskDialog = { task -> viewModel.setEditingTask(task) },
                        onDeleteTask = { viewModel.deleteTask(it) }
                    )
                }

                "TIMETABLE" -> {
                    TimetableScreen(
                        timetableEntries = uiState.timetableEntries,
                        subjects = uiState.subjects,
                        workingDays = userProfile.workingDays,
                        onOpenTimetableDialog = { entry, dayOfWeek ->
                            viewModel.setEditingTimetableEntry(entry, dayOfWeek)
                        },
                        onOpenSubjectDialog = { subject ->
                            viewModel.setEditingSubject(subject)
                        }
                    )
                }

                "MORE" -> {
                    MoreSettingsScreen(
                        userProfile = userProfile,
                        overallStats = uiState.overallStats,
                        holidays = uiState.holidays,
                        subjects = uiState.subjects,
                        totalTasksCount = uiState.tasks.size,
                        completedTasksCount = uiState.tasks.count { it.completed },
                        onSaveProfile = { viewModel.updateProfile(it) },
                        onOpenHolidayDialog = { holiday -> viewModel.setEditingHoliday(holiday) },
                        onDeleteHoliday = { viewModel.deleteHoliday(it) },
                        onLoadDemoData = { viewModel.loadDemoData() },
                        onResetAttendance = { viewModel.resetAttendanceRecords() },
                        onNavigateToTimetable = { viewModel.setActiveTab("TIMETABLE") }
                    )
                }
            }
        }
    }

    // SKIP IMPACT DIALOG (Absent recording with live calculation & reasons)
    if (uiState.skipImpactSubject != null && uiState.skipImpactCalculation != null) {
        SkipImpactDialog(
            subject = uiState.skipImpactSubject!!,
            skipImpact = uiState.skipImpactCalculation!!,
            date = uiState.skipImpactDate ?: "2026-08-17",
            timetableId = uiState.skipImpactTimetableId,
            onDismiss = { viewModel.closeSkipImpactDialog() },
            onConfirmAbsence = { reason, note ->
                viewModel.confirmSkipImpactAbsence(reason, note)
            }
        )
    }

    // CLASS DETAILS & CLASS NOTES DIALOG
    if (uiState.selectedClassForDetails != null) {
        val classItem = uiState.selectedClassForDetails!!
        ClassDetailsDialog(
            item = classItem,
            onDismiss = { viewModel.setSelectedClassForDetails(null) },
            onMarkPresent = {
                viewModel.recordAttendance(classItem.subject.id, classItem.date, "PRESENT", timetableEntryId = classItem.timetableEntry.id)
            },
            onOpenAbsentDialog = {
                viewModel.openSkipImpactDialog(classItem.subject, classItem.date, classItem.timetableEntry.id)
            },
            onMarkCancelled = {
                viewModel.recordAttendance(classItem.subject.id, classItem.date, "CANCELLED", timetableEntryId = classItem.timetableEntry.id)
            },
            onClearAttendance = {
                val record = classItem.attendanceRecord
                if (record != null) {
                    viewModel.deleteAttendanceRecord(record)
                }
            },
            onSaveNotes = { topics, study, note ->
                viewModel.saveClassNote(classItem.subject.id, classItem.date, topics, study, note)
            }
        )
    }

    // TASK DIALOG
    if (uiState.isTaskDialogVisible) {
        TaskDialog(
            task = uiState.editingTask,
            subjects = uiState.subjects,
            defaultDate = uiState.selectedCalendarDate.toString(),
            onDismiss = { viewModel.closeTaskDialog() },
            onSave = { task -> viewModel.saveTask(task) },
            onDelete = { task -> viewModel.deleteTask(task) }
        )
    }

    // EVENT / EXAM DIALOG
    if (uiState.isEventDialogVisible) {
        EventDialog(
            event = uiState.editingEvent,
            subjects = uiState.subjects,
            defaultDate = uiState.selectedCalendarDate.toString(),
            onDismiss = { viewModel.closeEventDialog() },
            onSave = { event -> viewModel.saveEvent(event) },
            onDelete = { event -> viewModel.deleteEvent(event) }
        )
    }

    // TIMETABLE ENTRY DIALOG
    if (uiState.isTimetableDialogVisible) {
        TimetableDialog(
            entry = uiState.editingTimetableEntry,
            subjects = uiState.subjects,
            defaultDayOfWeek = uiState.editingTimetableDayOfWeek,
            onDismiss = { viewModel.closeTimetableDialog() },
            onSave = { entry -> viewModel.saveTimetableEntry(entry) },
            onDelete = { entry -> viewModel.deleteTimetableEntry(entry) }
        )
    }

    // SUBJECT DIALOG
    if (uiState.isSubjectDialogVisible) {
        SubjectDialog(
            subject = uiState.editingSubject,
            onDismiss = { viewModel.closeSubjectDialog() },
            onSave = { subject -> viewModel.saveSubject(subject) },
            onDelete = { subject -> viewModel.deleteSubject(subject) }
        )
    }

    // HOLIDAY DIALOG
    if (uiState.isHolidayDialogVisible) {
        HolidayDialog(
            holiday = uiState.editingHoliday,
            defaultDate = uiState.selectedCalendarDate.toString(),
            onDismiss = { viewModel.closeHolidayDialog() },
            onSave = { holiday -> viewModel.saveHoliday(holiday) },
            onDelete = { holiday -> viewModel.deleteHoliday(holiday) }
        )
    }
}
