package com.example.data

import java.util.Calendar

object SampleData {

    private fun offsetDays(days: Int, hour: Int = 9, minute: Int = 0): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, days)
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    val timetableEntries: List<TimetableEntry> = listOf(
        // Monday
        TimetableEntry(dayOfWeek = 1, subject = "Mathematics", teacher = "Mr. Carter", room = "Room 204", startMinutes = 8 * 60 + 30, endMinutes = 9 * 60 + 30, colorKey = "cobalt"),
        TimetableEntry(dayOfWeek = 1, subject = "Physics", teacher = "Dr. Patel", room = "Lab 3B", startMinutes = 9 * 60 + 45, endMinutes = 10 * 60 + 45, colorKey = "azure"),
        TimetableEntry(dayOfWeek = 1, subject = "English Literature", teacher = "Ms. Bennett", room = "Room 112", startMinutes = 11 * 60 + 15, endMinutes = 12 * 60 + 15, colorKey = "indigo"),
        TimetableEntry(dayOfWeek = 1, subject = "Computer Science", teacher = "Mr. Kim", room = "Tech Hall 1", startMinutes = 13 * 60 + 30, endMinutes = 14 * 60 + 45, colorKey = "teal"),

        // Tuesday
        TimetableEntry(dayOfWeek = 2, subject = "Chemistry", teacher = "Mrs. Hayes", room = "Chem Lab 2", startMinutes = 8 * 60 + 30, endMinutes = 9 * 60 + 45, colorKey = "teal"),
        TimetableEntry(dayOfWeek = 2, subject = "Mathematics", teacher = "Mr. Carter", room = "Room 204", startMinutes = 10 * 60, endMinutes = 11 * 60, colorKey = "cobalt"),
        TimetableEntry(dayOfWeek = 2, subject = "History", teacher = "Mr. Brooks", room = "Room 108", startMinutes = 11 * 60 + 30, endMinutes = 12 * 60 + 30, colorKey = "slate"),
        TimetableEntry(dayOfWeek = 2, subject = "Biology", teacher = "Dr. Nguyen", room = "Bio Lab 1", startMinutes = 14 * 60, endMinutes = 15 * 60, colorKey = "azure"),

        // Wednesday
        TimetableEntry(dayOfWeek = 3, subject = "English Literature", teacher = "Ms. Bennett", room = "Room 112", startMinutes = 8 * 60 + 30, endMinutes = 9 * 60 + 30, colorKey = "indigo"),
        TimetableEntry(dayOfWeek = 3, subject = "Computer Science", teacher = "Mr. Kim", room = "Tech Hall 1", startMinutes = 9 * 60 + 45, endMinutes = 11 * 60, colorKey = "teal"),
        TimetableEntry(dayOfWeek = 3, subject = "Physics", teacher = "Dr. Patel", room = "Lab 3B", startMinutes = 11 * 60 + 15, endMinutes = 12 * 60 + 15, colorKey = "azure"),
        TimetableEntry(dayOfWeek = 3, subject = "Physical Education", teacher = "Coach Reed", room = "Main Gym", startMinutes = 14 * 60, endMinutes = 15 * 60, colorKey = "cobalt"),

        // Thursday
        TimetableEntry(dayOfWeek = 4, subject = "Mathematics", teacher = "Mr. Carter", room = "Room 204", startMinutes = 8 * 60 + 30, endMinutes = 9 * 60 + 30, colorKey = "cobalt"),
        TimetableEntry(dayOfWeek = 4, subject = "Chemistry", teacher = "Mrs. Hayes", room = "Chem Lab 2", startMinutes = 9 * 60 + 45, endMinutes = 11 * 60, colorKey = "teal"),
        TimetableEntry(dayOfWeek = 4, subject = "Biology", teacher = "Dr. Nguyen", room = "Bio Lab 1", startMinutes = 11 * 60 + 15, endMinutes = 12 * 60 + 15, colorKey = "azure"),
        TimetableEntry(dayOfWeek = 4, subject = "History", teacher = "Mr. Brooks", room = "Room 108", startMinutes = 13 * 60 + 30, endMinutes = 14 * 60 + 30, colorKey = "slate"),

        // Friday
        TimetableEntry(dayOfWeek = 5, subject = "Physics", teacher = "Dr. Patel", room = "Lab 3B", startMinutes = 8 * 60 + 30, endMinutes = 9 * 60 + 30, colorKey = "azure"),
        TimetableEntry(dayOfWeek = 5, subject = "Computer Science", teacher = "Mr. Kim", room = "Tech Hall 1", startMinutes = 9 * 60 + 45, endMinutes = 10 * 60 + 45, colorKey = "teal"),
        TimetableEntry(dayOfWeek = 5, subject = "English Literature", teacher = "Ms. Bennett", room = "Room 112", startMinutes = 11 * 60 + 15, endMinutes = 12 * 60 + 15, colorKey = "indigo"),
        TimetableEntry(dayOfWeek = 5, subject = "Study Seminar", teacher = "Mrs. Clarke", room = "Library 2F", startMinutes = 13 * 60 + 30, endMinutes = 14 * 60 + 30, colorKey = "cobalt"),

        // Saturday
        TimetableEntry(dayOfWeek = 6, subject = "Mathematics", teacher = "Mr. Carter", room = "Room 204", startMinutes = 9 * 60, endMinutes = 10 * 60 + 15, colorKey = "cobalt"),
        TimetableEntry(dayOfWeek = 6, subject = "Science Lab Club", teacher = "Dr. Patel", room = "Lab 3B", startMinutes = 10 * 60 + 30, endMinutes = 12 * 60, colorKey = "azure")
    )

    fun homeworkTasks(): List<HomeworkTask> = listOf(
        HomeworkTask(
            title = "Quadratic Equations Problem Set 4",
            subject = "Mathematics",
            dueDateMillis = offsetDays(0, 18, 0),
            priority = HomeworkPriority.HIGH.name,
            details = "Complete questions 1–15 on page 142 and graph vertex forms neatly.",
            isCompleted = false
        ),
        HomeworkTask(
            title = "Newton's Laws Lab Report",
            subject = "Physics",
            dueDateMillis = offsetDays(1, 9, 0),
            priority = HomeworkPriority.HIGH.name,
            details = "Include free-body diagrams, friction calculations, and error analysis.",
            isCompleted = false
        ),
        HomeworkTask(
            title = "Macbeth Act III Essay Outline",
            subject = "English Literature",
            dueDateMillis = offsetDays(2, 11, 15),
            priority = HomeworkPriority.MEDIUM.name,
            details = "Draft thesis statement with three supporting textual quotes.",
            isCompleted = false
        ),
        HomeworkTask(
            title = "Binary Search Tree Practice",
            subject = "Computer Science",
            dueDateMillis = offsetDays(4, 15, 0),
            priority = HomeworkPriority.MEDIUM.name,
            details = "Implement insertion, in-order traversal, and lookup test cases.",
            isCompleted = false
        ),
        HomeworkTask(
            title = "Periodic Trends Summary Chart",
            subject = "Chemistry",
            dueDateMillis = offsetDays(0, 12, 0),
            priority = HomeworkPriority.LOW.name,
            details = "Color-code atomic radius and electronegativity across Periods 2–3.",
            isCompleted = true
        ),
        HomeworkTask(
            title = "Cell Mitosis Flashcards",
            subject = "Biology",
            dueDateMillis = offsetDays(-1, 16, 0),
            priority = HomeworkPriority.LOW.name,
            details = "Review prophase, metaphase, anaphase, and telophase stages.",
            isCompleted = true
        )
    )

    fun studyNotes(): List<StudyNote> = listOf(
        StudyNote(
            title = "Kinematics Core Formulas",
            content = "Key equations for uniform acceleration:\n• v = u + at\n• s = ut + ½at²\n• v² = u² + 2as\n• s = ½(u + v)t\n\nTip: Always draw a positive axis arrow before substituting values into equations.",
            subject = "Physics",
            isPinned = true,
            updatedAt = System.currentTimeMillis() - 1000L * 60 * 45
        ),
        StudyNote(
            title = "Calculus Derivative Rules",
            content = "Quick reference sheet:\n• Power rule: d/dx(xⁿ) = n·xⁿ⁻¹\n• Product rule: (fg)' = f'g + fg'\n• Quotient rule: (f/g)' = (f'g − fg') / g²\n• Chain rule: d/dx[f(g(x))] = f'(g(x))·g'(x)",
            subject = "Mathematics",
            isPinned = true,
            updatedAt = System.currentTimeMillis() - 1000L * 60 * 180
        ),
        StudyNote(
            title = "Acid-Base Titration Steps",
            content = "1. Rinse burette with titrant solution.\n2. Pipette known volume of analyte into flask.\n3. Add 2–3 drops of indicator (phenolphthalein).\n4. Add titrant slowly while swirling until faint permanent color change.\n5. Record volume and repeat for concordant titres.",
            subject = "Chemistry",
            isPinned = false,
            updatedAt = System.currentTimeMillis() - 1000L * 60 * 60 * 18
        ),
        StudyNote(
            title = "Themes in Macbeth",
            content = "• Ambition unchecked leads to moral decay.\n• Guilt manifests psychologically (blood motif).\n• Appearance vs. reality creates tragic irony.\n• Kingship vs. tyranny defines social order.",
            subject = "English Literature",
            isPinned = false,
            updatedAt = System.currentTimeMillis() - 1000L * 60 * 60 * 30
        ),
        StudyNote(
            title = "Big-O Time Complexity",
            content = "Common algorithm growth rates (fastest to slowest):\nO(1) Constant → Hash lookup\nO(log n) Logarithmic → Binary search\nO(n) Linear → Single loop\nO(n log n) Linearithmic → Merge sort\nO(n²) Quadratic → Nested loops",
            subject = "Computer Science",
            isPinned = false,
            updatedAt = System.currentTimeMillis() - 1000L * 60 * 60 * 50
        )
    )

    fun reminders(): List<StudyReminder> = listOf(
        StudyReminder(
            title = "Submit Math Problem Set 4",
            subject = "Mathematics",
            triggerAtMillis = offsetDays(0, 17, 30),
            repeatLabel = "Once",
            isCompleted = false
        ),
        StudyReminder(
            title = "Evening Physics Formula Review",
            subject = "Physics",
            triggerAtMillis = offsetDays(0, 20, 0),
            repeatLabel = "Daily",
            isCompleted = false
        ),
        StudyReminder(
            title = "Pack Lab Coat & Goggles",
            subject = "Chemistry",
            triggerAtMillis = offsetDays(1, 7, 30),
            repeatLabel = "Weekdays",
            isCompleted = false
        ),
        StudyReminder(
            title = "Group Study Call — CS Project",
            subject = "Computer Science",
            triggerAtMillis = offsetDays(2, 16, 0),
            repeatLabel = "Weekly",
            isCompleted = false
        ),
        StudyReminder(
            title = "Morning Vocabulary Drill",
            subject = "English Literature",
            triggerAtMillis = offsetDays(-1, 8, 0),
            repeatLabel = "Daily",
            isCompleted = true
        )
    )

    fun exams(): List<ExamEntry> = listOf(
        ExamEntry(
            title = "Midterm Examination",
            subject = "Mathematics",
            examDateMillis = offsetDays(5, 9, 0),
            startTimeLabel = "09:00 AM",
            location = "Hall A • Seat 14",
            syllabus = "Chapters 1–4: Quadratics, Functions, Trigonometry, Sequences",
            colorKey = "cobalt"
        ),
        ExamEntry(
            title = "Unit 2 Mechanics Test",
            subject = "Physics",
            examDateMillis = offsetDays(9, 10, 30),
            startTimeLabel = "10:30 AM",
            location = "Science Wing 3B",
            syllabus = "Kinematics, Newton's Laws, Work-Energy Theorem, Momentum",
            colorKey = "azure"
        ),
        ExamEntry(
            title = "Organic Chemistry Quiz",
            subject = "Chemistry",
            examDateMillis = offsetDays(14, 9, 0),
            startTimeLabel = "09:00 AM",
            location = "Chem Lab 2",
            syllabus = "Bonding, Periodic Trends, Stoichiometry, Acids & Bases",
            colorKey = "teal"
        ),
        ExamEntry(
            title = "Literature Analysis Paper",
            subject = "English Literature",
            examDateMillis = offsetDays(21, 13, 0),
            startTimeLabel = "01:00 PM",
            location = "Room 112",
            syllabus = "Macbeth Acts I–V, Essay Structure, Close Reading Passage",
            colorKey = "indigo"
        )
    )
}
