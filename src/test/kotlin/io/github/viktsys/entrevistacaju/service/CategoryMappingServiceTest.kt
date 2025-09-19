package io.github.viktsys.entrevistacaju.service

import io.github.viktsys.entrevistacaju.domain.BalanceCategory
import io.github.viktsys.entrevistacaju.domain.MccCategoryMapping
import io.github.viktsys.entrevistacaju.domain.MerchantCategoryMapping
import io.github.viktsys.entrevistacaju.repository.MccCategoryMappingRepository
import io.github.viktsys.entrevistacaju.repository.MerchantCategoryMappingRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.annotation.DirtiesContext
import kotlin.test.assertEquals

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CategoryMappingServiceTest {

    @Autowired
    private lateinit var categoryMappingService: CategoryMappingService

    @Autowired
    private lateinit var mccCategoryMappingRepository: MccCategoryMappingRepository

    @Autowired
    private lateinit var merchantCategoryMappingRepository: MerchantCategoryMappingRepository

    @BeforeEach
    fun setUp() {
        // Clear existing data and set up test data
        mccCategoryMappingRepository.deleteAll()
        merchantCategoryMappingRepository.deleteAll()

        // Setup test MCC mappings
        val mccMappings = listOf(
            MccCategoryMapping(mcc = "5411", category = BalanceCategory.FOOD),
            MccCategoryMapping(mcc = "5412", category = BalanceCategory.FOOD),
            MccCategoryMapping(mcc = "5811", category = BalanceCategory.MEAL),
            MccCategoryMapping(mcc = "5812", category = BalanceCategory.MEAL)
        )
        mccCategoryMappingRepository.saveAll(mccMappings)

        // Setup test merchant mappings
        val merchantMappings = listOf(
            MerchantCategoryMapping(merchantPattern = "UBER EATS", category = BalanceCategory.MEAL, priority = 100),
            MerchantCategoryMapping(merchantPattern = "UBER TRIP", category = BalanceCategory.CASH, priority = 90),
            MerchantCategoryMapping(merchantPattern = "PAG*", category = BalanceCategory.CASH, priority = 80),
            MerchantCategoryMapping(merchantPattern = "PICPAY*BILHETEUNICO", category = BalanceCategory.CASH, priority = 70)
        )
        merchantCategoryMappingRepository.saveAll(merchantMappings)
    }

    @Test
    fun `should map FOOD MCCs correctly`() {
        assertEquals(BalanceCategory.FOOD, categoryMappingService.getCategoryForTransaction("5411", "SUPERMARKET"))
        assertEquals(BalanceCategory.FOOD, categoryMappingService.getCategoryForTransaction("5412", "GROCERY STORE"))
    }

    @Test
    fun `should map MEAL MCCs correctly`() {
        assertEquals(BalanceCategory.MEAL, categoryMappingService.getCategoryForTransaction("5811", "RESTAURANT"))
        assertEquals(BalanceCategory.MEAL, categoryMappingService.getCategoryForTransaction("5812", "CAFETERIA"))
    }

    @Test
    fun `should map unknown MCCs to CASH`() {
        assertEquals(BalanceCategory.CASH, categoryMappingService.getCategoryForTransaction("1234", "GENERAL STORE"))
        assertEquals(BalanceCategory.CASH, categoryMappingService.getCategoryForTransaction("9999", "UNKNOWN MERCHANT"))
    }

    @Test
    fun `merchant name should override MCC - UBER EATS`() {
        assertEquals(BalanceCategory.MEAL, categoryMappingService.getCategoryForTransaction("1234", "UBER EATS                   SAO PAULO BR"))
    }

    @Test
    fun `merchant name should override MCC - UBER TRIP`() {
        assertEquals(BalanceCategory.CASH, categoryMappingService.getCategoryForTransaction("5811", "UBER TRIP                   SAO PAULO BR"))
    }

    @Test
    fun `merchant name should override MCC - PAG payments`() {
        assertEquals(BalanceCategory.CASH, categoryMappingService.getCategoryForTransaction("5411", "PAG*JoseDaSilva          RIO DE JANEI BR"))
    }

    @Test
    fun `merchant name should override MCC - PICPAY`() {
        assertEquals(BalanceCategory.CASH, categoryMappingService.getCategoryForTransaction("5812", "PICPAY*BILHETEUNICO           GOIANIA BR"))
    }

    @Test
    fun `should use MCC when merchant has no override`() {
        assertEquals(BalanceCategory.FOOD, categoryMappingService.getCategoryForTransaction("5411", "REGULAR SUPERMARKET"))
        assertEquals(BalanceCategory.MEAL, categoryMappingService.getCategoryForTransaction("5811", "REGULAR RESTAURANT"))
    }
}
