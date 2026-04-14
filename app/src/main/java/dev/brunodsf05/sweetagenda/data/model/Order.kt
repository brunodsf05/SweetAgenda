@file:UseSerializers(LocalDateTimeSerializer::class)

package dev.brunodsf05.sweetagenda.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.brunodsf05.sweetagenda.core.serialization.LocalDateTimeSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import java.time.LocalDateTime

@Serializable
@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val deliveryClientName: String,
    val deliveryDateTime: LocalDateTime,
    val deliveryAddress: String?,
    val price: Long,
    val status: OrderStatus,
    val description: String?
) {
    companion object {
        fun createEmpty(deliveryDateTime: LocalDateTime = LocalDateTime.now()) = Order(
            id = 0,
            deliveryClientName = "",
            deliveryDateTime = deliveryDateTime,
            deliveryAddress = null,
            price = 0,
            status = OrderStatus.NOT_STARTED,
            description = null
        )
    }
}
