package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppThemeMode
import com.example.data.BlueAccent
import com.example.data.ExamEntry
import com.example.data.HomeworkTask
import com.example.data.StudyNote
import com.example.data.StudyReminder
import com.example.data.StudyXRepository
import com.example.data.TimetableEntry
import com.example.data.UserProfileSettings
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StudyXUiState(
    val timetable: List<TimetableEntry> = emptyList(),
    val homework: List<HomeworkTask> = emptyList(),
    val notes: List<StudyNote> = emptyList(),
    val reminders: List<StudyReminder> = emptyList(),
    val exams: List<ExamEntry> = emptyList(),
    val settings: UserProfileSettings = UserProfileSettings(),
    val isReady: Boolean = false
) {
    val pendingHomeworkCount: Int get() = homework.count { !it.isCompleted }
    val completedHomeworkCount: Int get() = homework.count { it.isCompleted }
    val upcomingRemindersCount: Int get() = reminders.count { !it.isCompleted }
    val upcomingExams: List<ExamEntry>
        get() = exams.filter { DateUtils.daysUntil(it.examDateMillis) >= 0 }.sortedBy { it.examDateMillis }
    val dailyProgressFraction: Float
        get() {
            val total = homework.size
            if (total == 0) return 0f
            return (completedHomeworkCount.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        }
    val todayClasses: List<TimetableEntry>
        get() {
            val day = DateUtils.todaySchoolDay()
            return timetable.filter { it.dayOfWeek == day }.sortedBy { it.startMinutes }
        }
}

class StudyXViewModel(
    private val repository: StudyXRepository
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<StudyXUiState> = combine(
        repository.timetable,
        repository.homework,
        repository.notes,
        repository.reminders,
        repository.exams,
        repository.settings
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        StudyXUiState(
            timetable = values[0] as List<TimetableEntry>,
            homework = values[1] as List<HomeworkTask>,
            notes = values[2] as List<StudyNote>,
            reminders = values[3] as List<StudyReminder>,
            exams = values[4] as List<ExamEntry>,
            settings = values[5] as UserProfileSettings,
            isReady = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StudyXUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSampleDataSeeded()
        }
    }

    private fun emitMessage(msg: String) {
        _events.tryEmit(msg)
    }

    // Timetable
    fun saveTimetable(entry: TimetableEntry) {
        viewModelScope.launch {
            repository.saveTimetable(entry)
            emitMessage(if (entry.id == 0L) "Class added to timetable" else "Class updated")
        }
    }

    fun deleteTimetable(entry: TimetableEntry) {
        viewModelScope.launch {
            repository.deleteTimetable(entry)
            emitMessage("Removed ${entry.subject}")
        }
    }

    // Homework
    fun saveHomework(task: HomeworkTask) {
        viewModelScope.launch {
            repository.saveHomework(task)
            emitMessage(if (task.id == 0L) "Homework added" else "Homework updated")
        }
    }

    fun toggleHomework(task: HomeworkTask) {
        viewModelScope.launch {
            repository.toggleHomeworkCompleted(task)
            emitMessage(if (!task.isCompleted) "Great job! Marked completed" else "Marked pending")
        }
    }

    fun deleteHomework(task: HomeworkTask) {
        viewModelScope.launch {
            repository.deleteHomework(task)
            emitMessage("Homework deleted")
        }
    }

    fun clearCompletedHomework() {
        viewModelScope.launch {
            repository.clearCompletedHomework()
            emitMessage("Cleared completed homework")
        }
    }

    // Notes
    fun saveNote(note: StudyNote) {
        viewModelScope.launch {
            repository.saveNote(note)
            emitMessage(if (note.id == 0L) "Note saved" else "Note updated")
        }
    }

    fun toggleNotePinned(note: StudyNote) {
        viewModelScope.launch {
            repository.toggleNotePinned(note)
            emitMessage(if (!note.isPinned) "Note pinned" else "Note unpinned")
        }
    }

    fun deleteNote(note: StudyNote) {
        viewModelScope.launch {
            repository.deleteNote(note)
            emitMessage("Note deleted")
        }
    }

    // Reminders
    fun saveReminder(reminder: StudyReminder) {
        viewModelScope.launch {
            repository.saveReminder(reminder)
            emitMessage(if (reminder.id == 0L) "Reminder created" else "Reminder updated")
        }
    }

    fun toggleReminder(reminder: StudyReminder) {
        viewModelScope.launch {
            repository.toggleReminderCompleted(reminder)
            emitMessage(if (!reminder.isCompleted) "Reminder marked done" else "Reminder restored")
        }
    }

    fun deleteReminder(reminder: StudyReminder) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
            emitMessage("Reminder deleted")
        }
    }

    // Exams
    fun saveExam(exam: ExamEntry) {
        viewModelScope.launch {
            repository.saveExam(exam)
            emitMessage(if (exam.id == 0L) "Exam added to tracker" else "Exam updated")
        }
    }

    fun deleteExam(exam: ExamEntry) {
        viewModelScope.launch {
            repository.deleteExam(exam)
            emitMessage("Exam removed")
        }
    }

    // Settings & Profile
    fun updateProfile(name: String, school: String, grade: String, dailyGoalTasks: Int, dailyStudyMinutes: Int) {
        viewModelScope.launch {
            repository.updateProfile(name, school, grade, dailyGoalTasks, dailyStudyMinutes)
            emitMessage("Profile saved")
        }
    }

    fun updateThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            repository.updateThemeMode(mode)
            emitMessage("Theme set to ${mode.label}")
        }
    }

    fun updateAccent(accent: BlueAccent) {
        viewModelScope.launch {
            repository.updateAccent(accent)
            emitMessage("Accent set to ${accent.label}")
        }
    }

    fun updateNotifications(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateNotifications(enabled)
        }
    }

    fun updateSound(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSound(enabled)
        }
    }

    fun updateCompactCards(compact: Boolean) {
        viewModelScope.launch {
            repository.updateCompactCards(compact)
        }
    }

    fun resetSampleData() {
        viewModelScope.launch {
            repository.resetSampleData()
            emitMessage("Sample study data restored")
        }
    }

    class Factory(private val repository: StudyXRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudyXViewModel(repository) as T
        }
    }
}
