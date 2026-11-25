package com.example.mozakerati.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val summary: String,
    val body: String,
    val category: String,
    val pinned: Boolean,
    val tag: String,
    val pages: Int,
    val createdAt: Long,
    val questionsJson: String
)
