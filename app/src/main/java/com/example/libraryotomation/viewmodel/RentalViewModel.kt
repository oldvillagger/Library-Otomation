package com.example.libraryotomation.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.libraryotomation.data.database.AppDatabase
import com.example.libraryotomation.data.model.Rental
import com.example.libraryotomation.data.model.RentalWithDetails
import com.example.libraryotomation.data.repository.RentalRepository
import kotlinx.coroutines.launch

class RentalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RentalRepository
    val allRentals: LiveData<List<RentalWithDetails>>
    val activeRentalCount: LiveData<Int>
    val overdueRentalCount: LiveData<Int>

    private val _statusFilter = MutableLiveData("")
    val filteredRentals: LiveData<List<RentalWithDetails>> = _statusFilter.switchMap { status ->
        repository.getFilteredRentals(status)
    }

    private val _operationResult = MutableLiveData<String?>()
    val operationResult: LiveData<String?> get() = _operationResult

    init {
        val db = AppDatabase.getDatabase(application)
        repository = RentalRepository(db.rentalDao())
        allRentals = repository.allRentals
        activeRentalCount = repository.activeRentalCount
        overdueRentalCount = repository.overdueRentalCount
        updateOverdueStatuses()
    }

    fun setStatusFilter(status: String) { _statusFilter.value = status }

    fun getRentalsByUser(userId: Int): LiveData<List<RentalWithDetails>> =
        repository.getRentalsByUser(userId)

    fun createRental(bookId: Int, userId: Int, startDate: Long, dueDate: Long, notes: String) =
        viewModelScope.launch {
            repository.insertRental(
                Rental(
                    bookId = bookId,
                    userId = userId,
                    startDate = startDate,
                    dueDate = dueDate,
                    notes = notes,
                    status = "active"
                )
            )
            _operationResult.postValue("Kiralama başarıyla oluşturuldu!")
        }

    fun returnBook(rental: Rental) = viewModelScope.launch {
        val updated = rental.copy(
            returnDate = System.currentTimeMillis(),
            status = "returned"
        )
        repository.updateRental(updated)
        _operationResult.postValue("Kitap başarıyla iade edildi!")
    }

    fun deleteRental(rental: Rental) = viewModelScope.launch { repository.deleteRental(rental) }

    private fun updateOverdueStatuses() = viewModelScope.launch {
        repository.updateOverdueRentals()
    }

    fun clearOperationResult() { _operationResult.value = null }
}
