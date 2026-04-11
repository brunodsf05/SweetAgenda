package dev.brunodsf05.sweetagenda.ui.screens.ordereditor

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.brunodsf05.sweetagenda.data.model.Order

@Composable
fun OrderEditorScreen(
    orderId: Int, viewModel: OrderEditorViewModel, onBack: () -> Unit
) {
    val order by viewModel.order.collectAsState()
    var description by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }

    LaunchedEffect(orderId) {
        viewModel.loadOrder(orderId)
    }

    LaunchedEffect(order) {
        order?.let {
            description = it.description
            date = it.date
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Edit Order ${orderId}", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.size(16.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.size(8.dp))

        OutlinedTextField(
            value = date,
            onValueChange = { date = it },
            label = { Text("Date (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.size(16.dp))

        Button(
            onClick = {
                viewModel.saveOrder(Order(orderId, description, date))
                onBack()
            }, modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save")
        }

        Spacer(modifier = Modifier.size(8.dp))

        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("← Return")
        }
    }
}
