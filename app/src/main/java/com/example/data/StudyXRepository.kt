package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class StudyXRepository(
    private val dao: StudyXDao,
    private val prefs: UserPreferencesRepository
) {
    val timetable: Flow<List<TimetableEntry>> = dao.observeAllTimetable()
    val homework: Flow<List<HomeworkTask>> = dao.observeAllHomework()
    val notes: Flow<List<StudyNote>> = dao.observeAllNotes()
    val reminders: Flow<List<StudyReminder>> = dao.observeAllReminders()
    val exams: Flow<List<ExamEntry>> = dao.observeAllExams()
    val settings: Flow<UserProfileSettings> = prefs.settings

    suspend fun ensureSampleDataSeeded() {
        val alreadySeeded = prefs.isDemoSeeded.first()
        if (!alreadySeeded) {
            if (dao.countTimetable() == 0) dao.insertTimetableAll(SampleData.timetableEntries)
            if (dao.countHomework() == 0) dao.insertHomeworkAll(SampleData.homeworkTasks())
            if (dao.countNotes() == 0) dao.insertNotesAll(SampleData.studyNotes())
            if (dao.countReminders() == 0) dao.insertRemindersAll(SampleData.reminders())
            if (dao.countExams() == 0) dao.insertExamsAll(SampleData.exams())
            prefs.markDemoSeeded()
        }
    }

    suspend fun resetSampleData() {
        dao.clearTimetable()
        dao.clearHomework()
        dao.clearNotes()
        dao.clearReminders()
        dao.clearExams()
        dao.insertTimetableAll(SampleData.timetableEntries)
        dao.insertHomeworkAll(SampleData.homeworkTasks())
        dao.insertNotesAll(SampleData.studyNotes())
        dao.insertRemindersAll(SampleData.reminders())
        dao.insertExamsAll(SampleData.exams())
        prefs.markDemoSeeded()
    }

    // Timetable
    suspend fun saveTimetable(entry: TimetableEntry) {
        if (entry.id == 0L) dao.insertTimetable(entry) else dao.updateTimetable(entry)
    }

    suspend fun deleteTimetable(entry: TimetableEntry) = dao.deleteTimetable(entry)

    // Homework
    suspend fun saveHomework(task: HomeworkTask) {
        if (task.id == 0L) dao.insertHomework(task) else dao.updateHomework(task)
    }

    suspend fun toggleHomeworkCompleted(task: HomeworkTask) {
        dao.updateHomework(task.copy(isCompleted = !task.isCompleted))
    }

    suspend fun deleteHomework(task: HomeworkTask) = dao.deleteHomework(task)

    suspend fun clearCompletedHomework() = dao.deleteCompletedHomework()

    // Notes
    suspend fun saveNote(note: StudyNote) {
        val stamped = note.copy(updatedAt = System.currentTimeMillis())
        if (stamped.id == 0L) dao.insertNote(stamped) else dao.updateNote(stamped)
    }

    suspend fun toggleNotePinned(note: StudyNote) {
        dao.updateNote(note.copy(isPinned = !note.isPinned))
    }

    suspend fun deleteNote(note: StudyNote) = dao.deleteNote(note)

    // Reminders
    suspend fun saveReminder(reminder: StudyReminder) {
        if (reminder.id == 0L) dao.insertReminder(reminder) else dao.updateReminder(reminder)
    }

    suspend fun toggleReminderCompleted(reminder: StudyReminder) {
        dao.updateReminder(reminder.copy(isCompleted = !reminder.isCompleted))
    }

    suspend fun deleteReminder(reminder: StudyReminder) = dao.deleteReminder(reminder)

    // Exams
    suspend fun saveExam(exam: ExamEntry) {
        if (exam.id == 0L) dao.insertExam(exam) else dao.updateExam(exam)
    }

    suspend fun deleteExam(exam: ExamEntry) = dao.deleteExam(exam)

    // Settings
    suspend fun updateProfile(name: String, school: String, grade: String, dailyGoalTasks: Int, dailyStudyMinutes: Int) =
        prefs.updateProfile(name, school, grade, dailyGoalTasks, dailyStudyMinutes)

    suspend fun updateThemeMode(mode: AppThemeMode) = prefs.updateThemeMode(mode)
    suspend fun updateAccent(accent: BlueAccent) = prefs.updateAccent(accent)
    suspend fun updateNotifications(enabled: Boolean) = prefs.updateNotifications(enabled)
    suspend fun updateSound(enabled: Boolean) = prefs.updateSound(enabled)
    suspend fun updateCompactCards(compact: Boolean) = prefs.updateCompactCards(compact)
}
