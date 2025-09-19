package io.github.viktsys.entrevistacaju.controller

import com.fasterxml.jackson.databind.ObjectMapper
import io.github.viktsys.entrevistacaju.domain.BalanceCategory
import io.github.viktsys.entrevistacaju.domain.MccCategoryMapping
import io.github.viktsys.entrevistacaju.domain.MerchantCategoryMapping
import io.github.viktsys.entrevistacaju.dto.CreateMccMappingRequest
import io.github.viktsys.entrevistacaju.dto.CreateMerchantMappingRequest
import io.github.viktsys.entrevistacaju.repository.MccCategoryMappingRepository
import io.github.viktsys.entrevistacaju.repository.MerchantCategoryMappingRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.annotation.DirtiesContext
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.context.WebApplicationContext

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class MappingControllerTest {

    @Autowired
    private lateinit var webApplicationContext: WebApplicationContext

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var mccCategoryMappingRepository: MccCategoryMappingRepository

    @Autowired
    private lateinit var merchantCategoryMappingRepository: MerchantCategoryMappingRepository

    private lateinit var mockMvc: MockMvc

    @BeforeEach
    fun setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build()

        // Clean repositories
        mccCategoryMappingRepository.deleteAll()
        merchantCategoryMappingRepository.deleteAll()

        // Setup test data
        val mccMapping = MccCategoryMapping(mcc = "5411", category = BalanceCategory.FOOD)
        mccCategoryMappingRepository.save(mccMapping)

        val merchantMapping = MerchantCategoryMapping(
            merchantPattern = "UBER EATS",
            category = BalanceCategory.MEAL,
            priority = 100
        )
        merchantCategoryMappingRepository.save(merchantMapping)
    }

    @Test
    fun `should get all MCC mappings`() {
        mockMvc.perform(get("/api/v1/mappings/mcc"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$").isArray)
            .andExpect(jsonPath("$[0].mcc").value("5411"))
            .andExpect(jsonPath("$[0].category").value("FOOD"))
            .andExpect(jsonPath("$[0].active").value(true))
    }

    @Test
    fun `should get all merchant mappings`() {
        mockMvc.perform(get("/api/v1/mappings/merchant"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$").isArray)
            .andExpect(jsonPath("$[0].merchantPattern").value("UBER EATS"))
            .andExpect(jsonPath("$[0].category").value("MEAL"))
            .andExpect(jsonPath("$[0].priority").value(100))
    }

    @Test
    fun `should create new MCC mapping`() {
        val request = CreateMccMappingRequest(mcc = "5812", category = BalanceCategory.MEAL)

        mockMvc.perform(
            post("/api/v1/mappings/mcc")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.mcc").value("5812"))
            .andExpect(jsonPath("$.category").value("MEAL"))
            .andExpect(jsonPath("$.active").value(true))
    }

    @Test
    fun `should create new merchant mapping`() {
        val request = CreateMerchantMappingRequest(
            merchantPattern = "RAPPI*",
            category = BalanceCategory.MEAL,
            priority = 95
        )

        mockMvc.perform(
            post("/api/v1/mappings/merchant")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.merchantPattern").value("RAPPI*"))
            .andExpect(jsonPath("$.category").value("MEAL"))
            .andExpect(jsonPath("$.priority").value(95))
    }

    @Test
    fun `should deactivate MCC mapping`() {
        val mapping = mccCategoryMappingRepository.findAll().first()

        mockMvc.perform(delete("/api/v1/mappings/mcc/${mapping.id}"))
            .andExpect(status().isNoContent)

        val updatedMapping = mccCategoryMappingRepository.findById(mapping.id!!).get()
        assert(!updatedMapping.active)
    }

    @Test
    fun `should deactivate merchant mapping`() {
        val mapping = merchantCategoryMappingRepository.findAll().first()

        mockMvc.perform(delete("/api/v1/mappings/merchant/${mapping.id}"))
            .andExpect(status().isNoContent)

        val updatedMapping = merchantCategoryMappingRepository.findById(mapping.id!!).get()
        assert(!updatedMapping.active)
    }

    @Test
    fun `should return 404 when trying to deactivate non-existent mapping`() {
        mockMvc.perform(delete("/api/v1/mappings/mcc/999999"))
            .andExpect(status().isNotFound)
    }
}
