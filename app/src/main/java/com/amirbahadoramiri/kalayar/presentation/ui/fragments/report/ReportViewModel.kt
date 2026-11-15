package com.amirbahadoramiri.kalayar.presentation.ui.fragments.report

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.amirbahadoramiri.kalayar.data.repository.RoomProductDataSource
import com.amirbahadoramiri.kalayar.data.repository.RoomStoreDataSource
import com.amirbahadoramiri.kalayar.data.repository.RoomTransactionDataSource
import com.amirbahadoramiri.kalayar.data.repository.RoomTransactionItemDataSource
import com.amirbahadoramiri.kalayar.domain.models.ReportData
import com.amirbahadoramiri.kalayar.domain.models.Store
import com.amirbahadoramiri.kalayar.domain.models.TransactionType
import com.amirbahadoramiri.kalayar.domain.repository.product.ProductRepository
import com.amirbahadoramiri.kalayar.domain.repository.store.StoreRepository
import com.amirbahadoramiri.kalayar.domain.repository.transaction.TransactionRepository
import com.amirbahadoramiri.kalayar.domain.repository.transactionitem.TransactionItemRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.util.Calendar

class ReportViewModel(application: Application) : AndroidViewModel(application) {

    private val productRepository = ProductRepository(RoomProductDataSource(application))
    private val transactionRepository = TransactionRepository(RoomTransactionDataSource(application))
    private val transactionItemRepository = TransactionItemRepository(RoomTransactionItemDataSource(application))
    private val storeRepository = StoreRepository(RoomStoreDataSource(application))

    val reportLiveData = MutableLiveData<ReportData>()
    val storeLiveData = MutableLiveData<Store?>()

    fun loadStore() {
        viewModelScope.launch {
            storeLiveData.value = storeRepository.getStore()
        }
    }

    /**
     * Every number is aggregated by SQLite. The old implementation loaded all
     * products, all transactions and all transaction items into RAM on every
     * report open; this version only receives a handful of summary rows.
     */
    fun calculateReport() {
        viewModelScope.launch {
            val todayStart = startOfToday()
            val oneMonthStart = monthsAgo(1)
            val threeMonthsStart = monthsAgo(3)
            val sixMonthsStart = monthsAgo(6)
            val oneYearStart = monthsAgo(12)

            val inventoryDeferred = async { productRepository.getInventorySummary() }
            val highValueDeferred = async { productRepository.getHighestStockValueProduct() }
            val salesDeferred = async {
                transactionItemRepository.getSalesSummary(
                    TransactionType.DECREASE,
                    todayStart,
                    oneMonthStart,
                    threeMonthsStart,
                    sixMonthsStart,
                    oneYearStart
                )
            }
            val productSalesDeferred = async {
                transactionItemRepository.getProductSales(TransactionType.DECREASE)
            }
            val transactionCountDeferred = async { transactionRepository.getTransactionCount() }

            val inventory = inventoryDeferred.await()
            val sales = salesDeferred.await()
            val productSales = productSalesDeferred.await()

            val topSellingProduct = productSales.maxByOrNull { it.totalSold }?.productName ?: "-"
            val leastSellingProduct = productSales.minByOrNull { it.totalSold }?.productName ?: "-"

            reportLiveData.value = ReportData(
                totalInventoryValue = inventory.totalInventoryValue,
                totalProductsCount = inventory.totalProductsCount,
                productTypesCount = inventory.productTypesCount,
                salesToday = sales.salesToday,
                sales1Month = sales.sales1Month,
                sales3Months = sales.sales3Months,
                sales6Months = sales.sales6Months,
                sales1Year = sales.sales1Year,
                totalSales = sales.totalSales,
                totalProfit = sales.totalProfit,
                lowStockCount = inventory.lowStockCount,
                transactionCount = transactionCountDeferred.await(),
                topSellingProduct = topSellingProduct,
                leastSellingProduct = leastSellingProduct,
                highValueProduct = highValueDeferred.await() ?: "-"
            )
        }
    }

    private fun startOfToday(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun monthsAgo(months: Int): Long {
        return Calendar.getInstance().apply {
            add(Calendar.MONTH, -months)
        }.timeInMillis
    }

}
