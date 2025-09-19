package io.github.viktsys.entrevistacaju.domain

import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "card_balances")
data class CardBalance(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "account_id")
    val accountId: String,

    @Enumerated(EnumType.STRING)
    val category: BalanceCategory,

    @Column(precision = 10, scale = 2)
    var balance: BigDecimal = BigDecimal.ZERO
) {
    fun debit(amount: BigDecimal): Boolean {
        if (balance >= amount) {
            balance = balance.subtract(amount)
            return true
        }
        return false
    }

    fun hasBalance(amount: BigDecimal): Boolean {
        return balance >= amount
    }
}
