package com.yigitokero.evtakip.data.repository

import com.yigitokero.evtakip.data.local.dao.TemplateDao
import com.yigitokero.evtakip.data.local.entity.MaintenanceTemplateEntity
import com.yigitokero.evtakip.domain.TemplateDefinition
import com.yigitokero.evtakip.domain.TemplateSeed
import com.yigitokero.evtakip.domain.TemplateSourceType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TemplateRepository(private val templateDao: TemplateDao) {

    fun observeAll(): Flow<List<TemplateDefinition>> =
        templateDao.observeAll().map { list -> list.map { it.toDefinition() } }

    fun observeByCategory(category: String): Flow<List<TemplateDefinition>> =
        templateDao.observeByCategory(category).map { list -> list.map { it.toDefinition() } }

    suspend fun ensureSeeded() {
        if (templateDao.count() == 0) {
            templateDao.insertAll(
                TemplateSeed.all.map { template ->
                    MaintenanceTemplateEntity(
                        key = template.key,
                        deviceCategory = template.deviceCategory,
                        title = template.title,
                        description = template.description,
                        recommendedMonths = template.recommendedMonths.joinToString(","),
                        recurrenceMonths = template.recurrenceMonths,
                        requiresProfessional = template.requiresProfessional,
                        sourceType = template.sourceType.name,
                        sourceNote = template.sourceNote,
                    )
                }
            )
        }
    }

    private fun MaintenanceTemplateEntity.toDefinition(): TemplateDefinition =
        TemplateDefinition(
            key = key,
            deviceCategory = deviceCategory,
            title = title,
            description = description,
            recommendedMonths = recommendedMonths.split(",")
                .mapNotNull { it.trim().toIntOrNull() }
                .filter { it in 1..12 },
            recurrenceMonths = recurrenceMonths,
            requiresProfessional = requiresProfessional,
            sourceType = TemplateSourceType.entries.firstOrNull { it.name == sourceType }
                ?: TemplateSourceType.GENERAL,
            sourceNote = sourceNote,
        )
}
