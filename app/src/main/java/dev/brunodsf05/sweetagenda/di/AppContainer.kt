package dev.brunodsf05.sweetagenda.di

import android.content.Context
import androidx.room.Room
import dev.brunodsf05.sweetagenda.data.local.database.AppDatabase
import dev.brunodsf05.sweetagenda.data.repository.OrderRepository
import dev.brunodsf05.sweetagenda.data.repository.OrderRepositoryRoom
import dev.brunodsf05.sweetagenda.data.repository.ThemeRepository

/**
 * Simple manual dependency injection container.
 */
object AppContainer {
    private var database: AppDatabase? = null
    private var _themeRepository: ThemeRepository? = null

    val orderRepository: OrderRepository by lazy {
        val db = database ?: throw IllegalStateException("AppContainer must be initialized with a Context")
        OrderRepositoryRoom(db.orderDao())
    }

    val themeRepository: ThemeRepository
        get() = _themeRepository ?: throw IllegalStateException("AppContainer must be initialized with a Context")

    fun initialize(context: Context) {
        if (database == null) {
            database = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "sweet_agenda_db"
            ).build()
        }
        if (_themeRepository == null) {
            _themeRepository = ThemeRepository(context.applicationContext)
        }
    }
}