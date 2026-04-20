package dev.brunodsf05.sweetagenda.data.repository

import dev.brunodsf05.sweetagenda.data.model.DayOrderSummary
import dev.brunodsf05.sweetagenda.data.model.Order
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface OrderRepository {
    fun getOrders(): Flow<List<Order>>

    fun getOrdersInDate(date: LocalDate): Flow<List<Order>>

    /**
     * @return A map of [LocalDate] to [DayOrderSummary] for the given date range (inclusive).
     */
    fun getDayOrderSummaries(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<Map<LocalDate, DayOrderSummary>>

    /**
     * @return A map of [LocalDate] to [DayOrderSummary] from [startDate] to [startDate] + [plusDays].
     */
    fun getDayOrderSummaries(
        startDate: LocalDate,
        plusDays: Int
    ): Flow<Map<LocalDate, DayOrderSummary>> {
        val endDate = startDate.plusDays(plusDays.toLong())
        return getDayOrderSummaries(startDate, endDate)
    }

    fun getOrderById(id: Long): Flow<Order?>

    suspend fun saveOrder(order: Order)

    suspend fun saveOrders(orders: List<Order>)

    suspend fun deleteOrder(id: Long)

    suspend fun deleteAllOrders()
}