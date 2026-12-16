package com.verdia.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.verdia.app.data.local.dao.GardenDao
import com.verdia.app.data.local.dao.PlantDao
import com.verdia.app.data.local.dao.UserDao
import com.verdia.app.data.local.dao.WateringDao
import com.verdia.app.data.local.entity.GardenEntity
import com.verdia.app.data.local.entity.PlantEntity
import com.verdia.app.data.local.entity.UserEntity
import com.verdia.app.data.local.entity.WateringEntity

@Database(
    entities = [UserEntity::class, PlantEntity::class, GardenEntity::class, WateringEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class VerdiaDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun plantDao(): PlantDao
    abstract fun gardenDao(): GardenDao
    abstract fun wateringDao(): WateringDao

    companion object {
        const val NAME = "verdia.db"
    }
}
