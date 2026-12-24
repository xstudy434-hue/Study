package com.example.ui

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {

    val weekDays = listOf(
        1 to "Mon",
        2 to "Tue",
        3 to "Wed",
        4 to "Thu",
        5 to "Fri",
        6 to "Sat"
    )

    val fullDayNames = mapOf(
        1 to "Monday",
        2 to "Tuesday",
        3 to "Wednesday",
        4 to "Thursday",
        5 to "Friday",
        6 to "Saturday"
    )

    val defaultSubjects = listOf(
        "Mathematics",
        "Physics",
        "Chemistry",
        "Biology",
        "English Literature",
        "Computer Science",
        "History",
        "General"
    )

    /** Returns 1 (Mon) .. 6 (Sat), defaulting Sunday to 1 (Monday) so timetable always highlights a valid tab. */
    fun todaySchoolDay(): Int {
        return when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            else -> 1
        }
    }

    fun formattedToday(): String =
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())

    fun formatShortDate(millis: Long): String =
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(millis))

    fun formatMediumDate(millis: Long): String =
        SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(millis))

    fun formatDateTime(millis: Long): String =
        SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault()).format(Date(millis))

    fun formatTime(millis: Long): String =
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(millis))

    fun formatMinutes(minutesFromMidnight: Int): String {
        val clamped = minutesFromMidnight.coerceIn(0, 23 * 60 + 59)
        val hour24 = clamped / 60
        val min = clamped % 60
        val amPm = if (hour24 >= 12) "PM" else "AM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.getDefault(), "%d:%02d %s", hour12, min, amPm)
    }

    fun durationLabel(startMinutes: Int, endMinutes: Int): String {
        val diff = (endMinutes - startMinutes).coerceAtLeast(0)
        val hrs = diff / 60
        val mins = diff % 60
        return when {
            hrs > 0 && mins > 0 -> "${hrs}h ${mins}m"
            hrs > 0 -> "${hrs}h"
            else -> "${mins}m"
        }
    }

    fun startOfDayMillis(millis: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = millis
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun daysUntil(targetMillis: Long): Long {
        val today = startOfDayMillis(System.currentTimeMillis())
        val target = startOfDayMillis(targetMillis)
        return TimeUnit.MILLISECONDS.toDays(target - today)
    }

    fun dueLabel(targetMillis: Long, isCompleted: Boolean = false): String {
        if (isCompleted) return "Completed"
        val days = daysUntil(targetMillis)
        return when {
            days < -1 -> "${-days} days overdue"
            days == -1L -> "Overdue yesterday"
            days == 0L -> "Due today"
            days == 1L -> "Due tomorrow"
            else -> "In $days days"
        }
    }

    fun examCountdownLabel(targetMillis: Long): String {
        val days = daysUntil(targetMillis)
        return when {
            days < 0 -> "Completed"
            days == 0L -> "Today!"
            days == 1L -> "Tomorrow"
            else -> "$days days left"
        }
    }

    fun greetingPrefix(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 4..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    fun relativeUpdated(millis: Long): String {
        val diffMin = ((System.currentTimeMillis() - millis) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMin < 1 -> "Just now"
            diffMin < 60 -> "${diffMin}m ago"
            diffMin < 1440 -> "${diffMin / 60}h ago"
            else -> formatShortDate(millis)
        }
    }
}
