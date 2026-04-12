package dev.brunodsf05.sweetagenda.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed class Routes : NavKey {
    @Serializable
    data object OrderCalendar : Routes()

    @Serializable
    data object OrdersPerDayList : Routes()

    @Serializable
    data class OrderEditor(val id: Long) : Routes()

    @Serializable
    data object Error : Routes()
}