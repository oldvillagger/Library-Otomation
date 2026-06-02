package com.example.libraryotomation.data.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.libraryotomation.data.model.User

@Dao
interface UserDao {

    @Query("SELECT * FROM users WHERE role = 'user' ORDER BY name ASC")
    fun getAllMembers(): LiveData<List<User>>

    @Query("SELECT * FROM users ORDER BY name ASC")
    fun getAllUsers(): LiveData<List<User>>

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: Int): User?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE (email = :emailOrName OR name = :emailOrName) AND passwordHash = :hash LIMIT 1")
    suspend fun login(emailOrName: String, hash: String): User?

    @Query("SELECT COUNT(*) FROM users WHERE role = 'user'")
    fun getMemberCount(): LiveData<Int>

    @Query("""
        SELECT * FROM users 
        WHERE role = 'user' AND (:query = '' OR name LIKE '%' || :query || '%' OR email LIKE '%' || :query || '%' OR phone LIKE '%' || :query || '%')
        ORDER BY name ASC
    """)
    fun searchMembers(query: String): LiveData<List<User>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)
}
