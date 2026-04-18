package dev.brunodsf05.sweetagenda.ui.screens.ordersperdaylist

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun OrdersPerDayListScreen(
    viewModel: OrdersPerDayListViewModel,
    onOpenOrder: (Long) -> Unit,
    onCreateOrder: () -> Unit,
    onBack: () -> Unit
) {
    val orders by viewModel.orders.collectAsState()
    val date = viewModel.date

    Column(modifier = Modifier.padding(16.dp)) {
        // TODO: Replace with better title
        Text("Orders per Day $date", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.size(16.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(orders) { order ->
                Card(
                    onClick = { onOpenOrder(order.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(order.description ?: "", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            order.deliveryDateTime.toString(),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.size(16.dp))
        Button(onClick = onCreateOrder) { Text("+ Create new") } // TODO: Replace with button icon
        Button(onClick = onBack) { Text("← Return") } // TODO: Replace with button icon
    }
}