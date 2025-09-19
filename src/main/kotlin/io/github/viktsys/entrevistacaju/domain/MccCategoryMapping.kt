package io.github.viktsys.entrevistacaju.domain

import jakarta.persistence.*

@Entity
@Table(name = "mcc_category_mappings")
data class MccCategoryMapping(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(unique = true, nullable = false)
    val mcc: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val category: BalanceCategory,

    @Column(nullable = false)
    var active: Boolean = true
)
