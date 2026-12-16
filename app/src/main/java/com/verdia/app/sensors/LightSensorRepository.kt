package com.verdia.app.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import javax.inject.Inject
import javax.inject.Singleton

/** Acceso al sensor de luz ambiental (TYPE_LIGHT), expuesto como Flow de lux. */
interface LightSensorRepository {
    val isAvailable: Boolean
    fun lux(): Flow<Float>
}

@Singleton
class LightSensorRepositoryImpl @Inject constructor(
    @ApplicationContext context: Context
) : LightSensorRepository {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val lightSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

    override val isAvailable: Boolean get() = lightSensor != null

    /**
     * callbackFlow convierte la API de listeners en un Flow frío: el listener se registra
     * cuando alguien empieza a recoger el Flow y se elimina en awaitClose al dejar de hacerlo,
     * de modo que el sensor no consume batería si la pantalla no está visible.
     */
    override fun lux(): Flow<Float> = callbackFlow {
        val sensor = lightSensor
        if (sensor == null) {
            close()
            return@callbackFlow
        }
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                trySend(event.values[0])
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        awaitClose { sensorManager.unregisterListener(listener) }
    }.conflate()
}
