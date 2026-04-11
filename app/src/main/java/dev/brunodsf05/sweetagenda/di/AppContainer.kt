package dev.brunodsf05.sweetagenda.di

import dev.brunodsf05.sweetagenda.data.repository.OrderRepository
import dev.brunodsf05.sweetagenda.data.repository.OrderRepositoryImpl

/**
 * Simple manual dependency injection container.
 */
object AppContainer {
    val orderRepository: OrderRepository by lazy {
        OrderRepositoryImpl()
    }
}
