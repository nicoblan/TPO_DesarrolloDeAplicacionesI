package com.subastasapp.backend.models

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "usuarios")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val nombre: String,

    @Column(nullable = false)
    val apellido: String,

    @Column(nullable = false, unique = true)
    val email: String,

    @Column(nullable = false)
    val password: String,

    @Column(name = "domicilio_legal")
    val domicilioLegal: String? = null,

    @Column(name = "pais_origen")
    val paisOrigen: String? = null,

    @Enumerated(EnumType.STRING)
    val categoria: UserCategory = UserCategory.COMUN,

    val verificado: Boolean = false,

    @Column(name = "created_at")
    val createdAt: LocalDateTime = LocalDateTime.now()
)

enum class UserCategory {
    COMUN, ESPECIAL, PLATA, ORO, PLATINO
}
