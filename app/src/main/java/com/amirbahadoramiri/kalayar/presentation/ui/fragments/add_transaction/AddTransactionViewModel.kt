package com.amirbahadoramiri.kalayar.presentation.ui.fragments.add_transaction

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.amirbahadoramiri.kalayar.data.repository.RoomProductDataSource
import com.amirbahadoramiri.kalayar.data.repository.RoomTransactionDataSource
import com.amirbahadoramiri.kalayar.domain.models.Product
import com.amirbahadoramiri.kalayar.domain.models.Transaction
import com.amirbahadoramiri.kalayar.domain.models.TransactionItem
import com.amirbahadoramiri.kalayar.domain.repository.product.ProductRepository
import com.amirbahadoramiri.kalayar.domain.repository.transaction.TransactionRepository
import kotlinx.coroutines.launch

class AddTransactionViewModel(application: Application) : AndroidViewModel(application) {

    private val productRepository = ProductRepository(RoomProductDataSource(application))
    private val transactionRepository = TransactionRepository(RoomTransactionDataSource(application))

    val transactionAddLiveData = MutableLiveData<Transaction>()
    val allProductsLiveData = MutableLiveData<List<Product>>()

    init {
        viewModelScope.launch {
            allProductsLiveData.value = productRepository.getAllProducts()
        }
    }

    fun addTransaction(transaction: Transaction, listProducts: MutableList<Product>) {
        viewModelScope.launch {
            val transactionItems = listProducts.map { productItem ->
                val previousCount = productItem.product_count
                // Apply the new stock count in memory before persisting it.
                productItem.product_count = productItem.final_value
                TransactionItem(
                    productItem.product_id,
                    productItem.product_name,
                    productItem.product_unit,
                    productItem.product_price,
                    productItem.product_purchase_price,
                    previousCount,
                    productItem.change_amount,
                    productItem.final_value,
                    transaction_id = transaction.transaction_id
                )
            }

            // One SQLite transaction for the header, the items and the stock update.
            val transactionId = transactionRepository.saveTransactionWithItems(
                transaction,
                transactionItems,
                listProducts
            )
            transaction.transaction_id = transactionId
            transactionAddLiveData.value = transaction
        }
    }

}
