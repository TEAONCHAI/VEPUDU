package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.domain.model.CartItemEntity
import com.example.domain.model.MenuItemEntity
import com.example.domain.model.OrderEntity
import com.example.domain.model.RestaurantEntity
import com.example.domain.model.UserEntity

@Database(
    entities = [RestaurantEntity::class, MenuItemEntity::class, CartItemEntity::class, OrderEntity::class, UserEntity::class],
    version = 8,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun restaurantDao(): RestaurantDao
    abstract fun menuDao(): MenuDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao
    abstract fun userDao(): UserDao
}
