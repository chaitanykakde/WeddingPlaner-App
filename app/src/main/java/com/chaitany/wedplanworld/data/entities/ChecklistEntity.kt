package com.chaitany.wedplanworld.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "checklist_items")
data class ChecklistEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val isCompleted: Boolean = false,
    val priority: String = "Medium", // High, Medium, Low
    val category: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
