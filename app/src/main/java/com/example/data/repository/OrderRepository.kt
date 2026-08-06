package com.example.data.repository

import com.example.data.local.OrderDao
import com.example.domain.model.Order
import com.example.domain.model.toDomain
import com.example.domain.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OrderRepository(private val orderDao: OrderDao) {
    val orders: Flow<List<Order>> = orderDao.getAllOrders().map { entities ->
        entities.map { it.toDomain() }
    }
    
    fun getOrderFlowById(id: String): Flow<Order?> {
        return orderDao.getOrderFlowById(id).map { it?.toDomain() }
    }

    suspend fun getOrderById(id: String): Order? {
        return orderDao.getOrderById(id)?.toDomain()
    }
    
    suspend fun getUnsyncedOrders(): List<Order> {
        return orderDao.getUnsyncedOrders().map { it.toDomain() }
    }

    suspend fun saveOrder(order: Order) {
        orderDao.insertOrder(order.toEntity())
    }

    suspend fun saveOrders(orders: List<Order>) {
        orderDao.insertAll(orders.map { it.toEntity() })
    }

    suspend fun clearAll() {
        orderDao.clearAll()
    }
}
