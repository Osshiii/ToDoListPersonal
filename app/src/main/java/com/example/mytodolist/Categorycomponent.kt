package com.example.mytodolist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

// ═══════════════════════════════════════════════════════════════════
//  CATEGORY CHIP ROW
// ═══════════════════════════════════════════════════════════════════

/**
 * Chip "Semua" selalu pertama — semua kategori (termasuk default) punya ⋮ edit/hapus,
 * KECUALI chip "Semua" itu sendiri (tidak masuk akal dihapus karena itu filter saja).
 */
@Composable
fun CategoryChipRow(
    categories: List<Category>,
    selectedCategoryId: String,
    onSelectCategory: (String) -> Unit,
    onEditCategory: (Category) -> Unit,
    onDeleteCategory: (Category) -> Unit,
    onAddCategory: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment     = Alignment.CenterVertically
    ) {
        // Chip "Semua" — tanpa menu (ini filter global, bukan kategori sungguhan)
        val semua = categories.firstOrNull { it.id == "cat_semua" }
        if (semua != null) {
            CategoryChipItem(
                category   = semua,
                isSelected = selectedCategoryId == "cat_semua",
                showMenu   = false,
                onSelect   = { onSelectCategory("cat_semua") },
                onEdit     = {},
                onDelete   = {}
            )
        }

        // Semua kategori lain — semua bisa diedit & dihapus
        categories
            .filter { it.id != "cat_semua" }
            .forEach { cat ->
                CategoryChipItem(
                    category   = cat,
                    isSelected = selectedCategoryId == cat.id,
                    showMenu   = true,
                    onSelect   = { onSelectCategory(cat.id) },
                    onEdit     = { onEditCategory(cat) },
                    onDelete   = { onDeleteCategory(cat) }
                )
            }

        // Tombol + tambah kategori
        FilledTonalIconButton(
            onClick  = onAddCategory,
            modifier = Modifier.size(32.dp),
            colors   = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = AppColors.PrimaryLight,
                contentColor   = AppColors.PrimaryDark
            )
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Tambah Kategori", modifier = Modifier.size(16.dp))
        }
    }
}

// ── Satu item chip ────────────────────────────────────────────────
@Composable
fun CategoryChipItem(
    category: Category,
    isSelected: Boolean,
    showMenu: Boolean,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        onClick  = onSelect,
        shape    = RoundedCornerShape(50),
        color    = if (isSelected) AppColors.Primary else AppColors.PrimaryLight,
        border   = if (isSelected) null else BorderStroke(1.dp, AppColors.ChipBorder),
        modifier = Modifier.height(34.dp)
    ) {
        Row(
            modifier          = Modifier.padding(start = 14.dp, end = if (showMenu) 2.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text       = category.name,
                fontSize   = 12.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color      = if (isSelected) Color.White else AppColors.PrimaryDark
            )

            if (showMenu) {
                Box {
                    IconButton(
                        onClick  = { menuExpanded = true },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector        = Icons.Rounded.MoreVert,
                            contentDescription = "Opsi",
                            tint               = if (isSelected) Color.White else AppColors.TextSecondary,
                            modifier           = Modifier.size(14.dp)
                        )
                    }
                    DropdownMenu(
                        expanded         = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Edit, null,
                                        modifier = Modifier.size(15.dp),
                                        tint     = AppColors.Primary)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Edit", fontSize = 13.sp)
                                }
                            },
                            onClick = { menuExpanded = false; onEdit() }
                        )
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Delete, null,
                                        modifier = Modifier.size(15.dp),
                                        tint     = AppColors.Error)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Hapus", fontSize = 13.sp, color = AppColors.Error)
                                }
                            },
                            onClick = { menuExpanded = false; onDelete() }
                        )
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
//  DIALOG TAMBAH / EDIT KATEGORI
// ═══════════════════════════════════════════════════════════════════
@Composable
fun CategoryDialog(
    existingCategory: Category?,
    onDismiss: () -> Unit,
    onSave: (Category) -> Unit
) {
    val isEdit  = existingCategory != null
    var name    by remember { mutableStateOf(existingCategory?.name ?: "") }
    var isError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape     = RoundedCornerShape(24.dp),
            colors    = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text       = if (isEdit) "✏️ Edit Kategori" else "Kategori Baru",
                    fontSize   = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color      = AppColors.PrimaryDark
                )
                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value         = name,
                    onValueChange = { name = it; isError = false },
                    label         = { Text("Nama Kategori") },
                    placeholder   = { Text("Tambahkan kategori", color = AppColors.TextHint) },
                    isError       = isError,
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth(),
                    shape         = RoundedCornerShape(14.dp),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = AppColors.Primary,
                        unfocusedBorderColor = AppColors.ChipBorder,
                        focusedLabelColor    = AppColors.PrimaryDark,
                        cursorColor          = AppColors.Primary
                    )
                )
                if (isError) {
                    Spacer(Modifier.height(4.dp))
                    Text("⚠️ Nama tidak boleh kosong!", fontSize = 12.sp, color = AppColors.Error)
                }

                Spacer(Modifier.height(20.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick  = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape    = RoundedCornerShape(50),
                        colors   = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.PrimaryDark),
                        border   = BorderStroke(1.dp, AppColors.ChipBorder)
                    ) { Text("Batal") }

                    Button(
                        onClick = {
                            if (name.isBlank()) { isError = true; return@Button }
                            onSave(
                                Category(
                                    id        = existingCategory?.id ?: java.util.UUID.randomUUID().toString(),
                                    name      = name.trim(),
                                    isDefault = false
                                )
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape    = RoundedCornerShape(50),
                        colors   = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
                    ) {
                        Text(if (isEdit) "Update" else "Simpan", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
//  CONFIRM DELETE KATEGORI
// ═══════════════════════════════════════════════════════════════════
@Composable
fun ConfirmDeleteCategoryDialog(
    category: Category,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(Icons.Rounded.Delete, contentDescription = null, tint = AppColors.Error)
        },
        title = {
            Text("Hapus Kategori?", fontWeight = FontWeight.Bold, color = AppColors.OnBackground)
        },
        text = {
            Text(
                "Kategori \"${category.name}\" akan dihapus. Rencana dalam kategori ini akan menjadi tanpa kategori.",
                fontSize = 14.sp,
                color    = AppColors.TextSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors  = ButtonDefaults.buttonColors(containerColor = AppColors.Error)
            ) { Text("Hapus", color = Color.White) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = AppColors.Primary)
            }
        },
        containerColor = Color.White,
        shape          = RoundedCornerShape(20.dp)
    )
}