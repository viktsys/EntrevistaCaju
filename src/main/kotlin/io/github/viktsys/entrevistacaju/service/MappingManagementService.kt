package io.github.viktsys.entrevistacaju.service

import io.github.viktsys.entrevistacaju.domain.MccCategoryMapping
import io.github.viktsys.entrevistacaju.domain.MerchantCategoryMapping
import io.github.viktsys.entrevistacaju.dto.CreateMccMappingRequest
import io.github.viktsys.entrevistacaju.dto.CreateMerchantMappingRequest
import io.github.viktsys.entrevistacaju.dto.MccCategoryMappingDto
import io.github.viktsys.entrevistacaju.dto.MerchantCategoryMappingDto
import io.github.viktsys.entrevistacaju.repository.MccCategoryMappingRepository
import io.github.viktsys.entrevistacaju.repository.MerchantCategoryMappingRepository
import org.springframework.cache.annotation.CacheEvict
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class MappingManagementService(
    private val mccCategoryMappingRepository: MccCategoryMappingRepository,
    private val merchantCategoryMappingRepository: MerchantCategoryMappingRepository
) {

    fun getAllMccMappings(): List<MccCategoryMappingDto> {
        return mccCategoryMappingRepository.findAll().map { it.toDto() }
    }

    fun getAllMerchantMappings(): List<MerchantCategoryMappingDto> {
        return merchantCategoryMappingRepository.findAll().map { it.toDto() }
    }

    @Transactional
    @CacheEvict(value = ["merchantCategories"], allEntries = true)
    fun createMccMapping(request: CreateMccMappingRequest): MccCategoryMappingDto {
        val mapping = MccCategoryMapping(
            mcc = request.mcc,
            category = request.category
        )
        val savedMapping = mccCategoryMappingRepository.save(mapping)
        return savedMapping.toDto()
    }

    @Transactional
    @CacheEvict(value = ["merchantCategories"], allEntries = true)
    fun createMerchantMapping(request: CreateMerchantMappingRequest): MerchantCategoryMappingDto {
        val mapping = MerchantCategoryMapping(
            merchantPattern = request.merchantPattern,
            category = request.category,
            priority = request.priority
        )
        val savedMapping = merchantCategoryMappingRepository.save(mapping)
        return savedMapping.toDto()
    }

    @Transactional
    @CacheEvict(value = ["merchantCategories"], allEntries = true)
    fun deactivateMccMapping(id: Long): Boolean {
        return mccCategoryMappingRepository.findById(id).map { mapping ->
            mapping.active = false
            mccCategoryMappingRepository.save(mapping)
            true
        }.orElse(false)
    }

    @Transactional
    @CacheEvict(value = ["merchantCategories"], allEntries = true)
    fun deactivateMerchantMapping(id: Long): Boolean {
        return merchantCategoryMappingRepository.findById(id).map { mapping ->
            mapping.active = false
            merchantCategoryMappingRepository.save(mapping)
            true
        }.orElse(false)
    }

    private fun MccCategoryMapping.toDto() = MccCategoryMappingDto(
        id = id,
        mcc = mcc,
        category = category,
        active = active
    )

    private fun MerchantCategoryMapping.toDto() = MerchantCategoryMappingDto(
        id = id,
        merchantPattern = merchantPattern,
        category = category,
        active = active,
        priority = priority
    )
}
