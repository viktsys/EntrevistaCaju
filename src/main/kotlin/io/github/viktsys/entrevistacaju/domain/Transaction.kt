package io.github.viktsys.entrevistacaju.domain

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "transactions")
data class Transaction(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "account_id")
    val accountId: String,

    @Column(precision = 10, scale = 2)
    val amount: BigDecimal,

    val mcc: String,

    val merchant: String,

    @Enumerated(EnumType.STRING)
    val status: TransactionStatus,

    @Enumerated(EnumType.STRING)
    val category: BalanceCategory,

    @Column(name = "created_at")
    val createdAt: LocalDateTime = LocalDateTime.now()
)

enum class TransactionStatus {
    APPROVED, REJECTED, ERROR
}
