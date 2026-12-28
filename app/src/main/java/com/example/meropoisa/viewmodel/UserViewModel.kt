package com.example.meropoisa.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.meropoisa.model.UserModel
import com.example.meropoisa.repo.UserRepo

class UserViewModel(val userRepo: UserRepo) : ViewModel() {

    private val _loading = MutableLiveData<Boolean>()
    val loading: MutableLiveData<Boolean> get() = _loading

    private val _users = MutableLiveData<UserModel?>()
    val users: MutableLiveData<UserModel?> get() = _users

    private val _allUsers = MutableLiveData<List<UserModel>?>()
    val allUser: MutableLiveData<List<UserModel>?> get() = _allUsers

    fun login(email: String, password: String, callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        userRepo.login(email, password) { success, msg ->
            _loading.postValue(false)
            callback(success, msg)
        }
    }

    fun register(email: String, password: String, callback: (Boolean, String, String) -> Unit) {
        _loading.postValue(true)
        userRepo.register(email, password) { success, msg, userID ->
            _loading.postValue(false)
            callback(success, msg, userID)
        }
    }

    fun forgotPassword(email: String, callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        userRepo.forgotPassword(email) { success, msg ->
            _loading.postValue(false)
            callback(success, msg)
        }
    }

    fun addUserToDatabase(id: String, model: UserModel, callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        userRepo.addUserToDatabase(id, model) { success, msg ->
            _loading.postValue(false)
            callback(success, msg)
        }
    }

    fun editProfile(userId: String, model: UserModel, callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        userRepo.editProfile(userId, model) { success, msg ->
            _loading.postValue(false)
            callback(success, msg)
        }
    }

    fun deleteUser(userId: String, callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        userRepo.deleteUser(userId) { success, msg ->
            _loading.postValue(false)
            callback(success, msg)
        }
    }

    fun getUserById(id: String) {
        _loading.postValue(true)
        userRepo.getUserById(id) { _, _, user ->
            _loading.postValue(false)
            _users.postValue(user)
        }
    }

    fun getAllUser() {
        _loading.postValue(true)
        userRepo.getAllUser { _, _, user ->
            _loading.postValue(false)
            _allUsers.postValue(user)
        }
    }

    fun checkUsernameUnique(username: String, currentUserId: String, callback: (Boolean) -> Unit) {
        userRepo.checkUsernameUnique(username, currentUserId, callback)
    }

    fun updatePassword(currentPass: String, newPass: String, callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        userRepo.updatePassword(currentPass, newPass) { success, msg ->
            _loading.postValue(false)
            callback(success, msg)
        }
    }

    fun logout(callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        userRepo.logout { success, msg ->
            _loading.postValue(false)
            callback(success, msg)
        }
    }

    fun isUserLoggedIn(): Boolean = userRepo.isUserLoggedIn()

    fun getCurrentUserId(): String? = userRepo.getCurrentUserId()
}
