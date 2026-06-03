package com.subastasapp.backend.models

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "pujas")
data class Bid(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne
    @JoinColumn(name = "subasta_id")
    val auction: Auction,

    @ManyToOne
    @JoinColumn(name = "item_id")
    val item: Item,

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    val user: User,

    @Column(nullable = false)
    val monto: Double,

    @Column(name = "fecha_hora")
    val fechaHora: LocalDateTime = LocalDateTime.now()
)
