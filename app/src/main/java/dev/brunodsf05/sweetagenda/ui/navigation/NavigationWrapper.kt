package dev.brunodsf05.sweetagenda.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import dev.brunodsf05.sweetagenda.core.extension.goBack
import dev.brunodsf05.sweetagenda.core.extension.goTo

@Composable
fun NavigationWrapper() {
    val backStack = rememberNavBackStack(Routes.OrderCalendar)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.goBack() },
        entryProvider = entryProvider {
            entry<Routes.OrderCalendar> {
                Column {
                    Text("Routes.OrderCalendar")
                    Button(onClick = { backStack.goTo(Routes.OrdersPerDayList) }) { Text("Open list") }
                }
            }

            entry<Routes.OrdersPerDayList> {
                Column {
                    Text("Routes.OrdersPerDayList")
                    Button(onClick = { backStack.goTo(Routes.OrderEditor(1)) }) { Text("Open 1st") }
                    Button(onClick = { backStack.goTo(Routes.OrderEditor(2)) }) { Text("Open 2nd") }
                    Button(onClick = { backStack.goTo(Routes.OrderEditor(3)) }) { Text("Open 3rd") }
                    Spacer(modifier = Modifier.size(16.dp))
                    Button(onClick = { backStack.goBack() }) { Text("← Return") }
                }
            }

            entry<Routes.OrderEditor> { key ->
                Column {
                    Text("Routes.OrderEditor ${key.id}")
                    Spacer(modifier = Modifier.size(16.dp))
                    Button(onClick = { backStack.goBack() }) { Text("← Return") }
                }
            }

            entry<Routes.Error> {
                Text("Error :(")
            }
        })
}