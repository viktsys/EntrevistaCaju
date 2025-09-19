package io.github.viktsys.entrevistacaju.service

import io.github.viktsys.entrevistacaju.domain.Account
import io.github.viktsys.entrevistacaju.domain.BalanceCategory
import io.github.viktsys.entrevistacaju.domain.CardBalance
import io.github.viktsys.entrevistacaju.dto.TransactionRequest
import io.github.viktsys.entrevistacaju.dto.TransactionResponse
import io.github.viktsys.entrevistacaju.repository.AccountRepository
import io.github.viktsys.entrevistacaju.repository.CardBalanceRepository
import io.github.viktsys.entrevistacaju.repository.TransactionRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.annotation.DirtiesContext
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import kotlin.test.assertEquals

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TransactionAuthorizationServiceTest {

    @Autowired
    private lateinit var authorizationService: TransactionAuthorizationService

    @Autowired
    private lateinit var accountRepository: AccountRepository

    @Autowired
    private lateinit var cardBalanceRepository: CardBalanceRepository

    @Autowired
    private lateinit var transactionRepository: TransactionRepository

    private lateinit var testAccount: Account

    @BeforeEach
    fun setUp() {
        testAccount = Account(id = "test-account")
        accountRepository.save(testAccount)

        // Create separate card balances for each category
        val foodBalance = CardBalance(
            accountId = "test-account",
            category = BalanceCategory.FOOD,
            balance = BigDecimal("100.00")
        )
        val mealBalance = CardBalance(
            accountId = "test-account",
            category = BalanceCategory.MEAL,
            balance = BigDecimal("50.00")
        )
        val cashBalance = CardBalance(
            accountId = "test-account",
            category = BalanceCategory.CASH,
            balance = BigDecimal("200.00")
        )

        cardBalanceRepository.saveAll(listOf(foodBalance, mealBalance, cashBalance))
    }

    @Test
    fun `L1 - should approve transaction with sufficient FOOD balance`() {
        val request = TransactionRequest(
            account = "test-account",
            amount = BigDecimal("50.00"),
            mcc = "5411", // FOOD category
            merchant = "SUPERMARKET XYZ"
        )

        val response = authorizationService.authorizeTransaction(request)

        assertEquals("00", response.code)

        val updatedFoodBalance = cardBalanceRepository.findByAccountIdAndCategory("test-account", BalanceCategory.FOOD).get()
        assertEquals(BigDecimal("50.00"), updatedFoodBalance.balance)
    }

    @Test
    fun `L1 - should approve transaction with sufficient MEAL balance`() {
        val request = TransactionRequest(
            account = "test-account",
            amount = BigDecimal("30.00"),
            mcc = "5811", // MEAL category
            merchant = "RESTAURANT ABC"
        )

        val response = authorizationService.authorizeTransaction(request)

        assertEquals("00", response.code)

        val updatedMealBalance = cardBalanceRepository.findByAccountIdAndCategory("test-account", BalanceCategory.MEAL).get()
        assertEquals(BigDecimal("20.00"), updatedMealBalance.balance)
    }

    @Test
    fun `L1 - should approve transaction with sufficient CASH balance`() {
        val request = TransactionRequest(
            account = "test-account",
            amount = BigDecimal("100.00"),
            mcc = "1234", // Other MCC -> CASH category
            merchant = "GENERAL STORE"
        )

        val response = authorizationService.authorizeTransaction(request)

        assertEquals("00", response.code)

        val updatedCashBalance = cardBalanceRepository.findByAccountIdAndCategory("test-account", BalanceCategory.CASH).get()
        assertEquals(BigDecimal("100.00"), updatedCashBalance.balance)
    }

    @Test
    fun `L1 - should reject transaction with insufficient balance`() {
        val request = TransactionRequest(
            account = "test-account",
            amount = BigDecimal("350.00"), // More than FOOD (100) + CASH (200) combined
            mcc = "5411", // FOOD category
            merchant = "EXPENSIVE MARKET"
        )

        val response = authorizationService.authorizeTransaction(request)

        assertEquals("51", response.code)

        // Balance should remain unchanged
        val updatedFoodBalance = cardBalanceRepository.findByAccountIdAndCategory("test-account", BalanceCategory.FOOD).get()
        assertEquals(BigDecimal("100.00"), updatedFoodBalance.balance)
    }

    @Test
    fun `L2 - should fallback to CASH when primary category has insufficient balance`() {
        val request = TransactionRequest(
            account = "test-account",
            amount = BigDecimal("80.00"), // More than MEAL balance (50), but CASH has enough
            mcc = "5811", // MEAL category
            merchant = "EXPENSIVE RESTAURANT"
        )

        val response = authorizationService.authorizeTransaction(request)

        assertEquals("00", response.code)

        val updatedMealBalance = cardBalanceRepository.findByAccountIdAndCategory("test-account", BalanceCategory.MEAL).get()
        assertEquals(BigDecimal("50.00"), updatedMealBalance.balance) // Unchanged
        val updatedCashBalance = cardBalanceRepository.findByAccountIdAndCategory("test-account", BalanceCategory.CASH).get()
        assertEquals(BigDecimal("120.00"), updatedCashBalance.balance) // Debited
    }

    @Test
    fun `L2 - should reject when both primary category and CASH have insufficient balance`() {
        val request = TransactionRequest(
            account = "test-account",
            amount = BigDecimal("250.00"), // More than any individual balance
            mcc = "5811", // MEAL category
            merchant = "VERY EXPENSIVE RESTAURANT"
        )

        val response = authorizationService.authorizeTransaction(request)

        assertEquals("51", response.code)
    }

    @Test
    fun `L3 - merchant name should override MCC for UBER EATS`() {
        val request = TransactionRequest(
            account = "test-account",
            amount = BigDecimal("25.00"),
            mcc = "1234", // Would normally be CASH, but merchant overrides
            merchant = "UBER EATS                   SAO PAULO BR"
        )

        val response = authorizationService.authorizeTransaction(request)

        assertEquals("00", response.code)

        val updatedMealBalance = cardBalanceRepository.findByAccountIdAndCategory("test-account", BalanceCategory.MEAL).get()
        assertEquals(BigDecimal("25.00"), updatedMealBalance.balance) // MEAL category used
        val updatedCashBalance = cardBalanceRepository.findByAccountIdAndCategory("test-account", BalanceCategory.CASH).get()
        assertEquals(BigDecimal("200.00"), updatedCashBalance.balance) // CASH unchanged
    }

    @Test
    fun `L3 - merchant name should override MCC for UBER TRIP`() {
        val request = TransactionRequest(
            account = "test-account",
            amount = BigDecimal("30.00"),
            mcc = "5811", // Would normally be MEAL, but merchant overrides to CASH
            merchant = "UBER TRIP                   SAO PAULO BR"
        )

        val response = authorizationService.authorizeTransaction(request)

        assertEquals("00", response.code)

        val updatedMealBalance = cardBalanceRepository.findByAccountIdAndCategory("test-account", BalanceCategory.MEAL).get()
        assertEquals(BigDecimal("50.00"), updatedMealBalance.balance) // MEAL unchanged
        val updatedCashBalance = cardBalanceRepository.findByAccountIdAndCategory("test-account", BalanceCategory.CASH).get()
        assertEquals(BigDecimal("170.00"), updatedCashBalance.balance) // CASH used
    }

    @Test
    fun `should return error code for non-existent account`() {
        val request = TransactionRequest(
            account = "non-existent",
            amount = BigDecimal("10.00"),
            mcc = "5411",
            merchant = "TEST MERCHANT"
        )

        val response = authorizationService.authorizeTransaction(request)

        assertEquals("07", response.code)
    }
}
