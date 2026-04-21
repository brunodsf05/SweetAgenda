package dev.brunodsf05.sweetagenda.data.model

import androidx.compose.runtime.Immutable

/**
 * Contains a summary of the orders for a given day.
 */
@Immutable
data class DayOrderSummary(
    val statusMap: Map<OrderStatus, Int>,
) {
    fun countOrders(): Int =
        statusMap.values.sum()
}