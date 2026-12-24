package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TimetableEntry
import com.example.ui.DateUtils
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.SheetHeader
import com.example.ui.components.StudyXCard
import com.example.ui.components.StudyXEmptyState
import com.example.ui.components.showTimePicker
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.SubjectPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableScreen(
    entries: List<TimetableEntry>,
    onSave: (TimetableEntry) -> Unit,
    onDelete: (TimetableEntry) -> Unit
) {
    var selectedDay by rememberSaveable { mutableIntStateOf(DateUtils.todaySchoolDay()) }
    var editingEntry by remember { mutableStateOf<TimetableEntry?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<TimetableEntry?>(null) }

    val dayEntries = remember(entries, selectedDay) {
        entries.filter { it.dayOfWeek == selectedDay }.sortedBy { it.startMinutes }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingEntry = null
                    showSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("add_class_fab")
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
                    text = "Weekly Timetable",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${DateUtils.fullDayNames[selectedDay]} • ${dayEntries.size} ${if (dayEntries.size == 1) "class" else "classes"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))

                // Monday to Saturday selector bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DateUtils.weekDays.forEach { (dayNum, label) ->
                        val isSelected = selectedDay == dayNum
                        val classCount = entries.count { it.dayOfWeek == dayNum }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedDay = dayNum }
                                .testTag("day_tab_$dayNum"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isSelected && classCount > 0 -> Color.White
                                                classCount > 0 -> MaterialTheme.colorScheme.primary
                                                else -> Color.Transparent
                                            }
                                        )
                                )
                            }
                        }
                    }
                }
            }

            if (dayEntries.isEmpty()) {
                StudyXEmptyState(
                    title = "No classes on ${DateUtils.fullDayNames[selectedDay]}",
                    subtitle = "Tap Add Class to schedule your school periods. Changes save automatically.",
                    buttonLabel = "Add Class",
                    onButtonClick = {
                        editingEntry = null
                        showSheet = true
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(dayEntries, key = { it.id }) { entry ->
                        val accent = SubjectPalette.colorFor(entry.colorKey)
                        StudyXCard(onClick = {
                            editingEntry = entry
                            showSheet = true
                        }) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Time column
                                Column(
                                    modifier = Modifier.width(74.dp),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Text(
                                        text = DateUtils.formatMinutes(entry.startMinutes),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = PlusJakartaSans,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = DateUtils.formatMinutes(entry.endMinutes),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                // Color bar
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(54.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(accent)
                                )
                                Spacer(Modifier.width(12.dp))

                                // Details
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.subject,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (entry.room.isNotBlank()) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Outlined.LocationOn,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(Modifier.width(3.dp))
                                                Text(
                                                    text = entry.room,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        if (entry.teacher.isNotBlank()) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Person,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(Modifier.width(3.dp))
                                                Text(
                                                    text = entry.teacher,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(5.dp))
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = accent.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = DateUtils.durationLabel(entry.startMinutes, entry.endMinutes),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = accent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                // Actions
                                Row {
                                    IconButton(onClick = {
                                        editingEntry = entry
                                        showSheet = true
                                    }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = stringResource(R.string.cd_edit),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(onClick = { pendingDelete = entry }) {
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
        TimetableEditorSheet(
            initialDay = editingEntry?.dayOfWeek ?: selectedDay,
            initial = editingEntry,
            onDismiss = { showSheet = false },
            onSave = { entry ->
                onSave(entry)
                selectedDay = entry.dayOfWeek
                showSheet = false
            }
        )
    }

    pendingDelete?.let { entry ->
        DeleteConfirmDialog(
            title = "Delete Class?",
            message = "Remove ${entry.subject} from ${DateUtils.fullDayNames[entry.dayOfWeek]}?",
            onConfirm = {
                onDelete(entry)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimetableEditorSheet(
    initialDay: Int,
    initial: TimetableEntry?,
    onDismiss: () -> Unit,
    onSave: (TimetableEntry) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var subject by remember { mutableStateOf(initial?.subject ?: "") }
    var teacher by remember { mutableStateOf(initial?.teacher ?: "") }
    var room by remember { mutableStateOf(initial?.room ?: "") }
    var dayOfWeek by remember { mutableIntStateOf(initialDay) }
    var startMinutes by remember { mutableIntStateOf(initial?.startMinutes ?: (9 * 60)) }
    var endMinutes by remember { mutableIntStateOf(initial?.endMinutes ?: (10 * 60)) }
    var colorKey by remember { mutableStateOf(initial?.colorKey ?: "cobalt") }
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
                title = if (initial == null) "Add Class" else "Edit Class",
                onClose = onDismiss
            )

            OutlinedTextField(
                value = subject,
                onValueChange = {
                    subject = it
                    errorText = null
                },
                label = { Text("Subject Name *") },
                placeholder = { Text("e.g. Mathematics") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("class_subject_input")
            )

            Text("Day of Week", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DateUtils.weekDays.forEach { (d, label) ->
                    val active = dayOfWeek == d
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { dayOfWeek = d },
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        showTimePicker(context, startMinutes / 60, startMinutes % 60) { h, m ->
                            startMinutes = h * 60 + m
                            if (endMinutes <= startMinutes) {
                                endMinutes = (startMinutes + 60).coerceAtMost(23 * 60 + 55)
                            }
                            errorText = null
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Start: ${DateUtils.formatMinutes(startMinutes)}")
                }
                OutlinedButton(
                    onClick = {
                        showTimePicker(context, endMinutes / 60, endMinutes % 60) { h, m ->
                            endMinutes = h * 60 + m
                            errorText = null
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("End: ${DateUtils.formatMinutes(endMinutes)}")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text("Room") },
                    placeholder = { Text("Room 204") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = teacher,
                    onValueChange = { teacher = it },
                    label = { Text("Teacher") },
                    placeholder = { Text("Mr. Carter") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Card Accent", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SubjectPalette.options.forEach { (key, color) ->
                    val chosen = key == colorKey
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { colorKey = key },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (chosen) 36.dp else 30.dp)
                                .clip(CircleShape)
                                .background(color),
                            contentAlignment = Alignment.Center
                        ) {
                            if (chosen) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                            }
                        }
                    }
                }
            }

            errorText?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    when {
                        subject.trim().isEmpty() -> errorText = "Please enter a subject name."
                        endMinutes <= startMinutes -> errorText = "End time must be after start time."
                        else -> onSave(
                            TimetableEntry(
                                id = initial?.id ?: 0L,
                                dayOfWeek = dayOfWeek,
                                subject = subject.trim(),
                                teacher = teacher.trim(),
                                room = room.trim(),
                                startMinutes = startMinutes,
                                endMinutes = endMinutes,
                                colorKey = colorKey
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_class_button")
            ) {
                Text(if (initial == null) "Save Class" else "Update Class")
            }
        }
    }
}
