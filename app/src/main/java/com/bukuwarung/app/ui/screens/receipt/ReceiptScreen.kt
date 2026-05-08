package com.bukuwarung.app.ui.screens.receipt

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bukuwarung.app.BukuWarungApp
import com.bukuwarung.app.domain.model.Transaction
import com.bukuwarung.app.util.PrinterManager
import com.bukuwarung.app.util.formatRupiah
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReceiptScreen(transactionId: Long, onDone: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as BukuWarungApp
    val scope = rememberCoroutineScope()

    var transaction by remember { mutableStateOf<Transaction?>(null) }
    val store by app.storeRepository.getStore().collectAsState(initial = null)

    LaunchedEffect(transactionId) {
        transaction = app.transactionRepository.getTransactionById(transactionId)
    }

    val tx = transaction ?: return

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Receipt preview
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .border(1.dp, Color.Gray)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(store?.name ?: "", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
            store?.address?.let { if (it.isNotBlank()) Text(it, textAlign = TextAlign.Center) }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text(
                SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(tx.timestamp)),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(8.dp))

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(tx.items) { item ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.productName, style = MaterialTheme.typography.bodyMedium)
                            Text("${item.quantity} x ${formatRupiah(item.priceSnapshot)}", style = MaterialTheme.typography.bodyMedium)
                        }
                        Text(formatRupiah(item.subtotal), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            if (tx.discountAmount > 0) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Diskon"); Text(formatRupiah(tx.discountAmount))
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("TOTAL", style = MaterialTheme.typography.titleLarge)
                Text(formatRupiah(tx.total), style = MaterialTheme.typography.titleLarge)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Bayar"); Text(formatRupiah(tx.amountPaid))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Kembalian"); Text(formatRupiah(tx.change))
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            store?.receiptFooter?.let { if (it.isNotBlank()) Text(it, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium) }
        }

        // Action buttons
        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = {
                    scope.launch { PrinterManager.printViaBluetooth(context, tx, store) }
                },
                modifier = Modifier.weight(1f)
            ) { Text("Cetak (Bluetooth)") }

            OutlinedButton(
                onClick = { /* TODO: render to bitmap → share */ },
                modifier = Modifier.weight(1f)
            ) { Text("Simpan Gambar") }
        }

        Button(onClick = onDone, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Text("SELESAI")
        }
    }
}
