package com.example.meropoisa.repo

import com.example.meropoisa.model.UserModel
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class UserRepoImpl : UserRepo {

    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    val database: FirebaseDatabase by lazy { FirebaseDatabase.getInstance() }
    val ref: DatabaseReference by lazy { database.getReference("users") }

    override fun login(
        email: String,
        password: String,
        callback: (Boolean, String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email.trim(), password.trim())
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "Login successfully")
                } else {
                    callback(false, it.exception?.localizedMessage ?: "Login failed")
                }
            }
    }

    override fun register(
        email: String,
        password: String,
        callback: (Boolean, String, String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email.trim(), password.trim())
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "Registered successfully", auth.currentUser?.uid.orEmpty())
                } else {
                    callback(false, it.exception?.localizedMessage ?: "Registration failed", "")
                }
            }
    }

    override fun forgotPassword(
        email: String,
        callback: (Boolean, String) -> Unit
    ) {
        val trimmedEmail = email.trim()
        auth.sendPasswordResetEmail(trimmedEmail).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Email sent to $trimmedEmail")
            } else {
                callback(false, it.exception?.localizedMessage ?: "Failed to send reset email")
            }
        }
    }

    override fun addUserToDatabase(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).setValue(model)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "User added successfully")
                } else {
                    callback(false, it.exception?.localizedMessage ?: "Failed to save user")
                }
            }
    }

    override fun editProfile(
        userId: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(userId).updateChildren(model.toMap())
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "Profile updated successfully")
                } else {
                    callback(false, it.exception?.localizedMessage ?: "Failed to update profile")
                }
            }
    }

    override fun deleteUser(
        userId: String,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(userId).removeValue().addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "User deleted successfully")
            } else {
                callback(false, it.exception?.localizedMessage ?: "Failed to delete user")
            }
        }
    }

    override fun getUserById(
        id: String,
        callback: (Boolean, String, UserModel?) -> Unit
    ) {
        ref.child(id).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val user = snapshot.getValue(UserModel::class.java)
                    if (user != null) {
                        callback(true, "Data fetched", user)
                    } else {
                        callback(false, "Failed to parse user data", null)
                    }
                } else {
                    callback(false, "User not found", null)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }

    override fun getAllUser(callback: (Boolean, String, List<UserModel>?) -> Unit) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val allUsersList = mutableListOf<UserModel>()
                    for (data in snapshot.children) {
                        val user = data.getValue(UserModel::class.java)
                        if (user != null) {
                            allUsersList.add(user)
                        }
                    }
                    callback(true, "Data fetched", allUsersList)
                } else {
                    callback(true, "No users found", emptyList())
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }

    override fun logout(callback: (Boolean, String) -> Unit) {
        try {
            auth.signOut()
            callback(true, "Logout successful")
        } catch (e: Exception) {
            callback(false, e.localizedMessage ?: "Logout failed")
        }
    }

    override fun isUserLoggedIn(): Boolean {
        return try {
            auth.currentUser != null
        } catch (e: Exception) {
            false
        }
    }

    override fun getCurrentUserId(): String? {
        return try {
            auth.currentUser?.uid
        } catch (e: Exception) {
            null
        }
    }

    override fun checkUsernameUnique(
        username: String,
        currentUserId: String,
        callback: (Boolean) -> Unit
    ) {
        val cleanUsername = username.trim().lowercase().removePrefix("@")
        if (cleanUsername.isBlank()) {
            callback(false)
            return
        }
        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) {
                    callback(true)
                    return
                }
                var isUnique = true
                for (child in snapshot.children) {
                    val userKey = child.key
                    val existingUsername = child.child("username").getValue(String::class.java)?.trim()?.lowercase()?.removePrefix("@")
                    if (existingUsername == cleanUsername && userKey != currentUserId) {
                        isUnique = false
                        break
                    }
                }
                callback(isUnique)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false)
            }
        })
    }

    override fun updatePassword(
        currentPass: String,
        newPass: String,
        callback: (Boolean, String) -> Unit
    ) {
        val currentUser = auth.currentUser
        val email = currentUser?.email
        if (currentUser == null || email.isNullOrEmpty()) {
            callback(false, "User not authenticated")
            return
        }
        val credential = EmailAuthProvider.getCredential(email, currentPass)
        currentUser.reauthenticate(credential).addOnCompleteListener { reauthTask ->
            if (reauthTask.isSuccessful) {
                currentUser.updatePassword(newPass).addOnCompleteListener { updateTask ->
                    if (updateTask.isSuccessful) {
                        callback(true, "Password updated successfully")
                    } else {
                        callback(false, updateTask.exception?.localizedMessage ?: "Failed to update password")
                    }
                }
            } else {
                callback(false, reauthTask.exception?.localizedMessage ?: "Incorrect current password")
            }
        }
    }
}
