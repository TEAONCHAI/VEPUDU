package com.example.data.repository

import com.example.data.local.RestaurantDao
import com.example.data.remote.ApiService
import com.example.domain.model.Restaurant
import com.example.domain.model.toDomain
import com.example.domain.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RestaurantRepository(
    private val dao: RestaurantDao,
    private val apiService: ApiService
) {
    val restaurants: Flow<List<Restaurant>> = dao.getAllRestaurants().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun refreshRestaurants() {
        try {
            val response = apiService.getRestaurants()
            if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                val remoteRestaurants = response.body()!!
                dao.clearAll()
                dao.insertAll(remoteRestaurants.map { it.toEntity() })
                return
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        // Fallback data when remote API endpoint is not yet connected to a live server
        val mockData = listOf(
            Restaurant("1", "Burger Haven", 4.5, "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?q=80&w=600&auto=format&fit=crop", false, "Burgers", false, true, true),
            Restaurant("2", "Auntie's Home Kitchen", 4.9, "https://images.unsplash.com/photo-1466637574441-749b8f19452f?q=80&w=600&auto=format&fit=crop", true, "Indian", true, true, false),
            Restaurant("3", "Pizza Palace", 4.2, "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?q=80&w=600&auto=format&fit=crop", false, "Italian", false, false, false),
            Restaurant("4", "Mom's Meals", 4.8, "https://images.unsplash.com/photo-1547592180-85f173990554?q=80&w=600&auto=format&fit=crop", true, "Italian", true, false, true)
        )
        dao.clearAll()
        dao.insertAll(mockData.map { it.toEntity() })
    }
}
