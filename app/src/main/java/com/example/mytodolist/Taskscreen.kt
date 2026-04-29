package com.example.mytodolist

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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

// ═══════════════════════════════════════════════════════════════════
//  SORT OPTION
// ═══════════════════════════════════════════════════════════════════
enum class SortOption(val label: String) {
    COMPLETED("Selesai"),
    INCOMPLETE("Belum Selesai"),
    DEADLINE_ASC("Jadwal Terdekat"),
    DEADLINE_DESC("Jadwal Terjauh")
}

// ═══════════════════════════════════════════════════════════════════
//  TASK SCREEN
// ═══════════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(
    tasks: SnapshotStateList<Task>,
    categories: SnapshotStateList<Category>
) {
    var selectedCategoryId by remember { mutableStateOf("cat_semua") }
    var sortOption         by remember { mutableStateOf(SortOption.DEADLINE_ASC) }
    var showSortMenu       by remember { mutableStateOf(false) }
    var showAddDialog      by remember { mutableStateOf(false) }
    var taskToEdit         by remember { mutableStateOf<Task?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var categoryToEdit     by remember { mutableStateOf<Category?>(null) }
    var categoryToDelete   by remember { mutableStateOf<Category?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope             = rememberCoroutineScope()

    // ── Pipeline filter + sort ─────────────────────────────────────
    val displayedTasks = remember(tasks.toList(), selectedCategoryId, sortOption) {
        var list = tasks.toList()
        if (selectedCategoryId != "cat_semua") {
            list = list.filter { it.categoryId == selectedCategoryId }
        }
        when (sortOption) {
            SortOption.COMPLETED  -> list.filter { it.isCompleted } + list.filter { !it.isCompleted }
            SortOption.INCOMPLETE -> list.filter { !it.isCompleted } + list.filter { it.isCompleted }

            SortOption.DEADLINE_ASC -> list.sortedWith(compareBy<Task> {
                if (it.date.isEmpty()) "99999999"
                else it.date.split("/").reversed().joinToString("")
            }.thenBy {
                it.time.ifEmpty { "23:59" }
            })

            SortOption.DEADLINE_DESC -> list.sortedWith(compareByDescending<Task> {
                if (it.date.isEmpty()) ""
                else it.date.split("/").reversed().joinToString("")
            }.thenByDescending {
                it.time.ifEmpty { "" }
            })
        }
    }

    val totalTask   = tasks.size
    val doneTask    = tasks.count { it.isCompleted }
    val pendingTask = totalTask - doneTask

    // ── Streak dihitung dari semua task ────────────────────────────
    val streak = remember(tasks.toList()) { calculateStreak(tasks.toList()) }

    Scaffold(
        snackbarHost   = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .background(AppColors.Background)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {

                // ── Header (dengan streak) ─────────────────────────
                HomeHeader(
                    total   = totalTask,
                    done    = doneTask,
                    pending = pendingTask,
                    streak  = streak
                )

                // ── Kategori chips ─────────────────────────────────
                CategoryChipRow(
                    categories         = categories,
                    selectedCategoryId = selectedCategoryId,
                    onSelectCategory   = { selectedCategoryId = it },
                    onEditCategory     = { cat ->
                        categoryToEdit     = cat
                        showCategoryDialog = true
                    },
                    onDeleteCategory   = { cat -> categoryToDelete = cat },
                    onAddCategory      = {
                        categoryToEdit     = null
                        showCategoryDialog = true
                    }
                )

                HorizontalDivider(color = AppColors.Divider, thickness = 1.dp)

                // ── Sort bar ───────────────────────────────────────
                Row(
                    modifier          = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text     = "${displayedTasks.size} rencana",
                        fontSize = 12.sp,
                        color    = AppColors.TextHint
                    )

                    Box {
                        Row(
                            modifier          = Modifier.clickable { showSortMenu = true },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(Icons.Rounded.Sort, null, tint = AppColors.Primary, modifier = Modifier.size(14.dp))
                            Text(
                                text       = "Urutkan: ${sortOption.label}",
                                fontSize   = 12.sp,
                                color      = AppColors.Primary,
                                fontWeight = FontWeight.Medium
                            )
                            Icon(Icons.Rounded.ExpandMore, null, tint = AppColors.Primary, modifier = Modifier.size(14.dp))
                        }
                        DropdownMenu(
                            expanded         = showSortMenu,
                            onDismissRequest = { showSortMenu = false },
                            modifier         = Modifier.background(Color.White)
                        ) {
                            SortOption.entries.forEach { opt ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text       = opt.label,
                                            fontSize   = 13.sp,
                                            fontWeight = if (opt == sortOption) FontWeight.SemiBold else FontWeight.Normal,
                                            color      = if (opt == sortOption) AppColors.Primary else AppColors.OnBackground
                                        )
                                    },
                                    trailingIcon = {
                                        if (opt == sortOption)
                                            Icon(Icons.Rounded.Check, null, tint = AppColors.Primary, modifier = Modifier.size(14.dp))
                                    },
                                    onClick = { sortOption = opt; showSortMenu = false }
                                )
                            }
                        }
                    }
                }

                // ── Daftar task ────────────────────────────────────
                if (displayedTasks.isEmpty()) {
                    EmptyTaskState()
                } else {
                    LazyColumn(
                        modifier            = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding      = PaddingValues(top = 0.dp, bottom = 100.dp)
                    ) {
                        items(items = displayedTasks, key = { it.id }) { task ->
                            AnimatedVisibility(
                                visible = true,
                                enter   = fadeIn(tween(220)) + slideInVertically(tween(220))
                            ) {
                                val catName = categories.find { it.id == task.categoryId }?.name ?: ""
                                TaskItem(
                                    task             = task,
                                    categoryName     = catName,
                                    onToggleComplete = { updated ->
                                        val idx = tasks.indexOfFirst { it.id == updated.id }
                                        if (idx >= 0) tasks[idx] = updated.copy(isCompleted = !updated.isCompleted)
                                    },
                                    onDelete = { toDelete -> tasks.removeIf { it.id == toDelete.id } },
                                    onEdit   = { toEdit -> taskToEdit = toEdit }
                                )
                            }
                        }
                    }
                }
            }

            // ── FAB ────────────────────────────────────────────────
            ExtendedFloatingActionButton(
                onClick        = { showAddDialog = true },
                modifier       = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 20.dp),
                containerColor = AppColors.Primary,
                contentColor   = Color.White,
                icon           = { Icon(Icons.Rounded.Add, null) },
                text           = { Text("Rencana", fontWeight = FontWeight.SemiBold) }
            )
        }
    }

    // ── Dialogs ────────────────────────────────────────────────────
    if (showAddDialog) {
        AddTaskDialog(
            existingTask = null,
            categories   = categories.filter { it.id != "cat_semua" },
            onDismiss    = { showAddDialog = false },
            onSave       = { newTask -> tasks.add(newTask); showAddDialog = false }
        )
    }

    taskToEdit?.let { editing ->
        AddTaskDialog(
            existingTask = editing,
            categories   = categories.filter { it.id != "cat_semua" },
            onDismiss    = { taskToEdit = null },
            onSave       = { updated ->
                val idx = tasks.indexOfFirst { it.id == updated.id }
                if (idx >= 0) tasks[idx] = updated
                taskToEdit = null
                scope.launch { snackbarHostState.showSnackbar("✅ Rencana berhasil diperbarui!") }
            }
        )
    }

    if (showCategoryDialog) {
        CategoryDialog(
            existingCategory = categoryToEdit,
            onDismiss        = { showCategoryDialog = false; categoryToEdit = null },
            onSave           = { saved ->
                val idx = categories.indexOfFirst { it.id == saved.id }
                if (idx >= 0) categories[idx] = saved else categories.add(saved)
                showCategoryDialog = false; categoryToEdit = null
            }
        )
    }

    categoryToDelete?.let { cat ->
        ConfirmDeleteCategoryDialog(
            category  = cat,
            onConfirm = {
                tasks.replaceAll { t -> if (t.categoryId == cat.id) t.copy(categoryId = "") else t }
                categories.removeIf { it.id == cat.id }
                if (selectedCategoryId == cat.id) selectedCategoryId = "cat_semua"
                categoryToDelete = null
                scope.launch { snackbarHostState.showSnackbar("🗑️ Kategori \"${cat.name}\" dihapus") }
            },
            onDismiss = { categoryToDelete = null }
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
//  HOME HEADER — summary stats + streak banner
// ═══════════════════════════════════════════════════════════════════
@Composable
fun HomeHeader(total: Int, done: Int, pending: Int, streak: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.Primary)
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 0.dp, bottom = 15.dp)
    ) {
        Column {
            Text(
                text          = "Rencanaku",
                fontSize      = 14.sp,
                fontWeight    = FontWeight.Medium,
                color         = AppColors.PrimaryLight,
                letterSpacing = 0.8.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text       = "Hei, produktif hari ini!",
                fontSize   = 19.sp,
                fontWeight = FontWeight.Bold,
                color      = Color.White
            )
            Spacer(Modifier.height(14.dp))

            // ── Stat chips ─────────────────────────────────────────
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryChip(label = "Total",   value = total.toString())
                SummaryChip(label = "Selesai", value = done.toString())
                SummaryChip(label = "Tersisa", value = pending.toString())
            }

            // ── Streak Banner ──────────────────────────────────────
            Spacer(Modifier.height(12.dp))
            StreakBanner(streak = streak)
        }
    }
}

