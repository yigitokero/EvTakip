package com.yigitokero.evtakip.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yigitokero.evtakip.data.local.entity.MaintenanceTemplateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TemplateDao {
    @Query("SELECT * FROM maintenance_templates ORDER BY deviceCategory ASC, title ASC")
    fun observeAll(): Flow<List<MaintenanceTemplateEntity>>

    @Query("SELECT * FROM maintenance_templates WHERE deviceCategory = :category ORDER BY title ASC")
    fun observeByCategory(category: String): Flow<List<MaintenanceTemplateEntity>>

    @Query("SELECT COUNT(*) FROM maintenance_templates")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(templates: List<MaintenanceTemplateEntity>)
}
