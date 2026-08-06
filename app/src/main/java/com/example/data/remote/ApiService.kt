package com.example.data.remote

import com.example.domain.model.MenuItem
import com.example.domain.model.Order
import com.example.domain.model.Restaurant
import retrofit2.Response
import retrofit2.http.*

data class StatusUpdateRequest(val status: String)
data class AdminStatsResponse(
    val totalVolumeProcessed: Double,
    val platformCommission: Double,
    val activeRidersCount: Int,
    val activeOrdersCount: Int,
    val apiLatencyMs: Long
)

interface ApiService {
    @GET("restaurants")
    suspend fun getRestaurants(): Response<List<Restaurant>>

    @GET("restaurants/{id}")
    suspend fun getRestaurantById(@Path("id") id: String): Response<Restaurant>

    @GET("restaurants/{id}/menu")
    suspend fun getMenuForRestaurant(@Path("id") restaurantId: String): Response<List<MenuItem>>

    @GET("orders")
    suspend fun getOrders(): Response<List<Order>>

    @GET("orders/{id}")
    suspend fun getOrderById(@Path("id") id: String): Response<Order>

    @POST("orders")
    suspend fun createOrder(@Body order: Order): Response<Order>

    @PUT("orders/{id}/status")
    suspend fun updateOrderStatus(
        @Path("id") id: String,
        @Body request: StatusUpdateRequest
    ): Response<Order>

    @GET("admin/stats")
    suspend fun getAdminStats(): Response<AdminStatsResponse>

    @POST("admin/payouts/{id}/settle")
    suspend fun settlePayout(@Path("id") id: String): Response<Map<String, String>>
}
