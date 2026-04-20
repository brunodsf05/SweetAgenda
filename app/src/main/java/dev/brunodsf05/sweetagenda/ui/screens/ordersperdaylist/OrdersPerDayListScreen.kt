package dev.brunodsf05.sweetagenda.ui.screens.ordersperdaylist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.brunodsf05.sweetagenda.R
import androidx.compose.ui.res.stringResource as t

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersPerDayListScreen(
    viewModel: OrdersPerDayListViewModel,
    onOpenOrder: (Long) -> Unit,
    onCreateOrder: () -> Unit,
    onBack: () -> Unit
) {
    val orders by viewModel.orders.collectAsState()
    val date = viewModel.date

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    // TODO: Replace with better title
                    Text("Orders per Day $date", style = MaterialTheme.typography.headlineMedium)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = t(R.string.screen_common_action_return)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateOrder
            ) {
                Icon(Icons.Rounded.Add, t(R.string.screen_common_action_create))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(orders) { order ->
                    Card(
                        onClick = { onOpenOrder(order.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                order.description ?: "",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                order.deliveryDateTime.toString(),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}