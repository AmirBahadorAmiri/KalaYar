package com.amirbahadoramiri.kalayar.presentation.ui.fragments.product

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.activity.OnBackPressedCallback
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.amirbahadoramiri.kalayar.R
import com.amirbahadoramiri.kalayar.databinding.ProductFragmentAddBottomSheetBinding
import com.amirbahadoramiri.kalayar.databinding.ProductFragmentBinding
import com.amirbahadoramiri.kalayar.domain.models.Product
import com.amirbahadoramiri.kalayar.presentation.base.BaseFragment
import com.amirbahadoramiri.kalayar.tools.number_utils.NumberUtils
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds


class ProductFragment : BaseFragment(), ProductEventListener {

    private var _binding: ProductFragmentBinding? = null
    private val binding get() = _binding!!

    private lateinit var productFragmentViewModel: ProductFragmentViewModel
    private val productAdapter = ProductAdapter(this)

    private var allProducts: List<Product> = emptyList()
    private var searchQuery: String = ""
    private var searchJob: Job? = null
    private var sortMode = SortMode.NONE
    private var ascending = true

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ProductFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setup()
    }

    override fun onResume() {
        super.onResume()
        // Reload on every return so changes made on other screens (or a database
        // import) show up without keeping a live query observer alive.
        productFragmentViewModel.refresh()
    }

    override fun onDestroyView() {
        searchJob?.cancel()
        super.onDestroyView()
        _binding = null
    }

    private fun setup() {
        productFragmentViewModel = ViewModelProvider(this)[ProductFragmentViewModel::class]

        // Room pushes the new list after every insert/update/delete.
        productFragmentViewModel.allProductsLiveData.observe(viewLifecycleOwner) { products ->
            allProducts = products
            applyFilterAndSort()
        }

        customOnBackPressed()

        binding.productRecyclerview.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = productAdapter
            setHasFixedSize(true)
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    when {
                        dy > 0 && binding.addProduct.isVisible -> binding.addProduct.hide()
                        dy < 0 && !binding.addProduct.isVisible -> binding.addProduct.show()
                    }
                }
            })
        }

        binding.productSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                searchJob?.cancel()
                searchJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(250.milliseconds)
                    searchQuery = s?.toString().orEmpty()
                    applyFilterAndSort()
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.productRecyclerviewTitleName.setOnClickListener {
            sortMode = SortMode.NAME
            ascending = !ascending
            applyFilterAndSort()
        }

        binding.productRecyclerviewTitlePrice.setOnClickListener {
            sortMode = SortMode.PRICE
            ascending = !ascending
            applyFilterAndSort()
        }

        binding.backBtn.setOnClickListener {
            popBackStack()
        }

        binding.addProduct.setOnClickListener {
            onShowProduct(null, 0)
        }
    }

    private fun applyFilterAndSort() {
        val query = searchQuery
        val filtered = if (query.isBlank()) {
            allProducts
        } else {
            allProducts.filter { it.product_name.contains(query, ignoreCase = true) }
        }

        val sorted = when (sortMode) {
            SortMode.NAME -> if (ascending) {
                filtered.sortedBy { it.product_name }
            } else {
                filtered.sortedByDescending { it.product_name }
            }
            SortMode.PRICE -> if (ascending) {
                filtered.sortedBy { it.product_price }
            } else {
                filtered.sortedByDescending { it.product_price }
            }
            SortMode.NONE -> filtered
        }
        productAdapter.submitList(sorted)
    }

    private fun customOnBackPressed() {
        val backPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                popBackStack()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, backPressedCallback)
    }

    override fun onShowProduct(product: Product?, position: Int) {
        val bottomSheetDialog = BottomSheetDialog(requireContext())
        val sheetBinding =
            ProductFragmentAddBottomSheetBinding.inflate(bottomSheetDialog.layoutInflater)
        bottomSheetDialog.setContentView(sheetBinding.root)
        if (product != null) sheetBinding.product = product

        sheetBinding.productCount.addTextChangedListener(
            textChangeListener(sheetBinding.productCount, 9)
        )
        sheetBinding.productPrice.addTextChangedListener(
            textChangeListener(sheetBinding.productPrice, 12)
        )
        sheetBinding.productPurchasePrice.addTextChangedListener(
            textChangeListener(sheetBinding.productPurchasePrice, 12)
        )

        sheetBinding.confirmButton.setOnClickListener {
            val product_name = sheetBinding.productName.text.toString()
            val product_unit = sheetBinding.productUnit.text.toString()
            val product_price = sheetBinding.productPrice.text.toString()
            val product_purchase_price = sheetBinding.productPurchasePrice.text.toString()
            val product_count = sheetBinding.productCount.text.toString()

            sheetBinding.productNameLayout.isErrorEnabled = false
            sheetBinding.productPriceLayout.isErrorEnabled = false
            sheetBinding.productPurchasePriceLayout.isErrorEnabled = false
            sheetBinding.productUnitLayout.isErrorEnabled = false
            sheetBinding.productCountLayout.isErrorEnabled = false

            if (product_name.isEmpty()) {
                sheetBinding.productNameLayout.error = getString(R.string.is_necessary)
                toast(getString(R.string.fill_necessary_field))
            } else if (product_price.isEmpty()) {
                sheetBinding.productPriceLayout.error = getString(R.string.is_necessary)
                toast(getString(R.string.fill_necessary_field))
            } else if (product_purchase_price.isEmpty()) {
                sheetBinding.productPurchasePriceLayout.error = getString(R.string.is_necessary)
                toast(getString(R.string.fill_necessary_field))
            } else if (product_count.isEmpty()) {
                sheetBinding.productCountLayout.error = getString(R.string.is_necessary)
                toast(getString(R.string.fill_necessary_field))
            } else if (product_unit.isEmpty()) {
                sheetBinding.productUnitLayout.error = getString(R.string.is_necessary)
                toast(getString(R.string.fill_necessary_field))
            } else {
                if (product == null) {
                    val newProduct = Product(
                        product_name,
                        product_unit,
                        product_price.replace(",", "").toLong(),
                        product_purchase_price.replace(",", "").toLong(),
                        product_count.replace(",", "").toLong()
                    )
                    onAddProduct(newProduct, 0)
                } else {
                    // Work on a copy so DiffUtil can detect the change and rebind
                    // only this row instead of mutating an object already in the list.
                    onUpdateProduct(
                        product.copy(
                            product_name = product_name,
                            product_unit = product_unit,
                            product_price = product_price.replace(",", "").toLong(),
                            product_purchase_price = product_purchase_price.replace(",", "").toLong(),
                            product_count = product_count.replace(",", "").toLong()
                        ),
                        position
                    )
                }
                bottomSheetDialog.dismiss()
            }
        }
        bottomSheetDialog.show()
    }

    override fun onRemoveProduct(product: Product, position: Int) {
        productFragmentViewModel.removeProduct(product)
    }

    override fun onUpdateProduct(product: Product, position: Int) {
        productFragmentViewModel.updateProduct(product)
    }

    override fun onAddProduct(product: Product, position: Int) {
        productFragmentViewModel.addProduct(product)
        binding.productRecyclerview.post { binding.productRecyclerview.scrollToPosition(0) }
    }

    private fun textChangeListener(editText: EditText, maxLength: Int): TextWatcher {
        return object : TextWatcher {

            var isProgrammaticChange = false

            override fun afterTextChanged(s: Editable?) {
                val text = s.toString().replace(",", "")
                if (text.isEmpty() || text.length > maxLength || isProgrammaticChange) return
                isProgrammaticChange = true
                val formatted = NumberUtils.numberFormat(text)
                editText.setText(formatted)
                editText.setSelection(formatted.length)
                isProgrammaticChange = false
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
        }
    }

    private enum class SortMode { NONE, NAME, PRICE }
}
