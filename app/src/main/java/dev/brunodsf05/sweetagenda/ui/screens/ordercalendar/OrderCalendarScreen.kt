package dev.brunodsf05.sweetagenda.ui.screens.ordercalendar

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun OrderCalendarScreen(
    viewModel: OrderCalendarViewModel,
    onOpenList: () -> Unit
) {
    Column {
        Text("Routes.OrderCalendar")
        Button(onClick = onOpenList) { Text("Open list") }
    }
}
