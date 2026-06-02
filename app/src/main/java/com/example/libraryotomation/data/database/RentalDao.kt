package com.example.libraryotomation.data.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.libraryotomation.data.model.Rental
import com.example.libraryotomation.data.model.RentalWithDetails

@Dao
interface RentalDao {

    @Transaction
    @Query("SELECT * FROM rentals ORDER BY startDate DESC")
    fun getAllRentalsWithDetails(): LiveData<List<RentalWithDetails>>

    @Transaction
    @Query("SELECT * FROM rentals WHERE status = :status ORDER BY dueDate ASC")
    fun getRentalsByStatus(status: String): LiveData<List<RentalWithDetails>>

    @Transaction
    @Query("SELECT * FROM rentals WHERE userId = :userId ORDER BY startDate DESC")
    fun getRentalsByUser(userId: Int): LiveData<List<RentalWithDetails>>

    @Query("SELECT COUNT(*) FROM rentals WHERE status = 'active'")
    fun getActiveRentalCount(): LiveData<Int>

    @Query("SELECT COUNT(*) FROM rentals WHERE status = 'overdue'")
    fun getOverdueRentalCount(): LiveData<Int>

    @Query("SELECT * FROM rentals WHERE id = :id")
    suspend fun getRentalById(id: Int): Rental?

    @Transaction
    @Query("""
        SELECT * FROM rentals 
        WHERE (:status = '' OR status = :status)
        ORDER BY 
            CASE WHEN status = 'overdue' THEN 0
                 WHEN status = 'active' THEN 1
                 ELSE 2 END,
            dueDate ASC
    """)
    fun getFilteredRentals(status: String): LiveData<List<RentalWithDetails>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRental(rental: Rental): Long

    @Update
    suspend fun updateRental(rental: Rental)

    @Delete
    suspend fun deleteRental(rental: Rental)

    @Query("UPDATE rentals SET status = 'overdue' WHERE status = 'active' AND dueDate < :currentTime")
    suspend fun updateOverdueRentals(currentTime: Long)
}
