package io.github.viktsys.entrevistacaju.repository

import io.github.viktsys.entrevistacaju.domain.Transaction
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface TransactionRepository : JpaRepository<Transaction, Long>
