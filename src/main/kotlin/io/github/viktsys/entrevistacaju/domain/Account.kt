package io.github.viktsys.entrevistacaju.domain

import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "accounts")
data class Account(
    @Id
    val id: String,

    @OneToMany(mappedBy = "accountId", cascade = [CascadeType.ALL], fetch = FetchType.EAGER)
    var cardBalances: MutableList<CardBalance> = mutableListOf()
) {
    fun getBalance(category: BalanceCategory): BigDecimal {
        return cardBalances.find { it.category == category }?.balance ?: BigDecimal.ZERO
    }

    fun debit(category: BalanceCategory, amount: BigDecimal): Boolean {
        val cardBalance = cardBalances.find { it.category == category }
        return cardBalance?.debit(amount) ?: false
    }

    fun hasBalance(category: BalanceCategory, amount: BigDecimal): Boolean {
        return cardBalances.find { it.category == category }?.hasBalance(amount) ?: false
    }
}

enum class BalanceCategory {
    FOOD, MEAL, CASH
}
