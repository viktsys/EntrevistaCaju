package io.github.viktsys.entrevistacaju.controller

import com.fasterxml.jackson.databind.ObjectMapper
import io.github.viktsys.entrevistacaju.domain.Account
import io.github.viktsys.entrevistacaju.domain.BalanceCategory
import io.github.viktsys.entrevistacaju.domain.CardBalance
import io.github.viktsys.entrevistacaju.dto.TransactionRequest
import io.github.viktsys.entrevistacaju.repository.AccountRepository
import io.github.viktsys.entrevistacaju.repository.CardBalanceRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.context.WebApplicationContext
import java.math.BigDecimal

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TransactionControllerTest {

    @Autowired
    private lateinit var webApplicationContext: WebApplicationContext

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var accountRepository: AccountRepository

    @Autowired
    private lateinit var cardBalanceRepository: CardBalanceRepository

    private lateinit var mockMvc: MockMvc

    @BeforeEach
    fun setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build()

        val testAccount = Account(id = "integration-test-account")
        accountRepository.save(testAccount)

        // Create separate card balances
        val balances = listOf(
            CardBalance(accountId = "integration-test-account", category = BalanceCategory.FOOD, balance = BigDecimal("100.00")),
            CardBalance(accountId = "integration-test-account", category = BalanceCategory.MEAL, balance = BigDecimal("50.00")),
            CardBalance(accountId = "integration-test-account", category = BalanceCategory.CASH, balance = BigDecimal("200.00"))
        )
        cardBalanceRepository.saveAll(balances)
    }

    @Test
    fun `should return 200 with approved code for valid transaction`() {
        val request = TransactionRequest(
            account = "integration-test-account",
            amount = BigDecimal("30.00"),
            mcc = "5411",
            merchant = "TEST SUPERMARKET"
        )

        mockMvc.perform(
            post("/api/v1/authorize")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.code").value("00"))
    }

    @Test
    fun `should return 200 with rejected code for insufficient balance`() {
        val request = TransactionRequest(
            account = "integration-test-account",
            amount = BigDecimal("350.00"), // More than FOOD (100) + CASH (200) combined
            mcc = "5411", // FOOD category, but account doesn't have enough even with fallback
            merchant = "EXPENSIVE STORE"
        )

        mockMvc.perform(
            post("/api/v1/authorize")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.code").value("51"))
    }

    @Test
    fun `should return 200 with error code for non-existent account`() {
        val request = TransactionRequest(
            account = "non-existent-account",
            amount = BigDecimal("10.00"),
            mcc = "5411",
            merchant = "TEST MERCHANT"
        )

        mockMvc.perform(
            post("/api/v1/authorize")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.code").value("07"))
    }

    @Test
    fun `should handle merchant override correctly`() {
        val request = TransactionRequest(
            account = "integration-test-account",
            amount = BigDecimal("25.00"),
            mcc = "1234", // Would be CASH, but merchant overrides to MEAL
            merchant = "UBER EATS                   SAO PAULO BR"
        )

        mockMvc.perform(
            post("/api/v1/authorize")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.code").value("00"))
    }
}
