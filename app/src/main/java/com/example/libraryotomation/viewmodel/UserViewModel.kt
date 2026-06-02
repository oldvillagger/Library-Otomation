package com.example.libraryotomation.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.libraryotomation.data.database.AppDatabase
import com.example.libraryotomation.data.model.User
import com.example.libraryotomation.data.repository.UserRepository
import com.example.libraryotomation.utils.HashUtils
import kotlinx.coroutines.launch

class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: UserRepository
    val allMembers: LiveData<List<User>>
    val memberCount: LiveData<Int>

    private val _searchQuery = MutableLiveData("")
    val filteredMembers: LiveData<List<User>> = _searchQuery.switchMap { query ->
        repository.searchMembers(query)
    }

    private val _loginResult = MutableLiveData<User?>()
    val loginResult: LiveData<User?> get() = _loginResult

    private val _registerResult = MutableLiveData<Boolean>()
    val registerResult: LiveData<Boolean> get() = _registerResult

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    init {
        val db = AppDatabase.getDatabase(application)
        repository = UserRepository(db.userDao())
        allMembers = repository.allMembers
        memberCount = repository.memberCount
    }

    fun setSearchQuery(query: String) { _searchQuery.value = query }

    fun login(emailOrName: String, password: String) = viewModelScope.launch {
        val hash = HashUtils.hash(password)
        val user = repository.login(emailOrName, hash)
        _loginResult.postValue(user)
    }

    fun register(name: String, email: String, phone: String, nationalId: String, password: String) =
        viewModelScope.launch {
            val existing = repository.getUserByEmail(email)
            if (existing != null) {
                _errorMessage.postValue("Bu e-posta zaten kayıtlı!")
                _registerResult.postValue(false)
                return@launch
            }
            try {
                repository.insertUser(
                    User(
                        name = name,
                        email = email,
                        phone = phone,
                        nationalId = nationalId,
                        passwordHash = HashUtils.hash(password),
                        role = "user"
                    )
                )
                _registerResult.postValue(true)
            } catch (e: Exception) {
                _errorMessage.postValue("Kayıt sırasında hata: ${e.message}")
                _registerResult.postValue(false)
            }
        }

    fun insertMember(user: User) = viewModelScope.launch { repository.insertUser(user) }

    fun updateMember(user: User) = viewModelScope.launch { repository.updateUser(user) }

    fun deleteMember(user: User) = viewModelScope.launch { repository.deleteUser(user) }

    fun clearLoginResult() { _loginResult.value = null }
    fun clearError() { _errorMessage.value = null }
}
