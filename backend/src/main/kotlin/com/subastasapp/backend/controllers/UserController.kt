package com.subastasapp.backend.controllers

import com.subastasapp.backend.dto.*
import com.subastasapp.backend.models.User
import com.subastasapp.backend.repositories.UserRepository
import org.springframework.http.ResponseEntity
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/user")
class UserController(
    private val userRepository: UserRepository,
    private val paymentMethodRepository: com.subastasapp.backend.repositories.PaymentMethodRepository
) {

    @GetMapping("/profile")
    fun getProfile(): ResponseEntity<*> {
        val email = SecurityContextHolder.getContext().authentication.name
        val user = userRepository.findByEmail(email).orElse(null)
            ?: return ResponseEntity.status(404).body(GenericResponse(false, "Usuario no encontrado"))

        return ResponseEntity.ok(UserProfileResponse(
            id = user.id ?: 0,
            nombre = user.nombre,
            apellido = user.apellido,
            email = user.email,
            categoria = user.categoria.name,
            fotoUrl = "https://ui-avatars.com/api/?name=${user.nombre}+${user.apellido}&background=C9A84C&color=fff" // Avatar generado por defecto
        ))
    }

    @GetMapping("/metrics")
    fun getMetrics(): ResponseEntity<*> {
        // Retornamos ceros ya que la sección de subastas aún no está activa
        return ResponseEntity.ok(UserMetricsResponse(
            totalAuctions = 0,
            wins = 0,
            totalBids = 0
        ))
    }

    @GetMapping("/payment-methods")
    fun getPaymentMethods(): ResponseEntity<*> {
        val email = SecurityContextHolder.getContext().authentication.name
        val user = userRepository.findByEmail(email).orElse(null)
            ?: return ResponseEntity.status(404).body(GenericResponse(false, "Usuario no encontrado"))

        val methods = paymentMethodRepository.findByUser(user)
        return ResponseEntity.ok(methods.map {
            PaymentMethodResponseDTO(
                id = it.id?.toInt() ?: 0,
                tipo = it.tipo,
                descripcion = it.detalle,
                ultimosDigitos = it.ultimosDigitos,
                verificado = it.verificado
            )
        })
    }
}

data class UserProfileResponse(
    val id: Long,
    val nombre: String,
    val apellido: String,
    val email: String,
    val categoria: String,
    val fotoUrl: String?
)

data class UserMetricsResponse(
    val totalAuctions: Int,
    val wins: Int,
    val totalBids: Int
)

data class PaymentMethodResponseDTO(
    val id: Int,
    val tipo: String,
    val descripcion: String,
    val ultimosDigitos: String?,
    val verificado: Boolean
)
