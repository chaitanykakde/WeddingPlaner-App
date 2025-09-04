package com.chaitany.wedplanworld.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "guests")
data class GuestEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val email: String = "",
    val phone: String = "",
    val rsvpStatus: String = "Pending", // Pending, Accepted, Declined
    val category: String = "General", // Family, Friends, Colleagues, etc.
    val plusOne: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
