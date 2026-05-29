package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "progress_logs",
    foreignKeys = [
        ForeignKey(
            entity = Goal::class,
            parentColumns = ["id"],
            childColumns = ["goalId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["goalId"])]
)
data class ProgressLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val goalId: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val valueAdded: Float,
    val note: String = ""
)
