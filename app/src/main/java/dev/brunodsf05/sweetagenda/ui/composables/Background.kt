package dev.brunodsf05.sweetagenda.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import dev.brunodsf05.sweetagenda.ui.theme.SweetAgendaTheme

@Composable
fun Background(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val gradientBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primaryContainer,
            if (darkTheme) Color.Black else Color.White
        )
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradientBrush)
    ) {
        content()
    }
}

@Preview(showBackground = true)
@Composable
fun BackgroundPreview() {
    SweetAgendaTheme(dynamicColor = false) {
        Background {
            // Preview content
        }
    }
}
