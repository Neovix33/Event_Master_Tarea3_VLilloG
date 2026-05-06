package com.example.event_master_tarea2_vlillog.ui.theme.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.event_master_tarea2_vlillog.data.local.dao.CategoryWithEvents
import com.example.event_master_tarea2_vlillog.ui.theme.components.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EventViewModel @Inject constructor(
    private val repository: CategoryRepository
) : ViewModel() {

    // Convertimos el Flow del repositorio en un StateFlow que la UI pueda observar
    val categoriesState: StateFlow<List<CategoryWithEvents>> = repository.categoriesWithEvents
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addCategory(name: String) {
        viewModelScope.launch {
            repository.insertCategory(name)
        }
    }

    fun addEventToCategory(categoryId: Long, title: String, description: String, date: String) {
        viewModelScope.launch {
            repository.insertEvent(categoryId, title, description, date)
        }
    }

    // Función auxiliar para buscar una categoría por nombre en el estado actual
    fun getCategoryById(id: Long): CategoryWithEvents? {
        return categoriesState.value.find { it.category.id == id }
    }
}
