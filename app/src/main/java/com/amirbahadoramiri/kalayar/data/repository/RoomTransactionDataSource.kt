package com.amirbahadoramiri.kalayar.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.amirbahadoramiri.kalayar.data.db.PublicDatabase
import com.amirbahadoramiri.kalayar.domain.models.Product
import com.amirbahadoramiri.kalayar.domain.models.Transaction
import com.amirbahadoramiri.kalayar.domain.models.TransactionItem
import com.amirbahadoramiri.kalayar.domain.repository.transaction.TransactionDataSource

class RoomTransactionDataSource(context: Context) : TransactionDataSource {

    private val appContext = context.applicationContext

    private val database
        get() = PublicDatabase.getPublicDatabase(appContext)

    private val publicDao
        get() = database.getPublicDAO()

    override suspend fun addTransaction(transaction: Transaction) = publicDao.addTransaction(transaction)

    /**
     * The header, the items and the resulting product stock changes are committed
     * as one SQLite transaction. Without this a crash or a disk error between the
     * writes could leave stock and history inconsistent.
     */
    override suspend fun saveTransactionWithItems(
        transaction: Transaction,
        items: List<TransactionItem>,
        products: List<Product>
    ): Long {
        val db = database
        return db.withTransaction {
            val dao = db.getPublicDAO()
            val transactionId = dao.addTransaction(transaction) ?: 0L
            items.forEach { it.transaction_id = transactionId }
            dao.addTransactionItems(items)
            if (products.isNotEmpty()) dao.updateProducts(products)
            transactionId
        }
    }

    override suspend fun deleteTransaction(transaction: Transaction) = publicDao.deleteTransaction(transaction)

    override suspend fun deleteTransactionWithItems(transaction: Transaction) {
        val db = database
        db.withTransaction {
            val dao = db.getPublicDAO()
            dao.deleteTransaction(transaction)
            transaction.transaction_id?.let { dao.deleteTransactionItemsByTransactionId(it) }
            Unit
        }
    }

    override suspend fun updateTransaction(transaction: Transaction) = publicDao.updateTransaction(transaction)

    override suspend fun getTransaction(id: Long) = publicDao.getTransaction(id)

    override suspend fun getAllTransactions(limit_count: Int) = publicDao.getAllTransaction(limit_count)

    override suspend fun getAllTransactions() = publicDao.getAllTransaction()

    override suspend fun getTransactionCount() = publicDao.getTransactionCount()
}
