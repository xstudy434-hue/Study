package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HomeworkPriority
import com.example.data.HomeworkTask
import com.example.ui.DateUtils
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.PriorityBadge
import com.example.ui.components.SheetHeader
import com.example.ui.components.StudyXCard
import com.example.ui.components.StudyXEmptyState
import com.example.ui.components.SubjectChip
import com.example.ui.components.SubjectSelectorRow
import com.example.ui.components.showDatePicker
import com.example.ui.theme.AlertRed
import com.example.ui.theme.SubjectPalette
import com.example.ui.theme.SuccessGreen

private enum class HomeworkFilter(val label: String) {
    PENDING("Pending"),
    COMPLETED("Completed"),
    ALL("All")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeworkScreen(
    tasks: List<HomeworkTask>,
    onSave: (HomeworkTask) -> Unit,
    onToggleCompleted: (HomeworkTask) -> Unit,
    onDelete: (HomeworkTask) -> Unit
) {
    var filter by remember { mutableStateOf(HomeworkFilter.PENDING) }
    var editingTask by remember { mutableStateOf<HomeworkTask?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<HomeworkTask?>(null) }

    val pendingCount = tasks.count { !it.isCompleted }
    val completedCount = tasks.count { it.isCompleted }
    val progress = if (tasks.isEmpty()) 0f else completedCount.toFloat() / tasks.size.toFloat()

    val filtered = remember(tasks, filter) {
        when (filter) {
            HomeworkFilter.PENDING -> tasks.filter { !it.isCompleted }
            HomeworkFilter.COMPLETED -> tasks.filter { it.isCompleted }
            HomeworkFilter.ALL -> tasks
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTask = null
                    showSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("add_homework_fab")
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
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = "Homework Manager",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "$pendingCount pending • $completedCount completed",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))

                StudyXCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Assignment Completion",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(99.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HomeworkFilter.entries.forEach { tab ->
                        val selected = filter == tab
                        val count = when (tab) {
                            HomeworkFilter.PENDING -> pendingCount
                            HomeworkFilter.COMPLETED -> completedCount
                            HomeworkFilter.ALL -> tasks.size
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { filter = tab },
                            label = { Text("${tab.label} ($count)") },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("homework_filter_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                StudyXEmptyState(
                    title = if (filter == HomeworkFilter.PENDING) "All homework done!" else "No assignments here",
                    subtitle = if (filter == HomeworkFilter.PENDING) {
                        "Enjoy your break or add a new task to stay ahead."
                    } else {
                        "Tasks matching this filter will appear here."
                    },
                    buttonLabel = "Add Homework",
                    onButtonClick = {
                        editingTask = null
                        showSheet = true
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { task ->
                        val subjectColor = SubjectPalette.colorForSubject(task.subject)
                        val isOverdue = !task.isCompleted && DateUtils.daysUntil(task.dueDateMillis) < 0
                        val checkColor by animateColorAsState(
                            if (task.isCompleted) SuccessGreen else subjectColor,
                            label = "hwCheckColor"
                        )

                        StudyXCard(
                            onClick = {
                                editingTask = task
                                showSheet = true
                            }
                        ) {
                            Column(modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)) {
                                Row(verticalAlignment = Alignment.Top) {
                                    IconButton(
                                        onClick = { onToggleCompleted(task) },
                                        modifier = Modifier.testTag("hw_toggle_${task.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = if (task.isCompleted) "Mark pending" else "Mark completed",
                                            tint = checkColor
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f).padding(top = 6.dp)) {
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                        )
                                        if (task.details.isNotBlank()) {
                                            Spacer(Modifier.height(3.dp))
                                            Text(
                                                text = task.details,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            SubjectChip(label = task.subject, accentColor = subjectColor)
                                            PriorityBadge(priority = task.priority)
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = "${DateUtils.formatShortDate(task.dueDateMillis)} • ${DateUtils.dueLabel(task.dueDateMillis, task.isCompleted)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = when {
                                                task.isCompleted -> SuccessGreen
                                                isOverdue -> AlertRed
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Column {
                                        IconButton(onClick = {
                                            editingTask = task
                                            showSheet = true
                                        }) {
                                            Icon(
                                                imageVector = Icons.Outlined.Edit,
                                                contentDescription = stringResource(R.string.cd_edit),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(onClick = { pendingDelete = task }) {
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
    }

    if (showSheet) {
        HomeworkEditorSheet(
            initial = editingTask,
            onDismiss = { showSheet = false },
            onSave = { task ->
                onSave(task)
                showSheet = false
            }
        )
    }

    pendingDelete?.let { task ->
        DeleteConfirmDialog(
            title = "Delete Homework?",
            message = "Are you sure you want to delete \"${task.title}\"?",
            onConfirm = {
                onDelete(task)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeworkEditorSheet(
    initial: HomeworkTask?,
    onDismiss: () -> Unit,
    onSave: (HomeworkTask) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf(initial?.title ?: "") }
    var subject by remember { mutableStateOf(initial?.subject ?: DateUtils.defaultSubjects.first()) }
    var details by remember { mutableStateOf(initial?.details ?: "") }
    var dueDateMillis by remember {
        mutableLongStateOf(initial?.dueDateMillis ?: (System.currentTimeMillis() + 86_400_000L))
    }
    var priority by remember { mutableStateOf(initial?.priority ?: HomeworkPriority.MEDIUM.name) }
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
                title = if (initial == null) "New Homework" else "Edit Homework",
                onClose = onDismiss
            )

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    errorText = null
                },
                label = { Text("Task Title *") },
                placeholder = { Text("e.g. Algebra Worksheet 5") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("homework_title_input")
            )

            Text("Subject", style = MaterialTheme.typography.labelLarge)
            SubjectSelectorRow(
                subjects = DateUtils.defaultSubjects,
                selectedSubject = subject,
                onSelect = { subject = it }
            )

            Text("Priority", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HomeworkPriority.entries.forEach { p ->
                    FilterChip(
                        selected = priority == p.name,
                        onClick = { priority = p.name },
                        label = { Text(p.label) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    showDatePicker(context, dueDateMillis) { picked -> dueDateMillis = picked }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Due Date: ${DateUtils.formatMediumDate(dueDateMillis)}")
            }

            OutlinedTextField(
                value = details,
                onValueChange = { details = it },
                label = { Text("Instructions / Notes") },
                placeholder = { Text("Pages, links, or reminders...") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            errorText?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    if (title.trim().isEmpty()) {
                        errorText = "Please enter a homework title."
                    } else {
                        onSave(
                            HomeworkTask(
                                id = initial?.id ?: 0L,
                                title = title.trim(),
                                subject = subject,
                                dueDateMillis = dueDateMillis,
                                priority = priority,
                                details = details.trim(),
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
                    .testTag("save_homework_button")
            ) {
                Text(if (initial == null) "Save Homework" else "Update Homework")
            }
        }
    }
}
