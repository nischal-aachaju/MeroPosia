package com.example.meropoisa.utils

import android.content.Context
import android.widget.Toast
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.example.meropoisa.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

object AuthManager {
    fun isUserLoggedIn(): Boolean {
        return try {
            FirebaseAuth.getInstance().currentUser != null
        } catch (e: Exception) {
            false
        }
    }

    fun saveUserToDatabase(uid: String, name: String, email: String) {
        try {
            val userMap = mapOf(
                "uid" to uid,
                "name" to name,
                "email" to email
            )
            FirebaseDatabase.getInstance().reference
                .child("users")
                .child(uid)
                .setValue(userMap)
        } catch (e: Exception) {
            e.printStackTrace()
        }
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
        try {
            FirebaseAuth.getInstance().signInWithEmailAndPassword(email.trim(), pass.trim())
                .addOnSuccessListener {
                    onSuccess()
                }
                .addOnFailureListener { e ->
                    onError(e.localizedMessage ?: "Login failed")
                }
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Firebase not initialized")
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
        try {
            FirebaseAuth.getInstance().createUserWithEmailAndPassword(email.trim(), pass.trim())
                .addOnSuccessListener { result ->
                    val uid = result.user?.uid ?: ""
                    if (uid.isNotEmpty()) {
                        saveUserToDatabase(uid, name.trim(), email.trim())
                    }
                    onSuccess()
                }
                .addOnFailureListener { e ->
                    onError(e.localizedMessage ?: "Registration failed")
                }
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Firebase not initialized")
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
                                saveUserToDatabase(
                                    user.uid,
                                    user.displayName ?: "User",
                                    user.email ?: ""
                                )
                            }
                            onSuccess()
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
