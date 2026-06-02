package com.example.libraryotomation.data.repository

import androidx.lifecycle.LiveData
import com.example.libraryotomation.data.database.BookDao
import com.example.libraryotomation.data.model.Book

class BookRepository(private val bookDao: BookDao) {

    val allBooks: LiveData<List<Book>> = bookDao.getAllBooks()
    val availableBooks: LiveData<List<Book>> = bookDao.getAvailableBooks()
    val totalBookCount: LiveData<Int> = bookDao.getTotalBookCount()

    fun searchBooks(query: String, category: String = ""): LiveData<List<Book>> =
        bookDao.searchBooks(query, category)

    suspend fun getBookById(id: Int): Book? = bookDao.getBookById(id)

    suspend fun insertBook(book: Book): Long = bookDao.insertBook(book)

    suspend fun updateBook(book: Book) = bookDao.updateBook(book)

    suspend fun deleteBook(book: Book) = bookDao.deleteBook(book)

    suspend fun decreaseAvailableCopies(bookId: Int) = bookDao.decreaseAvailableCopies(bookId)

    suspend fun increaseAvailableCopies(bookId: Int) = bookDao.increaseAvailableCopies(bookId)
}
