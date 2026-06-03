package com.subastasapp.ui.auction

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.subastasapp.ui.theme.*

@Composable
fun AuctionDetailScreen(
    auctionId: Long
) {
    var currentBid by remember { mutableStateOf(15000.0) }
    var bidAmount by remember { mutableStateOf("") }
    val bids = remember { mutableStateListOf("Puja de Admin: $15000") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(16.dp)
    ) {
        Text(
            text = "Subasta de Arte Moderno",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Card del Artículo Actual
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Artículo Actual", fontWeight = FontWeight.Bold)
                Text(text = "Cuadro Abstracto #1", fontSize = 20.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Oferta Máxima: $${currentBid}", color = MaterialTheme.colorScheme.secondary, fontSize = 24.sp, fontWeight = FontWeight.Black)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Historial de pujas
        Text(text = "Historial de Pujas", fontWeight = FontWeight.Bold)
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(bids) { bid ->
                Text(text = bid, modifier = Modifier.padding(vertical = 4.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Control de Puja
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = bidAmount,
                onValueChange = { bidAmount = it },
                label = { Text("Monto") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    val amount = bidAmount.toDoubleOrNull()
                    if (amount != null && amount > currentBid) {
                        currentBid = amount
                        bids.add(0, "Tu puja: $${amount}")
                        bidAmount = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("PUJAR")
            }
        }
    }
}
