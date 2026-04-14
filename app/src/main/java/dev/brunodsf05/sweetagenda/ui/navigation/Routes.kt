@file:UseSerializers(LocalDateSerializer::class)

package dev.brunodsf05.sweetagenda.ui.navigation

import androidx.navigation3.runtime.NavKey
import dev.brunodsf05.sweetagenda.core.serialization.LocalDateSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import java.time.LocalDate

sealed class Routes : NavKey {
    @Serializable
    data object Settings : Routes()

    @Serializable
    data object OrderCalendar : Routes()

    @Serializable
    data class OrdersPerDayList(val date: LocalDate) : Routes()

    @Serializable
    data class OrderEditor(val id: Long, val date: LocalDate) : Routes()

    @Serializable
    data object Error : Routes()
}