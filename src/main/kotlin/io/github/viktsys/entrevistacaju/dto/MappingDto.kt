package io.github.viktsys.entrevistacaju.dto

import io.github.viktsys.entrevistacaju.domain.BalanceCategory

data class MccCategoryMappingDto(
    val id: Long? = null,
    val mcc: String,
    val category: BalanceCategory,
    val active: Boolean = true
)

data class MerchantCategoryMappingDto(
    val id: Long? = null,
    val merchantPattern: String,
    val category: BalanceCategory,
    val active: Boolean = true,
    val priority: Int = 0
)

data class CreateMccMappingRequest(
    val mcc: String,
    val category: BalanceCategory
)

data class CreateMerchantMappingRequest(
    val merchantPattern: String,
    val category: BalanceCategory,
    val priority: Int = 0
)
