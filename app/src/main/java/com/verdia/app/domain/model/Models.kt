package com.verdia.app.domain.model

/** Nivel de luz que necesita una planta, con el rango orientativo de lux. */
enum class LightNeed(val label: String, val minLux: Int, val maxLux: Int) {
    LOW("Poca luz", 50, 1_000),
    MEDIUM("Luz indirecta", 1_000, 10_000),
    HIGH("Sol directo", 10_000, 100_000);

    companion object {
        /** Devuelve qué nivel de luz corresponde a una lectura del sensor. */
        fun fromLux(lux: Float): LightNeed = when {
            lux < LOW.maxLux -> LOW
            lux < MEDIUM.maxLux -> MEDIUM
            else -> HIGH
        }
    }
}

/** Modelo de dominio de una planta del catálogo (independiente de Room). */
data class Plant(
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
    val petFriendly: Boolean
)

data class User(
    val id: Long,
    val name: String,
    val email: String,
    val createdAt: Long
)

/** Planta que el usuario tiene en su jardín, con su foto y su último riego. */
data class GardenPlant(
    val plant: Plant,
    val photoPath: String?,
    val addedAt: Long,
    val lastWatered: Long?
) {
    /** True si nunca se ha regado o ya han pasado los días de riego recomendados. */
    fun needsWater(now: Long = System.currentTimeMillis()): Boolean =
        lastWatered == null || lastWatered + wateringDays * DAY_MILLIS <= now

    private val wateringDays: Long get() = plant.wateringDays.toLong()

    private companion object {
        const val DAY_MILLIS = 24L * 60 * 60 * 1000
    }
}

data class WateringLog(
    val id: Long,
    val plantId: Long,
    val timestamp: Long
)

object PlantCategories {
    val all = listOf("Interior", "Suculentas", "Aromáticas", "Exterior")
}
