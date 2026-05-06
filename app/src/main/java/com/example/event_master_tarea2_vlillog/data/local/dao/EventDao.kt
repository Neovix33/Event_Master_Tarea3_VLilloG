package com.example.event_master_tarea2_vlillog.data.local.dao

import androidx.room.*
import com.example.event_master_tarea2_vlillog.data.local.entity.CategoryEntity
import com.example.event_master_tarea2_vlillog.data.local.entity.EventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("SELECT * FROM categories")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity): Long

    @Query("SELECT * FROM events WHERE categoryId = :categoryId")
    fun getEventsForCategory(categoryId: Long): Flow<List<EventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: EventEntity)

    @Transaction
    @Query("SELECT * FROM categories")
    fun getCategoriesWithEvents(): Flow<List<CategoryWithEvents>>
}

data class CategoryWithEvents(
    @Embedded val category: CategoryEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "categoryId"
    )
    val events: List<EventEntity>
)
