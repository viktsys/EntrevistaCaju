package io.github.viktsys.entrevistacaju.controller

import io.github.viktsys.entrevistacaju.dto.*
import io.github.viktsys.entrevistacaju.service.MappingManagementService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/mappings")
class MappingController(
    private val mappingManagementService: MappingManagementService
) {

    @GetMapping("/mcc")
    fun getAllMccMappings(): ResponseEntity<List<MccCategoryMappingDto>> {
        val mappings = mappingManagementService.getAllMccMappings()
        return ResponseEntity.ok(mappings)
    }

    @GetMapping("/merchant")
    fun getAllMerchantMappings(): ResponseEntity<List<MerchantCategoryMappingDto>> {
        val mappings = mappingManagementService.getAllMerchantMappings()
        return ResponseEntity.ok(mappings)
    }

    @PostMapping("/mcc")
    fun createMccMapping(@RequestBody request: CreateMccMappingRequest): ResponseEntity<MccCategoryMappingDto> {
        val mapping = mappingManagementService.createMccMapping(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(mapping)
    }

    @PostMapping("/merchant")
    fun createMerchantMapping(@RequestBody request: CreateMerchantMappingRequest): ResponseEntity<MerchantCategoryMappingDto> {
        val mapping = mappingManagementService.createMerchantMapping(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(mapping)
    }

    @DeleteMapping("/mcc/{id}")
    fun deactivateMccMapping(@PathVariable id: Long): ResponseEntity<Void> {
        val deactivated = mappingManagementService.deactivateMccMapping(id)
        return if (deactivated) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @DeleteMapping("/merchant/{id}")
    fun deactivateMerchantMapping(@PathVariable id: Long): ResponseEntity<Void> {
        val deactivated = mappingManagementService.deactivateMerchantMapping(id)
        return if (deactivated) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }
}
