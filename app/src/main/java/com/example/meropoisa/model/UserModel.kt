package com.example.meropoisa.model

data class UserModel(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val username: String = "",
    val imageUrl: String = ""
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "name" to name,
            "email" to email,
            "username" to username,
            "imageUrl" to imageUrl
        )
    }
}
