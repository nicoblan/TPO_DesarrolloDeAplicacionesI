package com.subastasapp.backend.repositories

import com.subastasapp.backend.models.Auction
import com.subastasapp.backend.models.AuctionStatus
import com.subastasapp.backend.models.UserCategory
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface AuctionRepository : JpaRepository<Auction, Long> {
    fun findAllByEstado(estado: AuctionStatus): List<Auction>
    // Filtrar por categoría (las subastas con categoría mínima menor o igual a la del usuario)
}
