package com.example.mytodolist

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.util.Calendar

// ═══════════════════════════════════════════════════════════════════
//  DIALOG TAMBAH / EDIT TASK
// ═══════════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(
    existingTask: Task?,
    prefilledDate: String? = null,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (Task) -> Unit
) {
    val isEditMode = existingTask != null
    val context    = LocalContext.current
    val calendar   = Calendar.getInstance()

    var taskName      by remember { mutableStateOf(existingTask?.name  ?: "") }
    var taskDate      by remember { mutableStateOf(
        existingTask?.date ?: prefilledDate ?: ""
    )}
    var taskTime      by remember { mutableStateOf(existingTask?.time  ?: "") }
    var selectedCatId by remember { mutableStateOf(existingTask?.categoryId ?: "") }
    var showError     by remember { mutableStateOf(false) }
    var catDropdown   by remember { mutableStateOf(false) }

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, day ->
            taskDate = "%02d/%02d/%04d".format(day, month + 1, year)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hour, minute -> taskTime = "%02d:%02d".format(hour, minute) },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true
    )

    val selectedCatName = categories.find { it.id == selectedCatId }?.name ?: ""

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape     = RoundedCornerShape(28.dp),
            colors    = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {

                Text(
                    text       = if (isEditMode) "✏️ Edit Rencana" else "📋 Rencana Baru",
                    fontSize   = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color      = AppColors.PrimaryDark
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text     = if (isEditMode) "Ubah detail rencana kamu~" else "Isi detail rencana baru kamu~",
                    fontSize = 13.sp,
                    color    = AppColors.TextSecondary
                )

                Spacer(Modifier.height(18.dp))

                // ── Nama Task (WAJIB) ──────────────────────────────
                OutlinedTextField(
                    value         = taskName,
                    onValueChange = { taskName = it; showError = false },
                    label         = { Text("Nama Rencana", fontSize = 13.sp) },
                    placeholder   = { Text("Masukkan rencana baru", color = AppColors.TextHint, fontSize = 13.sp) },
                    isError       = showError && taskName.isBlank(),
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth(),
                    shape         = RoundedCornerShape(14.dp),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = AppColors.Primary,
                        unfocusedBorderColor = AppColors.ChipBorder,
                        focusedLabelColor    = AppColors.PrimaryDark,
                        cursorColor          = AppColors.Primary,
                        errorBorderColor     = AppColors.Error
                    )
                )

                Spacer(Modifier.height(12.dp))

                // ── Dropdown Kategori (OPSIONAL) ───────────────────
                Box {
                    PickerField(
                        value       = selectedCatName.ifEmpty { "Tanpa kategori" },
                        placeholder = "Pilih kategori",
                        icon        = Icons.Rounded.Category,
                        isError     = false,
                        isEmpty     = selectedCatName.isEmpty(),
                        onClick     = { catDropdown = true }
                    )
                    DropdownMenu(
                        expanded         = catDropdown,
                        onDismissRequest = { catDropdown = false }
                    ) {
                        // Opsi "Tanpa kategori"
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "Tanpa Kategori",
                                    fontSize   = 13.sp,
                                    fontWeight = if (selectedCatId.isEmpty()) FontWeight.SemiBold else FontWeight.Normal,
                                    color      = if (selectedCatId.isEmpty()) AppColors.Primary else AppColors.TextSecondary
                                )
                            },
                            onClick = { selectedCatId = ""; catDropdown = false },
                            trailingIcon = {
                                if (selectedCatId.isEmpty())
                                    Icon(Icons.Rounded.Check, null,
                                        tint = AppColors.Primary, modifier = Modifier.size(15.dp))
                            }
                        )
                        HorizontalDivider(color = AppColors.Divider)
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        cat.name,
                                        fontSize   = 13.sp,
                                        fontWeight = if (cat.id == selectedCatId) FontWeight.SemiBold else FontWeight.Normal,
                                        color      = if (cat.id == selectedCatId) AppColors.Primary else AppColors.OnBackground
                                    )
                                },
                                onClick = { selectedCatId = cat.id; catDropdown = false },
                                trailingIcon = {
                                    if (cat.id == selectedCatId)
                                        Icon(Icons.Rounded.Check, null,
                                            tint = AppColors.Primary, modifier = Modifier.size(15.dp))
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // ── Tanggal (OPSIONAL) ─────────────────────────────
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        PickerField(
                            value       = taskDate,
                            placeholder = "Tanggal",
                            icon        = Icons.Rounded.CalendarToday,
                            isError     = false,
                            isEmpty     = taskDate.isEmpty(),
                            onClick     = { datePickerDialog.show() }
                        )
                    }

                    // ── Waktu (OPSIONAL) ───────────────────────────
                    Box(modifier = Modifier.weight(1f)) {
                        PickerField(
                            value       = taskTime,
                            placeholder = "Waktu",
                            icon        = Icons.Rounded.Schedule,
                            isError     = false,
                            isEmpty     = taskTime.isEmpty(),
                            onClick     = { timePickerDialog.show() }
                        )
                    }
                }

                // Clear tanggal & waktu
                if (taskDate.isNotEmpty() || taskTime.isNotEmpty()) {
                    TextButton(
                        onClick  = { taskDate = ""; taskTime = "" },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Hapus deadline", fontSize = 11.sp, color = AppColors.PrimaryDark)
                    }
                }

                if (showError) {
                    Spacer(Modifier.height(6.dp))
                    Text("⚠️ Nama rencana wajib diisi!", fontSize = 12.sp, color = AppColors.Error)
                }

                Spacer(Modifier.height(20.dp))

                // ── Tombol ─────────────────────────────────────────
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick  = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape    = RoundedCornerShape(50),
                        border   = BorderStroke(1.dp, AppColors.ChipBorder),
                        colors   = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.PrimaryDark)
                    ) { Text("Batal") }

                    Button(
                        onClick = {
                            if (taskName.isBlank()) {
                                showError = true
                            } else {
                                onSave(
                                    Task(
                                        id          = existingTask?.id ?: java.util.UUID.randomUUID().toString(),
                                        name        = taskName.trim(),
                                        date        = taskDate.trim(),
                                        time        = taskTime.trim(),
                                        isCompleted = existingTask?.isCompleted ?: false,
                                        categoryId  = selectedCatId
                                    )
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape    = RoundedCornerShape(50),
                        colors   = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (isEditMode) "Update" else "Simpan",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
//  PICKER FIELD — read-only clickable field
// ═══════════════════════════════════════════════════════════════════
@Composable
fun PickerField(
    value: String,
    placeholder: String,
    icon: ImageVector,
    isError: Boolean,
    isEmpty: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        isError  -> AppColors.Error
        !isEmpty -> AppColors.Primary
        else     -> AppColors.ChipBorder
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 13.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector        = icon,
                contentDescription = null,
                tint               = if (!isEmpty) AppColors.Primary else AppColors.TextHint,
                modifier           = Modifier.size(17.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text     = if (!isEmpty) value else placeholder,
                fontSize = 13.sp,
                color    = if (!isEmpty) AppColors.OnBackground else AppColors.TextHint
            )
        }
    }
}