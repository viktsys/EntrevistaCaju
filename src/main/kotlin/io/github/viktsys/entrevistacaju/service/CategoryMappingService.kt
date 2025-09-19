package io.github.viktsys.entrevistacaju.service

import io.github.viktsys.entrevistacaju.domain.BalanceCategory
import io.github.viktsys.entrevistacaju.repository.MccCategoryMappingRepository
import io.github.viktsys.entrevistacaju.repository.MerchantCategoryMappingRepository
import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Service

@Service
class CategoryMappingService(
    private val mccCategoryMappingRepository: MccCategoryMappingRepository,
    private val merchantCategoryMappingRepository: MerchantCategoryMappingRepository
) {

    @Cacheable("merchantCategories")
    fun getCategoryForTransaction(mcc: String, merchant: String): BalanceCategory {
        // L3: Merchant-dependent categorization (merchant name has precedence over MCC)
        val merchantCategory = getMerchantCategory(merchant)
        if (merchantCategory != null) {
            return merchantCategory
        }

        // L1: MCC-based categorization from database
        return getMccCategory(mcc)
    }

    private fun getMerchantCategory(merchant: String): BalanceCategory? {
        val merchantMappings = merchantCategoryMappingRepository.findByActiveTrueOrderByPriorityDesc()

        return merchantMappings
            .firstOrNull { mapping ->
                merchant.uppercase().contains(mapping.merchantPattern.uppercase())
            }
            ?.category
    }

    private fun getMccCategory(mcc: String): BalanceCategory {
        return mccCategoryMappingRepository.findByMccAndActiveTrue(mcc)
            .map { it.category }
            .orElse(BalanceCategory.CASH) // Default fallback
    }
}
