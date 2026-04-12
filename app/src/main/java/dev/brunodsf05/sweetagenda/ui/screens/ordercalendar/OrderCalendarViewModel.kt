package dev.brunodsf05.sweetagenda.ui.screens.ordercalendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.brunodsf05.sweetagenda.data.model.DayOrderSummary
import dev.brunodsf05.sweetagenda.data.repository.OrderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

class OrderCalendarViewModel(private val repository: OrderRepository) : ViewModel() {
    val dayOrderSummaries: StateFlow<Map<LocalDate, DayOrderSummary>> = flow {
        val now = LocalDate.now()
        val start = now.withDayOfYear(1)
        val end = now.withDayOfYear(now.lengthOfYear())
        emitAll(repository.getDayOrderSummaries(start, end))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyMap()
    )
}
