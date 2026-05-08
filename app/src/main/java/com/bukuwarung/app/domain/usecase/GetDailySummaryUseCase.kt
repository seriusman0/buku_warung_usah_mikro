package com.bukuwarung.app.domain.usecase

import com.bukuwarung.app.domain.repository.ProductRepository
import com.bukuwarung.app.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.Calendar

data class DailySummary(
    val revenue: Long,
    val transactionCount: Int,
    val lowStockCount: Int
)

class GetDailySummaryUseCase(
    private val transactionRepo: TransactionRepository,
    private val productRepo: ProductRepository
) {
    operator fun invoke(): Flow<DailySummary> {
        val (startMs, endMs) = todayRange()
        return combine(
            transactionRepo.getDailyRevenue(startMs, endMs),
            transactionRepo.getDailyTransactionCount(startMs, endMs),
            productRepo.getLowStockProducts()
        ) { revenue, count, lowStock ->
            DailySummary(revenue, count, lowStock.size)
        }
    }

    private fun todayRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.DAY_OF_MONTH, 1)
        return start to cal.timeInMillis
    }
}
