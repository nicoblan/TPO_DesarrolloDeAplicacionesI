package com.subastasapp.backend.controllers

import com.subastasapp.backend.models.AuctionStatus
import com.subastasapp.backend.models.Bid
import com.subastasapp.backend.models.ItemStatus
import com.subastasapp.backend.repositories.AuctionRepository
import com.subastasapp.backend.repositories.BidRepository
import com.subastasapp.backend.repositories.ItemRepository
import com.subastasapp.backend.repositories.UserRepository
import org.springframework.http.ResponseEntity
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/auctions")
class AuctionController(
    private val auctionRepository: AuctionRepository,
    private val itemRepository: ItemRepository,
    private val bidRepository: BidRepository,
    private val userRepository: UserRepository,
    private val messagingTemplate: SimpMessagingTemplate
) {

    @GetMapping
    fun getActiveAuctions(): ResponseEntity<*> {
        return ResponseEntity.ok(auctionRepository.findAllByEstado(AuctionStatus.ACTIVA))
    }

    @GetMapping("/{id}")
    fun getAuction(@PathVariable id: Long): ResponseEntity<*> {
        val auction = auctionRepository.findById(id)
            .orElseThrow { RuntimeException("Subasta no encontrada") }
        return ResponseEntity.ok(auction)
    }

    @GetMapping("/{id}/current-item")
    fun getCurrentItem(@PathVariable id: Long): ResponseEntity<*> {
        val items = itemRepository.findByAuctionIdAndEstado(id, ItemStatus.EN_SUBASTA)
        if (items.isEmpty()) return ResponseEntity.notFound().build<Any>()
        
        val currentItem = items[0]
        val maxBid = bidRepository.findFirstByItemIdOrderByMontoDesc(currentItem.id!!)
        
        return ResponseEntity.ok(mapOf(
            "item" to currentItem,
            "maxBid" to maxBid?.monto,
            "maxBidUser" to maxBid?.user?.nombre
        ))
    }

    @PostMapping("/{id}/bid")
    fun placeBid(@PathVariable id: Long, @RequestBody bidRequest: Map<String, Any>): ResponseEntity<*> {
        val email = SecurityContextHolder.getContext().authentication.name
        val user = userRepository.findByEmail(email).get()
        
        val itemId = (bidRequest["itemId"] as Number).toLong()
        val monto = (bidRequest["monto"] as Number).toDouble()
        
        val auction = auctionRepository.findById(id).get()
        val item = itemRepository.findById(itemId).get()
        
        // Validaciones de negocio simplificadas
        val lastBid = bidRepository.findFirstByItemIdOrderByMontoDesc(itemId)
        val minBid = (lastBid?.monto ?: item.precioBase) * 1.01
        
        if (monto < minBid) {
            return ResponseEntity.badRequest().body("La oferta mínima es $minBid")
        }

        val bid = Bid(
            auction = auction,
            item = item,
            user = user,
            monto = monto
        )
        
        val savedBid = bidRepository.save(bid)
        
        // Notificar por WebSocket
        messagingTemplate.convertAndSend("/topic/auction/$id", mapOf(
            "type" to "NEW_BID",
            "monto" to savedBid.monto,
            "user" to user.nombre,
            "itemId" to itemId
        ))
        
        return ResponseEntity.ok(savedBid)
    }
}
