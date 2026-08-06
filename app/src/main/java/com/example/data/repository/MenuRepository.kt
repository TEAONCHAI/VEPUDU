package com.example.data.repository

import com.example.data.local.MenuDao
import com.example.data.remote.ApiService
import com.example.domain.model.MenuItem
import com.example.domain.model.toDomain
import com.example.domain.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MenuRepository(
    private val dao: MenuDao,
    private val apiService: ApiService? = null
) {
    fun getMenuForRestaurant(restaurantId: String): Flow<List<MenuItem>> =
        dao.getMenuForRestaurant(restaurantId).map { entities ->
            entities.map { it.toDomain() }
        }

    fun getMenuItemById(id: String): Flow<MenuItem?> =
        dao.getMenuItemById(id).map { it?.toDomain() }

    suspend fun refreshMenu(restaurantId: String) {
        if (apiService != null) {
            try {
                val response = apiService.getMenuForRestaurant(restaurantId)
                if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                    dao.insertAll(response.body()!!.map { it.toEntity() })
                    return
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        // Default fallback data if API is offline or unreachable
        val mockData = listOf(
            MenuItem("m1", restaurantId, "Classic Burger", "Juicy grilled chicken patty with cheese", 249.0, "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?q=80&w=600&auto=format&fit=crop", "Mains", true),
            MenuItem("m2", restaurantId, "Fries", "Crispy golden fries", 129.0, "https://images.unsplash.com/photo-1576107232684-1279f3908594?q=80&w=600&auto=format&fit=crop", "Sides", true),
            MenuItem("m3", restaurantId, "Coke", "Chilled beverage", 79.0, "https://images.unsplash.com/photo-1622483767028-3f66f32aef97?q=80&w=600&auto=format&fit=crop", "Drinks", true)
        )
        dao.insertAll(mockData.map { it.toEntity() })
    }
}

