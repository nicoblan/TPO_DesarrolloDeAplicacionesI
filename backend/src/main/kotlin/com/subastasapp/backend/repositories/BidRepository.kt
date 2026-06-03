package com.subastasapp.backend.repositories

import com.subastasapp.backend.models.Bid
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface BidRepository : JpaRepository<Bid, Long> {
    fun findAllByAuctionId(auctionId: Long): List<Bid>
    fun findFirstByItemIdOrderByMontoDesc(itemId: Long): Bid?
}
