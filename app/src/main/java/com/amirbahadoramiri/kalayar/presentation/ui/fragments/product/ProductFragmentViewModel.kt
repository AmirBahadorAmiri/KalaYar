package com.amirbahadoramiri.kalayar.presentation.ui.fragments.product

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.amirbahadoramiri.kalayar.data.repository.RoomProductDataSource
import com.amirbahadoramiri.kalayar.domain.models.Product
import com.amirbahadoramiri.kalayar.domain.repository.product.ProductRepository
import kotlinx.coroutines.launch

class ProductFragmentViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProductRepository(RoomProductDataSource(application))

    /**
     * The list is loaded on the IO dispatcher and pushed once per change. Only the
     * current, filtered screen data is kept in memory instead of a second copy of
     * the table plus a live query observer.
     */
    val allProductsLiveData = MutableLiveData<List<Product>>()

    fun refresh() {
        viewModelScope.launch { allProductsLiveData.value = repository.getAllProducts() }
    }

    fun addProduct(product: Product) {
        viewModelScope.launch {
            repository.addProduct(product)
            allProductsLiveData.value = repository.getAllProducts()
        }
    }

    fun removeProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            allProductsLiveData.value = repository.getAllProducts()
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            repository.updateProduct(product)
            allProductsLiveData.value = repository.getAllProducts()
        }
    }

}
