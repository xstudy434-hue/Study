package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyXDao {

    // Timetable
    @Query("SELECT * FROM timetable_entries ORDER BY dayOfWeek ASC, startMinutes ASC")
    fun observeAllTimetable(): Flow<List<TimetableEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetable(entry: TimetableEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetableAll(entries: List<TimetableEntry>)

    @Update
    suspend fun updateTimetable(entry: TimetableEntry)

    @Delete
    suspend fun deleteTimetable(entry: TimetableEntry)

    @Query("DELETE FROM timetable_entries")
    suspend fun clearTimetable()

    @Query("SELECT COUNT(*) FROM timetable_entries")
    suspend fun countTimetable(): Int

    // Homework
    @Query("SELECT * FROM homework_tasks ORDER BY isCompleted ASC, dueDateMillis ASC")
    fun observeAllHomework(): Flow<List<HomeworkTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomework(task: HomeworkTask): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomeworkAll(tasks: List<HomeworkTask>)

    @Update
    suspend fun updateHomework(task: HomeworkTask)

    @Delete
    suspend fun deleteHomework(task: HomeworkTask)

    @Query("DELETE FROM homework_tasks WHERE isCompleted = 1")
    suspend fun deleteCompletedHomework()

    @Query("DELETE FROM homework_tasks")
    suspend fun clearHomework()

    @Query("SELECT COUNT(*) FROM homework_tasks")
    suspend fun countHomework(): Int

    // Notes
    @Query("SELECT * FROM study_notes ORDER BY isPinned DESC, updatedAt DESC")
    fun observeAllNotes(): Flow<List<StudyNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: StudyNote): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotesAll(notes: List<StudyNote>)

    @Update
    suspend fun updateNote(note: StudyNote)

    @Delete
    suspend fun deleteNote(note: StudyNote)

    @Query("DELETE FROM study_notes")
    suspend fun clearNotes()

    @Query("SELECT COUNT(*) FROM study_notes")
    suspend fun countNotes(): Int

    // Reminders
    @Query("SELECT * FROM study_reminders ORDER BY isCompleted ASC, triggerAtMillis ASC")
    fun observeAllReminders(): Flow<List<StudyReminder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: StudyReminder): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRemindersAll(reminders: List<StudyReminder>)

    @Update
    suspend fun updateReminder(reminder: StudyReminder)

    @Delete
    suspend fun deleteReminder(reminder: StudyReminder)

    @Query("DELETE FROM study_reminders")
    suspend fun clearReminders()

    @Query("SELECT COUNT(*) FROM study_reminders")
    suspend fun countReminders(): Int

    // Exams
    @Query("SELECT * FROM exam_entries ORDER BY examDateMillis ASC")
    fun observeAllExams(): Flow<List<ExamEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(exam: ExamEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamsAll(exams: List<ExamEntry>)

    @Update
    suspend fun updateExam(exam: ExamEntry)

    @Delete
    suspend fun deleteExam(exam: ExamEntry)

    @Query("DELETE FROM exam_entries")
    suspend fun clearExams()

    @Query("SELECT COUNT(*) FROM exam_entries")
    suspend fun countExams(): Int
}
