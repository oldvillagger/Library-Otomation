package com.example.libraryotomation.data.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.libraryotomation.data.model.Book

@Dao
interface BookDao {

    @Query("SELECT * FROM books ORDER BY title ASC")
    fun getAllBooks(): LiveData<List<Book>>

    @Query("SELECT * FROM books WHERE id = :id")
    suspend fun getBookById(id: Int): Book?

    @Query("""
        SELECT * FROM books 
        WHERE (:query = '' OR title LIKE '%' || :query || '%' OR author LIKE '%' || :query || '%' OR isbn LIKE '%' || :query || '%')
        AND (:category = '' OR category = :category)
        ORDER BY title ASC
    """)
    fun searchBooks(query: String, category: String): LiveData<List<Book>>

    @Query("SELECT * FROM books WHERE availableCopies > 0 ORDER BY title ASC")
    fun getAvailableBooks(): LiveData<List<Book>>

    @Query("SELECT COUNT(*) FROM books")
    fun getTotalBookCount(): LiveData<Int>

    @Query("SELECT COUNT(*) FROM books WHERE availableCopies = 0")
    fun getUnavailableBookCount(): LiveData<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: Book): Long

    @Update
    suspend fun updateBook(book: Book)

    @Delete
    suspend fun deleteBook(book: Book)

    @Query("UPDATE books SET availableCopies = availableCopies - 1 WHERE id = :bookId AND availableCopies > 0")
    suspend fun decreaseAvailableCopies(bookId: Int)

    @Query("UPDATE books SET availableCopies = availableCopies + 1 WHERE id = :bookId AND availableCopies < totalCopies")
    suspend fun increaseAvailableCopies(bookId: Int)
}
