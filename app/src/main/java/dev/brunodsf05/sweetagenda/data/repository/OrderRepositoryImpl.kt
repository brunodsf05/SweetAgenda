package dev.brunodsf05.sweetagenda.data.repository

import dev.brunodsf05.sweetagenda.data.model.DayOrderSummary
import dev.brunodsf05.sweetagenda.data.model.Order
import dev.brunodsf05.sweetagenda.data.model.OrderStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.LocalDateTime

class OrderRepositoryImpl : OrderRepository {
    private val orders = MutableStateFlow(
        listOf(
            Order(
                1,
                "Marcus",
                LocalDateTime.now(),
                "Street 123",
                1000L,
                OrderStatus.IN_PROGRESS,
                "Cake for Birthday",
            ),
            Order(
                2,
                "John",
                LocalDateTime.now().plusHours(1),
                "Street 456",
                2000L,
                OrderStatus.FINISHED,
                "Cake for Wedding"
            ),
            Order(
                3,
                "Daniel",
                LocalDateTime.now().plusDays(1),
                "Street 789",
                3000L,
                OrderStatus.NOT_STARTED,
                "Cake for Anniversary"
            ),
            Order(
                4,
                "Samantha",
                LocalDateTime.now().withDayOfMonth(1),
                "Street 789",
                4000L,
                OrderStatus.CANCELED,
                "Cake for Anniversary"
            )
        )
    )

    override fun getOrders(): Flow<List<Order>> = orders

    override fun getOrdersInDate(date: LocalDate): Flow<List<Order>> =
        orders.map { list ->
            list.filter {
                it.deliveryDateTime.toLocalDate() == date
            }
        }

    override suspend fun getDayOrderSummaries(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<Map<LocalDate, DayOrderSummary>> =
        orders.map { list ->
            val ordersByDate = list.groupBy { it.deliveryDateTime.toLocalDate() }

            buildMap {
                var current = startDate
                while (!current.isAfter(endDate)) {
                    val ordersForDay = ordersByDate[current] ?: emptyList()
                    val statusMap = ordersForDay.groupBy { it.status }.mapValues { it.value.size }
                    put(current, DayOrderSummary(statusMap))
                    current = current.plusDays(1)
                }
            }
        }

    override fun getOrderById(id: Long): Flow<Order?> =
        orders.map { list -> list.find { it.id == id } }

    override suspend fun saveOrder(order: Order) {
        orders.update { list ->
            val index = list.indexOfFirst { it.id == order.id && it.id != 0L }
            if (index != -1) {
                list.toMutableList().apply { set(index, order) }
            } else {
                val newId = (list.maxOfOrNull { it.id } ?: 0) + 1
                list + order.copy(id = newId)
            }
        }
    }

    override suspend fun saveOrders(orders: List<Order>) {
        this.orders.update { it + orders }
    }

    override suspend fun deleteOrder(id: Long) {
        orders.update { list -> list.filterNot { it.id == id } }
    }

    override suspend fun deleteAllOrders() {
        orders.update { emptyList() }
    }
}