package io.github.viktsys.entrevistacaju.controller

import io.github.viktsys.entrevistacaju.dto.TransactionRequest
import io.github.viktsys.entrevistacaju.dto.TransactionResponse
import io.github.viktsys.entrevistacaju.service.TransactionAuthorizationService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1")
class TransactionController(
    private val authorizationService: TransactionAuthorizationService
) {

    @PostMapping("/authorize")
    fun authorizeTransaction(@RequestBody request: TransactionRequest): ResponseEntity<TransactionResponse> {
        val response = authorizationService.authorizeTransaction(request)
        return ResponseEntity.ok(response)
    }
}
