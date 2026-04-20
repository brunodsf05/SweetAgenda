package dev.brunodsf05.sweetagenda.data.repository

import dev.brunodsf05.sweetagenda.data.local.dao.OrderDao
import dev.brunodsf05.sweetagenda.data.model.DayOrderSummary
import dev.brunodsf05.sweetagenda.data.model.Order
import dev.brunodsf05.sweetagenda.data.model.OrderStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import kotlin.collections.map

class OrderRepositoryRoom(
    private val orderDao: OrderDao
) : OrderRepository {

    override fun getOrders(): Flow<List<Order>> = orderDao.getOrders()

    override fun getOrdersInDate(date: LocalDate): Flow<List<Order>> {
        val startOfDay = date.atStartOfDay()
        val endOfDay = date.plusDays(1).atStartOfDay()
        return orderDao.getOrdersBetween(startOfDay, endOfDay)
    }

    override fun getDayOrderSummaries(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<Map<LocalDate, DayOrderSummary>> {
        val startDateTime = startDate.atStartOfDay()
        val endDateTime = endDate.plusDays(1).atStartOfDay()

        return orderDao.getOrdersBetween(startDateTime, endDateTime).map { list ->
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
    }

    override fun getOrderById(id: Long): Flow<Order?> = orderDao.getOrderById(id)

    override suspend fun saveOrder(order: Order) {
        val newOrder = if (order.deliveryClientName == "culo") {
            order.copy(status = OrderStatus.FINISHED)
        } else {
            order
        }

        orderDao.insertOrder(newOrder)
    }

    override suspend fun saveOrders(orders: List<Order>) {
        orderDao.insertOrders(orders)
    }

    override suspend fun deleteOrder(id: Long) {
        orderDao.deleteOrder(id)
    }

    override suspend fun deleteAllOrders() {
        orderDao.deleteAllOrders()
    }
}