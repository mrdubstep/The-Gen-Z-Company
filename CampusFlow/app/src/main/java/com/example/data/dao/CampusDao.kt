package com.example.data.dao

import androidx.room.*
import com.example.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CampusDao {

    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileOnce(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUserProfile(profile: UserProfile)

    // Subjects
    @Query("SELECT * FROM subjects WHERE userId = :userId ORDER BY name ASC")
    fun getAllSubjects(userId: Long = 1L): Flow<List<Subject>>

    @Query("SELECT * FROM subjects WHERE id = :id LIMIT 1")
    suspend fun getSubjectById(id: Long): Subject?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: Subject): Long

    @Update
    suspend fun updateSubject(subject: Subject)

    @Delete
    suspend fun deleteSubject(subject: Subject)

    @Query("DELETE FROM subjects WHERE id = :id")
    suspend fun deleteSubjectById(id: Long)

    // Timetable Entries
    @Query("SELECT * FROM timetable_entries WHERE userId = :userId ORDER BY dayOfWeek ASC, startTime ASC")
    fun getAllTimetableEntries(userId: Long = 1L): Flow<List<TimetableEntry>>

    @Query("SELECT * FROM timetable_entries WHERE userId = :userId AND dayOfWeek = :dayOfWeek ORDER BY startTime ASC")
    fun getTimetableForDay(dayOfWeek: Int, userId: Long = 1L): Flow<List<TimetableEntry>>

    @Query("SELECT * FROM timetable_entries WHERE subjectId = :subjectId")
    suspend fun getTimetableForSubject(subjectId: Long): List<TimetableEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetableEntry(entry: TimetableEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetableEntries(entries: List<TimetableEntry>)

    @Update
    suspend fun updateTimetableEntry(entry: TimetableEntry)

    @Delete
    suspend fun deleteTimetableEntry(entry: TimetableEntry)

    @Query("DELETE FROM timetable_entries WHERE id = :id")
    suspend fun deleteTimetableEntryById(id: Long)

    @Query("DELETE FROM timetable_entries WHERE subjectId = :subjectId")
    suspend fun deleteTimetableEntriesForSubject(subjectId: Long)

    // Attendance Records
    @Query("SELECT * FROM attendance_records WHERE userId = :userId ORDER BY date DESC, id DESC")
    fun getAllAttendanceRecords(userId: Long = 1L): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE userId = :userId AND subjectId = :subjectId ORDER BY date DESC, id DESC")
    fun getAttendanceForSubject(subjectId: Long, userId: Long = 1L): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE userId = :userId AND date = :date")
    fun getAttendanceForDate(date: String, userId: Long = 1L): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE userId = :userId AND subjectId = :subjectId AND date = :date LIMIT 1")
    suspend fun getAttendanceForSubjectAndDate(subjectId: Long, date: String, userId: Long = 1L): AttendanceRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceRecord(record: AttendanceRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceRecords(records: List<AttendanceRecord>)

    @Update
    suspend fun updateAttendanceRecord(record: AttendanceRecord)

    @Delete
    suspend fun deleteAttendanceRecord(record: AttendanceRecord)

    @Query("DELETE FROM attendance_records WHERE id = :id")
    suspend fun deleteAttendanceRecordById(id: Long)

    @Query("DELETE FROM attendance_records WHERE subjectId = :subjectId AND date = :date")
    suspend fun deleteAttendanceForSubjectAndDate(subjectId: Long, date: String)

    // Tasks
    @Query("SELECT * FROM tasks WHERE userId = :userId ORDER BY dueDate ASC, priority DESC")
    fun getAllTasks(userId: Long = 1L): Flow<List<TaskItem>>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: Long): TaskItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskItem>)

    @Update
    suspend fun updateTask(task: TaskItem)

    @Query("UPDATE tasks SET completed = :completed WHERE id = :id")
    suspend fun toggleTaskCompleted(id: Long, completed: Boolean)

    @Delete
    suspend fun deleteTask(task: TaskItem)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Long)

    // Academic Events
    @Query("SELECT * FROM academic_events WHERE userId = :userId ORDER BY date ASC, startTime ASC")
    fun getAllEvents(userId: Long = 1L): Flow<List<AcademicEvent>>

    @Query("SELECT * FROM academic_events WHERE userId = :userId AND date = :date ORDER BY startTime ASC")
    fun getEventsForDate(date: String, userId: Long = 1L): Flow<List<AcademicEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: AcademicEvent): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<AcademicEvent>)

    @Update
    suspend fun updateEvent(event: AcademicEvent)

    @Delete
    suspend fun deleteEvent(event: AcademicEvent)

    @Query("DELETE FROM academic_events WHERE id = :id")
    suspend fun deleteEventById(id: Long)

    // Holidays
    @Query("SELECT * FROM holidays WHERE userId = :userId ORDER BY date ASC")
    fun getAllHolidays(userId: Long = 1L): Flow<List<Holiday>>

    @Query("SELECT * FROM holidays WHERE userId = :userId AND date = :date LIMIT 1")
    suspend fun getHolidayForDate(date: String, userId: Long = 1L): Holiday?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHoliday(holiday: Holiday): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHolidays(holidays: List<Holiday>)

    @Delete
    suspend fun deleteHoliday(holiday: Holiday)

    @Query("DELETE FROM holidays WHERE id = :id")
    suspend fun deleteHolidayById(id: Long)

    // Class Notes
    @Query("SELECT * FROM class_notes WHERE userId = :userId ORDER BY date DESC")
    fun getAllClassNotes(userId: Long = 1L): Flow<List<ClassNote>>

    @Query("SELECT * FROM class_notes WHERE userId = :userId AND subjectId = :subjectId AND date = :date LIMIT 1")
    fun getClassNoteForSubjectAndDate(subjectId: Long, date: String, userId: Long = 1L): Flow<ClassNote?>

    @Query("SELECT * FROM class_notes WHERE userId = :userId AND subjectId = :subjectId AND date = :date LIMIT 1")
    suspend fun getClassNoteOnce(subjectId: Long, date: String, userId: Long = 1L): ClassNote?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClassNote(note: ClassNote): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClassNotes(notes: List<ClassNote>)

    @Update
    suspend fun updateClassNote(note: ClassNote)

    @Delete
    suspend fun deleteClassNote(note: ClassNote)

    // Clear all for demo reset
    @Query("DELETE FROM user_profile")
    suspend fun clearUserProfile()

    @Query("DELETE FROM subjects")
    suspend fun clearSubjects()

    @Query("DELETE FROM timetable_entries")
    suspend fun clearTimetable()

    @Query("DELETE FROM attendance_records")
    suspend fun clearAttendance()

    @Query("DELETE FROM tasks")
    suspend fun clearTasks()

    @Query("DELETE FROM academic_events")
    suspend fun clearEvents()

    @Query("DELETE FROM holidays")
    suspend fun clearHolidays()

    @Query("DELETE FROM class_notes")
    suspend fun clearClassNotes()
}
