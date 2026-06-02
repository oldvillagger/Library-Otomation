package com.example.libraryotomation.data.repository

import androidx.lifecycle.LiveData
import com.example.libraryotomation.data.database.UserDao
import com.example.libraryotomation.data.model.User

class UserRepository(private val userDao: UserDao) {

    val allMembers: LiveData<List<User>> = userDao.getAllMembers()
    val memberCount: LiveData<Int> = userDao.getMemberCount()

    fun searchMembers(query: String): LiveData<List<User>> = userDao.searchMembers(query)

    suspend fun getUserById(id: Int): User? = userDao.getUserById(id)

    suspend fun getUserByEmail(email: String): User? = userDao.getUserByEmail(email)

    suspend fun login(emailOrName: String, hash: String): User? = userDao.login(emailOrName, hash)

    suspend fun insertUser(user: User): Long = userDao.insertUser(user)

    suspend fun updateUser(user: User) = userDao.updateUser(user)

    suspend fun deleteUser(user: User) = userDao.deleteUser(user)
}
