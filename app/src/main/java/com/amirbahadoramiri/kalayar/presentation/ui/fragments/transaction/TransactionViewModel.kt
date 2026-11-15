package com.amirbahadoramiri.kalayar.presentation.ui.fragments.transaction

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.amirbahadoramiri.kalayar.data.repository.RoomStoreDataSource
import com.amirbahadoramiri.kalayar.data.repository.RoomTransactionDataSource
import com.amirbahadoramiri.kalayar.data.repository.RoomTransactionItemDataSource
import com.amirbahadoramiri.kalayar.domain.models.Store
import com.amirbahadoramiri.kalayar.domain.models.Transaction
import com.amirbahadoramiri.kalayar.domain.models.TransactionItem
import com.amirbahadoramiri.kalayar.domain.repository.store.StoreRepository
import com.amirbahadoramiri.kalayar.domain.repository.transaction.TransactionRepository
import com.amirbahadoramiri.kalayar.domain.repository.transactionitem.TransactionItemRepository
import kotlinx.coroutines.launch

class TransactionViewModel(application: Application) : AndroidViewModel(application) {

    private val transactionRepository = TransactionRepository(RoomTransactionDataSource(application))
    private val transactionItemRepository = TransactionItemRepository(RoomTransactionItemDataSource(application))
    private val storeRepository = StoreRepository(RoomStoreDataSource(application))

    /**
     * Newest first (sorted by SQLite). Reloaded after each change instead of
     * keeping a second copy of the table in a live query observer.
     */
    val allTransactionsLiveData = MutableLiveData<List<Transaction>>()

    fun refresh() {
        viewModelScope.launch {
            allTransactionsLiveData.value = transactionRepository.getAllTransactions()
        }
    }

    suspend fun getTransactionItems(transactionId: Long): List<TransactionItem> =
        transactionItemRepository.getItems(transactionId)

    suspend fun getStoreOnce(): Store? = storeRepository.getStore()

    fun removeTransaction(transaction: Transaction) {
        viewModelScope.launch {
            // Deletes the transaction and its items in one SQLite transaction.
            transactionRepository.deleteTransactionWithItems(transaction)
            allTransactionsLiveData.value = transactionRepository.getAllTransactions()
        }
    }

}
