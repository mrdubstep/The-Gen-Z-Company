package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.entity.*
import com.example.data.model.*
import com.example.data.repository.CampusRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class MainUiState(
    val userProfile: UserProfile? = null,
    val isProfileSetupVisible: Boolean = false,
    val subjects: List<Subject> = emptyList(),
    val timetableEntries: List<TimetableEntry> = emptyList(),
    val attendanceRecords: List<AttendanceRecord> = emptyList(),
    val tasks: List<TaskItem> = emptyList(),
    val events: List<AcademicEvent> = emptyList(),
    val holidays: List<Holiday> = emptyList(),
    val classNotes: List<ClassNote> = emptyList(),
    val currentDate: LocalDate = LocalDate.of(2026, 8, 17),
    val selectedCalendarDate: LocalDate = LocalDate.of(2026, 8, 17),
    val calendarViewMode: String = "MONTH", // "MONTH", "WEEK", "DAY"
    val activeTab: String = "HOME", // "HOME", "CALENDAR", "ATTENDANCE", "TASKS", "TIMETABLE", "MORE"
    val isLoading: Boolean = false,

    // Dialog & Detail Navigation States
    val selectedClassForDetails: TodayClassItem? = null,
    val selectedSubjectForDetail: Subject? = null,
    val skipImpactSubject: Subject? = null,
    val skipImpactCalculation: SkipImpactCalculation? = null,
    val skipImpactDate: String? = null,
    val skipImpactTimetableId: Long? = null,

    val editingTask: TaskItem? = null,
    val isTaskDialogVisible: Boolean = false,

    val editingEvent: AcademicEvent? = null,
    val isEventDialogVisible: Boolean = false,

    val editingTimetableEntry: TimetableEntry? = null,
    val editingTimetableDayOfWeek: Int = 1,
    val isTimetableDialogVisible: Boolean = false,

    val editingSubject: Subject? = null,
    val isSubjectDialogVisible: Boolean = false,

    val editingHoliday: Holiday? = null,
    val isHolidayDialogVisible: Boolean = false
) {
    val minimumAttendanceRequirement: Double
        get() = userProfile?.attendanceRequirement ?: 75.0

    val todayClasses: List<TodayClassItem>
        get() {
            val dtf = DateTimeFormatter.ISO_LOCAL_DATE
            val dateStr = currentDate.format(dtf)
            val dayOfWeek = currentDate.dayOfWeek.value

            val isHoliday = holidays.any { it.date == dateStr }
            val workingDaysList = (userProfile?.workingDays ?: "MONDAY,TUESDAY,WEDNESDAY,THURSDAY,FRIDAY")
                .split(",").map { it.trim().uppercase() }
            val isWorkingDay = workingDaysList.contains(currentDate.dayOfWeek.name.uppercase())

            if (isHoliday || !isWorkingDay) {
                return emptyList()
            }

            return timetableEntries.filter { it.dayOfWeek == dayOfWeek }
                .sortedBy { it.startTime }
                .mapNotNull { entry ->
                    val subject = subjects.find { it.id == entry.subjectId } ?: return@mapNotNull null
                    val record = attendanceRecords.find { it.subjectId == subject.id && it.date == dateStr }
                    val note = classNotes.find { it.subjectId == subject.id && it.date == dateStr }
                    TodayClassItem(
                        timetableEntry = entry,
                        subject = subject,
                        date = dateStr,
                        attendanceRecord = record,
                        status = record?.status ?: "NOT_MARKED",
                        classNote = note
                    )
                }
        }

    val subjectStats: List<SubjectAttendanceStats>
        get() {
            val req = minimumAttendanceRequirement
            return subjects.map { subject ->
                AttendanceCalculator.calculateSubjectStats(subject, attendanceRecords, req)
            }
        }

    val overallStats: OverallAttendanceStats
        get() {
            val req = minimumAttendanceRequirement
            return AttendanceCalculator.calculateOverallStats(subjects, attendanceRecords, req)
        }

    val alerts: List<String>
        get() {
            val alertList = mutableListOf<String>()
            val dtf = DateTimeFormatter.ISO_LOCAL_DATE
            val todayStr = currentDate.format(dtf)
            val tomorrowStr = currentDate.plusDays(1).format(dtf)
            val req = minimumAttendanceRequirement

            // Attendance alerts
            subjects.forEach { subject ->
                val stats = AttendanceCalculator.calculateSubjectStats(subject, attendanceRecords, req)
                if (stats.totalConducted > 0) {
                    if (stats.status == AttendanceStatus.CRITICAL) {
                        alertList.add("${subject.name} (${subject.code}) is at ${stats.attendancePercentage}%, below the required ${req.toInt()}%.")
                    } else if (stats.status == AttendanceStatus.WARNING) {
                        alertList.add("${subject.name} (${subject.code}) is near the limit at ${stats.attendancePercentage}%.")
                    }
                }
            }

            // Task alerts
            tasks.filter { !it.completed }.forEach { task ->
                if (task.dueDate == todayStr) {
                    alertList.add("Task due today: ${task.title}")
                } else if (task.dueDate == tomorrowStr) {
                    alertList.add("Task due tomorrow: ${task.title}")
                }
            }

            // Exam alerts in next 7 days
            val nextWeek = currentDate.plusDays(7).format(dtf)
            events.filter { it.eventType == "Exam" && it.date in todayStr..nextWeek }.forEach { exam ->
                val examDate = LocalDate.parse(exam.date, dtf)
                val days = java.time.temporal.ChronoUnit.DAYS.between(currentDate, examDate)
                if (days == 0L) {
                    alertList.add("Exam today: ${exam.title} at ${exam.startTime}")
                } else if (days == 1L) {
                    alertList.add("Exam tomorrow: ${exam.title} (${exam.startTime})")
                } else {
                    alertList.add("Upcoming exam in $days days: ${exam.title}")
                }
            }

            return alertList
        }
}

