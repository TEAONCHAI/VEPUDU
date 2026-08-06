package com.example.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: String, // e.g., "Customer", "Rider", "Partner"
    val profilePictureUri: String? = null,
    val addresses: List<String> = emptyList()
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val role: String,
    val profilePictureUri: String? = null,
    val addresses: List<String> = emptyList()
)

fun UserEntity.toDomain() = User(id, name, email, role, profilePictureUri, addresses)
fun User.toEntity() = UserEntity(id, name, email, role, profilePictureUri, addresses)
