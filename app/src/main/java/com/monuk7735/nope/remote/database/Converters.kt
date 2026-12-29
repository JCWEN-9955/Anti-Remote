package com.monuk7735.nope.remote.database

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonParseException
import com.google.gson.reflect.TypeToken
import com.monuk7735.nope.remote.infrared.patterns.IRPattern
import com.monuk7735.nope.remote.infrared.patterns.IRPatternType
import com.monuk7735.nope.remote.models.custom.macros.MacroTransmit
import com.monuk7735.nope.remote.models.database.AndroidTvButtonDBModel
import com.monuk7735.nope.remote.models.database.RemoteButtonDBModel
import java.lang.reflect.Type
import java.util.Date

class Converters {

    @TypeConverter
    fun fromListRemoteButtonDBModel(data: List<RemoteButtonDBModel>): String = gson.toJson(data)

    @TypeConverter
    fun toListRemoteButtonDBModel(data: String): List<RemoteButtonDBModel> =
        gson.fromJson(data, REMOTE_BUTTONS)

    @TypeConverter
    fun fromListAndroidTvButtonDBModel(data: List<AndroidTvButtonDBModel>?): String? =
        data?.let { gson.toJson(it) }

    @TypeConverter
    fun toListAndroidTvButtonDBModel(data: String?): List<AndroidTvButtonDBModel>? =
        data?.let { gson.fromJson(it, ANDROID_TV_BUTTONS) }

    @TypeConverter
    fun fromListOfMacroTransmit(data: List<MacroTransmit>): String = gson.toJson(data)

    @TypeConverter
    fun toListOfMacroTransmit(data: String): List<MacroTransmit> = gson.fromJson(data, MACRO_STEPS)

    @TypeConverter
    fun fromDate(data: Date): String = gson.toJson(data)

    @TypeConverter
    fun toDate(data: String): Date =
        runCatching { gson.fromJson(data, Date::class.java) }.getOrNull() ?: Date(0)

    private companion object {
        val gson: Gson = GsonBuilder()
            .registerTypeAdapter(IRPattern::class.java, IRPatternDeserializer)
            .create()
        val REMOTE_BUTTONS: Type = object : TypeToken<List<RemoteButtonDBModel>>() {}.type
        val ANDROID_TV_BUTTONS: Type = object : TypeToken<List<AndroidTvButtonDBModel>>() {}.type
        val MACRO_STEPS: Type = object : TypeToken<List<MacroTransmit>>() {}.type
    }
}

/**
 * Releases up to 1.1.0 were shrunk without keeping the field names of [IRPattern], so their
 * databases contain `{"d":"Cycles","e":38000,"f":[..],"g":[..],"h":[..]}`. The fields are told
 * apart by type. The original signal is stored twice there, next to its converted form.
 */
internal object IRPatternDeserializer : JsonDeserializer<IRPattern> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext,
    ): IRPattern {
        val fields = json.asJsonObject
        val primitives = fields.entrySet().map { it.value }.filter { it.isJsonPrimitive }
        val type = fields.get("irPatternType")?.asString
            ?: primitives.firstOrNull { it.asJsonPrimitive.isString }?.asString
        val frequency = fields.get("frequency")?.asInt
            ?: primitives.firstOrNull { it.asJsonPrimitive.isNumber }?.asInt
        val arrays = fields.entrySet().map { it.value }.filter { it.isJsonArray }
        val data = fields.get("data")
            ?: arrays.firstOrNull { candidate -> arrays.count { it == candidate } > 1 }
            ?: arrays.firstOrNull()
        if (type == null || frequency == null || data == null) {
            throw JsonParseException("Not an IR pattern")
        }
        return IRPattern(
            irPatternType = IRPatternType.valueOf(type),
            frequency = frequency,
            data = data.asJsonArray.map { it.asInt }.toIntArray(),
        )
    }
}
