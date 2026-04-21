package dev.brunodsf05.sweetagenda.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.brunodsf05.sweetagenda.data.model.Order
import dev.brunodsf05.sweetagenda.data.repository.OrderRepository
import dev.brunodsf05.sweetagenda.data.repository.ThemePolarity
import dev.brunodsf05.sweetagenda.data.repository.ThemeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class SettingsViewModel(
    private val repository: OrderRepository,
    private val themeRepository: ThemeRepository
) : ViewModel() {

    val themePolarity: StateFlow<ThemePolarity> = themeRepository.themePolarity
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ThemePolarity.AUTO
        )

    fun setThemePolarity(polarity: ThemePolarity) {
        viewModelScope.launch {
            themeRepository.setThemePolarity(polarity)
        }
    }

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun exportData(onResult: (String) -> Unit) {
        viewModelScope.launch {
            val orders = repository.getOrders().first()
            val backup = BackupWrapper(data = orders)
            onResult(json.encodeToString(backup))
        }
    }

    fun importData(jsonString: String) {
        viewModelScope.launch {
            try {
                val backup = json.decodeFromString<BackupWrapper>(jsonString)
                val orders = backup.data.map { it.copy(id = 0) }
                repository.deleteAllOrders()
                repository.saveOrders(orders)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteAll() {
        viewModelScope.launch {
            repository.deleteAllOrders()
        }
    }
}

@Serializable
private data class BackupMeta(val version: Int = 1)

@Serializable
private data class BackupWrapper(
    val meta: BackupMeta = BackupMeta(),
    val data: List<Order>
)
