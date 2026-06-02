package com.example.libraryotomation.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val email: String,
    val phone: String = "",
    val nationalId: String = "",
    val passwordHash: String,
    val role: String = "user", // "admin" veya "user"
    val registrationDate: Long = System.currentTimeMillis()
)
