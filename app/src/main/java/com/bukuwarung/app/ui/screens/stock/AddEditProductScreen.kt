package com.bukuwarung.app.ui.screens.stock

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.bukuwarung.app.BukuWarungApp
import com.bukuwarung.app.domain.model.Product
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class RupiahVisualTransformation : VisualTransformation {
    private val nf = NumberFormat.getNumberInstance(Locale("id", "ID"))
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val formatted = if (digits.isEmpty()) "" else {
            val num = digits.toLongOrNull() ?: return TransformedText(text, OffsetMapping.Identity)
            nf.format(num)
        }
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int = formatted.length
            override fun transformedToOriginal(offset: Int): Int = digits.length
        }
        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProductScreen(
    existingProduct: Product? = null,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as BukuWarungApp
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(existingProduct?.name ?: "") }
    var priceDigits by remember { mutableStateOf(existingProduct?.sellPrice?.toString() ?: "") }
    var stockStr by remember { mutableStateOf(existingProduct?.stock?.toString() ?: "1") }
    var category by remember { mutableStateOf(existingProduct?.category ?: "") }

    // Use mutableStateListOf for reactive list mutations
    val barcodes = remember {
        mutableStateListOf<String>().also { list ->
            existingProduct?.barcodes?.let { list.addAll(it) }
        }
    }

    var showScanner by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    if (showScanner) {
        BarcodeScannerScreen(
            initialBarcodes = barcodes.toList(),
            onDone = { newBarcodes ->
                barcodes.clear()
                barcodes.addAll(newBarcodes)
                showScanner = false
            },
            onClose = { showScanner = false }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (existingProduct == null) "Tambah Produk" else "Edit Produk") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Nama Produk *") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )

            OutlinedTextField(
                value = priceDigits,
                onValueChange = { priceDigits = it.filter { c -> c.isDigit() } },
                label = { Text("Harga Jual *") },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = RupiahVisualTransformation(),
                prefix = { Text("Rp ") }
            )

            OutlinedTextField(
                value = stockStr,
                onValueChange = { stockStr = it.filter { c -> c.isDigit() } },
                label = { Text("Stok Awal") },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            OutlinedTextField(
                value = category, onValueChange = { category = it },
                label = { Text("Kategori (opsional)") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )

            // Barcode section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Barcode (${barcodes.size})", style = MaterialTheme.typography.titleMedium)
                OutlinedButton(
                    onClick = { showScanner = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.QrCodeScanner, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Scan Barcode")
                }
            }

            if (barcodes.isNotEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        // Use index-based for loop (valid inside @Composable Column lambda)
                        for (index in barcodes.indices) {
                            val barcode = barcodes[index]
                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { value ->
                                    if (value == SwipeToDismissBoxValue.EndToStart) {
                                        barcodes.removeAt(index)
                                        true
                                    } else false
                                }
                            )
                            SwipeToDismissBox(
                                state = dismissState,
                                backgroundContent = {
                                    Box(
                                        modifier = Modifier.fillMaxSize().padding(end = 16.dp),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Icon(Icons.Default.Delete, null,
                                            tint = MaterialTheme.colorScheme.error)
                                    }
                                },
                                enableDismissFromStartToEnd = false
                            ) {
                                ListItem(
                                    headlineContent = { Text(barcode) },
                                    leadingContent = {
                                        Text("${index + 1}.", style = MaterialTheme.typography.bodySmall)
                                    }
                                )
                            }
                            if (index < barcodes.lastIndex) HorizontalDivider()
                        }
                    }
                }
            } else {
                Text(
                    "Belum ada barcode. Tap 'Scan Barcode' untuk menambahkan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            errorMsg?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            Button(
                onClick = {
                    val price = priceDigits.toLongOrNull()
                    when {
                        name.isBlank() -> errorMsg = "Nama produk wajib diisi"
                        price == null || price <= 0 -> errorMsg = "Harga jual tidak valid"
                        else -> {
                            isSaving = true
                            scope.launch {
                                app.productRepository.saveProduct(
                                    Product(
                                        id = existingProduct?.id ?: 0,
                                        barcodes = barcodes.toList(),
                                        name = name.trim(),
                                        sellPrice = price,
                                        stock = stockStr.toIntOrNull() ?: 1,
                                        category = category.trim()
                                    )
                                )
                                onSaved()
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = !isSaving
            ) {
                if (isSaving) CircularProgressIndicator(modifier = Modifier.size(24.dp))
                else Text("SIMPAN PRODUK", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
