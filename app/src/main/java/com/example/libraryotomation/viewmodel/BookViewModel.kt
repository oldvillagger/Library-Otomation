package com.example.libraryotomation.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.libraryotomation.data.database.AppDatabase
import com.example.libraryotomation.data.model.Book
import com.example.libraryotomation.data.repository.BookRepository
import kotlinx.coroutines.launch

class BookViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BookRepository
    val allBooks: LiveData<List<Book>>
    val availableBooks: LiveData<List<Book>>
    val totalBookCount: LiveData<Int>

    private val _searchQuery = MutableLiveData("")
    private val _selectedCategory = MutableLiveData("")

    val filteredBooks: LiveData<List<Book>> = MediatorLiveData<List<Book>>().apply {
        fun update() {
            val query = _searchQuery.value ?: ""
            val category = _selectedCategory.value ?: ""
            removeSource(repository.searchBooks("", ""))
            addSource(repository.searchBooks(query, category)) { books ->
                value = books
            }
        }
        addSource(_searchQuery) { update() }
        addSource(_selectedCategory) { update() }
        update()
    }

    init {
        val db = AppDatabase.getDatabase(application)
        repository = BookRepository(db.bookDao())
        allBooks = repository.allBooks
        availableBooks = repository.availableBooks
        totalBookCount = repository.totalBookCount
    }

    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setCategory(category: String) { _selectedCategory.value = category }

    suspend fun getBookById(id: Int): Book? = repository.getBookById(id)

    fun insertBook(book: Book) = viewModelScope.launch { repository.insertBook(book) }

    fun updateBook(book: Book) = viewModelScope.launch { repository.updateBook(book) }

    fun deleteBook(book: Book) = viewModelScope.launch { repository.deleteBook(book) }

    fun decreaseCopies(bookId: Int) = viewModelScope.launch { repository.decreaseAvailableCopies(bookId) }

    fun increaseCopies(bookId: Int) = viewModelScope.launch { repository.increaseAvailableCopies(bookId) }
}
