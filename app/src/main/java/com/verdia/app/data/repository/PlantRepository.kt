package com.verdia.app.data.repository

import com.verdia.app.data.local.SeedData
import com.verdia.app.data.local.dao.GardenDao
import com.verdia.app.data.local.dao.PlantDao
import com.verdia.app.data.local.dao.WateringDao
import com.verdia.app.data.local.entity.GardenEntity
import com.verdia.app.data.local.entity.WateringEntity
import com.verdia.app.data.local.toDomain
import com.verdia.app.domain.model.GardenPlant
import com.verdia.app.domain.model.Plant
import com.verdia.app.domain.model.WateringLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

interface PlantRepository {
    fun plants(): Flow<List<Plant>>
    fun plant(id: Long): Flow<Plant?>
    fun gardenIds(userId: Long): Flow<Set<Long>>
    fun garden(userId: Long): Flow<List<GardenPlant>>
    fun gardenPhoto(userId: Long, plantId: Long): Flow<String?>
    fun isInGarden(userId: Long, plantId: Long): Flow<Boolean>
    suspend fun toggleGarden(userId: Long, plantId: Long)
    suspend fun setPhoto(userId: Long, plantId: Long, path: String?)
    suspend fun water(userId: Long, plantId: Long)
    fun waterings(userId: Long, plantId: Long): Flow<List<WateringLog>>
    fun wateringsSince(userId: Long, since: Long): Flow<List<WateringLog>>
    fun wateringCount(userId: Long): Flow<Int>
    suspend fun ensureSeeded()
}

@Singleton
class PlantRepositoryImpl @Inject constructor(
    private val plantDao: PlantDao,
    private val gardenDao: GardenDao,
    private val wateringDao: WateringDao
) : PlantRepository {

    override fun plants(): Flow<List<Plant>> =
        plantDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun plant(id: Long): Flow<Plant?> = plantDao.observeById(id).map { it?.toDomain() }

    override fun gardenIds(userId: Long): Flow<Set<Long>> =
        gardenDao.observeGardenIds(userId).map { it.toSet() }

    override fun garden(userId: Long): Flow<List<GardenPlant>> =
        gardenDao.observeGarden(userId).map { rows -> rows.map { it.toDomain() } }

    override fun gardenPhoto(userId: Long, plantId: Long): Flow<String?> =
        gardenDao.observeEntry(userId, plantId).map { it?.photoPath }

    override fun isInGarden(userId: Long, plantId: Long): Flow<Boolean> =
        gardenDao.observeEntry(userId, plantId).map { it != null }

    override suspend fun toggleGarden(userId: Long, plantId: Long) {
        val current = gardenDao.observeEntry(userId, plantId).first()
        if (current == null) gardenDao.upsert(GardenEntity(userId = userId, plantId = plantId))
        else gardenDao.delete(current)
    }

    override suspend fun setPhoto(userId: Long, plantId: Long, path: String?) {
        // Si la planta aún no estaba en el jardín, la añadimos al hacerle una foto
        val current = gardenDao.observeEntry(userId, plantId).first()
        if (current == null) gardenDao.upsert(GardenEntity(userId, plantId, photoPath = path))
        else gardenDao.updatePhoto(userId, plantId, path)
    }

    override suspend fun water(userId: Long, plantId: Long) {
        wateringDao.insert(WateringEntity(userId = userId, plantId = plantId))
    }

    override fun waterings(userId: Long, plantId: Long): Flow<List<WateringLog>> =
        wateringDao.observeForPlant(userId, plantId).map { list -> list.map { it.toDomain() } }

    override fun wateringsSince(userId: Long, since: Long): Flow<List<WateringLog>> =
        wateringDao.observeSince(userId, since).map { list -> list.map { it.toDomain() } }

    override fun wateringCount(userId: Long): Flow<Int> = wateringDao.observeCount(userId)

    override suspend fun ensureSeeded() {
        if (plantDao.count() == 0) plantDao.insertAll(SeedData.plants)
    }
}
