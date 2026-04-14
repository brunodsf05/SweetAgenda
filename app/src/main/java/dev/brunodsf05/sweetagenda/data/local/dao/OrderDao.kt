package dev.brunodsf05.sweetagenda.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.brunodsf05.sweetagenda.data.model.Order
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY deliveryDateTime ASC")
    fun getOrders(): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE deliveryDateTime >= :startOfDay AND deliveryDateTime < :endOfDay ORDER BY deliveryDateTime ASC")
    fun getOrdersBetween(startOfDay: LocalDateTime, endOfDay: LocalDateTime): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE id = :id")
    fun getOrderById(id: Long): Flow<Order?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrders(orders: List<Order>)

    @Query("DELETE FROM orders WHERE id = :id")
    suspend fun deleteOrder(id: Long)

    @Query("DELETE FROM orders")
    suspend fun deleteAllOrders()
}