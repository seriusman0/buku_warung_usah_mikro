package com.bukuwarung.app.ui.screens.stock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.bukuwarung.app.BukuWarungApp
import com.bukuwarung.app.domain.model.Product
import com.bukuwarung.app.util.formatRupiah
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockScreen(
    onBack: () -> Unit,
    onAddProduct: () -> Unit,
    onEditProduct: (Long) -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as BukuWarungApp
    val scope = rememberCoroutineScope()

    val products by app.productRepository.getAllProducts().collectAsState(initial = emptyList())
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    val searchResults by app.productRepository.searchProducts(searchQuery).collectAsState(initial = emptyList())

    val displayList = if (searchQuery.isBlank()) products else searchResults

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manajemen Stok") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddProduct) {
                Icon(Icons.Default.Add, "Tambah Produk")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Cari produk...") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true
            )
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(displayList, key = { it.id }) { product ->
                    ProductListItem(
                        product = product,
                        onTap = { selectedProduct = product },
                        onEdit = { onEditProduct(product.id) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    // Quick stock update bottom sheet
    selectedProduct?.let { product ->
        StockUpdateSheet(
            product = product,
            onDismiss = { selectedProduct = null },
            onUpdate = { newStock ->
                scope.launch {
                    val delta = newStock - product.stock
                    if (delta != 0) app.productRepository.updateStock(product.id, delta)
                    selectedProduct = null
                }
            }
        )
    }
}

@Composable
private fun ProductListItem(product: Product, onTap: () -> Unit, onEdit: () -> Unit) {
    val stockColor = when {
        product.isOutOfStock -> Color(0xFFD32F2F)
        product.isLowStock -> Color(0xFFFF9800)
        else -> Color(0xFF388E3C)
    }
    ListItem(
        headlineContent = { Text(product.name) },
        supportingContent = {
            Column {
                Text(formatRupiah(product.sellPrice))
                if (product.barcodes.isNotEmpty()) {
                    Text(
                        "${product.barcodes.size} barcode",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .background(stockColor, shape = MaterialTheme.shapes.small)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("${product.stock}", color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit produk",
                        tint = MaterialTheme.colorScheme.primary)
                }
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
    // Tap anywhere on row = quick stock update sheet
    Surface(onClick = onTap, modifier = Modifier.fillMaxWidth()) { Spacer(Modifier.height(0.dp)) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StockUpdateSheet(product: Product, onDismiss: () -> Unit, onUpdate: (Int) -> Unit) {
    var stockStr by remember { mutableStateOf("${product.stock}") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(horizontal = 24.dp).padding(bottom = 32.dp)) {
            Text("Update Stok: ${product.name}", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = stockStr,
                onValueChange = { stockStr = it.filter { c -> c.isDigit() } },
                label = { Text("Jumlah Stok") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Batal") }
                Button(
                    onClick = { onUpdate(stockStr.toIntOrNull() ?: product.stock) },
                    modifier = Modifier.weight(1f)
                ) { Text("SIMPAN") }
            }
        }
    }
}
