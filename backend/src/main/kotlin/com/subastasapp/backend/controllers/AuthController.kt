package com.subastasapp.backend.controllers

import com.subastasapp.backend.dto.*
import com.subastasapp.backend.models.PasswordResetCode
import com.subastasapp.backend.models.User
import com.subastasapp.backend.repositories.PasswordResetCodeRepository
import com.subastasapp.backend.repositories.UserRepository
import com.subastasapp.backend.security.JwtUtils
import org.springframework.http.ResponseEntity
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime

@RestController
@RequestMapping("/auth")
class AuthController(
    private val userRepository: UserRepository,
    private val passwordResetCodeRepository: PasswordResetCodeRepository,
    private val paymentMethodRepository: com.subastasapp.backend.repositories.PaymentMethodRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtUtils: JwtUtils
) {

    private val tempUserEmail = mutableMapOf<String, String>() // Para vincular el paso 3 con el usuario recién creado

    @PostMapping("/login")
    fun login(@RequestBody loginRequest: LoginRequest): ResponseEntity<*> {
        if (loginRequest.email.isBlank()) {
            return ResponseEntity.badRequest().body(GenericResponse(false, "Usuario incompleto."))
        }
        if (loginRequest.password.isBlank()) {
            return ResponseEntity.badRequest().body(GenericResponse(false, "Contraseña incompleta."))
        }

        val user = userRepository.findByEmail(loginRequest.email).orElse(null)
            ?: return ResponseEntity.status(401).body(GenericResponse(false, "Usuario o contraseña incorrectos."))

        if (!passwordEncoder.matches(loginRequest.password, user.password)) {
            return ResponseEntity.status(401).body(GenericResponse(false, "Usuario o contraseña incorrectos."))
        }

        val token = jwtUtils.generateJwtToken(user.email)
        return ResponseEntity.ok(JwtResponse(
            token = token,
            email = user.email,
            nombre = "${user.nombre} ${user.apellido}",
            categoria = user.categoria.name
        ))
    }

    @PostMapping("/register/step1")
    fun registerStep1(@RequestBody request: RegisterStep1Request): ResponseEntity<*> {
        if (request.nombre.isBlank()) {
            return ResponseEntity.badRequest().body(GenericResponse(false, "El nombre es obligatorio."))
        }
        if (request.apellido.isBlank()) {
            return ResponseEntity.badRequest().body(GenericResponse(false, "El apellido es obligatorio."))
        }
        if (request.domicilioLegal.isNullOrBlank()) {
            return ResponseEntity.badRequest().body(GenericResponse(false, "El domicilio legal es obligatorio."))
        }
        if (request.paisOrigen.isNullOrBlank()) {
            return ResponseEntity.badRequest().body(GenericResponse(false, "El país de origen es obligatorio."))
        }

        return ResponseEntity.ok(GenericResponse(true, "Paso 1 completado exitosamente."))
    }

    @PostMapping("/register")
    fun register(@RequestBody registerRequest: RegisterRequest): ResponseEntity<*> {
        if (registerRequest.email.isBlank()) {
            return ResponseEntity.badRequest().body(GenericResponse(false, "El email es obligatorio."))
        }
        if (registerRequest.password.isBlank()) {
            return ResponseEntity.badRequest().body(GenericResponse(false, "La contraseña es obligatoria."))
        }
        if (userRepository.existsByEmail(registerRequest.email)) {
            return ResponseEntity.badRequest().body(GenericResponse(false, "El email ya está registrado."))
        }

        val user = User(
            nombre = registerRequest.nombre,
            apellido = registerRequest.apellido,
            email = registerRequest.email,
            password = passwordEncoder.encode(registerRequest.password),
            domicilioLegal = registerRequest.domicilioLegal,
            paisOrigen = registerRequest.paisOrigen
        )

        userRepository.save(user)
        return ResponseEntity.ok(mapOf("success" to true, "message" to "Usuario registrado exitosamente (Paso 2).", "email" to user.email))
    }

    @PostMapping("/register/step3")
    fun registerStep3(@RequestBody request: Map<String, Any>): ResponseEntity<*> {
        val email = request["email"] as? String ?: return ResponseEntity.badRequest().body(GenericResponse(false, "Email no proporcionado."))
        val paymentMethodsData = request["paymentMethods"] as? List<Map<String, Any>> ?: emptyList()

        if (paymentMethodsData.isEmpty()) {
            return ResponseEntity.badRequest().body(GenericResponse(false, "Debes agregar al menos un método de pago."))
        }

        val user = userRepository.findByEmail(email).orElse(null)
            ?: return ResponseEntity.status(404).body(GenericResponse(false, "Usuario no encontrado."))

        paymentMethodsData.forEach { data ->
            val type = data["type"] as String
            val description = when(type) {
                "BANK_ACCOUNT" -> "${data["banco"]} - ${data["cbu"]}"
                "CREDIT_CARD" -> "Visa **** ${data["numeroUltimos4"]}"
                else -> "Cheque ${data["banco"]} $${data["monto"]}"
            }
            
            val paymentMethod = com.subastasapp.backend.models.PaymentMethod(
                user = user,
                tipo = type,
                detalle = description,
                ultimosDigitos = data["numeroUltimos4"] as? String,
                verificado = true
            )
            paymentMethodRepository.save(paymentMethod)
        }

        return ResponseEntity.ok(GenericResponse(true, "Registro finalizado exitosamente."))
    }

    @PostMapping("/forgot-password")
    fun forgotPassword(@RequestBody request: ForgotPasswordRequest): ResponseEntity<*> {
        val user = userRepository.findByEmail(request.email)
            .orElse(null) ?: return ResponseEntity.ok(mapOf("message" to "Si el email existe, se enviará un código."))

        val code = (100000..999999).random().toString()
        val resetCode = PasswordResetCode(
            email = request.email,
            code = code,
            expiryDate = LocalDateTime.now().plusMinutes(15)
        )
        passwordResetCodeRepository.save(resetCode)

        // En una app real, enviaríamos un email. Aquí lo logueamos en la consola.
        println("\n\n************************************************")
        println("CÓDIGO DE RECUPERACIÓN PARA ${request.email}: $code")
        println("************************************************\n\n")

        return ResponseEntity.ok(mapOf("message" to "Código enviado exitosamente"))
    }

    @PostMapping("/verify-reset-code")
    fun verifyCode(@RequestBody request: VerifyCodeRequest): ResponseEntity<*> {
        val resetCode = passwordResetCodeRepository.findByEmailAndCodeAndUsedFalse(request.email, request.code)
            .orElse(null) ?: return ResponseEntity.badRequest().body("Código inválido")

        if (resetCode.expiryDate.isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest().body("El código ha expirado")
        }

        return ResponseEntity.ok(mapOf("message" to "Código verificado correctamente"))
    }

    @PostMapping("/reset-password")
    fun resetPassword(@RequestBody request: ResetPasswordRequest): ResponseEntity<*> {
        val resetCode = passwordResetCodeRepository.findByEmailAndCodeAndUsedFalse(request.email, request.code)
            .orElse(null) ?: return ResponseEntity.badRequest().body("Código inválido o ya usado")

        if (resetCode.expiryDate.isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest().body("El código ha expirado")
        }

        val user = userRepository.findByEmail(request.email)
            .orElse(null) ?: return ResponseEntity.badRequest().body("Usuario no encontrado")

        val updatedUser = user.copy(password = passwordEncoder.encode(request.newPassword))
        userRepository.save(updatedUser)

        passwordResetCodeRepository.save(resetCode.copy(used = true))

        return ResponseEntity.ok(mapOf("message" to "Contraseña actualizada exitosamente"))
    }
}
