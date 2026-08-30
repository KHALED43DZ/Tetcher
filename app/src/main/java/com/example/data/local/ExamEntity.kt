package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subject: String,
    val levelGrade: String,
    val totalScore: Float,
    val questionsCount: Int,
    val jsonContent: String,
    val createdAt: Long,
    val updatedAt: Long,
    val isTemplate: Boolean = false
)
