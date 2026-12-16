package com.verdia.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.verdia.app.data.local.entity.GardenEntity
import com.verdia.app.data.local.entity.GardenRow
import com.verdia.app.data.local.entity.PlantEntity
import com.verdia.app.data.local.entity.UserEntity
import com.verdia.app.data.local.entity.WateringEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    /** Lanza SQLiteConstraintException si el email ya existe (índice único). */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id")
    fun observeById(id: Long): Flow<UserEntity?>

    @Query("UPDATE users SET name = :name WHERE id = :id")
    suspend fun updateName(id: Long, name: String)

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface PlantDao {
    @Query("SELECT * FROM plants ORDER BY name")
    fun observeAll(): Flow<List<PlantEntity>>

    @Query("SELECT * FROM plants WHERE id = :id")
    fun observeById(id: Long): Flow<PlantEntity?>

    @Query("SELECT COUNT(*) FROM plants")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(plants: List<PlantEntity>)
}

@Dao
interface GardenDao {
    @Query("SELECT plantId FROM garden WHERE userId = :userId")
    fun observeGardenIds(userId: Long): Flow<List<Long>>

    @Query("SELECT * FROM garden WHERE userId = :userId AND plantId = :plantId")
    fun observeEntry(userId: Long, plantId: Long): Flow<GardenEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: GardenEntity)

    @Delete
    suspend fun delete(entry: GardenEntity)

    @Query("UPDATE garden SET photoPath = :path WHERE userId = :userId AND plantId = :plantId")
    suspend fun updatePhoto(userId: Long, plantId: Long, path: String?)

    /** JOIN entre jardín, catálogo y riegos para mostrar el estado de cada planta. */
    @Query(
        """
        SELECT p.*, g.photoPath AS photoPath, g.addedAt AS addedAt,
               (SELECT MAX(w.timestamp) FROM waterings w
                 WHERE w.userId = g.userId AND w.plantId = g.plantId) AS lastWatered
        FROM garden g INNER JOIN plants p ON p.id = g.plantId
        WHERE g.userId = :userId
        ORDER BY g.addedAt DESC
        """
    )
    fun observeGarden(userId: Long): Flow<List<GardenRow>>
}

@Dao
interface WateringDao {
    @Insert
    suspend fun insert(watering: WateringEntity): Long

    @Query("SELECT * FROM waterings WHERE userId = :userId AND plantId = :plantId ORDER BY timestamp DESC")
    fun observeForPlant(userId: Long, plantId: Long): Flow<List<WateringEntity>>

    @Query("SELECT * FROM waterings WHERE userId = :userId AND timestamp >= :since ORDER BY timestamp")
    fun observeSince(userId: Long, since: Long): Flow<List<WateringEntity>>

    @Query("SELECT COUNT(*) FROM waterings WHERE userId = :userId")
    fun observeCount(userId: Long): Flow<Int>
}
