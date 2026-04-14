package dev.brunodsf05.sweetagenda.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import dev.brunodsf05.sweetagenda.data.local.dao.OrderDao
import dev.brunodsf05.sweetagenda.data.model.Order

@Database(entities = [Order::class], version = 1)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun orderDao(): OrderDao
}