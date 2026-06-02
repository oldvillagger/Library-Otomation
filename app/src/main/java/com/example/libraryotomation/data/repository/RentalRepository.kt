package com.example.libraryotomation.data.repository

import androidx.lifecycle.LiveData
import com.example.libraryotomation.data.database.RentalDao
import com.example.libraryotomation.data.model.Rental
import com.example.libraryotomation.data.model.RentalWithDetails

class RentalRepository(private val rentalDao: RentalDao) {

    val allRentals: LiveData<List<RentalWithDetails>> = rentalDao.getAllRentalsWithDetails()
    val activeRentalCount: LiveData<Int> = rentalDao.getActiveRentalCount()
    val overdueRentalCount: LiveData<Int> = rentalDao.getOverdueRentalCount()

    fun getRentalsByStatus(status: String): LiveData<List<RentalWithDetails>> =
        rentalDao.getRentalsByStatus(status)

    fun getRentalsByUser(userId: Int): LiveData<List<RentalWithDetails>> =
        rentalDao.getRentalsByUser(userId)

    fun getFilteredRentals(status: String): LiveData<List<RentalWithDetails>> =
        rentalDao.getFilteredRentals(status)

    suspend fun getRentalById(id: Int): Rental? = rentalDao.getRentalById(id)

    suspend fun insertRental(rental: Rental): Long = rentalDao.insertRental(rental)

    suspend fun updateRental(rental: Rental) = rentalDao.updateRental(rental)

    suspend fun deleteRental(rental: Rental) = rentalDao.deleteRental(rental)

    suspend fun updateOverdueRentals() = rentalDao.updateOverdueRentals(System.currentTimeMillis())
}
