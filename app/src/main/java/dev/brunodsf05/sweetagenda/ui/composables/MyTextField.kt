package dev.brunodsf05.sweetagenda.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun MyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    readOnly: Boolean = onClick != null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    textStyle: TextStyle = TextStyle.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    error: String? = null,
) {
    val fieldStylePadding = 12.dp
    val fieldStyleRoundness = RoundedCornerShape(8.dp)
    val fieldStyleText = MaterialTheme.typography.bodyMedium
        .merge(TextStyle(color = MaterialTheme.colorScheme.onBackground))
        .merge(textStyle)

    val isClickable = onClick != null

    Column(modifier) {
        Row(
            modifier = Modifier
                .padding(horizontal = fieldStylePadding)
        ) {
            Text(
                text = label,
                style = fieldStyleText,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier
                    .padding(start = fieldStylePadding)
                    .weight(1f)
            )

            if (error is String) Text(
                text = error,
                textAlign = TextAlign.Right,
                style = fieldStyleText,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .padding(end = fieldStylePadding)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, fieldStyleRoundness)
                .background(MaterialTheme.colorScheme.background, fieldStyleRoundness)
                .innerShadow(fieldStyleRoundness, Shadow(5.dp, Color.Black.copy(0.3f)))
                .clickable(enabled = isClickable) {
                    onClick?.invoke()
                }
                .padding(fieldStylePadding)
        ) {
            if (isClickable) {
                Text(
                    text = value,
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = fieldStyleText,
                    keyboardOptions = keyboardOptions,
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    singleLine = singleLine,
                    maxLines = maxLines,
                    minLines = minLines,
                    readOnly = readOnly,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun <T> MyDropdown(
    label: String,
    options: Map<T, String>,
    selected: T?,
    onSelectedChange: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }

    val selectedText = selected?.let { options[it] } ?: ""

    MyTextField(
        value = selectedText,
        onValueChange = {},
        label = label,
        modifier = modifier,
        onClick = { showDialog = true }
    )

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {},
            title = {
                Text(text = label)
            },
            text = {
                Column {
                    options.forEach { (key, value) ->
                        Text(
                            text = value,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectedChange(key)
                                    showDialog = false
                                }
                                .padding(12.dp)
                        )
                    }
                }
            }
        )
    }
}

@Preview
@Composable
private fun Preview() {
    Background {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(8.dp)
        ) {
            MyTextField("Input", {}, "Label", error = "Error")
            MyTextField("Clickable", {}, "Label", onClick = {})
        }
    }
}