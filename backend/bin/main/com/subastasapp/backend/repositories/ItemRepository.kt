package com.subastasapp.backend.repositories

import com.subastasapp.backend.models.Item
import com.subastasapp.backend.models.ItemStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ItemRepository : JpaRepository<Item, Long> {
    fun findByAuctionIdAndEstado(auctionId: Long, estado: ItemStatus): List<Item>
}
