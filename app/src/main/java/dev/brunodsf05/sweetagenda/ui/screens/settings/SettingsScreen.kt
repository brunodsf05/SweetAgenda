package dev.brunodsf05.sweetagenda.ui.screens.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.brunodsf05.sweetagenda.R
import dev.brunodsf05.sweetagenda.data.repository.ThemePolarity
import dev.brunodsf05.sweetagenda.ui.composables.AppScaffold
import dev.brunodsf05.sweetagenda.ui.composables.TopBarHeader
import androidx.compose.ui.res.stringResource as t

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val themePolarity by viewModel.themePolarity.collectAsStateWithLifecycle()
    var showDeleteAllDialog by remember { mutableStateOf(false) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            uri?.let { uri ->
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val jsonString = stream.bufferedReader().use { it.readText() }
                    viewModel.importData(jsonString)
                }
            }
        }
    )

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
        onResult = { uri ->
            uri?.let {
                viewModel.exportData { jsonString ->
                    context.contentResolver.openOutputStream(it)?.use { stream ->
                        stream.write(jsonString.toByteArray())
                    }
                }
            }
        }
    )

    AppScaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                ),
                title = {
                    TopBarHeader(
                        t(R.string.screen_settings_title),
                        t(R.string.screen_settings_subtitle)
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
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionTitle(R.string.screen_settings_section_data_title)

            Button(
                onClick = { importLauncher.launch(arrayOf("application/json")) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(t(R.string.screen_settings_section_data_action_import))
            }

            Button(
                onClick = { exportLauncher.launch("backup.json") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(t(R.string.screen_settings_section_data_action_export))
            }

            Button(
                onClick = { showDeleteAllDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text(t(R.string.screen_settings_section_data_action_deleteeverything))
            }

            if (showDeleteAllDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteAllDialog = false },
                    title = { Text(t(R.string.screen_settings_section_data_action_deleteeverything_dialog_title)) },
                    text = { Text(t(R.string.screen_settings_section_data_action_deleteeverything_dialog_message)) },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                viewModel.deleteAll()
                                showDeleteAllDialog = false
                            }
                        ) {
                            Text(t(R.string.screen_common_action_yes))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteAllDialog = false }) {
                            Text(t(R.string.screen_common_action_no))
                        }
                    }
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface)

            SectionTitle(R.string.screen_settings_section_style_title)
            ThemeSelector(
                selectedPolarity = themePolarity,
                onPolarityChange = { viewModel.setThemePolarity(it) }
            )
        }
    }
}

@Composable
private fun SectionTitle(@StringRes id: Int, small: Boolean = false) {
    val style = if (small) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleLarge
    Text(t(id), style = style)
}

@Composable
fun ThemeSelector(
    selectedPolarity: ThemePolarity,
    onPolarityChange: (ThemePolarity) -> Unit
) {
    val options = listOf(
        ThemePolarity.LIGHT to R.string.screen_settings_section_style_action_setpolarity_light,
        ThemePolarity.AUTO to R.string.screen_settings_section_style_action_setpolarity_auto,
        ThemePolarity.DARK to R.string.screen_settings_section_style_action_setpolarity_dark
    )
    val icons = listOf(
        Icons.Rounded.LightMode,
        Icons.Rounded.BrightnessAuto,
        Icons.Rounded.DarkMode
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        SectionTitle(R.string.screen_settings_section_style_action_setpolarity_title, small = true)
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth()
        ) {
            options.forEachIndexed { index, (polarity, labelRes) ->
                SegmentedButton(
                    selected = polarity == selectedPolarity,
                    onClick = { onPolarityChange(polarity) },
                    shape = SegmentedButtonDefaults.itemShape(index, options.size),
                    icon = {}
                ) {
                    Icon(
                        imageVector = icons[index],
                        contentDescription = t(labelRes)
                    )
                }
            }
        }
    }
}
