package dev.brunodsf05.sweetagenda.data.model

/**
 * Contains a summary of the orders for a given day.
 */
data class DayOrderSummary(
    val statusMap: Map<OrderStatus, Int>,
) {
    fun countOrders(): Int =
        statusMap.values.sum()
}
