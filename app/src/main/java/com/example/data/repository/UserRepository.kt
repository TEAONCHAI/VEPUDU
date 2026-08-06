package com.example.data.repository

import com.example.data.local.UserDao
import com.example.domain.model.User
import com.example.domain.model.toDomain
import com.example.domain.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserRepository(private val userDao: UserDao) {
    val users: Flow<List<User>> = userDao.getAllUsers().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun getUserById(id: String): User? {
        return userDao.getUserById(id)?.toDomain()
    }

    suspend fun saveUser(user: User) {
        userDao.insertUser(user.toEntity())
    }

    suspend fun clearAll() {
        userDao.clearAll()
    }
}
