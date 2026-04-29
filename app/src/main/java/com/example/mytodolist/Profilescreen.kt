package com.example.mytodolist

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ═══════════════════════════════════════════════════════════════════
//  PROFILE SCREEN
// ═══════════════════════════════════════════════════════════════════
@Composable
fun ProfileScreen(tasks: SnapshotStateList<Task>) {
    val taskList    = tasks.toList()
    val totalTask   = taskList.size
    val doneTask    = taskList.count { it.isCompleted }
    val pendingTask = totalTask - doneTask
    val progress    = if (totalTask == 0) 0f else doneTask.toFloat() / totalTask

    val streak    = remember(taskList) { calculateStreak(taskList) }
    val weekRecap = remember(taskList) { getWeeklyRecap(taskList) }

    LazyColumn(
        modifier       = Modifier
            .fillMaxSize()
            .background(AppColors.Background),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // ── Header ─────────────────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppColors.Primary)
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 0.dp, bottom = 15.dp)
            ) {
                Column {
                    Text(
                        "Profilku 👤",
                        fontSize      = 14.sp,
                        color         = AppColors.PrimaryLight,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        "Lihat pencapaianmu!",
                        fontSize   = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color      = Color.White
                    )
                }
            }
        }

        // ── 3 stat card ─────────────────────────────────────────────
        item {
            Row(
                modifier              = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileStatCard(
                    modifier = Modifier.weight(1f),
                    emoji    = "✅",
                    value    = doneTask.toString(),
                    label    = "Selesai",
                    color    = AppColors.Primary
                )
                ProfileStatCard(
                    modifier = Modifier.weight(1f),
                    emoji    = "⏳",
                    value    = pendingTask.toString(),
                    label    = "Tersisa",
                    color    = Color(0xFFFF8F00)
                )
                ProfileStatCard(
                    modifier = Modifier.weight(1f),
                    emoji    = if (streak > 0) "🔥" else "💤",
                    value    = streak.toString(),
                    label    = "Streak",
                    color    = if (streak > 0) Color(0xFFE64A19) else AppColors.TextHint
                )
            }
        }

        // ── Streak card ─────────────────────────────────────────────
        item {
            SectionCard(title = if (streak > 0) "🔥 Streak Harian" else "💤 Streak Harian") {
                Row(
                    modifier          = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Lingkaran streak
                    Box(
                        modifier         = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(
                                if (streak > 0) Color(0xFFFFF3E0) else AppColors.PrimaryLight
                            )
                            .border(
                                width = 2.dp,
                                color = if (streak > 0) Color(0xFFE64A19) else AppColors.ChipBorder,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text     = if (streak > 0) "🔥" else "💤",
                                fontSize = 24.sp
                            )
                            Text(
                                text       = streak.toString(),
                                fontSize   = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color      = if (streak > 0) Color(0xFFE64A19) else AppColors.TextHint
                            )
                        }
                    }

                    Spacer(Modifier.width(16.dp))

                    Column {
                        Text(
                            text       = if (streak == 0) "Belum ada streak" else "$streak hari berturut-turut! 🎉",
                            fontSize   = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color      = AppColors.OnBackground
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text       = streakDescription(streak),
                            fontSize   = 12.sp,
                            color      = AppColors.TextSecondary,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        // ── Progress keseluruhan ────────────────────────────────────
        item {
            SectionCard(title = "📊 Progress Keseluruhan") {
                val animProgress by animateFloatAsState(
                    targetValue   = progress,
                    animationSpec = tween(700),
                    label         = "progress"
                )
                Column {
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "$doneTask dari $totalTask rencana selesai",
                            fontSize = 13.sp,
                            color    = AppColors.TextSecondary
                        )
                        Text(
                            "${(progress * 100).toInt()}%",
                            fontSize   = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color      = AppColors.PrimaryDark
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress         = { animProgress },
                        modifier         = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color            = AppColors.Primary,
                        trackColor       = AppColors.PrimaryLight,
                        strokeCap        = StrokeCap.Round
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text     = motivasiQuote(totalTask, progress),
                        fontSize = 12.sp,
                        color    = AppColors.TextSecondary
                    )
                }
            }
        }

        // ── Weekly recap ────────────────────────────────────────────
        item {
            SectionCard(title = "📅 Recap 7 Hari Terakhir") {
                WeeklyRecapBar(recap = weekRecap)
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
//  KOMPONEN
// ═══════════════════════════════════════════════════════════════════

@Composable
fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text       = title,
                fontSize   = 14.sp,
                fontWeight = FontWeight.Bold,
                color      = AppColors.PrimaryDark
            )
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun ProfileStatCard(
    modifier: Modifier = Modifier,
    emoji: String,
    value: String,
    label: String,
    color: Color
) {
    Card(
        modifier  = modifier,
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier            = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 22.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                text       = value,
                fontSize   = 22.sp,
                fontWeight = FontWeight.Bold,
                color      = color
            )
            Text(
                text     = label,
                fontSize = 11.sp,
                color    = AppColors.TextSecondary
            )
        }
    }
}

@Composable
fun WeeklyRecapBar(recap: List<DayRecap>) {
    val maxVal = recap.maxOf { it.done }.coerceAtLeast(1)

    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment     = Alignment.Bottom
    ) {
        recap.forEach { day ->
            val fillRatio = day.done.toFloat() / maxVal
            val isToday   = day.dateStr == todayStr()

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier            = Modifier.width(36.dp)
            ) {
                if (day.done > 0) {
                    Text(
                        text       = day.done.toString(),
                        fontSize   = 9.sp,
                        color      = AppColors.Primary,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    Spacer(Modifier.height(13.dp))
                }
                Spacer(Modifier.height(2.dp))

                val barHeight = (48 * fillRatio).coerceAtLeast(if (day.total > 0) 4f else 0f)
                Box(
                    modifier         = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (day.total > 0 || day.done > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(barHeight.dp)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(
                                    if (day.done > 0) AppColors.Primary else AppColors.PrimaryLight
                                )
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    text       = day.label,
                    fontSize   = 10.sp,
                    color      = if (isToday) AppColors.Primary else AppColors.TextSecondary,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                    textAlign  = TextAlign.Center
                )

                if (isToday) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(AppColors.Primary)
                    )
                }
            }
        }
    }
}

// ── Helpers ───────────────────────────────────────────────────────
private fun streakDescription(streak: Int): String = when {
    streak == 0  -> "Selesaikan minimal 1 rencana hari ini\nuntuk memulai streak!"
    streak < 3   -> "Bagus! Pertahankan streak kamu 💪"
    streak < 7   -> "Keren! Sudah $streak hari konsisten!"
    streak < 14  -> "Luar biasa! $streak hari berturut-turut! 🌟"
    else         -> "WOW! $streak hari! Kamu benar-benar juara! 🏆"
}

private fun motivasiQuote(total: Int, progress: Float): String = when {
    total == 0      -> "Belum ada rencana. Ayo mulai hari ini!"
    progress == 1f  -> "Semua rencana selesai! Luar biasa!"
    progress >= 0.7f -> "Hampir selesai, terus semangat!"
    progress >= 0.4f -> "Sudah separuh jalan, bagus!"
    else            -> "Satu langkah kecil adalah awal segalanya!"
}