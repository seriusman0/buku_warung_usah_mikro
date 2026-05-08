package com.bukuwarung.app.domain.usecase

import com.bukuwarung.app.data.db.dao.StockLogDao
import com.bukuwarung.app.domain.model.PaymentMethod
import com.bukuwarung.app.domain.model.Transaction
import com.bukuwarung.app.domain.model.TransactionItem
import com.bukuwarung.app.domain.repository.ProductRepository
import com.bukuwarung.app.domain.repository.TransactionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class CreateTransactionUseCaseTest {

    private lateinit var txRepo: TransactionRepository
    private lateinit var productRepo: ProductRepository
    private lateinit var stockLogDao: StockLogDao
    private lateinit var useCase: CreateTransactionUseCase

    @Before
    fun setUp() {
        txRepo = mock()
        productRepo = mock()
        stockLogDao = mock()
        useCase = CreateTransactionUseCase(txRepo, productRepo, stockLogDao)
    }

    @Test
    fun `empty cart returns failure`() = runTest {
        val result = useCase(Transaction(items = emptyList(), amountPaid = 0))
        assertTrue(result.isFailure)
        verify(txRepo, never()).saveTransaction(any())
    }

    @Test
    fun `underpaid returns failure`() = runTest {
        val item = TransactionItem(productId = 1, productName = "Aqua", priceSnapshot = 5000, quantity = 2)
        val tx = Transaction(items = listOf(item), amountPaid = 5000)
        val result = useCase(tx)
        assertTrue(result.isFailure)
        verify(txRepo, never()).saveTransaction(any())
    }

    @Test
    fun `valid transaction saves and deducts stock`() = runTest {
        val item = TransactionItem(productId = 1, productName = "Aqua", priceSnapshot = 5000, quantity = 2)
        val tx = Transaction(items = listOf(item), amountPaid = 10000, paymentMethod = PaymentMethod.CASH)
        whenever(txRepo.saveTransaction(any())).thenReturn(42L)

        val result = useCase(tx)

        assertTrue(result.isSuccess)
        verify(txRepo).saveTransaction(any())
        verify(productRepo).updateStock(1L, -2)
        verify(stockLogDao).insert(any())
    }
}
