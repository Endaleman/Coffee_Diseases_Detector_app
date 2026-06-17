package com.project.coffeediseasedetectapp.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class HistoryRepository {
    private val _historyItems = MutableStateFlow<List<HistoryItem>>(emptyList())
    val historyItems: StateFlow<List<HistoryItem>> = _historyItems.asStateFlow()

    fun addHistoryItem(item: HistoryItem) {
        val currentList = _historyItems.value.toMutableList()
        currentList.add(0, item) // Add to the beginning of the list
        _historyItems.value = currentList
    }

    fun deleteHistoryItem(id: String) {
        val currentList = _historyItems.value.toMutableList()
        currentList.removeAll { it.id == id }
        _historyItems.value = currentList
    }

    fun clearHistory() {
        _historyItems.value = emptyList()
    }

    companion object {
        private var instance: HistoryRepository? = null

        fun getInstance(): HistoryRepository {
            return instance ?: synchronized(this) {
                instance ?: HistoryRepository().also { instance = it }
            }
        }
    }
}
