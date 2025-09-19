package io.github.viktsys.entrevistacaju.repository

import io.github.viktsys.entrevistacaju.domain.BalanceCategory
import io.github.viktsys.entrevistacaju.domain.CardBalance
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import jakarta.persistence.LockModeType
import java.util.*

@Repository
interface CardBalanceRepository : JpaRepository<CardBalance, Long> {

    fun findByAccountIdAndCategory(accountId: String, category: BalanceCategory): Optional<CardBalance>

    fun findByAccountId(accountId: String): List<CardBalance>

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT cb FROM CardBalance cb WHERE cb.accountId = :accountId AND cb.category = :category")
    fun findByAccountIdAndCategoryWithLock(accountId: String, category: BalanceCategory): Optional<CardBalance>
}
