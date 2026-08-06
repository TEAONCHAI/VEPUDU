package com.example.data.local

import androidx.room.TypeConverter
import com.example.domain.model.CartItem
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class Converters {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val stringListType = Types.newParameterizedType(List::class.java, String::class.java)
    private val stringListAdapter = moshi.adapter<List<String>>(stringListType)

    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        return value?.let { stringListAdapter.toJson(it) } ?: "[]"
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        return stringListAdapter.fromJson(value) ?: emptyList()
    }

    private val listType = Types.newParameterizedType(List::class.java, CartItem::class.java)
    private val adapter = moshi.adapter<List<CartItem>>(listType)

    @TypeConverter
    fun fromCartItemList(value: List<CartItem>?): String {
        return value?.let { adapter.toJson(it) } ?: "[]"
    }

    @TypeConverter
    fun toCartItemList(value: String): List<CartItem> {
        return adapter.fromJson(value) ?: emptyList()
    }
}
