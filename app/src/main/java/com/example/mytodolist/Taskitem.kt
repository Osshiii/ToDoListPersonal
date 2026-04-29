package com.example.mytodolist

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ═══════════════════════════════════════════════════════════════════
//  TASK ITEM CARD
// ═══════════════════════════════════════════════════════════════════

@Composable
fun TaskItem(
    task: Task,
    categoryName: String,
    onToggleComplete: (Task) -> Unit,
    onDelete: (Task) -> Unit,
    onEdit: (Task) -> Unit
) {
    val cardColor by animateColorAsState(
        targetValue   = if (task.isCompleted) AppColors.PrimaryLight else Color.White,
        animationSpec = tween(300),
        label         = "cardColor"
    )

    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .alpha(if (task.isCompleted) 0.75f else 1f),
        shape     = RoundedCornerShape(18.dp),
        colors    = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (task.isCompleted) 0.dp else 2.dp
        )
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checkbox
            Checkbox(
                checked         = task.isCompleted,
                onCheckedChange = { onToggleComplete(task) },
                colors          = CheckboxDefaults.colors(
                    checkedColor   = AppColors.Primary,
                    uncheckedColor = AppColors.ChipBorder,
                    checkmarkColor = Color.White
                )
            )

            Spacer(Modifier.width(6.dp))

            // Konten
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text  = task.name,
                    style = TextStyle(
                        fontSize       = 14.sp,
                        fontWeight     = if (task.isCompleted) FontWeight.Normal else FontWeight.SemiBold,
                        color          = if (task.isCompleted) AppColors.TextHint else AppColors.OnSurface,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                // Badge kategori + deadline (date & time opsional)
                Row(
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Badge kategori
                    if (categoryName.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = AppColors.AccentLight
                        ) {
                            Text(
                                text       = categoryName,
                                fontSize   = 9.sp,
                                color      = AppColors.PrimaryDark,
                                fontWeight = FontWeight.Medium,
                                modifier   = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // Tanggal (opsional)
                    if (task.date.isNotEmpty()) {
                        Icon(
                            Icons.Rounded.CalendarToday, null,
                            tint     = AppColors.Primary,
                            modifier = Modifier.size(10.dp)
                        )
                        Text(task.date, fontSize = 10.sp, color = AppColors.TextSecondary)
                    }

                    // Waktu (opsional)
                    if (task.time.isNotEmpty()) {
                        Icon(
                            Icons.Rounded.AccessTime, null,
                            tint     = AppColors.Primary,
                            modifier = Modifier.size(10.dp)
                        )
                        Text(task.time, fontSize = 10.sp, color = AppColors.TextSecondary)
                    }
                }

                // Badge selesai
                if (task.isCompleted) {
                    Spacer(Modifier.height(3.dp))
                    Surface(shape = RoundedCornerShape(50), color = AppColors.PrimaryContainer) {
                        Text(
                            text       = "✓ Selesai",
                            fontSize   = 9.sp,
                            color      = AppColors.PrimaryDark,
                            fontWeight = FontWeight.Medium,
                            modifier   = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Tombol Edit
            IconButton(onClick = { onEdit(task) }, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.Rounded.Edit, "Edit",
                    tint     = AppColors.Primary,
                    modifier = Modifier.size(17.dp)
                )
            }

            // Tombol Hapus
            IconButton(onClick = { onDelete(task) }, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.Rounded.Delete, "Hapus",
                    tint     = AppColors.Error,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}