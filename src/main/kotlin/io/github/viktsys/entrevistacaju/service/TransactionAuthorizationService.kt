package io.github.viktsys.entrevistacaju.service

import io.github.viktsys.entrevistacaju.domain.BalanceCategory
import io.github.viktsys.entrevistacaju.domain.Transaction
import io.github.viktsys.entrevistacaju.domain.TransactionStatus
import io.github.viktsys.entrevistacaju.dto.TransactionRequest
import io.github.viktsys.entrevistacaju.dto.TransactionResponse
import io.github.viktsys.entrevistacaju.repository.AccountRepository
import io.github.viktsys.entrevistacaju.repository.CardBalanceRepository
import io.github.viktsys.entrevistacaju.repository.TransactionRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
class TransactionAuthorizationService(
    private val accountRepository: AccountRepository,
    private val cardBalanceRepository: CardBalanceRepository,
    private val transactionRepository: TransactionRepository,
    private val categoryMappingService: CategoryMappingService
) {

    @Transactional
    fun authorizeTransaction(request: TransactionRequest): TransactionResponse {
        return try {
            // L4: Handle concurrent transactions by using pessimistic locking
            val account = accountRepository.findByIdWithLock(request.account)
                .orElse(null) ?: return TransactionResponse.error()

            val primaryCategory = categoryMappingService.getCategoryForTransaction(request.mcc, request.merchant)

            // L1: Simple authorization with primary category
            if (authorizeWithCategory(request.account, primaryCategory, request.amount)) {
                saveTransaction(request, primaryCategory, TransactionStatus.APPROVED)
                return TransactionResponse.approved()
            }

            // L2: Fallback to CASH if primary category doesn't have sufficient balance
            if (primaryCategory != BalanceCategory.CASH &&
                authorizeWithCategory(request.account, BalanceCategory.CASH, request.amount)) {
                saveTransaction(request, BalanceCategory.CASH, TransactionStatus.APPROVED)
                return TransactionResponse.approved()
            }

            // Transaction rejected due to insufficient funds
            saveTransaction(request, primaryCategory, TransactionStatus.REJECTED)
            return TransactionResponse.rejected()

        } catch (e: Exception) {
            // Any other problem that prevents transaction processing
            try {
                val primaryCategory = categoryMappingService.getCategoryForTransaction(request.mcc, request.merchant)
                saveTransaction(request, primaryCategory, TransactionStatus.ERROR)
            } catch (ignored: Exception) {
                // If we can't even save the error transaction, just return error code
            }
            return TransactionResponse.error()
        }
    }

    private fun authorizeWithCategory(accountId: String, category: BalanceCategory, amount: BigDecimal): Boolean {
        val cardBalance = cardBalanceRepository.findByAccountIdAndCategoryWithLock(accountId, category)
            .orElse(null) ?: return false

        val success = cardBalance.debit(amount)
        if (success) {
            cardBalanceRepository.save(cardBalance)
        }
        return success
    }

    private fun saveTransaction(request: TransactionRequest, category: BalanceCategory, status: TransactionStatus): Transaction {
        val transaction = Transaction(
            accountId = request.account,
            amount = request.amount,
            mcc = request.mcc,
            merchant = request.merchant,
            status = status,
            category = category
        )
        return transactionRepository.save(transaction)
    }
}
