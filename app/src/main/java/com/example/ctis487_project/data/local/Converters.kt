package com.example.ctis487_project.data.local

import androidx.room.TypeConverter
import org.json.JSONArray

class Converters {

    @TypeConverter
    fun fromList(list: List<String>): String {
        return JSONArray(list).toString()
    }

    @TypeConverter
    fun toList(value: String): List<String> {
        val array = JSONArray(value)

        return List(array.length()) {
            array.getString(it)
        }
    }
}