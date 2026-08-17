package com.example.data.repository

import com.example.data.dao.CampusDao
import com.example.data.entity.*
import com.example.data.model.DemoDataProvider
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class CampusRepository(private val campusDao: CampusDao) {

    // User Profile
    val userProfile: Flow<UserProfile?> = campusDao.getUserProfile()

    suspend fun getUserProfileOnce(): UserProfile? = campusDao.getUserProfileOnce()

    suspend fun saveUserProfile(profile: UserProfile) {
        campusDao.insertOrUpdateUserProfile(profile)
    }

    // Subjects
    val allSubjects: Flow<List<Subject>> = campusDao.getAllSubjects()

    suspend fun insertSubject(subject: Subject): Long = campusDao.insertSubject(subject)

    suspend fun updateSubject(subject: Subject) = campusDao.updateSubject(subject)

    suspend fun deleteSubject(subject: Subject) {
        campusDao.deleteTimetableEntriesForSubject(subject.id)
        campusDao.deleteSubject(subject)
    }

    // Timetable
    val allTimetableEntries: Flow<List<TimetableEntry>> = campusDao.getAllTimetableEntries()

    fun getTimetableForDay(dayOfWeek: Int): Flow<List<TimetableEntry>> = campusDao.getTimetableForDay(dayOfWeek)

    suspend fun insertTimetableEntry(entry: TimetableEntry): Long = campusDao.insertTimetableEntry(entry)

    suspend fun updateTimetableEntry(entry: TimetableEntry) = campusDao.updateTimetableEntry(entry)

    suspend fun deleteTimetableEntry(entry: TimetableEntry) = campusDao.deleteTimetableEntry(entry)

    suspend fun deleteTimetableEntryById(id: Long) = campusDao.deleteTimetableEntryById(id)

    // Attendance
    val allAttendanceRecords: Flow<List<AttendanceRecord>> = campusDao.getAllAttendanceRecords()

    fun getAttendanceForSubject(subjectId: Long): Flow<List<AttendanceRecord>> = campusDao.getAttendanceForSubject(subjectId)

    fun getAttendanceForDate(date: String): Flow<List<AttendanceRecord>> = campusDao.getAttendanceForDate(date)

    suspend fun recordAttendance(
        subjectId: Long,
        date: String,
        status: String,
        absenceReason: String? = null,
        note: String? = null,
        timetableId: Long? = null
    ) {
        val existing = campusDao.getAttendanceForSubjectAndDate(subjectId, date)
        if (existing != null) {
            val updated = existing.copy(
                status = status,
                absenceReason = if (status == "ABSENT") absenceReason else null,
                note = if (status == "ABSENT") note else existing.note,
                timetableId = timetableId ?: existing.timetableId
            )
            campusDao.updateAttendanceRecord(updated)
        } else {
            val newRecord = AttendanceRecord(
                userId = 1L,
                subjectId = subjectId,
                timetableId = timetableId,
                date = date,
                status = status,
                absenceReason = if (status == "ABSENT") absenceReason else null,
                note = if (status == "ABSENT") note else null
            )
            campusDao.insertAttendanceRecord(newRecord)
        }
    }

    suspend fun deleteAttendanceRecord(record: AttendanceRecord) {
        campusDao.deleteAttendanceRecord(record)
    }

    suspend fun deleteAttendanceForSubjectAndDate(subjectId: Long, date: String) {
        campusDao.deleteAttendanceForSubjectAndDate(subjectId, date)
    }

    // Tasks
    val allTasks: Flow<List<TaskItem>> = campusDao.getAllTasks()

    suspend fun insertTask(task: TaskItem): Long = campusDao.insertTask(task)

    suspend fun updateTask(task: TaskItem) = campusDao.updateTask(task)

    suspend fun toggleTaskCompleted(id: Long, completed: Boolean) = campusDao.toggleTaskCompleted(id, completed)

    suspend fun deleteTask(task: TaskItem) = campusDao.deleteTask(task)

    suspend fun deleteTaskById(id: Long) = campusDao.deleteTaskById(id)

    // Events
    val allEvents: Flow<List<AcademicEvent>> = campusDao.getAllEvents()

    fun getEventsForDate(date: String): Flow<List<AcademicEvent>> = campusDao.getEventsForDate(date)

    suspend fun insertEvent(event: AcademicEvent): Long = campusDao.insertEvent(event)

    suspend fun updateEvent(event: AcademicEvent) = campusDao.updateEvent(event)

    suspend fun deleteEvent(event: AcademicEvent) = campusDao.deleteEvent(event)

    suspend fun deleteEventById(id: Long) = campusDao.deleteEventById(id)

    // Holidays
    val allHolidays: Flow<List<Holiday>> = campusDao.getAllHolidays()

    suspend fun insertHoliday(holiday: Holiday): Long = campusDao.insertHoliday(holiday)

    suspend fun deleteHoliday(holiday: Holiday) = campusDao.deleteHoliday(holiday)

    suspend fun deleteHolidayById(id: Long) = campusDao.deleteHolidayById(id)

    // Class Notes
    val allClassNotes: Flow<List<ClassNote>> = campusDao.getAllClassNotes()

    fun getClassNoteForSubjectAndDate(subjectId: Long, date: String): Flow<ClassNote?> =
        campusDao.getClassNoteForSubjectAndDate(subjectId, date)

    suspend fun saveClassNote(note: ClassNote) {
        val existing = campusDao.getClassNoteOnce(note.subjectId, note.date)
        if (existing != null) {
            campusDao.updateClassNote(note.copy(id = existing.id, updatedAt = System.currentTimeMillis()))
        } else {
            campusDao.insertClassNote(note.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun deleteClassNote(note: ClassNote) = campusDao.deleteClassNote(note)

    // Load Realistic Demo Data
    suspend fun loadDemoData(today: LocalDate = LocalDate.of(2026, 8, 17)) {
        clearAllData()
        campusDao.insertOrUpdateUserProfile(DemoDataProvider.getDemoProfile())
        DemoDataProvider.getDemoSubjects().forEach { campusDao.insertSubject(it) }
        campusDao.insertTimetableEntries(DemoDataProvider.getDemoTimetable())
        campusDao.insertAttendanceRecords(DemoDataProvider.getDemoAttendance(today))
        campusDao.insertTasks(DemoDataProvider.getDemoTasks(today))
        campusDao.insertEvents(DemoDataProvider.getDemoEvents(today))
        campusDao.insertHolidays(DemoDataProvider.getDemoHolidays(today))
        campusDao.insertClassNotes(DemoDataProvider.getDemoClassNotes(today))
    }

    // Reset all database tables
    suspend fun clearAllData() {
        campusDao.clearUserProfile()
        campusDao.clearSubjects()
        campusDao.clearTimetable()
        campusDao.clearAttendance()
        campusDao.clearTasks()
        campusDao.clearEvents()
        campusDao.clearHolidays()
        campusDao.clearClassNotes()
    }
}
