package com.verdia.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.verdia.app.domain.model.LightNeed

/** Usuario registrado. El email es único y la contraseña se guarda con hash + sal. */
@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val passwordHash: String,
    val salt: String,
    val createdAt: Long = System.currentTimeMillis()
)

/** Catálogo de plantas (datos semilla insertados la primera vez). */
@Entity(tableName = "plants")
data class PlantEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val scientificName: String,
    val category: String,
    val emoji: String,
    val description: String,
    val light: LightNeed,
    val wateringDays: Int,
    val difficulty: Int,
    val temperature: String,
    val petFriendly: Boolean
)

/** Relación N:M usuario–planta: las plantas que cada usuario tiene en su jardín. */
@Entity(
    tableName = "garden",
    primaryKeys = ["userId", "plantId"],
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class, parentColumns = ["id"], childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PlantEntity::class, parentColumns = ["id"], childColumns = ["plantId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("plantId")]
)
data class GardenEntity(
    val userId: Long,
    val plantId: Long,
    val photoPath: String? = null,
    val addedAt: Long = System.currentTimeMillis()
)

/** Historial de riegos: un registro cada vez que el usuario riega una planta. */
@Entity(
    tableName = "waterings",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class, parentColumns = ["id"], childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PlantEntity::class, parentColumns = ["id"], childColumns = ["plantId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId"), Index("plantId")]
)
data class WateringEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val plantId: Long,
    val timestamp: Long = System.currentTimeMillis()
)

/** Resultado de la consulta JOIN jardín + catálogo + último riego. */
data class GardenRow(
    val id: Long,
    val name: String,
    val scientificName: String,
    val category: String,
    val emoji: String,
    val description: String,
    val light: LightNeed,
    val wateringDays: Int,
    val difficulty: Int,
    val temperature: String,
    val petFriendly: Boolean,
    val photoPath: String?,
    val addedAt: Long,
    val lastWatered: Long?
)
