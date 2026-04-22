package dev.brunodsf05.sweetagenda.ui.screens.ordercalendar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kizitonwose.calendar.compose.HorizontalCalendar
import com.kizitonwose.calendar.compose.rememberCalendarState
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.CalendarMonth
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.OutDateStyle
import dev.brunodsf05.sweetagenda.R
import dev.brunodsf05.sweetagenda.data.model.DayOrderSummary
import dev.brunodsf05.sweetagenda.ui.composables.AppScaffold
import dev.brunodsf05.sweetagenda.ui.composables.TopBarHeader
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import androidx.compose.ui.res.stringResource as t

const val monthLimitRadius = 10

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderCalendarScreen(
    viewModel: OrderCalendarViewModel, onOpenList: (LocalDate) -> Unit, onOpenSettings: () -> Unit
) {
    val dayOrderSummaries by viewModel.dayOrderSummaries.collectAsStateWithLifecycle()

    val currentMonth = remember { YearMonth.now() }
    val startMonth = remember { YearMonth.of(currentMonth.year.minus(monthLimitRadius), 1) }
    val endMonth = remember { YearMonth.of(currentMonth.year.plus(monthLimitRadius), 12) }

    val state = rememberCalendarState(
        startMonth = startMonth,
        endMonth = endMonth,
        firstVisibleMonth = currentMonth,
        outDateStyle = OutDateStyle.EndOfGrid
    )

    AppScaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Unspecified,
                    navigationIconContentColor = Color.Unspecified,
                    titleContentColor = Color.Unspecified,
                    actionIconContentColor = Color.Unspecified
                ), title = {
                    TopBarHeader(
                        t(R.string.app_name), t(R.string.screen_ordercalendar_title)
                    )
                },
                navigationIcon = {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(2.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_sweetagenda_app),
                            contentDescription = t(R.string.app_name),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }, actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = t(R.string.screen_settings_title)
                        )
                    }
                })
        }) { padding ->
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(padding)
                .padding(8.dp)
                .fillMaxSize()
        ) {
            val shape = remember { RoundedCornerShape(16.dp) }
            Column {
                Box(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .shadow(elevation = 4.dp, shape = shape)
                        .background(color = MaterialTheme.colorScheme.background, shape = shape)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), shape)
                        .padding(8.dp)
                ) {
                    HorizontalCalendar(state = state, dayContent = { day ->
                        Day(
                            day = day,
                            summary = dayOrderSummaries[day.date],
                            onClick = onOpenList
                        )
                    }, monthHeader = { MonthHeader(it) }, monthFooter = { MonthFooter(it) })
                }
                Box(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun MonthHeader(month: CalendarMonth) {
    val daysOfWeek = remember(month) { month.weekDays.first().map { it.date.dayOfWeek } }

    Row(modifier = Modifier.fillMaxWidth()) {
        for (dayOfWeek in daysOfWeek) {
            Text(
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                text = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
fun MonthFooter(month: CalendarMonth) {
    val monthFormat = remember { DateTimeFormatter.ofPattern("LLLL", Locale.getDefault()) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = month.yearMonth.format(monthFormat).uppercase(),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${month.yearMonth.year}",
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Right,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun Day(day: CalendarDay, summary: DayOrderSummary?, onClick: (LocalDate) -> Unit) {
    val isOutsideOfCurrentMonth = day.position != DayPosition.MonthDate

    val hasOrders = remember(summary) { summary != null && summary.countOrders() > 0 }
    val needsWork = remember(summary) {
        summary?.statusMap?.any { it.key.needsWork() && it.value > 0 } ?: false
    }

    val backgroundColor = when {
        isOutsideOfCurrentMonth -> Color.Transparent
        needsWork -> MaterialTheme.colorScheme.primaryContainer
        hasOrders -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> Color.Transparent
    }

    val contentColor = when {
        needsWork -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    val roundness = remember { RoundedCornerShape(8.dp) }
    val date = day.date

    Box(
        contentAlignment = Alignment.Center, modifier = Modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .then(
                if (needsWork && !isOutsideOfCurrentMonth) {
                    Modifier.shadow(2.dp, roundness)
                } else Modifier
            )
            .clip(roundness)
            .background(backgroundColor)
            .alpha(if (isOutsideOfCurrentMonth) 0.3f else 1f)
            .clickable(
                enabled = !isOutsideOfCurrentMonth, onClick = { onClick(date) })
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyMedium.copy(
                textDecoration = if (needsWork) TextDecoration.Underline else null
            ),
            color = contentColor,
            fontWeight = if (hasOrders) FontWeight.Bold else FontWeight.Normal
        )
    }
}