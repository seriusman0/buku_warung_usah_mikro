package com.bukuwarung.app.ui.screens.report

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.bukuwarung.app.BukuWarungApp
import com.bukuwarung.app.domain.model.Transaction
import com.bukuwarung.app.util.formatRupiah
import java.text.SimpleDateFormat
import java.util.*

private enum class RangeFilter(val label: String, val days: Int) {
    TODAY("Hari Ini", 0),
    WEEK("7 Hari", 7),
    MONTH("30 Hari", 30)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(onBack: () -> Unit, initialTab: Int = 0) {
    val context = LocalContext.current
    val app = context.applicationContext as BukuWarungApp

    var selectedRange by remember { mutableStateOf(RangeFilter.TODAY) }

    val (startMs, endMs) = remember(selectedRange) { dateRange(selectedRange) }

    val revenue by app.transactionRepository.getDailyRevenue(startMs, endMs)
        .collectAsState(initial = 0L)
    val txCount by app.transactionRepository.getDailyTransactionCount(startMs, endMs)
        .collectAsState(initial = 0)
    val transactions by app.transactionRepository.getTransactionsByDate(startMs, endMs)
        .collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Laporan Penjualan") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Range filter chips
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RangeFilter.entries.forEach { range ->
                    FilterChip(
                        selected = selectedRange == range,
                        onClick = { selectedRange = range },
                        label = { Text(range.label) }
                    )
                }
            }

            // Summary cards
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard("Pendapatan", formatRupiah(revenue), Modifier.weight(1f))
                SummaryCard("Transaksi", "$txCount", Modifier.weight(1f))
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text(
                "Riwayat Transaksi",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            if (transactions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Belum ada transaksi", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(transactions, key = { it.id }) { tx ->
                        TransactionItem(tx)
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge)
            Text(label, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TransactionItem(tx: Transaction) {
    val fmt = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    ListItem(
        headlineContent = { Text("${fmt.format(Date(tx.timestamp))} • ${tx.items.size} item") },
        supportingContent = {
            Text(
                "${tx.paymentMethod.name} • ${tx.items.joinToString(", ") { it.productName }.take(40)}",
                maxLines = 1
            )
        },
        trailingContent = {
            Column(horizontalAlignment = Alignment.End) {
                Text(formatRupiah(tx.total), style = MaterialTheme.typography.titleMedium)
                if (tx.status.name == "VOIDED") {
                    Text("VOID", color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    )
}

private fun dateRange(filter: RangeFilter): Pair<Long, Long> {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
    val endCal = Calendar.getInstance()
    endCal.set(Calendar.HOUR_OF_DAY, 23); endCal.set(Calendar.MINUTE, 59)
    endCal.set(Calendar.SECOND, 59); endCal.set(Calendar.MILLISECOND, 999)
    if (filter.days > 0) cal.add(Calendar.DAY_OF_MONTH, -filter.days)
    return cal.timeInMillis to endCal.timeInMillis
}
