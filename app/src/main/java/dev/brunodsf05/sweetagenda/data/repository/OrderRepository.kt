package dev.brunodsf05.sweetagenda.data.repository

import dev.brunodsf05.sweetagenda.data.model.Order
import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    fun getOrders(): Flow<List<Order>>
    fun getOrderById(id: Long): Flow<Order?>
    suspend fun saveOrder(order: Order)
    suspend fun deleteOrder(id: Long)
}
