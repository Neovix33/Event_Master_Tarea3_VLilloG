package com.example.event_master_tarea2_vlillog.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.event_master_tarea2_vlillog.data.local.dao.EventDao
import com.example.event_master_tarea2_vlillog.data.local.entity.CategoryEntity
import com.example.event_master_tarea2_vlillog.data.local.entity.EventEntity

@Database(entities = [CategoryEntity::class, EventEntity::class], version = 1)
abstract class EventDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
}
