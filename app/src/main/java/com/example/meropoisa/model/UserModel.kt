package com.example.meropoisa.model

data class UserModel(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val username: String = "",
    val imageUrl: String = ""
) {
    fun toMap(): Map<String, Any?> {
        val map = mutableMapOf<String, Any?>()
        if (id.isNotEmpty()) map["id"] = id
        if (name.isNotEmpty()) map["name"] = name
        if (email.isNotEmpty()) map["email"] = email
        if (username.isNotEmpty()) map["username"] = username
        if (imageUrl.isNotEmpty()) map["imageUrl"] = imageUrl
        return map
    }
}
