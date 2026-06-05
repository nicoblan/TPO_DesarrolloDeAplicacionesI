package com.subastasapp.backend.models

import jakarta.persistence.*

@Entity
@Table(name = "medios_pago")
data class PaymentMethod(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    val user: User,

    @Column(nullable = false)
    val tipo: String, // "BANK_ACCOUNT", "CREDIT_CARD", "CHEQUE"

    @Column(nullable = false)
    val detalle: String,

    @Column(name = "ultimos_digitos")
    val ultimosDigitos: String? = null,

    val verificado: Boolean = true
)
