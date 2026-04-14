package dev.brunodsf05.sweetagenda.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.brunodsf05.sweetagenda.data.model.Order
import dev.brunodsf05.sweetagenda.data.repository.OrderRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class SettingsViewModel(private val repository: OrderRepository) : ViewModel() {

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
