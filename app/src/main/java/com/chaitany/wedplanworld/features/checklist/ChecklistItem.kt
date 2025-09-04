package com.chaitany.wedplanworld.features.checklist

data class ChecklistItem(
    val id: String = "",
    val title: String = "",
    val isCompleted: Boolean = false,
    val priority: String = "Medium",
    val category: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
