package io.github.viktsys.entrevistacaju.repository

import io.github.viktsys.entrevistacaju.domain.MerchantCategoryMapping
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface MerchantCategoryMappingRepository : JpaRepository<MerchantCategoryMapping, Long> {

    fun findByActiveTrue(): List<MerchantCategoryMapping>

    @Query("SELECT m FROM MerchantCategoryMapping m WHERE m.active = true ORDER BY m.priority DESC, m.merchantPattern DESC")
    fun findByActiveTrueOrderByPriorityDesc(): List<MerchantCategoryMapping>
}