class CampusViewModel(private val repository: CampusRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        observeDatabase()
    }

    @Suppress("UNCHECKED_CAST")
    private fun observeDatabase() {
        viewModelScope.launch {
            combine(
                repository.userProfile,
                repository.allSubjects,
                repository.allTimetableEntries,
                repository.allAttendanceRecords,
                repository.allTasks,
                repository.allEvents,
                repository.allHolidays,
                repository.allClassNotes
            ) { args: Array<Any?> ->
                val profile = args[0] as? UserProfile
                val subjects = (args[1] as? List<*>)?.filterIsInstance<Subject>() ?: emptyList()
                val timetable = (args[2] as? List<*>)?.filterIsInstance<TimetableEntry>() ?: emptyList()
                val attendance = (args[3] as? List<*>)?.filterIsInstance<AttendanceRecord>() ?: emptyList()
                val tasks = (args[4] as? List<*>)?.filterIsInstance<TaskItem>() ?: emptyList()
                val events = (args[5] as? List<*>)?.filterIsInstance<AcademicEvent>() ?: emptyList()
                val holidays = (args[6] as? List<*>)?.filterIsInstance<Holiday>() ?: emptyList()
                val notes = (args[7] as? List<*>)?.filterIsInstance<ClassNote>() ?: emptyList()

                _uiState.update { current ->
                    current.copy(
                        userProfile = profile,
                        isProfileSetupVisible = profile == null || !profile.isOnboarded,
                        subjects = subjects,
                        timetableEntries = timetable,
                        attendanceRecords = attendance,
                        tasks = tasks,
                        events = events,
                        holidays = holidays,
                        classNotes = notes,
                        isLoading = false
                    )
                }
            }.collect()
        }
    }

    fun setActiveTab(tab: String) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun setSelectedCalendarDate(date: LocalDate) {
        _uiState.update { it.copy(selectedCalendarDate = date) }
    }

    fun setCalendarViewMode(mode: String) {
        _uiState.update { it.copy(calendarViewMode = mode) }
    }

    // Profile Actions
    fun saveProfile(
        name: String,
        college: String,
        course: String,
        year: String,
        semester: String,
        academicYear: String,
        attendanceRequirement: Double
    ) {
        viewModelScope.launch {
            val current = _uiState.value.userProfile ?: UserProfile()
            val updated = current.copy(
                name = name.ifBlank { "Alex" },
                college = college.ifBlank { "University Institute" },
                course = course.ifBlank { "Computer Science" },
                year = year,
                semester = semester,
                academicYear = academicYear,
                attendanceRequirement = attendanceRequirement,
                isOnboarded = true
            )
            repository.saveUserProfile(updated)
            _uiState.update { it.copy(isProfileSetupVisible = false) }
        }
    }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.saveUserProfile(profile)
        }
    }

    fun loadDemoData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.loadDemoData(_uiState.value.currentDate)
        }
    }

    // Attendance Actions
    fun recordAttendance(
        subjectId: Long,
        date: String,
        status: String,
        absenceReason: String? = null,
        note: String? = null,
        timetableEntryId: Long? = null
    ) {
        viewModelScope.launch {
            repository.recordAttendance(
                subjectId = subjectId,
                date = date,
                status = status,
                absenceReason = absenceReason,
                note = note,
                timetableId = timetableEntryId
            )
        }
    }

    fun updateAttendanceRecord(record: AttendanceRecord) {
        viewModelScope.launch {
            repository.recordAttendance(
                subjectId = record.subjectId,
                date = record.date,
                status = record.status,
                absenceReason = record.absenceReason,
                note = record.note,
                timetableId = record.timetableId
            )
        }
    }

    fun deleteAttendanceRecord(record: AttendanceRecord) {
        viewModelScope.launch {
            repository.deleteAttendanceRecord(record)
        }
    }

    fun resetAttendanceRecords() {
        viewModelScope.launch {
            repository.clearAllData()
            repository.loadDemoData(_uiState.value.currentDate)
        }
    }

    // Skip Impact Actions
    fun openSkipImpactDialog(subject: Subject, date: String? = null, timetableId: Long? = null) {
        val calc = AttendanceCalculator.calculateSkipImpact(
            subject = subject,
            records = _uiState.value.attendanceRecords,
            requirement = _uiState.value.minimumAttendanceRequirement
        )
        _uiState.update {
            it.copy(
                skipImpactSubject = subject,
                skipImpactCalculation = calc,
                skipImpactDate = date ?: it.currentDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
                skipImpactTimetableId = timetableId
            )
        }
    }

    fun closeSkipImpactDialog() {
        _uiState.update {
            it.copy(
                skipImpactSubject = null,
                skipImpactCalculation = null,
                skipImpactDate = null,
                skipImpactTimetableId = null
            )
        }
    }

    fun confirmSkipImpactAbsence(reason: String, note: String) {
        val sub = _uiState.value.skipImpactSubject ?: return
        val date = _uiState.value.skipImpactDate ?: _uiState.value.currentDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val timetableId = _uiState.value.skipImpactTimetableId
        recordAttendance(
            subjectId = sub.id,
            date = date,
            status = "ABSENT",
            absenceReason = reason,
            note = note.ifBlank { null },
            timetableEntryId = timetableId
        )
        closeSkipImpactDialog()
    }

    // Class Details Dialog
    fun setSelectedClassForDetails(item: TodayClassItem?) {
        _uiState.update { it.copy(selectedClassForDetails = item) }
    }

    fun setSelectedSubjectForDetail(subject: Subject?) {
        _uiState.update { it.copy(selectedSubjectForDetail = subject) }
    }

    fun saveClassNote(subjectId: Long, date: String, topics: String, study: String, note: String) {
        viewModelScope.launch {
            repository.saveClassNote(
                ClassNote(
                    userId = 1L,
                    subjectId = subjectId,
                    date = date,
                    topicsCovered = topics,
                    thingsToStudy = study,
                    personalNote = note
                )
            )
        }
    }

    // Task Actions
    fun saveTask(task: TaskItem) {
        viewModelScope.launch {
            if (task.id == 0L) {
                repository.insertTask(task)
            } else {
                repository.updateTask(task)
            }
            closeTaskDialog()
        }
    }

    fun toggleTaskCompletion(taskId: Long, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleTaskCompleted(taskId, completed)
        }
    }

    fun deleteTask(task: TaskItem) {
        viewModelScope.launch {
            repository.deleteTask(task)
            closeTaskDialog()
        }
    }

    fun setEditingTask(task: TaskItem?) {
        _uiState.update { it.copy(editingTask = task, isTaskDialogVisible = true) }
    }

    fun closeTaskDialog() {
        _uiState.update { it.copy(editingTask = null, isTaskDialogVisible = false) }
    }

    // Academic Event Actions
    fun saveEvent(event: AcademicEvent) {
        viewModelScope.launch {
            if (event.id == 0L) {
                repository.insertEvent(event)
            } else {
                repository.updateEvent(event)
            }
            closeEventDialog()
        }
    }

    fun deleteEvent(event: AcademicEvent) {
        viewModelScope.launch {
            repository.deleteEvent(event)
            closeEventDialog()
        }
    }

    fun setEditingEvent(event: AcademicEvent?) {
        _uiState.update { it.copy(editingEvent = event, isEventDialogVisible = true) }
    }

    fun closeEventDialog() {
        _uiState.update { it.copy(editingEvent = null, isEventDialogVisible = false) }
    }

    // Timetable Actions
    fun saveTimetableEntry(entry: TimetableEntry) {
        viewModelScope.launch {
            if (entry.id == 0L) {
                repository.insertTimetableEntry(entry)
            } else {
                repository.updateTimetableEntry(entry)
            }
            closeTimetableDialog()
        }
    }

    fun deleteTimetableEntry(entry: TimetableEntry) {
        viewModelScope.launch {
            repository.deleteTimetableEntry(entry)
            closeTimetableDialog()
        }
    }

    fun setEditingTimetableEntry(entry: TimetableEntry?, dayOfWeek: Int = 1) {
        _uiState.update {
            it.copy(
                editingTimetableEntry = entry,
                editingTimetableDayOfWeek = dayOfWeek,
                isTimetableDialogVisible = true
            )
        }
    }

    fun closeTimetableDialog() {
        _uiState.update {
            it.copy(editingTimetableEntry = null, isTimetableDialogVisible = false)
        }
    }

    // Subject Actions
    fun saveSubject(subject: Subject) {
        viewModelScope.launch {
            if (subject.id == 0L) {
                repository.insertSubject(subject)
            } else {
                repository.updateSubject(subject)
            }
            closeSubjectDialog()
        }
    }

    fun deleteSubject(subject: Subject) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
            closeSubjectDialog()
        }
    }

    fun setEditingSubject(subject: Subject?) {
        _uiState.update { it.copy(editingSubject = subject, isSubjectDialogVisible = true) }
    }

    fun closeSubjectDialog() {
        _uiState.update { it.copy(editingSubject = null, isSubjectDialogVisible = false) }
    }

    // Holiday Actions
    fun saveHoliday(holiday: Holiday) {
        viewModelScope.launch {
            if (holiday.id == 0L) {
                repository.insertHoliday(holiday)
            } else {
                repository.insertHoliday(holiday)
            }
            closeHolidayDialog()
        }
    }

    fun deleteHoliday(holiday: Holiday) {
        viewModelScope.launch {
            repository.deleteHoliday(holiday)
            closeHolidayDialog()
        }
    }

    fun setEditingHoliday(holiday: Holiday?) {
        _uiState.update { it.copy(editingHoliday = holiday, isHolidayDialogVisible = true) }
    }

    fun closeHolidayDialog() {
        _uiState.update { it.copy(editingHoliday = null, isHolidayDialogVisible = false) }
    }
}
