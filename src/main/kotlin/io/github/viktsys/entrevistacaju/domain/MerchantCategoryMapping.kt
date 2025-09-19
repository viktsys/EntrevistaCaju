package io.github.viktsys.entrevistacaju.domain

import jakarta.persistence.*

@Entity
@Table(name = "merchant_category_mappings")
data class MerchantCategoryMapping(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val merchantPattern: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val category: BalanceCategory,

    @Column(nullable = false)
    var active: Boolean = true,

    @Column(nullable = false)
    var priority: Int = 0  // Para definir precedência quando múltiplos padrões coincidem
)
