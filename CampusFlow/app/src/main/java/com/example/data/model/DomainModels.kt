package com.example.data.model

import com.example.data.entity.*
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max

enum class AttendanceStatus(val label: String) {
    SAFE("Safe"),
    WARNING("Warning"),
    CRITICAL("Critical")
}

data class SubjectAttendanceStats(
    val subject: Subject,
    val presentCount: Int,
    val absentCount: Int,
    val cancelledCount: Int,
    val totalConducted: Int, // present + absent
    val attendancePercentage: Double,
    val status: AttendanceStatus,
    val ifAttendNextPercentage: Double,
    val ifMissNextPercentage: Double,
    val classesNeededForRequirement: Int,
    val classesCanMissSafely: Int
)

data class SkipImpactCalculation(
    val subject: Subject,
    val currentPercentage: Double,
    val newPercentage: Double,
    val currentPresent: Int,
    val currentConducted: Int,
    val newPresent: Int,
    val newConducted: Int,
    val requirement: Double,
    val willBeSafe: Boolean,
    val message: String
)

data class OverallAttendanceStats(
    val totalPresent: Int,
    val totalAbsent: Int,
    val totalConducted: Int,
    val overallPercentage: Double,
    val status: AttendanceStatus,
    val safeSubjectsCount: Int,
    val warningSubjectsCount: Int,
    val criticalSubjectsCount: Int
)

data class TodayClassItem(
    val timetableEntry: TimetableEntry,
    val subject: Subject,
    val date: String,
    val attendanceRecord: AttendanceRecord?,
    val status: String, // "NOT_MARKED", "PRESENT", "ABSENT", "CANCELLED"
    val classNote: ClassNote?
)

sealed class CalendarEventItem {
    data class ClassSession(
        val timetableEntry: TimetableEntry,
        val subject: Subject,
        val timeDisplay: String,
        val room: String,
        val faculty: String,
        val attendanceRecord: AttendanceRecord?
    ) : CalendarEventItem()

    data class Task(
        val task: TaskItem,
        val subject: Subject?
    ) : CalendarEventItem()

    data class Event(
        val event: AcademicEvent,
        val subject: Subject?
    ) : CalendarEventItem()

    data class HolidayItem(
        val holiday: Holiday
    ) : CalendarEventItem()
}

object AttendanceCalculator {

    fun calculateSubjectStats(
        subject: Subject,
        records: List<AttendanceRecord>,
        requirement: Double
    ): SubjectAttendanceStats {
        val subjectRecords = records.filter { it.subjectId == subject.id }
        val present = subjectRecords.count { it.status == "PRESENT" }
        val absent = subjectRecords.count { it.status == "ABSENT" }
        val cancelled = subjectRecords.count { it.status == "CANCELLED" }
        val conducted = present + absent

        val percentage = if (conducted == 0) 100.0 else (present.toDouble() / conducted.toDouble()) * 100.0
        val roundedPercentage = Math.round(percentage * 10.0) / 10.0

        val status = getStatus(roundedPercentage, requirement)

        // Predictions for next class
        val nextIfAttend = if (conducted == 0) 100.0 else ((present + 1).toDouble() / (conducted + 1).toDouble()) * 100.0
        val nextIfMiss = if (conducted == 0) 0.0 else (present.toDouble() / (conducted + 1).toDouble()) * 100.0

        // Consecutive classes needed to reach requirement (req/100)
        // (P + X) / (C + X) >= R => X >= (R * C - P) / (1 - R)
        val r = requirement / 100.0
        val needed = if (percentage >= requirement || conducted == 0) {
            0
        } else {
            val num = (r * conducted) - present
            val den = 1.0 - r
            if (den <= 0.0) 0 else max(0, ceil(num / den).toInt())
        }

        // Safe margin: how many can be missed while staying >= requirement
        // (P) / (C + M) >= R => M <= (P - R * C) / R
        val safeMargin = if (percentage < requirement || conducted == 0) {
            0
        } else {
            val num = present - (r * conducted)
            if (r <= 0.0) 0 else max(0, floor(num / r).toInt())
        }

        return SubjectAttendanceStats(
            subject = subject,
            presentCount = present,
            absentCount = absent,
            cancelledCount = cancelled,
            totalConducted = conducted,
            attendancePercentage = roundedPercentage,
            status = status,
            ifAttendNextPercentage = Math.round(nextIfAttend * 10.0) / 10.0,
            ifMissNextPercentage = Math.round(nextIfMiss * 10.0) / 10.0,
            classesNeededForRequirement = needed,
            classesCanMissSafely = safeMargin
        )
    }

