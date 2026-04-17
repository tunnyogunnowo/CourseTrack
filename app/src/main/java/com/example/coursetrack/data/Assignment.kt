package com.example.coursetrack.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "assignments",
    foreignKeys = [ForeignKey(
        entity = Course::class,
        parentColumns = ["courseId"],
        childColumns = ["courseOwnerId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class Assignment(
    @PrimaryKey(autoGenerate = true) val assignmentId: Int = 0,
    val title: String,
    val dueDate: String,
    val description: String,
    val isCompleted: Boolean = false,
    val courseOwnerId: Int
)
