package com.subastasapp.backend.repositories

import com.subastasapp.backend.models.PaymentMethod
import com.subastasapp.backend.models.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface PaymentMethodRepository : JpaRepository<PaymentMethod, Long> {
    fun findByUser(user: User): List<PaymentMethod>
}
