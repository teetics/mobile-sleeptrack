package com.example.sleeptrack.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sleep_records",
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["profileId"]),
        Index(value = ["profileId", "date"], unique = true)
    ]
)
data class SleepRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val profileId: Long = 1L,
    val date: String,
    val sleepStart: String,
    val wakeUp: String? = null,
    val durationMinutes: Int? = null,
    val quality: String = "",
    val phoneUsage: Boolean = false,
    val reasons: String = "",
    val note: String = "",
    val status: String = "DONE",
    val startedAt: Long = System.currentTimeMillis()
)