    fun calculateSkipImpact(
        subject: Subject,
        records: List<AttendanceRecord>,
        requirement: Double
    ): SkipImpactCalculation {
        val subjectRecords = records.filter { it.subjectId == subject.id }
        val present = subjectRecords.count { it.status == "PRESENT" }
        val absent = subjectRecords.count { it.status == "ABSENT" }
        val conducted = present + absent

        val currentPercentage = if (conducted == 0) 100.0 else (present.toDouble() / conducted.toDouble()) * 100.0
        val roundedCurrent = Math.round(currentPercentage * 10.0) / 10.0

        val newPresent = present
        val newConducted = conducted + 1
        val newPercentage = (newPresent.toDouble() / newConducted.toDouble()) * 100.0
        val roundedNew = Math.round(newPercentage * 10.0) / 10.0

        val willBeSafe = roundedNew >= requirement
        val message = if (willBeSafe) {
            "You can miss this class and remain above your minimum attendance requirement (${roundedNew}% ≥ ${requirement}%)."
        } else {
            "Warning: Missing this class will drop your attendance to ${roundedNew}%, which is below your minimum requirement (${requirement}%)."
        }

        return SkipImpactCalculation(
            subject = subject,
            currentPercentage = roundedCurrent,
            newPercentage = roundedNew,
            currentPresent = present,
            currentConducted = conducted,
            newPresent = newPresent,
            newConducted = newConducted,
            requirement = requirement,
            willBeSafe = willBeSafe,
            message = message
        )
    }

    fun calculateOverallStats(
        subjects: List<Subject>,
        records: List<AttendanceRecord>,
        requirement: Double
    ): OverallAttendanceStats {
        var totalPresent = 0
        var totalAbsent = 0
        var safeCount = 0
        var warningCount = 0
        var criticalCount = 0

        subjects.forEach { subject ->
            val stats = calculateSubjectStats(subject, records, requirement)
            totalPresent += stats.presentCount
            totalAbsent += stats.absentCount
            when (stats.status) {
                AttendanceStatus.SAFE -> safeCount++
                AttendanceStatus.WARNING -> warningCount++
                AttendanceStatus.CRITICAL -> criticalCount++
            }
        }

        val totalConducted = totalPresent + totalAbsent
        val overallPct = if (totalConducted == 0) 100.0 else (totalPresent.toDouble() / totalConducted.toDouble()) * 100.0
        val roundedOverall = Math.round(overallPct * 10.0) / 10.0

        return OverallAttendanceStats(
            totalPresent = totalPresent,
            totalAbsent = totalAbsent,
            totalConducted = totalConducted,
            overallPercentage = roundedOverall,
            status = getStatus(roundedOverall, requirement),
            safeSubjectsCount = safeCount,
            warningSubjectsCount = warningCount,
            criticalSubjectsCount = criticalCount
        )
    }

    fun getStatus(percentage: Double, requirement: Double): AttendanceStatus {
        return when {
            percentage >= requirement + 5.0 -> AttendanceStatus.SAFE
            percentage >= requirement -> AttendanceStatus.WARNING
            else -> AttendanceStatus.CRITICAL
        }
    }
}
