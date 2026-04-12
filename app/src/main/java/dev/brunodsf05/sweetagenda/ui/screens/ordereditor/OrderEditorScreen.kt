package dev.brunodsf05.sweetagenda.ui.screens.ordereditor

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.brunodsf05.sweetagenda.data.model.Order
import dev.brunodsf05.sweetagenda.data.model.OrderStatus
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun OrderEditorScreen(
    orderId: Long, viewModel: OrderEditorViewModel, onBack: () -> Unit
) {
    val order by viewModel.order.collectAsState()
    val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    var clientName by remember { mutableStateOf("") }
    var deliveryDateTime by remember { mutableStateOf(LocalDateTime.now().format(formatter)) }
    var deliveryAddress by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(OrderStatus.NOT_STARTED) }
    var description by remember { mutableStateOf("") }

    LaunchedEffect(orderId) {
        viewModel.loadOrder(orderId)
    }

    LaunchedEffect(order) {
        order?.let {
            clientName = it.deliveryClientName
            deliveryDateTime = it.deliveryDateTime.format(formatter)
            deliveryAddress = it.deliveryAddress ?: ""
            price = it.price.toString()
            status = it.status
            description = it.description ?: ""
        }
    }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Edit Order $orderId", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.size(16.dp))

        OutlinedTextField(
            value = clientName,
            onValueChange = { clientName = it },
            label = { Text("Client Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.size(8.dp))

        OutlinedTextField(
            value = deliveryDateTime,
            onValueChange = { deliveryDateTime = it },
            label = { Text("Date (YYYY-MM-DDTHH:MM:SS)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.size(8.dp))

        OutlinedTextField(
            value = deliveryAddress,
            onValueChange = { deliveryAddress = it },
            label = { Text("Delivery Address") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.size(8.dp))

        OutlinedTextField(
            value = price,
            onValueChange = { price = it },
            label = { Text("Price") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.size(8.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.size(16.dp))

        Button(
            onClick = {
                val updatedOrder = Order(
                    id = orderId.toLong(),
                    deliveryClientName = clientName,
                    deliveryDateTime = LocalDateTime.parse(deliveryDateTime, formatter),
                    deliveryAddress = deliveryAddress.ifBlank { null },
                    price = price.toLongOrNull() ?: 0L,
                    status = status,
                    description = description.ifBlank { null }
                )
                viewModel.saveOrder(updatedOrder)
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
