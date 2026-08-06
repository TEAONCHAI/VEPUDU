package com.example.util

import android.util.Log
import com.example.data.repository.OrderRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class OrderSyncManager(
    private val networkMonitor: NetworkMonitor,
    private val orderRepository: OrderRepository
) {
    fun startSyncing(scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {
            orderRepository.orders.combine(networkMonitor.isConnected) { orders, isConnected ->
                Pair(orders.filter { !it.isSynced }, isConnected)
            }.collect { (unsyncedOrders, isConnected) ->
                if (isConnected && unsyncedOrders.isNotEmpty()) {
                    syncPendingOrders(unsyncedOrders)
                }
            }
        }
    }

    private suspend fun syncPendingOrders(unsyncedOrders: List<com.example.domain.model.Order>) {
        Log.d("OrderSyncManager", "Syncing ${unsyncedOrders.size} pending orders")
        unsyncedOrders.forEach { order ->
            // Pretend to send to network
            kotlinx.coroutines.delay(500)
            // Mark as synced
            orderRepository.saveOrder(order.copy(isSynced = true))
        }
        Log.d("OrderSyncManager", "Sync complete")
    }
}
