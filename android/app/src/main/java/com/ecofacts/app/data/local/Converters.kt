package com.ecofacts.app.data.local

import androidx.room.TypeConverter
import com.ecofacts.app.data.model.Transaction
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Room TypeConverters for converting complex types to/from JSON.
 * @author Irtiza Aziz
 */
class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromTransactionList(transactions: List<Transaction>?): String? {
        return transactions?.let { gson.toJson(it) }
    }

    @TypeConverter
    fun toTransactionList(json: String?): List<Transaction>? {
        return json?.let {
            val type = object : TypeToken<List<Transaction>>() {}.type
            gson.fromJson(it, type)
        }
    }

    @TypeConverter
    fun fromStringList(list: List<String>?): String? {
        return list?.let { gson.toJson(it) }
    }

    @TypeConverter
    fun toStringList(json: String?): List<String>? {
        return json?.let {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson(it, type)
        }
    }
}
