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
import java.time.format.DateTimeFormatter
import dev.brunodsf05.sweetagenda.R
import androidx.compose.ui.res.stringResource as t

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderEditorScreen(
    viewModel: OrderEditorViewModel, onBack: () -> Unit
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

    LaunchedEffect(order) {
        order.let {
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
        // TODO: Replace with title that changes based if it is editing or creating
        Text("Edit Order ${order.id}", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.size(16.dp))

        OutlinedTextField(
            value = clientName,
            onValueChange = { clientName = it },
            label = { Text(t(R.string.screen_ordereditor_field_clientname)) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.size(8.dp))

        OutlinedTextField(
            value = deliveryDateTimeVisual,
            onValueChange = {},
            label = { Text(t(R.string.screen_ordereditor_field_deliverydatetime)) },
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            enabled = true,
            trailingIcon = {
                TextButton(onClick = { deliveryDateTimeShowDialog = true }) {
                    Text("Pick") // TODO: Replace with better UI
                }
            }
        )

        if (deliveryDateTimeShowDialog) {
            TimePickerDialog(
                onDismissRequest = { deliveryDateTimeShowDialog = false },
                confirmButton = {
                    Button(onClick = {
                        order.let {
                            deliveryDateTimeVisual = it.deliveryDateTime
                                .withHour(deliveryDateTime.hour)
                                .withMinute(deliveryDateTime.minute)
                                .format(formatter)
                        }
                        deliveryDateTimeShowDialog = false
                    }) {
                        Text(t(R.string.screen_common_action_cancel))
                    }
                },
                title = {
                    Text(t(R.string.screen_ordereditor_popup_deliverytime))
                },
            ) {
                TimePicker(state = deliveryDateTime)
            }
        }

        Spacer(modifier = Modifier.size(8.dp))

        OutlinedTextField(
            value = deliveryAddress,
            onValueChange = { deliveryAddress = it },
            label = { Text(t(R.string.screen_ordereditor_field_deliveryaddress)) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.size(8.dp))

        OutlinedTextField(
            value = price,
            onValueChange = { price = it },
            label = { Text(t(R.string.screen_ordereditor_field_price)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.size(8.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text(t(R.string.screen_ordereditor_field_description)) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.size(16.dp))

        Button(
            onClick = {
                val newDeliveryDateTime = (order.deliveryDateTime)
                    .withHour(deliveryDateTime.hour)
                    .withMinute(deliveryDateTime.minute)
                    .withSecond(0)

                val updatedOrder = Order(
                    id = order.id,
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
            Text(t(R.string.screen_common_action_save))
        }

        Spacer(modifier = Modifier.size(8.dp))

        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text(t(R.string.screen_common_action_return))
        }
    }
}