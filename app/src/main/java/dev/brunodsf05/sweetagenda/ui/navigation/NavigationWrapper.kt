package dev.brunodsf05.sweetagenda.ui.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import dev.brunodsf05.sweetagenda.core.extension.goBack
import dev.brunodsf05.sweetagenda.core.extension.goTo
import dev.brunodsf05.sweetagenda.di.AppContainer
import dev.brunodsf05.sweetagenda.ui.screens.ordercalendar.OrderCalendarScreen
import dev.brunodsf05.sweetagenda.ui.screens.ordercalendar.OrderCalendarViewModel
import dev.brunodsf05.sweetagenda.ui.screens.ordereditor.OrderEditorScreen
import dev.brunodsf05.sweetagenda.ui.screens.ordereditor.OrderEditorViewModel
import dev.brunodsf05.sweetagenda.ui.screens.ordersperdaylist.OrdersPerDayListScreen
import dev.brunodsf05.sweetagenda.ui.screens.ordersperdaylist.OrdersPerDayListViewModel
import dev.brunodsf05.sweetagenda.ui.screens.settings.SettingsScreen
import dev.brunodsf05.sweetagenda.ui.screens.settings.SettingsViewModel

@Composable
fun NavigationWrapper() {
    val backStack = rememberNavBackStack(Routes.OrderCalendar)
    val repository = AppContainer.orderRepository
    val themeRepository = AppContainer.themeRepository

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.goBack() },
        entryProvider = entryProvider {
            entry<Routes.OrderCalendar> {
                val viewModel: OrderCalendarViewModel =
                    viewModel { OrderCalendarViewModel(repository) }

                OrderCalendarScreen(
                    viewModel = viewModel,
                    onOpenList = { date ->
                        backStack.goTo(Routes.OrdersPerDayList(date))
                    },
                    onOpenSettings = {
                        backStack.goTo(Routes.Settings)
                    }
                )
            }

            entry<Routes.Settings> {
                val viewModel: SettingsViewModel =
                    viewModel { SettingsViewModel(repository, themeRepository) }
                SettingsScreen(viewModel = viewModel, onBack = { backStack.goBack() })
            }

            entry<Routes.OrdersPerDayList> { key ->
                val viewModel: OrdersPerDayListViewModel =
                    viewModel(key = key.date.toString()) {
                        OrdersPerDayListViewModel(
                            repository,
                            key.date
                        )
                    }

                OrdersPerDayListScreen(
                    viewModel = viewModel,
                    onOpenOrder = { id -> backStack.goTo(Routes.OrderEditor(id, key.date)) },
                    onCreateOrder = { backStack.goTo(Routes.OrderEditor(0L, key.date)) },
                    onBack = { backStack.goBack() })
            }

            entry<Routes.OrderEditor> { key ->
                val viewModel: OrderEditorViewModel =
                    viewModel(key = "${key.id}${key.date}") {
                        OrderEditorViewModel(
                            repository,
                            key.id,
                            key.date.atTime(15, 0)
                        )
                    }

                OrderEditorScreen(
                    viewModel = viewModel,
                    onBack = { backStack.goBack() }
                )
            }

            entry<Routes.Error> {
                Text("Error :(")
            }
        })
}