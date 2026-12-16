package com.verdia.app.data.local

import androidx.room.TypeConverter
import com.verdia.app.domain.model.LightNeed

/** Convierte el enum LightNeed a texto para guardarlo en SQLite. */
class Converters {
    @TypeConverter
    fun fromLightNeed(value: LightNeed): String = value.name

    @TypeConverter
    fun toLightNeed(value: String): LightNeed = LightNeed.valueOf(value)
}
