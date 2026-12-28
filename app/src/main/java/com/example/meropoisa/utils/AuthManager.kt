package com.example.meropoisa.utils

import android.content.Context
import android.widget.Toast
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.example.meropoisa.R
import com.example.meropoisa.model.UserModel
import com.example.meropoisa.repo.UserRepoImpl
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

object AuthManager {
    private val userRepo = UserRepoImpl()

    fun isUserLoggedIn(): Boolean = userRepo.isUserLoggedIn()

    fun saveUserToDatabase(uid: String, name: String, email: String) {
        val model = UserModel(
            id = uid,
            name = name,
            email = email
        )
        userRepo.addUserToDatabase(uid, model) { _, _ -> }
    }

    fun loginUser(
        context: Context,
        email: String,
        pass: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (email.isBlank() || pass.isBlank()) {
            onError("Please fill in all fields")
            return
        }
        userRepo.login(email, pass) { success, message ->
            if (success) onSuccess() else onError(message)
        }
    }

    fun registerUser(
        context: Context,
        name: String,
        email: String,
        pass: String,
        confirmPass: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (name.isBlank() || email.isBlank() || pass.isBlank() || confirmPass.isBlank()) {
            onError("Please fill in all fields")
            return
        }
        if (pass != confirmPass) {
            onError("Passwords do not match")
            return
        }
        if (pass.length < 6) {
            onError("Password must be at least 6 characters")
            return
        }
        userRepo.register(email, pass) { success, message, userId ->
            if (success) {
                val model = UserModel(
                    id = userId,
                    name = name.trim(),
                    email = email.trim()
                )
                userRepo.addUserToDatabase(userId, model) { dbSuccess, dbMessage ->
                    if (dbSuccess) onSuccess() else onError(dbMessage)
                }
            } else {
                onError(message)
            }
        }
    }

    fun signInWithGoogle(
        context: Context,
        scope: CoroutineScope,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        scope.launch {
            try {
                val credentialManager = CredentialManager.create(context)
                val webClientId = try {
                    context.getString(R.string.default_web_client_id)
                } catch (e: Exception) {
                    "YOUR_WEB_CLIENT_ID"
                }

                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(context = context, request = request)
                val credential = result.credential
                if (credential is GoogleIdTokenCredential) {
                    val idToken = credential.idToken
                    val authCredential = GoogleAuthProvider.getCredential(idToken, null)
                    FirebaseAuth.getInstance().signInWithCredential(authCredential)
                        .addOnSuccessListener { authResult ->
                            val user = authResult.user
                            if (user != null) {
                                val model = UserModel(
                                    id = user.uid,
                                    name = user.displayName ?: "User",
                                    email = user.email ?: ""
                                )
                                userRepo.addUserToDatabase(user.uid, model) { dbSuccess, dbMessage ->
                                    if (dbSuccess) {
                                        onSuccess()
                                    } else {
                                        onError(dbMessage)
                                    }
                                }
                            } else {
                                onSuccess()
                            }
                        }
                        .addOnFailureListener { e ->
                            onError(e.localizedMessage ?: "Google Auth failed")
                        }
                } else {
                    onError("Invalid credential type")
                }
            } catch (e: GetCredentialException) {
                onError(e.localizedMessage ?: "Google sign-in canceled")
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Sign-in error")
            }
        }
    }
}
