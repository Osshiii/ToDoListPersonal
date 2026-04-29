package com.example.mytodolist

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun CalendarScreen(
    tasks: SnapshotStateList<Task>,
    categories: SnapshotStateList<Category>
) {
    val today        = remember { java.util.Calendar.getInstance() }
    var displayYear  by remember { mutableStateOf(today.get(java.util.Calendar.YEAR)) }
    var displayMonth by remember { mutableStateOf(today.get(java.util.Calendar.MONTH)) }
    var selectedDate: String? by remember {
        mutableStateOf(
            "%02d/%02d/%04d".format(
                today.get(java.util.Calendar.DAY_OF_MONTH),
                today.get(java.util.Calendar.MONTH) + 1,
                today.get(java.util.Calendar.YEAR)
            )
        )
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var taskToEdit    by remember { mutableStateOf<Task?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope             = rememberCoroutineScope()

    val taskDates: Set<String> = remember(tasks.toList()) {
        tasks.mapNotNull { it.date }.filter { it.isNotEmpty() }.toSet()
    }

    val tasksOnSelected: List<Task> = remember(selectedDate, tasks.toList()) {
        if (selectedDate == null) tasks.toList()
        else tasks.filter { it.date == selectedDate }
    }

    Scaffold(
        snackbarHost   = { SnackbarHost(snackbarHostState) },
        containerColor = AppColors.Background
    ) { innerPadding ->
        LazyColumn(
            modifier       = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .background(AppColors.Background),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppColors.Primary)
                        .statusBarsPadding()
                        .padding(start = 20.dp, end = 20.dp, top = 0.dp, bottom = 18.dp)
                ) {
                    Column {
                        Text(
                            "Kalender",
                            fontSize      = 13.sp,
                            color         = AppColors.PrimaryLight,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            "Lihat & kelola rencana kamu",
                            fontSize   = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color      = Color.White
                        )
                    }
                }
            }

            item {
                Card(
                    modifier  = Modifier.fillMaxWidth().padding(16.dp),
                    shape     = RoundedCornerShape(20.dp),
                    colors    = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = {
                                if (displayMonth == 0) { displayMonth = 11; displayYear-- }
                                else displayMonth--
                            }) {
                                Icon(Icons.Rounded.ChevronLeft, null, tint = AppColors.Primary)
                            }
                            Text(
                                "${getMonthName(displayMonth)} $displayYear",
                                fontSize   = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color      = AppColors.PrimaryDark
                            )
                            IconButton(onClick = {
                                if (displayMonth == 11) { displayMonth = 0; displayYear++ }
                                else displayMonth++
                            }) {
                                Icon(Icons.Rounded.ChevronRight, null, tint = AppColors.Primary)
                            }
                        }

                        Spacer(Modifier.height(6.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("Min","Sen","Sel","Rab","Kam","Jum","Sab").forEach { d ->
                                Text(
                                    d,
                                    modifier   = Modifier.weight(1f),
                                    textAlign  = TextAlign.Center,
                                    fontSize   = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color      = AppColors.TextSecondary
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))

                        CalendarGrid(
                            year         = displayYear,
                            month        = displayMonth,
                            today        = today,
                            taskDates    = taskDates,
                            selectedDate = selectedDate,
                            onDateClick  = { dateStr ->
                                selectedDate = if (selectedDate == dateStr) null else dateStr
                            }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    LegendItem(color = AppColors.Primary,          label = "Hari ini")
                    LegendItem(color = AppColors.Accent,           label = "Ada rencana")
                    LegendItem(color = AppColors.PrimaryContainer, label = "Dipilih")
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Event, null,
                            tint     = AppColors.Primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text       = if (selectedDate != null) "Rencana $selectedDate"
                            else "Semua rencana",
                            fontWeight = FontWeight.SemiBold,
                            color      = AppColors.PrimaryDark,
                            fontSize   = 14.sp
                        )
                        if (tasksOnSelected.isNotEmpty()) {
                            Spacer(Modifier.width(6.dp))
                            Surface(shape = CircleShape, color = AppColors.Primary) {
                                Text(
                                    tasksOnSelected.size.toString(),
                                    fontSize   = 11.sp,
                                    color      = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier   = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    TextButton(onClick = { showAddDialog = true }) {
                        Icon(
                            Icons.Rounded.Add, null,
                            tint     = AppColors.Primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Tambah", fontSize = 12.sp, color = AppColors.Primary)
                    }
                }
            }

            // ── List task atau empty state ─────────────────────────
            if (tasksOnSelected.isEmpty()) {
                item {
                    Column(
                        modifier            = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("📋", fontSize = 48.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (selectedDate != null)
                                "Tidak ada rencana\ndi tanggal ini"
                            else
                                "Belum ada rencana.\nTambahkan tugas pertamamu!",
                            textAlign  = TextAlign.Center,
                            color      = AppColors.TextSecondary,
                            fontSize   = 13.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
            } else {
                items(tasksOnSelected, key = { it.id }) { task ->
                    AnimatedVisibility(
                        visible = true,
                        enter   = fadeIn(tween(200)) + expandVertically()
                    ) {
                        CalendarTaskRow(
                            task             = task,
                            categories       = categories,
                            onToggleComplete = { updated ->
                                val idx = tasks.indexOfFirst { it.id == updated.id }
                                if (idx >= 0) tasks[idx] = updated.copy(isCompleted = !updated.isCompleted)
                            },
                            onEdit   = { taskToEdit = it },
                            onDelete = { toDelete ->
                                tasks.removeIf { it.id == toDelete.id }
                                scope.launch { snackbarHostState.showSnackbar("🗑️ Rencana dihapus") }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddTaskDialog(
            existingTask  = null,
            prefilledDate = selectedDate,
            categories   = categories.filter { it.id != "cat_semua" },
            onDismiss     = { showAddDialog = false },
            onSave        = { newTask ->
                tasks.add(newTask)
                showAddDialog = false
            }
        )
    }

    taskToEdit?.let { editing ->
        AddTaskDialog(
            existingTask  = editing,
            prefilledDate = null,
            categories   = categories.filter { it.id != "cat_semua" },
            onDismiss     = { taskToEdit = null },
            onSave        = { updated ->
                val idx = tasks.indexOfFirst { it.id == updated.id }
                if (idx >= 0) tasks[idx] = updated
                taskToEdit = null
                scope.launch { snackbarHostState.showSnackbar("✅ Rencana diperbarui!") }
            }
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
//  CALENDAR GRID
// ═══════════════════════════════════════════════════════════════════
@Composable
fun CalendarGrid(
    year: Int,
    month: Int,
    today: java.util.Calendar,
    taskDates: Set<String>,
    selectedDate: String?,
    onDateClick: (String) -> Unit
) {
    val cal = java.util.Calendar.getInstance().apply {
        set(java.util.Calendar.YEAR, year)
        set(java.util.Calendar.MONTH, month)
        set(java.util.Calendar.DAY_OF_MONTH, 1)
    }
    val firstDayOfWeek = cal.get(java.util.Calendar.DAY_OF_WEEK) - 1
    val daysInMonth    = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
    val todayStr = "%02d/%02d/%04d".format(
        today.get(java.util.Calendar.DAY_OF_MONTH),
        today.get(java.util.Calendar.MONTH) + 1,
        today.get(java.util.Calendar.YEAR)
    )

    val cells: List<Int?> = buildList {
        repeat(firstDayOfWeek) { add(null) }
        for (d in 1..daysInMonth) add(d)
        val rem = size % 7
        if (rem != 0) repeat(7 - rem) { add(null) }
    }

    cells.chunked(7).forEach { week ->
        Row(modifier = Modifier.fillMaxWidth()) {
            week.forEach { day ->
                Box(
                    modifier         = Modifier.weight(1f).aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    if (day != null) {
                        val dateStr  = "%02d/%02d/%04d".format(day, month + 1, year)
                        val isToday  = dateStr == todayStr
                        val hasTask  = dateStr in taskDates
                        val isSelect = dateStr == selectedDate

                        val bgColor = when {
                            isToday  -> AppColors.Primary
                            isSelect -> AppColors.PrimaryContainer
                            else     -> Color.Transparent
                        }

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(bgColor)
                                .then(
                                    if (!isToday && !isSelect && hasTask)
                                        Modifier.border(1.5.dp, AppColors.Accent, CircleShape)
                                    else Modifier
                                )
                                .clickable { onDateClick(dateStr) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    day.toString(),
                                    fontSize   = 12.sp,
                                    fontWeight = if (isToday || isSelect) FontWeight.Bold else FontWeight.Normal,
                                    color      = when {
                                        isToday  -> Color.White
                                        isSelect -> AppColors.PrimaryDark
                                        else     -> AppColors.OnBackground
                                    }
                                )
                                if (hasTask && !isToday) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(AppColors.Accent)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(2.dp))
    }
}

// ═══════════════════════════════════════════════════════════════════
//  CALENDAR TASK ROW
// ═══════════════════════════════════════════════════════════════════
@Composable
fun CalendarTaskRow(
    task: Task,
    categories: List<Category>,
    onToggleComplete: (Task) -> Unit,
    onEdit: (Task) -> Unit,
    onDelete: (Task) -> Unit
) {
    val catName = categories.find { it.id == task.categoryId }?.name ?: ""

    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape     = RoundedCornerShape(14.dp),
        colors    = CardDefaults.cardColors(
            containerColor = if (task.isCompleted) AppColors.PrimaryLight else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked         = task.isCompleted,
                onCheckedChange = { onToggleComplete(task) },
                modifier        = Modifier.size(20.dp),
                colors          = CheckboxDefaults.colors(
                    checkedColor   = AppColors.Primary,
                    uncheckedColor = AppColors.ChipBorder,
                    checkmarkColor = Color.White
                )
            )
            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = task.name,
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color      = if (task.isCompleted) AppColors.TextHint else AppColors.PrimaryDark
                )
                Row(
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (catName.isNotEmpty()) {
                        Text(catName, fontSize = 10.sp, color = AppColors.TextSecondary)
                    }
                    val timeVal = task.time
                    if (!timeVal.isNullOrEmpty()) {
                        Text("🕐 $timeVal", fontSize = 10.sp, color = AppColors.TextSecondary)
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = if (task.isCompleted) AppColors.PrimaryContainer else AppColors.AccentLight
            ) {
                Text(
                    text     = if (task.isCompleted) "✓" else "⏳",
                    fontSize = 10.sp,
                    color    = if (task.isCompleted) AppColors.PrimaryDark else AppColors.Accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            Spacer(Modifier.width(4.dp))

            IconButton(onClick = { onEdit(task) }, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Rounded.Edit, null, tint = AppColors.Primary, modifier = Modifier.size(15.dp))
            }

            IconButton(onClick = { onDelete(task) }, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Rounded.Delete, null, tint = AppColors.Error, modifier = Modifier.size(15.dp))
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
//  HELPERS
// ═══════════════════════════════════════════════════════════════════
@Composable
fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 11.sp, color = AppColors.TextSecondary)
    }
}

fun getMonthName(month: Int): String = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)[month]