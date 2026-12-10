package com.example.sleeptrack.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val nickname: String,
    val avatarId: Int = 0,
    val pinHash: String,
    val salt: String,
    val targetBedtime: String = "22:30",
    val targetWake: String = "06:00",
    val initialStyle: String = "Penjelajah Malam",
    val createdAt: Long = System.currentTimeMillis()
)