package com.subastasapp.backend.models

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "subastas")
data class Auction(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val titulo: String,

    @Enumerated(EnumType.STRING)
    @Column(name = "categoria_minima")
    val categoriaMinima: UserCategory = UserCategory.COMUN,

    @Enumerated(EnumType.STRING)
    val estado: AuctionStatus = AuctionStatus.PROGRAMADA,

    @Column(name = "fecha_inicio")
    val fechaInicio: LocalDateTime,

    @Column(name = "precio_base_total")
    val precioBaseTotal: Double
)

enum class AuctionStatus {
    PROGRAMADA, ACTIVA, FINALIZADA
}
