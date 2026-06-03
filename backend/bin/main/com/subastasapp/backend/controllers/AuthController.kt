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
    private val passwordEncoder: PasswordEncoder,
    private val jwtUtils: JwtUtils
) {

    @PostMapping("/login")
    fun login(@RequestBody loginRequest: LoginRequest): ResponseEntity<*> {
        val user = userRepository.findByEmail(loginRequest.email)
            .orElseThrow { RuntimeException("Usuario no encontrado") }

        if (!passwordEncoder.matches(loginRequest.password, user.password)) {
            return ResponseEntity.badRequest().body("Credenciales incorrectas")
        }

        val token = jwtUtils.generateJwtToken(user.email)
        return ResponseEntity.ok(JwtResponse(
            token = token,
            email = user.email,
            nombre = "${user.nombre} ${user.apellido}",
            categoria = user.categoria.name
        ))
    }

    @PostMapping("/register")
    fun register(@RequestBody registerRequest: RegisterRequest): ResponseEntity<*> {
        if (userRepository.existsByEmail(registerRequest.email)) {
            return ResponseEntity.badRequest().body("El email ya está registrado")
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
        return ResponseEntity.ok("Usuario registrado exitosamente")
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
