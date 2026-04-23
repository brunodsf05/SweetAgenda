package dev.brunodsf05.sweetagenda.ui.screens.ordereditor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.brunodsf05.sweetagenda.R
import dev.brunodsf05.sweetagenda.core.PriceParsingError
import dev.brunodsf05.sweetagenda.core.parsePriceFromString
import dev.brunodsf05.sweetagenda.core.parsePriceToString
import dev.brunodsf05.sweetagenda.data.model.Order
import dev.brunodsf05.sweetagenda.data.model.OrderStatus
import dev.brunodsf05.sweetagenda.ui.composables.AppScaffold
import dev.brunodsf05.sweetagenda.ui.composables.MyDropdown
import dev.brunodsf05.sweetagenda.ui.composables.MyTextField
import dev.brunodsf05.sweetagenda.ui.composables.TopBarHeader
import java.time.format.DateTimeFormatter
import androidx.compose.ui.res.stringResource as t

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderEditorScreen(
    viewModel: OrderEditorViewModel, onBack: () -> Unit
) {
    val order by viewModel.order.collectAsState()

    var clientName by remember { mutableStateOf("") }
    val deliveryTime = rememberTimePickerState(is24Hour = true)
    val deliveryDate = rememberDatePickerState()
    var deliveryAddress by remember { mutableStateOf("") }
    var price by remember { mutableLongStateOf(0L) }
    var status by remember { mutableStateOf(OrderStatus.NOT_STARTED) }
    var description by remember { mutableStateOf("") }

    var priceFieldText by remember { mutableStateOf("") }
    var priceFieldError: String? by remember { mutableStateOf(null) }

    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    var deliveryDateShowDialog by remember { mutableStateOf(false) }
    var deliveryTimeShowDialog by remember { mutableStateOf(false) }
    var deliveryDateVisual by remember { mutableStateOf("") }
    var deliveryTimeVisual by remember { mutableStateOf("") }

    LaunchedEffect(order) {
        order.let {
            clientName = it.deliveryClientName
            deliveryAddress = it.deliveryAddress ?: ""
            price = it.price
            status = it.status
            description = it.description ?: ""
            deliveryTime.hour = it.deliveryDateTime.hour
            deliveryTime.minute = it.deliveryDateTime.minute
            deliveryDate.selectedDateMillis = it.deliveryDateTime
                .atZone(java.time.ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()

            deliveryDateVisual = it.deliveryDateTime.format(dateFormatter)
            deliveryTimeVisual = it.deliveryDateTime.format(timeFormatter)

            priceFieldText = parsePriceToString(it.price)
            priceFieldError = ""
        }
    }


    AppScaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                ),
                title = {
                    TopBarHeader(
                        t(R.string.screen_ordereditor_title),
                        t(R.string.screen_ordereditor_mode_create_subtitle)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = t(R.string.screen_common_action_return)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val selectedDate = deliveryDate.selectedDateMillis?.let {
                        java.time.Instant.ofEpochMilli(it)
                            .atZone(java.time.ZoneOffset.UTC)
                            .toLocalDate()
                    } ?: order.deliveryDateTime.toLocalDate()

                    val newDeliveryDateTime = selectedDate.atTime(
                        deliveryTime.hour,
                        deliveryTime.minute,
                        0
                    )

                    val updatedOrder = Order(
                        id = order.id,
                        deliveryClientName = clientName,
                        deliveryDateTime = newDeliveryDateTime,
                        deliveryAddress = deliveryAddress.ifBlank { null },
                        price = price,
                        status = status,
                        description = description.ifBlank { null }
                    )
                    viewModel.saveOrder(updatedOrder)
                    onBack()
                }
            ) {
                Icon(Icons.Rounded.Save, t(R.string.screen_common_action_save))
            }
        }
    ) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .padding(padding)
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(horizontal = 8.dp)
                .verticalScroll(rememberScrollState())
                .imePadding()
        ) {
            MyTextField(
                value = clientName,
                onValueChange = { clientName = it },
                label = t(R.string.screen_ordereditor_field_clientname),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MyTextField(
                    value = deliveryDateVisual,
                    onValueChange = {},
                    onClick = { deliveryDateShowDialog = true },
                    label = t(R.string.screen_ordereditor_field_deliverydate),
                    modifier = Modifier.weight(1f),
                )

                MyTextField(
                    value = deliveryTimeVisual,
                    onValueChange = {},
                    onClick = { deliveryTimeShowDialog = true },
                    label = t(R.string.screen_ordereditor_field_deliverytime),
                    modifier = Modifier.weight(1f),
                )
            }

            if (deliveryDateShowDialog) {
                DatePickerDialog(
                    onDismissRequest = { deliveryDateShowDialog = false },
                    confirmButton = {
                        Button(onClick = {
                            deliveryDate.selectedDateMillis?.let { millis ->
                                val localDate = java.time.Instant.ofEpochMilli(millis)
                                    .atZone(java.time.ZoneOffset.UTC)
                                    .toLocalDate()
                                deliveryDateVisual = localDate.format(dateFormatter)
                            }
                            deliveryDateShowDialog = false
                        }) {
                            Text(t(R.string.screen_common_action_save))
                        }
                    },
                    dismissButton = {
                        Button(onClick = { deliveryDateShowDialog = false }) {
                            Text(t(R.string.screen_common_action_cancel))
                        }
                    }
                ) {
                    DatePicker(state = deliveryDate)
                }
            }

            if (deliveryTimeShowDialog) {
                TimePickerDialog(
                    onDismissRequest = { deliveryTimeShowDialog = false },
                    confirmButton = {
                        Button(onClick = {
                            order.let {
                                deliveryTimeVisual = it.deliveryDateTime
                                    .withHour(deliveryTime.hour)
                                    .withMinute(deliveryTime.minute)
                                    .format(timeFormatter)
                            }
                            deliveryTimeShowDialog = false
                        }) {
                            Text(t(R.string.screen_common_action_cancel))
                        }
                    },
                    title = {
                        Text(t(R.string.screen_ordereditor_popup_deliverytime))
                    },
                ) {
                    TimePicker(state = deliveryTime)
                }
            }

            MyTextField(
                value = deliveryAddress,
                onValueChange = { deliveryAddress = it },
                label = t(R.string.screen_ordereditor_field_deliveryaddress),
                modifier = Modifier.fillMaxWidth()
            )

            val priceErrors = mapOf(
                PriceParsingError.NON_NUMERIC to t(R.string.screen_ordereditor_field_price_error_nonnumeric),
                PriceParsingError.HAS_MORE_THAN_TWO_DECIMALS to t(R.string.screen_ordereditor_field_price_error_hasmorethantwodecimals),
            )

            MyTextField(
                value = priceFieldText,
                label = t(R.string.screen_ordereditor_field_price),
                error = priceFieldError,
                onValueChange = { line ->
                    priceFieldText = line
                    parsePriceFromString(line).let { parsedPrice ->
                        val (cents, error) = parsedPrice
                        price = cents
                        priceFieldError = error?.let { priceErrors[it] }
                    }
                },
                maxLines = 1,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            MyTextField(
                value = description,
                onValueChange = { description = it },
                label = t(R.string.screen_ordereditor_field_description),
                minLines = 6,
                modifier = Modifier.fillMaxWidth()
            )

            val statusOptions = mapOf(
                OrderStatus.NOT_STARTED to t(R.string.data_enum_orderstatus_notstarted),
                OrderStatus.IN_PROGRESS to t(R.string.data_enum_orderstatus_inprogress),
                OrderStatus.FINISHED to t(R.string.data_enum_orderstatus_finished),
                OrderStatus.DELIVERED to t(R.string.data_enum_orderstatus_delivered),
                OrderStatus.CANCELED to t(R.string.data_enum_orderstatus_canceled),
            )

            MyDropdown(
                label = t(R.string.screen_ordereditor_field_status),
                options = statusOptions,
                selected = status,
                onSelectedChange = { status = it }
            ) { key, onClick ->
                val icon = when (key) {
                    OrderStatus.NOT_STARTED -> Icons.Rounded.Schedule
                    OrderStatus.IN_PROGRESS -> Icons.Rounded.Sync
                    OrderStatus.FINISHED -> Icons.Rounded.CheckCircle
                    OrderStatus.DELIVERED -> Icons.Rounded.LocalShipping
                    OrderStatus.CANCELED -> Icons.Rounded.Cancel
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onClick)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(icon, contentDescription = null)
                    Text(text = statusOptions[key] ?: "")
                }
            }
        }
    }
}