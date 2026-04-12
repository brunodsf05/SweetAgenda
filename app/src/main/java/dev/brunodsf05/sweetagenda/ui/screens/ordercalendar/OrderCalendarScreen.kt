package dev.brunodsf05.sweetagenda.ui.screens.ordercalendar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.kizitonwose.calendar.compose.HorizontalCalendar
import com.kizitonwose.calendar.compose.rememberCalendarState
import com.kizitonwose.calendar.core.CalendarDay
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun OrderCalendarScreen(
    viewModel: OrderCalendarViewModel,
    onOpenList: (LocalDate) -> Unit
) {
    val currentMonth = remember { YearMonth.now() }
    val startMonth = remember { YearMonth.of(currentMonth.year, 1) }
    val endMonth = remember { YearMonth.of(currentMonth.year, 12) }

    val state = rememberCalendarState(
        startMonth = startMonth,
        endMonth = endMonth,
        firstVisibleMonth = currentMonth,
    )

    Column {
        Text("Routes.OrderCalendar")

        HorizontalCalendar(
            state = state,
            dayContent = { Day(it, onOpenList) }
        )
    }

//    If you need a vertical calendar.
//    VerticalCalendar(
//        state = state,
//        dayContent = { Day(it) }
//    )
}

@Composable
fun Day(day: CalendarDay, onClick: (LocalDate) -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .aspectRatio(1f)
            .clickable(onClick = { onClick(day.date) })
    ) {
        Text(
            text = day.date.dayOfMonth.toString()
        )
    }
}