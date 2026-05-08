package com.bukuwarung.app.ui.screens.pos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.bukuwarung.app.BukuWarungApp
import com.bukuwarung.app.domain.model.PaymentMethod
import com.bukuwarung.app.domain.model.Product
import com.bukuwarung.app.domain.model.Transaction
import com.bukuwarung.app.domain.model.TransactionItem
import com.bukuwarung.app.ui.screens.stock.BarcodeScannerScreen
import com.bukuwarung.app.util.formatRupiah
import kotlinx.coroutines.launch

data class CartItem(val product: Product, val quantity: Int) {
    val subtotal: Long get() = product.sellPrice * quantity
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(onTransactionComplete: (Long) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as BukuWarungApp
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    val searchResults by app.productRepository.searchProducts(searchQuery).collectAsState(initial = emptyList())
    var cart by remember { mutableStateOf<List<CartItem>>(emptyList()) }
    var discountStr by remember { mutableStateOf("") }
    var amountPaidStr by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.CASH) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showBarcodeScanner by remember { mutableStateOf(false) }

    // When scanner returns a barcode, lookup product and add to cart
    val onBarcodeScanned: (String) -> Unit = { barcode ->
        scope.launch {
            val product = app.productRepository.getProductByBarcode(barcode)
            if (product != null) {
                cart = cart.toMutableList().apply {
                    val idx = indexOfFirst { it.product.id == product.id }
                    if (idx >= 0) this[idx] = this[idx].copy(quantity = this[idx].quantity + 1)
                    else add(CartItem(product, 1))
                }
            } else {
                errorMsg = "Produk dengan barcode '$barcode' tidak ditemukan"
            }
        }
    }

    // Show barcode scanner full screen
    if (showBarcodeScanner) {
        BarcodeScannerScreen(
            posMode = true,
            onPosBarcodeDetected = { barcode -> onBarcodeScanned(barcode) },
            onDone = { showBarcodeScanner = false },
            onClose = { showBarcodeScanner = false }
        )
        return
    }

    val discount = discountStr.toLongOrNull() ?: 0L
    val subtotal = cart.sumOf { it.subtotal }
    val total = (subtotal - discount).coerceAtLeast(0)
    val amountPaid = amountPaidStr.toLongOrNull() ?: 0L
    val change = amountPaid - total

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kasir") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Search row with scan button
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Cari nama produk") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                IconButton(
                    onClick = { showBarcodeScanner = true },
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(
                        Icons.Default.QrCodeScanner,
                        contentDescription = "Scan Barcode",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // Search results dropdown
            if (searchQuery.isNotBlank() && searchResults.isNotEmpty()) {
                Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                        items(searchResults.take(5)) { product ->
                            ListItem(
                                headlineContent = { Text(product.name) },
                                supportingContent = { Text("${formatRupiah(product.sellPrice)} | Stok: ${product.stock}") },
                                trailingContent = {
                                    IconButton(onClick = {
                                        cart = cart.toMutableList().apply {
                                            val idx = indexOfFirst { it.product.id == product.id }
                                            if (idx >= 0) this[idx] = this[idx].copy(quantity = this[idx].quantity + 1)
                                            else add(CartItem(product, 1))
                                        }
                                        searchQuery = ""
                                    }) { Icon(Icons.Default.Add, null) }
                                }
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }

            // Cart list
            LazyColumn(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
                items(cart, key = { it.product.id }) { cartItem ->
                    CartItemRow(
                        cartItem = cartItem,
                        onIncrease = {
                            cart = cart.map {
                                if (it.product.id == cartItem.product.id) it.copy(quantity = it.quantity + 1) else it
                            }
                        },
                        onDecrease = {
                            cart = cart.mapNotNull {
                                if (it.product.id == cartItem.product.id) {
                                    if (it.quantity > 1) it.copy(quantity = it.quantity - 1) else null
                                } else it
                            }
                        }
                    )
                }
                if (cart.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center) {
                            Text("Keranjang kosong",
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Footer
            Surface(tonalElevation = 4.dp) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal", style = MaterialTheme.typography.bodyLarge)
                        Text(formatRupiah(subtotal), style = MaterialTheme.typography.bodyLarge)
                    }
                    OutlinedTextField(
                        value = discountStr,
                        onValueChange = { discountStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Diskon (Rp)") },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        prefix = { Text("Rp ") }
                    )
                    OutlinedTextField(
                        value = amountPaidStr,
                        onValueChange = { amountPaidStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Uang Bayar (Rp)") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        prefix = { Text("Rp ") }
                    )
                    if (change >= 0 && amountPaidStr.isNotBlank()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Kembalian", style = MaterialTheme.typography.titleMedium)
                            Text(formatRupiah(change), style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    errorMsg?.let {
                        Text(it, color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp))
                    }

                    Button(
                        onClick = {
                            errorMsg = null
                            if (cart.isEmpty()) { errorMsg = "Keranjang kosong"; return@Button }
                            if (amountPaid < total) { errorMsg = "Uang bayar kurang"; return@Button }
                            scope.launch {
                                val tx = Transaction(
                                    items = cart.map {
                                        TransactionItem(
                                            productId = it.product.id,
                                            productName = it.product.name,
                                            priceSnapshot = it.product.sellPrice,
                                            quantity = it.quantity
                                        )
                                    },
                                    discountAmount = discount,
                                    paymentMethod = paymentMethod,
                                    amountPaid = amountPaid
                                )
                                app.createTransactionUseCase(tx)
                                    .onSuccess { txId -> onTransactionComplete(txId) }
                                    .onFailure { e -> errorMsg = e.message }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(60.dp).padding(top = 8.dp)
                    ) {
                        Text("BAYAR ${formatRupiah(total)}", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(cartItem: CartItem, onIncrease: () -> Unit, onDecrease: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(cartItem.product.name, style = MaterialTheme.typography.bodyLarge)
            Text(formatRupiah(cartItem.product.sellPrice), style = MaterialTheme.typography.bodyMedium)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDecrease) { Icon(Icons.Default.Remove, null) }
            Text("${cartItem.quantity}", style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.width(32.dp))
            IconButton(onClick = onIncrease) { Icon(Icons.Default.Add, null) }
        }
        Text(formatRupiah(cartItem.subtotal), style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.width(96.dp))
    }
    HorizontalDivider()
}
