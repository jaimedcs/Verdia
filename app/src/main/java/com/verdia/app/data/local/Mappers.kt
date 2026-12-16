package com.verdia.app.data.local

import com.verdia.app.data.local.entity.GardenRow
import com.verdia.app.data.local.entity.PlantEntity
import com.verdia.app.data.local.entity.UserEntity
import com.verdia.app.data.local.entity.WateringEntity
import com.verdia.app.domain.model.GardenPlant
import com.verdia.app.domain.model.Plant
import com.verdia.app.domain.model.User
import com.verdia.app.domain.model.WateringLog

// Conversión entidades Room -> modelos de dominio. La UI nunca ve las entidades.

fun PlantEntity.toDomain() = Plant(
    id = id, name = name, scientificName = scientificName, category = category,
    emoji = emoji, description = description, light = light, wateringDays = wateringDays,
    difficulty = difficulty, temperature = temperature, petFriendly = petFriendly
)

fun UserEntity.toDomain() = User(id = id, name = name, email = email, createdAt = createdAt)

fun WateringEntity.toDomain() = WateringLog(id = id, plantId = plantId, timestamp = timestamp)

fun GardenRow.toDomain() = GardenPlant(
    plant = Plant(
        id = id, name = name, scientificName = scientificName, category = category,
        emoji = emoji, description = description, light = light, wateringDays = wateringDays,
        difficulty = difficulty, temperature = temperature, petFriendly = petFriendly
    ),
    photoPath = photoPath,
    addedAt = addedAt,
    lastWatered = lastWatered
)
