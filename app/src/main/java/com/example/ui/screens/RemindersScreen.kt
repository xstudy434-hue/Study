package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.StudyReminder
import com.example.ui.DateUtils
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.SecondaryTopBar
import com.example.ui.components.SheetHeader
import com.example.ui.components.StudyXCard
import com.example.ui.components.StudyXEmptyState
import com.example.ui.components.SubjectChip
import com.example.ui.components.SubjectSelectorRow
import com.example.ui.components.showDatePicker
import com.example.ui.components.showTimePicker
import com.example.ui.theme.SubjectPalette
import com.example.ui.theme.SuccessGreen
import java.util.Calendar

private val repeatOptions = listOf("Once", "Daily", "Weekdays", "Weekly")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
    reminders: List<StudyReminder>,
    onBack: () -> Unit,
    onSave: (StudyReminder) -> Unit,
    onToggleCompleted: (StudyReminder) -> Unit,
    onDelete: (StudyReminder) -> Unit
) {
    BackHandler(onBack = onBack)

    var showCompleted by remember { mutableStateOf(false) }
    var editingReminder by remember { mutableStateOf<StudyReminder?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<StudyReminder?>(null) }

    val upcomingCount = reminders.count { !it.isCompleted }
    val completedCount = reminders.count { it.isCompleted }
    val visible = remember(reminders, showCompleted) {
        reminders.filter { it.isCompleted == showCompleted }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingReminder = null
                    showSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("add_reminder_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_add))
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SecondaryTopBar(title = "Study Reminders", onBack = onBack)

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "$upcomingCount upcoming • $completedCount done",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showCompleted,
                        onClick = { showCompleted = false },
                        label = { Text("Upcoming ($upcomingCount)") },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = showCompleted,
                        onClick = { showCompleted = true },
                        label = { Text("Completed ($completedCount)") },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
                Spacer(Modifier.height(10.dp))
            }

            if (visible.isEmpty()) {
                StudyXEmptyState(
                    title = if (showCompleted) "No completed reminders" else "No upcoming reminders",
                    subtitle = "Set date and time alerts so you never miss a study session or deadline.",
                    buttonLabel = "Add Reminder",
                    onButtonClick = {
                        editingReminder = null
                        showSheet = true
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(visible, key = { it.id }) { reminder ->
                        val subjectColor = SubjectPalette.colorForSubject(reminder.subject)
                        StudyXCard(onClick = {
                            editingReminder = reminder
                            showSheet = true
                        }) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { onToggleCompleted(reminder) },
                                    modifier = Modifier.testTag("reminder_toggle_${reminder.id}")
                                ) {
                                    Icon(
                                        imageVector = if (reminder.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = if (reminder.isCompleted) "Restore reminder" else "Mark completed",
                                        tint = if (reminder.isCompleted) SuccessGreen else MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = reminder.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (reminder.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                        textDecoration = if (reminder.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = DateUtils.formatDateTime(reminder.triggerAtMillis),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        SubjectChip(label = reminder.subject, accentColor = subjectColor)
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Text(
                                                text = reminder.repeatLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                                Column {
                                    IconButton(onClick = {
                                        editingReminder = reminder
                                        showSheet = true
                                    }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = stringResource(R.string.cd_edit),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(onClick = { pendingDelete = reminder }) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = stringResource(R.string.cd_delete),
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        ReminderEditorSheet(
            initial = editingReminder,
            onDismiss = { showSheet = false },
            onSave = { reminder ->
                onSave(reminder)
                showSheet = false
            }
        )
    }

    pendingDelete?.let { reminder ->
        DeleteConfirmDialog(
            title = "Delete Reminder?",
            message = "Remove \"${reminder.title}\"?",
            onConfirm = {
                onDelete(reminder)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderEditorSheet(
    initial: StudyReminder?,
    onDismiss: () -> Unit,
    onSave: (StudyReminder) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf(initial?.title ?: "") }
    var subject by remember { mutableStateOf(initial?.subject ?: "General") }
    var triggerMillis by remember {
        mutableLongStateOf(initial?.triggerAtMillis ?: (System.currentTimeMillis() + 3_600_000L))
    }
    var repeatLabel by remember { mutableStateOf(initial?.repeatLabel ?: "Once") }
    var errorText by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SheetHeader(
                title = if (initial == null) "New Reminder" else "Edit Reminder",
                onClose = onDismiss
            )

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    errorText = null
                },
                label = { Text("Reminder Title *") },
                placeholder = { Text("e.g. Revise Chemistry equations") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reminder_title_input")
            )

            Text("Subject", style = MaterialTheme.typography.labelLarge)
            SubjectSelectorRow(
                subjects = DateUtils.defaultSubjects,
                selectedSubject = subject,
                onSelect = { subject = it }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        showDatePicker(context, triggerMillis) { picked -> triggerMillis = picked }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(DateUtils.formatShortDate(triggerMillis))
                }
                OutlinedButton(
                    onClick = {
                        val cal = Calendar.getInstance().apply { timeInMillis = triggerMillis }
                        showTimePicker(context, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE)) { h, m ->
                            val updated = Calendar.getInstance().apply {
                                timeInMillis = triggerMillis
                                set(Calendar.HOUR_OF_DAY, h)
                                set(Calendar.MINUTE, m)
                            }
                            triggerMillis = updated.timeInMillis
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Alarm, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(DateUtils.formatTime(triggerMillis))
                }
            }

            Text("Repeat", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeatOptions.forEach { option ->
                    FilterChip(
                        selected = repeatLabel == option,
                        onClick = { repeatLabel = option },
                        label = { Text(option) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            errorText?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    if (title.trim().isEmpty()) {
                        errorText = "Please enter a reminder title."
                    } else {
                        onSave(
                            StudyReminder(
                                id = initial?.id ?: 0L,
                                title = title.trim(),
                                subject = subject,
                                triggerAtMillis = triggerMillis,
                                repeatLabel = repeatLabel,
                                isCompleted = initial?.isCompleted ?: false,
                                createdAt = initial?.createdAt ?: System.currentTimeMillis()
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_reminder_button")
            ) {
                Text(if (initial == null) "Save Reminder" else "Update Reminder")
            }
        }
    }
}
