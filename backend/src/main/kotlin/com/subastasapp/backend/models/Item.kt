package com.subastasapp.backend.models

import jakarta.persistence.*

@Entity
@Table(name = "items")
data class Item(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne
    @JoinColumn(name = "subasta_id")
    val auction: Auction?,

    @ManyToOne
    @JoinColumn(name = "consignatario_id")
    val consignatario: User,

    @Column(nullable = false)
    val nombre: String,

    @Column(columnDefinition = "TEXT")
    val descripcion: String,

    @Column(name = "precio_base", nullable = false)
    val precioBase: Double,

    @Column(name = "foto_url")
    val fotoUrl: String? = null,

    @Enumerated(EnumType.STRING)
    val estado: ItemStatus = ItemStatus.DISPONIBLE
)

enum class ItemStatus {
    DISPONIBLE, EN_SUBASTA, VENDIDO
}
