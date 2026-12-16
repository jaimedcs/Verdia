package com.verdia.app.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.verdia.app.data.local.VerdiaDatabase
import com.verdia.app.data.local.dao.GardenDao
import com.verdia.app.data.local.dao.PlantDao
import com.verdia.app.data.local.dao.UserDao
import com.verdia.app.data.local.dao.WateringDao
import com.verdia.app.data.repository.AuthRepository
import com.verdia.app.data.repository.AuthRepositoryImpl
import com.verdia.app.data.repository.PlantRepository
import com.verdia.app.data.repository.PlantRepositoryImpl
import com.verdia.app.data.repository.SettingsRepository
import com.verdia.app.data.repository.SettingsRepositoryImpl
import com.verdia.app.sensors.LightSensorRepository
import com.verdia.app.sensors.LightSensorRepositoryImpl
import com.verdia.app.notifications.ReminderScheduler
import com.verdia.app.notifications.WorkManagerReminderScheduler
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "verdia_prefs")

/** Proveedores de objetos que no podemos anotar con @Inject (Room, DataStore, DAOs). */
@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): VerdiaDatabase =
        Room.databaseBuilder(context, VerdiaDatabase::class.java, VerdiaDatabase.NAME).build()

    @Provides fun provideUserDao(db: VerdiaDatabase): UserDao = db.userDao()
    @Provides fun providePlantDao(db: VerdiaDatabase): PlantDao = db.plantDao()
    @Provides fun provideGardenDao(db: VerdiaDatabase): GardenDao = db.gardenDao()
    @Provides fun provideWateringDao(db: VerdiaDatabase): WateringDao = db.wateringDao()

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> = context.dataStore
}

/** Enlaza cada interfaz de repositorio con su implementación. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds @Singleton
    abstract fun bindPlantRepository(impl: PlantRepositoryImpl): PlantRepository

    @Binds @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds @Singleton
    abstract fun bindLightSensorRepository(impl: LightSensorRepositoryImpl): LightSensorRepository

    @Binds @Singleton
    abstract fun bindReminderScheduler(impl: WorkManagerReminderScheduler): ReminderScheduler
}
