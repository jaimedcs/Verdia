package com.verdia.app.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.verdia.app.data.local.dao.UserDao
import com.verdia.app.data.local.entity.UserEntity
import com.verdia.app.data.local.toDomain
import com.verdia.app.data.preferences.UserPreferencesDataSource
import com.verdia.app.domain.model.User
import com.verdia.app.util.PasswordHasher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** Errores de autenticación con un mensaje apto para mostrar al usuario. */
class AuthException(message: String) : Exception(message)

/** Contrato de autenticación. La UI depende de la interfaz, no de la implementación. */
interface AuthRepository {
    val sessionUserId: Flow<Long?>
    val currentUser: Flow<User?>
    suspend fun register(name: String, email: String, password: String): Result<User>
    suspend fun login(email: String, password: String): Result<User>
    suspend fun logout()
    suspend fun updateName(userId: Long, name: String)
    suspend fun deleteAccount(userId: Long)
}

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val prefs: UserPreferencesDataSource,
    private val hasher: PasswordHasher
) : AuthRepository {

    override val sessionUserId: Flow<Long?> = prefs.sessionUserId

    @OptIn(ExperimentalCoroutinesApi::class)
    override val currentUser: Flow<User?> = prefs.sessionUserId.flatMapLatest { id ->
        if (id == null) flowOf(null) else userDao.observeById(id).map { it?.toDomain() }
    }

    override suspend fun register(name: String, email: String, password: String): Result<User> {
        val normalizedEmail = email.trim().lowercase()
        if (userDao.findByEmail(normalizedEmail) != null) {
            return Result.failure(AuthException("Ya existe una cuenta con ese email"))
        }
        val salt = hasher.newSalt()
        val entity = UserEntity(
            name = name.trim(),
            email = normalizedEmail,
            passwordHash = hasher.hash(password, salt),
            salt = salt
        )
        return try {
            val id = userDao.insert(entity)
            prefs.setSession(id)
            Result.success(entity.copy(id = id).toDomain())
        } catch (e: SQLiteConstraintException) {
            Result.failure(AuthException("Ya existe una cuenta con ese email"))
        }
    }

    override suspend fun login(email: String, password: String): Result<User> {
        val user = userDao.findByEmail(email.trim().lowercase())
            ?: return Result.failure(AuthException("No existe ninguna cuenta con ese email"))
        if (!hasher.verify(password, user.salt, user.passwordHash)) {
            return Result.failure(AuthException("Contraseña incorrecta"))
        }
        prefs.setSession(user.id)
        return Result.success(user.toDomain())
    }

    override suspend fun logout() = prefs.setSession(null)

    override suspend fun updateName(userId: Long, name: String) = userDao.updateName(userId, name.trim())

    override suspend fun deleteAccount(userId: Long) {
        userDao.deleteById(userId) // el jardín y los riegos se borran en cascada
        prefs.setSession(null)
    }
}
