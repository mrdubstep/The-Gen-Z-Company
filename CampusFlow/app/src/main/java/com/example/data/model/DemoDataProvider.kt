package com.example.data.model

import com.example.data.entity.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object DemoDataProvider {

    fun getDemoProfile(): UserProfile {
        return UserProfile(
            id = 1L,
            name = "Alex",
            college = "Metro Institute of Medical & Health Sciences",
            course = "MBBS / Biomedical Sciences",
            year = "3rd Year",
            semester = "5th Semester",
            academicYear = "2026-2027",
            attendanceRequirement = 75.0,
            workingDays = "MONDAY,TUESDAY,WEDNESDAY,THURSDAY,FRIDAY",
            isOnboarded = true
        )
    }

    fun getDemoSubjects(): List<Subject> {
        return listOf(
            Subject(
                id = 1L,
                userId = 1L,
                name = "Biochemistry",
                code = "BIO301",
                faculty = "Dr. Kumar",
                room = "B204",
                colorHex = "#3B82F6" // Blue
            ),
            Subject(
                id = 2L,
                userId = 1L,
                name = "Anatomy",
                code = "ANT302",
                faculty = "Dr. Sarah Jenkins",
                room = "A103",
                colorHex = "#10B981" // Emerald
            ),
            Subject(
                id = 3L,
                userId = 1L,
                name = "Physiology",
                code = "PHY303",
                faculty = "Prof. Chen",
                room = "P108",
                colorHex = "#8B5CF6" // Purple
            ),
            Subject(
                id = 4L,
                userId = 1L,
                name = "Pharmacology",
                code = "PHM304",
                faculty = "Dr. Roberts",
                room = "L301",
                colorHex = "#F59E0B" // Amber
            ),
            Subject(
                id = 5L,
                userId = 1L,
                name = "Pathology",
                code = "PAT305",
                faculty = "Dr. Mehra",
                room = "B110",
                colorHex = "#EC4899" // Pink
            )
        )
    }

    fun getDemoTimetable(): List<TimetableEntry> {
        return listOf(
            // Monday (1)
            TimetableEntry(id = 1L, subjectId = 1L, dayOfWeek = 1, startTime = "09:00", endTime = "10:00", room = "B204", faculty = "Dr. Kumar"),
            TimetableEntry(id = 2L, subjectId = 2L, dayOfWeek = 1, startTime = "10:00", endTime = "11:00", room = "A103", faculty = "Dr. Sarah Jenkins"),
            TimetableEntry(id = 3L, subjectId = 3L, dayOfWeek = 1, startTime = "11:30", endTime = "12:30", room = "P108", faculty = "Prof. Chen"),
            TimetableEntry(id = 4L, subjectId = 4L, dayOfWeek = 1, startTime = "14:00", endTime = "15:30", room = "L301", faculty = "Dr. Roberts"),

            // Tuesday (2)
            TimetableEntry(id = 5L, subjectId = 2L, dayOfWeek = 2, startTime = "09:00", endTime = "10:30", room = "A103", faculty = "Dr. Sarah Jenkins"),
            TimetableEntry(id = 6L, subjectId = 5L, dayOfWeek = 2, startTime = "10:45", endTime = "12:00", room = "B110", faculty = "Dr. Mehra"),
            TimetableEntry(id = 7L, subjectId = 1L, dayOfWeek = 2, startTime = "13:30", endTime = "14:30", room = "B204", faculty = "Dr. Kumar"),

            // Wednesday (3)
            TimetableEntry(id = 8L, subjectId = 3L, dayOfWeek = 3, startTime = "09:00", endTime = "10:30", room = "P108", faculty = "Prof. Chen"),
            TimetableEntry(id = 9L, subjectId = 4L, dayOfWeek = 3, startTime = "10:45", endTime = "12:00", room = "L301", faculty = "Dr. Roberts"),
            TimetableEntry(id = 10L, subjectId = 5L, dayOfWeek = 3, startTime = "13:30", endTime = "15:00", room = "B110", faculty = "Dr. Mehra"),

            // Thursday (4)
            TimetableEntry(id = 11L, subjectId = 1L, dayOfWeek = 4, startTime = "09:00", endTime = "10:00", room = "B204", faculty = "Dr. Kumar"),
            TimetableEntry(id = 12L, subjectId = 2L, dayOfWeek = 4, startTime = "10:15", endTime = "11:45", room = "A103", faculty = "Dr. Sarah Jenkins"),
            TimetableEntry(id = 13L, subjectId = 4L, dayOfWeek = 4, startTime = "13:00", endTime = "14:30", room = "L301", faculty = "Dr. Roberts"),

            // Friday (5)
            TimetableEntry(id = 14L, subjectId = 3L, dayOfWeek = 5, startTime = "09:00", endTime = "10:30", room = "P108", faculty = "Prof. Chen"),
            TimetableEntry(id = 15L, subjectId = 5L, dayOfWeek = 5, startTime = "10:45", endTime = "12:15", room = "B110", faculty = "Dr. Mehra"),
            TimetableEntry(id = 16L, subjectId = 1L, dayOfWeek = 5, startTime = "13:30", endTime = "15:00", room = "B204", faculty = "Dr. Kumar")
        )
    }

    fun getDemoAttendance(today: LocalDate = LocalDate.of(2026, 8, 17)): List<AttendanceRecord> {
        val records = mutableListOf<AttendanceRecord>()
        var recordId = 1L
        val dtf = DateTimeFormatter.ISO_LOCAL_DATE

        // Generate historic records matching:
        // Biochemistry (id=1): 23 Present, 5 Absent (82.1%)
        // Anatomy (id=2): 22 Present, 7 Absent (75.9% - Warning)
        // Physiology (id=3): 20 Present, 2 Absent (90.9% - Safe)
        // Pharmacology (id=4): 16 Present, 6 Absent (72.7% - Critical Warning)
        // Pathology (id=5): 19 Present, 4 Absent (82.6% - Safe)

        val subjectTarget = listOf(
            Triple(1L, 23, 5),
            Triple(2L, 22, 7),
            Triple(3L, 20, 2),
            Triple(4L, 16, 6),
            Triple(5L, 19, 4)
        )

        val reasons = listOf(
            "Personal" to "Family function out of town",
            "Health" to "Severe viral fever and doctor consultation",
            "College activity" to "Attended entrepreneurship cell event",
            "Travel" to "Train delay returning from hometown",
            "Other" to "Urgent document submission"
        )

        subjectTarget.forEach { (subId, presentTarget, absentTarget) ->
            var presentAdded = 0
            var absentAdded = 0
            var daysBack = 1

            while (presentAdded < presentTarget || absentAdded < absentTarget) {
                val checkDate = today.minusDays(daysBack.toLong())
                daysBack++
                // Only weekdays
                if (checkDate.dayOfWeek.value in 1..5) {
                    val dateStr = checkDate.format(dtf)
                    if (absentAdded < absentTarget && (daysBack % 4 == 0 || presentAdded >= presentTarget)) {
                        val reasonPair = reasons[absentAdded % reasons.size]
                        records.add(
                            AttendanceRecord(
                                id = recordId++,
                                userId = 1L,
                                subjectId = subId,
                                date = dateStr,
                                status = "ABSENT",
                                absenceReason = reasonPair.first,
                                note = reasonPair.second
                            )
                        )
                        absentAdded++
                    } else if (presentAdded < presentTarget) {
                        records.add(
                            AttendanceRecord(
                                id = recordId++,
                                userId = 1L,
                                subjectId = subId,
                                date = dateStr,
                                status = "PRESENT"
                            )
                        )
                        presentAdded++
                    }
                }
            }
        }

        return records
    }

    fun getDemoTasks(today: LocalDate = LocalDate.of(2026, 8, 17)): List<TaskItem> {
        val dtf = DateTimeFormatter.ISO_LOCAL_DATE
        return listOf(
            TaskItem(
                id = 1L,
                userId = 1L,
                subjectId = 1L,
                title = "Biochemistry Record Work",
                description = "Complete Michaelis-Menten kinetic equations and enzyme inhibition diagrams.",
                dueDate = today.plusDays(1).format(dtf), // Tomorrow
                category = "Record Work",
                priority = "High",
                completed = false
            ),
            TaskItem(
                id = 2L,
                userId = 1L,
                subjectId = 2L,
                title = "Anatomy Assignment",
                description = "Submit labeled anatomical sketches of brachial plexus and cranial nerves.",
                dueDate = today.plusDays(2).format(dtf), // Wednesday
                category = "Assignment",
                priority = "Medium",
                completed = false
            ),
            TaskItem(
                id = 3L,
                userId = 1L,
                subjectId = 3L,
                title = "Physiology Lab Report",
                description = "Tabulate cardiovascular stress test readings and write clinical inference.",
                dueDate = today.plusDays(4).format(dtf),
                category = "Project",
                priority = "High",
                completed = false
            ),
            TaskItem(
                id = 4L,
                userId = 1L,
                subjectId = 5L,
                title = "Pathology Quiz Preparation",
                description = "Review cellular adaptation, necrosis vs apoptosis, and inflammation markers.",
                dueDate = today.plusDays(6).format(dtf),
                category = "Exam Preparation",
                priority = "Medium",
                completed = false
            ),
            TaskItem(
                id = 5L,
                userId = 1L,
                subjectId = 4L,
                title = "Pharmacokinetics Notes Submission",
                description = "Drug clearance formulas and volume of distribution calculations.",
                dueDate = today.minusDays(2).format(dtf), // Completed past task
                category = "Submission",
                priority = "Low",
                completed = true
            )
        )
    }

    fun getDemoEvents(today: LocalDate = LocalDate.of(2026, 8, 17)): List<AcademicEvent> {
        val dtf = DateTimeFormatter.ISO_LOCAL_DATE
        return listOf(
            AcademicEvent(
                id = 1L,
                userId = 1L,
                subjectId = 3L,
                title = "Physiology Mid-Term Exam",
                eventType = "Exam",
                date = today.plusDays(4).format(dtf),
                startTime = "09:00",
                endTime = "12:00",
                description = "Covers modules 1 to 4: Cardiac, Respiratory, Renal, and Endocrine physiology. Hall A."
            ),
            AcademicEvent(
                id = 2L,
                userId = 1L,
                subjectId = 1L,
                title = "Biochemistry Assignment Deadline",
                eventType = "Assignment deadline",
                date = today.plusDays(1).format(dtf),
                startTime = "17:00",
                endTime = "18:00",
                description = "Online portal submission for Enzymology case studies."
            ),
            AcademicEvent(
                id = 3L,
                userId = 1L,
                subjectId = null,
                title = "Annual Health Sciences Symposium",
                eventType = "College event",
                date = today.plusDays(11).format(dtf),
                startTime = "10:00",
                endTime = "16:00",
                description = "Keynote presentations by visiting researchers at University Auditorium."
            )
        )
    }

    fun getDemoHolidays(today: LocalDate = LocalDate.of(2026, 8, 17)): List<Holiday> {
        val dtf = DateTimeFormatter.ISO_LOCAL_DATE
        return listOf(
            Holiday(id = 1L, userId = 1L, date = today.minusDays(2).format(dtf), name = "Independence Day"),
            Holiday(id = 2L, userId = 1L, date = today.plusDays(14).format(dtf), name = "Founders Memorial Day"),
            Holiday(id = 3L, userId = 1L, date = "2026-09-07", name = "Labor Day")
        )
    }

    fun getDemoClassNotes(today: LocalDate = LocalDate.of(2026, 8, 17)): List<ClassNote> {
        val dtf = DateTimeFormatter.ISO_LOCAL_DATE
        return listOf(
            ClassNote(
                id = 1L,
                userId = 1L,
                subjectId = 1L, // Biochemistry
                date = today.format(dtf),
                topicsCovered = "- Enzymes & Catalytic Mechanisms\n- Michaelis-Menten Kinetics equation\n- Lineweaver-Burk double reciprocal plots",
                thingsToStudy = "- Competitive vs Non-competitive inhibition effects on Km and Vmax\n- Allosteric regulation examples",
                personalNote = "Ask Dr. Kumar about question 4 on the assignment before submitting tomorrow.",
                updatedAt = System.currentTimeMillis()
            ),
            ClassNote(
                id = 2L,
                userId = 1L,
                subjectId = 2L, // Anatomy
                date = today.format(dtf),
                topicsCovered = "- Upper limb nerve pathways\n- Median and Ulnar nerve clinical tests",
                thingsToStudy = "- Carpal tunnel syndrome etiology\n- Claw hand presentation",
                personalNote = "Review lab dissection specimen photos.",
                updatedAt = System.currentTimeMillis()
            )
        )
    }
}
