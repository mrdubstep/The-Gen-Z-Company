package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Long = 1L,
    val name: String = "Alex",
    val college: String = "Metro Institute of Science & Technology",
    val course: String = "Biomedical Sciences / MBBS",
    val year: String = "3rd Year",
    val semester: String = "5th Semester",
    val academicYear: String = "2026-2027",
    val attendanceRequirement: Double = 75.0,
    val workingDays: String = "MONDAY,TUESDAY,WEDNESDAY,THURSDAY,FRIDAY",
    val isOnboarded: Boolean = false
)

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: Long = 1L,
    val name: String,
    val code: String,
    val faculty: String = "",
    val room: String = "",
    val colorHex: String = "#4F46E5"
)

@Entity(tableName = "timetable_entries")
data class TimetableEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: Long = 1L,
    val subjectId: Long,
    val dayOfWeek: Int, // 1 = Monday, 2 = Tuesday, ..., 7 = Sunday (matches java.time.DayOfWeek.value)
    val startTime: String, // "09:00"
    val endTime: String,   // "10:00"
    val room: String = "",
    val faculty: String = ""
)

@Entity(tableName = "attendance_records")
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: Long = 1L,
    val subjectId: Long,
    val timetableId: Long? = null,
    val date: String, // "YYYY-MM-DD"
    val status: String, // "PRESENT", "ABSENT", "CANCELLED"
    val absenceReason: String? = null, // "Personal", "Health", "College activity", "Travel", "Other"
    val note: String? = null
)

@Entity(tableName = "tasks")
data class TaskItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: Long = 1L,
    val subjectId: Long? = null,
    val title: String,
    val description: String = "",
    val dueDate: String, // "YYYY-MM-DD"
    val category: String = "Assignment", // "Assignment", "Project", "Record Work", "Exam Preparation", "Submission", "Other"
    val priority: String = "Medium", // "Low", "Medium", "High"
    val completed: Boolean = false
)

@Entity(tableName = "academic_events")
data class AcademicEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: Long = 1L,
    val subjectId: Long? = null,
    val title: String,
    val eventType: String = "Exam", // "Exam", "Assignment deadline", "Project", "College event", "Personal academic event"
    val date: String, // "YYYY-MM-DD"
    val startTime: String = "09:00",
    val endTime: String = "12:00",
    val description: String = ""
)

@Entity(tableName = "holidays")
data class Holiday(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: Long = 1L,
    val date: String, // "YYYY-MM-DD"
    val name: String
)

@Entity(tableName = "class_notes")
data class ClassNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: Long = 1L,
    val subjectId: Long,
    val date: String, // "YYYY-MM-DD"
    val topicsCovered: String = "",
    val thingsToStudy: String = "",
    val personalNote: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
