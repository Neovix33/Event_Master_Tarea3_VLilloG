package com.example.event_master_tarea2_vlillog.ui.theme.components

import com.example.event_master_tarea2_vlillog.data.local.entity.CategoryEntity
import com.example.event_master_tarea2_vlillog.data.local.dao.CategoryWithEvents
import com.example.event_master_tarea2_vlillog.data.local.dao.EventDao
import com.example.event_master_tarea2_vlillog.data.local.entity.EventEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepository @Inject constructor(
    private val eventDao: EventDao
) {
    // Obtenemos todas las categorías con sus eventos como un Flujo (Flow)
    val categoriesWithEvents: Flow<List<CategoryWithEvents>> = eventDao.getCategoriesWithEvents()

    suspend fun insertCategory(name: String) {
        eventDao.insertCategory(CategoryEntity(name = name))
    }

    suspend fun insertEvent(categoryId: Long, title: String, description: String, date: String) {
        eventDao.insertEvent(
            EventEntity(
                categoryId = categoryId,
                title = title,
                description = description,
                date = date
            )
        )
    }
}
