package com.example.libraryotomation.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class Book(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val author: String,
    val isbn: String = "",
    val category: String,
    val totalCopies: Int = 1,
    val availableCopies: Int = 1,
    val publishYear: Int = 0,
    val description: String = ""
)