/**
 * Banner streak yang ditampilkan di bawah stat chips.
 * Menampilkan pesan berbeda tergantung nilai streak.
 */
@Composable
fun StreakBanner(streak: Int) {
    val (emoji, text, bgAlpha) = when {
        streak == 0  -> Triple("💤", "Belum ada streak — selesaikan 1 rencana hari ini!", 0.15f)
        streak < 3   -> Triple("🔥", "Streak $streak hari! Terus semangat!", 0.20f)
        streak < 7   -> Triple("🔥", "Streak $streak hari berturut-turut! Bagus!", 0.22f)
        streak < 14  -> Triple("🔥", "Streak $streak hari berturut-turut! Keren!", 0.25f)
        else         -> Triple("🏆", "WOW! Streak $streak hari! Kamu luar biasa!", 0.28f)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = bgAlpha)
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(emoji, fontSize = 18.sp)
            Column {
                Text(
                    text       = text,
                    fontSize   = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color      = Color.White
                )
            }
        }
    }
}

@Composable
fun SummaryChip(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.20f)
    ) {
        Column(
            modifier            = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(label, fontSize = 10.sp, color = AppColors.PrimaryLight)
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
//  EMPTY STATE
// ═══════════════════════════════════════════════════════════════════
@Composable
fun EmptyTaskState() {
    Column(
        modifier            = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("📋", fontSize = 48.sp)
        Spacer(Modifier.height(8.dp))
        Text(
            text       = "Belum ada rencana~\nAyo mulai tambahkan!",
            fontSize   = 15.sp,
            fontWeight = FontWeight.Medium,
            color      = AppColors.TextSecondary,
            textAlign  = TextAlign.Center,
            lineHeight = 22.sp
        )
    }
}