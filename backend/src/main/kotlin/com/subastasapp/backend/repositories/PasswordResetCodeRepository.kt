package com.subastasapp.backend.repositories

import com.subastasapp.backend.models.PasswordResetCode
import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface PasswordResetCodeRepository : JpaRepository<PasswordResetCode, Long> {
    fun findByEmailAndCodeAndUsedFalse(email: String, code: String): Optional<PasswordResetCode>
    fun findTopByEmailAndUsedFalseOrderByExpiryDateDesc(email: String): Optional<PasswordResetCode>
}
