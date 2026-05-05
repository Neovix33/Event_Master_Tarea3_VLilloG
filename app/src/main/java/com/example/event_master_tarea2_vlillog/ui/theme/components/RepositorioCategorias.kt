package com.example.event_master_tarea2_vlillog.ui.theme.components

import androidx.compose.runtime.mutableStateListOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepository @Inject constructor() {

    val categories = mutableStateListOf(
        Category("Música"),
        Category("Deportes"),
        Category("Tecnología"),
        Category("Arte")
    )

}