package dev.brunodsf05.sweetagenda.data.repository

import dev.brunodsf05.sweetagenda.data.model.Order
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class OrderRepositoryImpl : OrderRepository {
    private val orders = MutableStateFlow(
        listOf(
            Order(1, "Cake for Birthday", "2023-10-27"),
            Order(2, "Cookies for Party", "2023-10-28"),
            Order(3, "Wedding Cake", "2023-10-29")
        )
    )

    override fun getOrders(): Flow<List<Order>> = orders

    override fun getOrderById(id: Int): Flow<Order?> = 
        orders.map { list -> list.find { it.id == id } }

    override suspend fun saveOrder(order: Order) {
        orders.update { list ->
            val index = list.indexOfFirst { it.id == order.id }
            if (index != -1) {
                list.toMutableList().apply { set(index, order) }
            } else {
                list + order
            }
        }
    }

    override suspend fun deleteOrder(id: Int) {
        orders.update { list -> list.filterNot { it.id == id } }
    }
}
