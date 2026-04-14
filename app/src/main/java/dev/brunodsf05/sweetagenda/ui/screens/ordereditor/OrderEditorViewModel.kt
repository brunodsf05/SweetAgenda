package dev.brunodsf05.sweetagenda.ui.screens.ordereditor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.brunodsf05.sweetagenda.data.model.Order
import dev.brunodsf05.sweetagenda.data.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class OrderEditorViewModel(
    private val repository: OrderRepository,
    orderId: Long,
    private val deliveryDateTime: LocalDateTime
) :
    ViewModel() {
    private val _order = MutableStateFlow(Order.createEmpty())
    val order = _order.asStateFlow()

    init {
        loadOrder(orderId)
    }

    /**
     * Loads the order with the given ID from the repository.
     *
     * @param id The ID of the order to load. If zero, a new empty order will be created.
     */
    fun loadOrder(id: Long) {
        viewModelScope.launch {
            if (id == 0L) {
                _order.value = Order.createEmpty(deliveryDateTime)
            } else {
                repository.getOrderById(id).collect {
                    _order.value = it ?: Order.createEmpty()
                }
            }
        }
    }

    fun saveOrder(order: Order) {
        viewModelScope.launch {
            repository.saveOrder(order)
        }
    }
}