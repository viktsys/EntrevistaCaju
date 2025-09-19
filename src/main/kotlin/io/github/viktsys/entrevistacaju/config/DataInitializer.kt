package io.github.viktsys.entrevistacaju.config

import io.github.viktsys.entrevistacaju.domain.*
import io.github.viktsys.entrevistacaju.repository.AccountRepository
import io.github.viktsys.entrevistacaju.repository.CardBalanceRepository
import io.github.viktsys.entrevistacaju.repository.MccCategoryMappingRepository
import io.github.viktsys.entrevistacaju.repository.MerchantCategoryMappingRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import java.math.BigDecimal

@Component
class DataInitializer(
    private val accountRepository: AccountRepository,
    private val cardBalanceRepository: CardBalanceRepository,
    private val mccCategoryMappingRepository: MccCategoryMappingRepository,
    private val merchantCategoryMappingRepository: MerchantCategoryMappingRepository
) : CommandLineRunner {

    override fun run(vararg args: String?) {
        initializeMccMappings()
        initializeMerchantMappings()
        initializeTestAccounts()

        println("Database initialized with MCC mappings, merchant mappings and test accounts!")
    }

    private fun initializeMccMappings() {
        if (mccCategoryMappingRepository.count() == 0L) {
            val mccMappings = listOf(
                MccCategoryMapping(mcc = "5411", category = BalanceCategory.FOOD),
                MccCategoryMapping(mcc = "5412", category = BalanceCategory.FOOD),
                MccCategoryMapping(mcc = "5811", category = BalanceCategory.MEAL),
                MccCategoryMapping(mcc = "5812", category = BalanceCategory.MEAL)
            )
            mccCategoryMappingRepository.saveAll(mccMappings)
            println("MCC category mappings created!")
        }
    }

    private fun initializeMerchantMappings() {
        if (merchantCategoryMappingRepository.count() == 0L) {
            val merchantMappings = listOf(
                MerchantCategoryMapping(
                    merchantPattern = "UBER EATS",
                    category = BalanceCategory.MEAL,
                    priority = 100
                ),
                MerchantCategoryMapping(
                    merchantPattern = "UBER TRIP",
                    category = BalanceCategory.CASH,
                    priority = 90
                ),
                MerchantCategoryMapping(
                    merchantPattern = "PAG*",
                    category = BalanceCategory.CASH,
                    priority = 80
                ),
                MerchantCategoryMapping(
                    merchantPattern = "PICPAY*BILHETEUNICO",
                    category = BalanceCategory.CASH,
                    priority = 70
                )
            )
            merchantCategoryMappingRepository.saveAll(merchantMappings)
            println("Merchant category mappings created!")
        }
    }

    private fun initializeTestAccounts() {
        if (accountRepository.count() == 0L) {
            // Create test accounts with initial balances
            createAccountWithBalances("123",
                mapOf(
                    BalanceCategory.FOOD to BigDecimal("500.00"),
                    BalanceCategory.MEAL to BigDecimal("300.00"),
                    BalanceCategory.CASH to BigDecimal("1000.00")
                ))

            createAccountWithBalances("456",
                mapOf(
                    BalanceCategory.FOOD to BigDecimal("100.00"),
                    BalanceCategory.MEAL to BigDecimal("50.00"),
                    BalanceCategory.CASH to BigDecimal("200.00")
                ))

            createAccountWithBalances("789",
                mapOf(
                    BalanceCategory.FOOD to BigDecimal("0.00"),
                    BalanceCategory.MEAL to BigDecimal("0.00"),
                    BalanceCategory.CASH to BigDecimal("50.00")
                ))

            println("Test accounts with separate card balances created!")
        }
    }

    private fun createAccountWithBalances(accountId: String, balances: Map<BalanceCategory, BigDecimal>) {
        val account = Account(id = accountId)
        accountRepository.save(account)

        balances.forEach { (category, amount) ->
            val cardBalance = CardBalance(
                accountId = accountId,
                category = category,
                balance = amount
            )
            cardBalanceRepository.save(cardBalance)
        }
    }
}
