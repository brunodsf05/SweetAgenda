package dev.brunodsf05.sweetagenda.ui.screens.ordereditor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.brunodsf05.sweetagenda.data.model.Order
import dev.brunodsf05.sweetagenda.data.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OrderEditorViewModel(private val repository: OrderRepository) : ViewModel() {
    private val _order = MutableStateFlow<Order?>(null)
    val order: StateFlow<Order?> = _order.asStateFlow()

    fun loadOrder(id: Long) {
        viewModelScope.launch {
            repository.getOrderById(id).collect {
                _order.value = it
            }
        }
    }

    fun saveOrder(order: Order) {
        viewModelScope.launch {
            repository.saveOrder(order)
        }
    }
}
