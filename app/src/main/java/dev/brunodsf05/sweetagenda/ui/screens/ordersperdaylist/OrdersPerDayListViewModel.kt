package dev.brunodsf05.sweetagenda.ui.screens.ordersperdaylist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.brunodsf05.sweetagenda.data.model.Order
import dev.brunodsf05.sweetagenda.data.repository.OrderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

class OrdersPerDayListViewModel(repository: OrderRepository, val date: LocalDate) : ViewModel() {
    val orders: StateFlow<List<Order>> = repository.getOrdersInDate(date).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
}
