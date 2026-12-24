package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class HomeworkPriority(val label: String) {
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low")
}

enum class AppThemeMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System")
}

enum class BlueAccent(val label: String) {
    ROYAL("Royal Blue"),
    OCEAN("Ocean Blue"),
    SKY("Azure Sky")
}

@Entity(tableName = "timetable_entries")
data class TimetableEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayOfWeek: Int, // 1 = Monday .. 6 = Saturday
    val subject: String,
    val teacher: String = "",
    val room: String = "",
    val startMinutes: Int, // minutes from midnight, e.g., 510 = 08:30
    val endMinutes: Int,
    val colorKey: String = "cobalt"
)

@Entity(tableName = "homework_tasks")
data class HomeworkTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String,
    val dueDateMillis: Long,
    val priority: String = HomeworkPriority.MEDIUM.name,
    val details: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_notes")
data class StudyNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val subject: String,
    val isPinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_reminders")
data class StudyReminder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String = "General",
    val triggerAtMillis: Long,
    val repeatLabel: String = "Once",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "exam_entries")
data class ExamEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String,
    val examDateMillis: Long,
    val startTimeLabel: String = "09:00 AM",
    val location: String = "",
    val syllabus: String = "",
    val colorKey: String = "cobalt"
)

data class UserProfileSettings(
    val studentName: String = "Alex Rivera",
    val schoolName: String = "Westbridge High School",
    val gradeLevel: String = "Grade 11 • Science",
    val dailyGoalTasks: Int = 5,
    val dailyStudyMinutes: Int = 180,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val accent: BlueAccent = BlueAccent.ROYAL,
    val notificationsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val compactCards: Boolean = false
)
