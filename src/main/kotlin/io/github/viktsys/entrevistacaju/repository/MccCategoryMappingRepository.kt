package io.github.viktsys.entrevistacaju.repository

import io.github.viktsys.entrevistacaju.domain.BalanceCategory
import io.github.viktsys.entrevistacaju.domain.MccCategoryMapping
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface MccCategoryMappingRepository : JpaRepository<MccCategoryMapping, Long> {

    fun findByMccAndActiveTrue(mcc: String): Optional<MccCategoryMapping>

    fun findByActiveTrue(): List<MccCategoryMapping>
}
