package io.github.viktsys.entrevistacaju.dto

import java.math.BigDecimal

data class TransactionRequest(
    val account: String,
    val amount: BigDecimal,
    val mcc: String,
    val merchant: String
)

data class TransactionResponse(
    val code: String
) {
    companion object {
        fun approved() = TransactionResponse("00")
        fun rejected() = TransactionResponse("51")
        fun error() = TransactionResponse("07")
    }
}
