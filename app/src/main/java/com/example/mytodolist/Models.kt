package com.example.mytodolist

import java.util.UUID

/**
 * Representasi satu task/tugas.
 */
data class Task(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val date: String = "",
    val time: String = "",
    val isCompleted: Boolean = false,
    val categoryId: String = ""
)

/**
 * Representasi satu kategori.
 */
data class Category(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val isDefault: Boolean = false
)

/** Halaman aktif di Bottom Navigation */
enum class Screen {
    HOME, CALENDAR, PROFILE
}

/** Kategori default bawaan aplikasi */
val defaultCategories = mutableListOf(
    Category(id = "cat_semua",     name = "Semua",       isDefault = true),
    Category(id = "cat_tugas",   name = "Tugas",     isDefault = false),
    Category(id = "cat_pribadi",  name = "Pribadi",    isDefault = false),
    Category(id = "cat_wishlist",     name = "Wishlist", isDefault = false)
)