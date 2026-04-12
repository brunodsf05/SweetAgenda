package dev.brunodsf05.sweetagenda.data.model

import java.time.LocalDateTime

data class Order(
    val id: Long = 0,
    val deliveryClientName: String,
    val deliveryDateTime: LocalDateTime,
    val deliveryAddress: String?,
    val price: Long,
    val status: OrderStatus,
    val description: String?
)
