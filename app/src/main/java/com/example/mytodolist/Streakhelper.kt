package com.example.mytodolist

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// ═══════════════════════════════════════════════════════════════════
//  STREAK & WEEKLY RECAP HELPER
// ═══════════════════════════════════════════════════════════════════

private val DATE_FORMAT = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

fun formatDate(cal: Calendar): String = DATE_FORMAT.format(cal.time)

fun todayStr(): String = formatDate(Calendar.getInstance())

// ── Set tanggal yang punya minimal 1 task selesai ─────────────────
private fun completedDatesSet(tasks: List<Task>): Set<String> =
    tasks.filter { it.isCompleted && it.date.isNotEmpty() }
        .map { it.date }
        .toSet()

// ═══════════════════════════════════════════════════════════════════
//  STREAK
//  • Hitung mundur dari hari ini
//  • Hari tanpa task selesai → streak PUTUS, tidak dilewati
// ═══════════════════════════════════════════════════════════════════
fun calculateStreak(tasks: List<Task>): Int {
    val completedDates = completedDatesSet(tasks)
    if (completedDates.isEmpty()) return 0

    val cursor = Calendar.getInstance()
    var streak = 0

    for (i in 0..364) {
        val dayStr = formatDate(cursor)
        if (dayStr in completedDates) {
            streak++
        } else {
            if (streak > 0) break
        }
        cursor.add(Calendar.DAY_OF_YEAR, -1)
    }
    return streak
}

// ═══════════════════════════════════════════════════════════════════
//  WEEKLY RECAP — 7 hari terakhir
// ═══════════════════════════════════════════════════════════════════
data class DayRecap(
    val label: String,   // "Sen", "Sel", dst
    val dateStr: String, // "dd/MM/yyyy"
    val done: Int,       // jumlah task selesai
    val total: Int       // total task di hari itu
)

private val DAY_LABELS = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")

fun getWeeklyRecap(tasks: List<Task>): List<DayRecap> {
    val result = mutableListOf<DayRecap>()
    val cursor = Calendar.getInstance()

    repeat(7) { cursor.add(Calendar.DAY_OF_YEAR, -1) }

    repeat(7) {
        cursor.add(Calendar.DAY_OF_YEAR, 1)
        val dStr     = formatDate(cursor)
        val dayIdx   = cursor.get(Calendar.DAY_OF_WEEK) - 1
        val dayTasks = tasks.filter { it.date == dStr }
        result.add(
            DayRecap(
                label  = DAY_LABELS[dayIdx],
                dateStr = dStr,
                done   = dayTasks.count { it.isCompleted },
                total  = dayTasks.size
            )
        )
    }
    return result
}