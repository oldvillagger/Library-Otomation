package com.example.libraryotomation.data.model

import androidx.room.Embedded
import androidx.room.Relation

data class RentalWithDetails(
    @Embedded
    val rental: Rental,

    @Relation(
        parentColumn = "bookId",
        entityColumn = "id"
    )
    val book: Book,

    @Relation(
        parentColumn = "userId",
        entityColumn = "id"
    )
    val user: User
)
