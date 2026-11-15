package com.amirbahadoramiri.kalayar.domain.repository.transaction

import com.amirbahadoramiri.kalayar.domain.models.Product
import com.amirbahadoramiri.kalayar.domain.models.Transaction
import com.amirbahadoramiri.kalayar.domain.models.TransactionItem

class TransactionRepository(private val transactionDataSource: TransactionDataSource) {

    suspend fun addTransaction(transaction: Transaction) = transactionDataSource.addTransaction(transaction)
    suspend fun saveTransactionWithItems(
        transaction: Transaction,
        items: List<TransactionItem>,
        products: List<Product>
    ) = transactionDataSource.saveTransactionWithItems(transaction, items, products)
    suspend fun deleteTransaction(transaction: Transaction) = transactionDataSource.deleteTransaction(transaction)
    suspend fun deleteTransactionWithItems(transaction: Transaction) = transactionDataSource.deleteTransactionWithItems(transaction)
    suspend fun updateTransaction(transaction: Transaction) = transactionDataSource.updateTransaction(transaction)
    suspend fun getTransaction(id: Long) = transactionDataSource.getTransaction(id)
    suspend fun getAllTransactions(limit_count: Int) = transactionDataSource.getAllTransactions(limit_count)
    suspend fun getAllTransactions() = transactionDataSource.getAllTransactions()
    suspend fun getTransactionCount() = transactionDataSource.getTransactionCount()

}
