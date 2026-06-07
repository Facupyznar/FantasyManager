package com.example.fantasy.data.repository

import androidx.room.withTransaction
import com.example.fantasy.data.local.AppDatabase
import com.example.fantasy.data.local.UserDao
import com.example.fantasy.data.local.UserEntity
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted

@Singleton
@OptIn(ExperimentalCoroutinesApi::class)
class AuthRepository @Inject constructor(
    private val appDatabase: AppDatabase,
    private val userDao: UserDao
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeUserId = MutableStateFlow<Long?>(null)

    val activeUser: StateFlow<UserEntity?> = activeUserId
        .flatMapLatest { userId ->
            if (userId == null) {
                flowOf(null)
            } else {
                userDao.observeUserById(userId)
            }
        }
        .stateIn(scope, SharingStarted.Eagerly, null)

    fun observeUsers(): Flow<List<UserEntity>> = userDao.observeAllUsers()

    suspend fun login(name: String, password: String): UserEntity? {
        val user = userDao.getUserByCredentials(
            name = name.trim(),
            password = password.trim()
        )
        if (user != null) {
            registerSuccessfulLogin(user.id)
        } else {
            activeUserId.value = null
        }
        return user
    }

    suspend fun loginWithLastUser(): UserEntity? {
        val user = userDao.getLastLoggedInUser() ?: return null
        registerSuccessfulLogin(user.id)
        return userDao.getUserById(user.id) ?: user
    }

    suspend fun createUser(name: String, password: String): UserEntity {
        val cleanName = name.trim()
        val cleanPassword = password.trim()
        val existingUser = userDao.getUserByName(cleanName)
        if (existingUser != null) {
            throw IllegalArgumentException("User already exists")
        }

        val userId = userDao.insertUser(
            UserEntity(
                name = cleanName,
                password = cleanPassword,
                totalPoints = 0,
                lastLoginAt = currentTimestamp()
            )
        )
        val createdUser = UserEntity(
            id = userId,
            name = cleanName,
            password = cleanPassword,
            totalPoints = 0,
            lastLoginAt = currentTimestamp()
        )
        registerSuccessfulLogin(createdUser.id)
        return createdUser
    }

    suspend fun loginWithGoogle(email: String, displayName: String): UserEntity {
        val key = email.trim().ifBlank { displayName.trim() }
        val existing = userDao.getUserByName(key)
        val user = existing ?: userDao.getUserById(
            userDao.insertUser(
                UserEntity(
                    name = key,
                    password = GOOGLE_SENTINEL,
                    totalPoints = 0,
                    lastLoginAt = currentTimestamp()
                )
            )
        )!!
        registerSuccessfulLogin(user.id)
        return user
    }

    suspend fun hasLastLoggedInUser(): Boolean = userDao.getLastLoggedInUser() != null

    private suspend fun registerSuccessfulLogin(userId: Long) {
        appDatabase.withTransaction {
            userDao.updateLastLoginAt(userId, currentTimestamp())
            activeUserId.value = userId
        }
    }

    private fun currentTimestamp(): Long = System.currentTimeMillis()

    suspend fun getAllUsers(): List<UserEntity> = userDao.getAllUsers()

    fun logout() {
        activeUserId.value = null
    }

    companion object {
        private const val GOOGLE_SENTINEL = "__google__"
    }
}
