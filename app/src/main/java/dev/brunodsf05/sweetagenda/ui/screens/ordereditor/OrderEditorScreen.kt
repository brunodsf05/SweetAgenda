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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberTimePickerState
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderEditorScreen(
    orderId: Long, viewModel: OrderEditorViewModel, onBack: () -> Unit
) {
    val order by viewModel.order.collectAsState()
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    var clientName by remember { mutableStateOf("") }
    val deliveryDateTime = rememberTimePickerState(is24Hour = true)
    var deliveryAddress by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(OrderStatus.NOT_STARTED) }
    var description by remember { mutableStateOf("") }

    var deliveryDateTimeShowDialog by remember { mutableStateOf(false) }
    var deliveryDateTimeVisual by remember { mutableStateOf("") }

    LaunchedEffect(orderId) {
        viewModel.loadOrder(orderId)
    }

    LaunchedEffect(order) {
        order?.let {
            clientName = it.deliveryClientName
            deliveryDateTimeVisual = it.deliveryDateTime.format(formatter)
            deliveryAddress = it.deliveryAddress ?: ""
            price = it.price.toString()
            status = it.status
            description = it.description ?: ""
            deliveryDateTime.hour = it.deliveryDateTime.hour
            deliveryDateTime.minute = it.deliveryDateTime.minute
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
            value = deliveryDateTimeVisual,
            onValueChange = {},
            label = { Text("Date") },
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            enabled = true,
            trailingIcon = {
                TextButton(onClick = { deliveryDateTimeShowDialog = true }) {
                    Text("Pick")
                }
            }
        )

        if (deliveryDateTimeShowDialog) {
            TimePickerDialog(
                onDismissRequest = { deliveryDateTimeShowDialog = false },
                confirmButton = {
                    Button(onClick = {
                        order?.let {
                            deliveryDateTimeVisual = it.deliveryDateTime
                                .withHour(deliveryDateTime.hour)
                                .withMinute(deliveryDateTime.minute)
                                .format(formatter)
                        }
                        deliveryDateTimeShowDialog = false
                    }) {
                        Text("OK")
                    }
                },
                title = {
                    Text("Pick hour")
                },
            ) {
                TimePicker(state = deliveryDateTime)
            }
        }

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
                val newDeliveryDateTime = (order?.deliveryDateTime ?: LocalDateTime.now())
                    .withHour(deliveryDateTime.hour)
                    .withMinute(deliveryDateTime.minute)
                    .withSecond(0)

                val updatedOrder = Order(
                    id = orderId,
                    deliveryClientName = clientName,
                    deliveryDateTime = newDeliveryDateTime,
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
