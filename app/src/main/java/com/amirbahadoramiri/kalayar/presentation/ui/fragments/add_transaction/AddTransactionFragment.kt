package com.amirbahadoramiri.kalayar.presentation.ui.fragments.add_transaction

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.amirbahadoramiri.kalayar.R
import com.amirbahadoramiri.kalayar.databinding.TransactionAddProductFragmentBinding
import com.amirbahadoramiri.kalayar.databinding.TransactionAddProductSearchSheetBinding
import com.amirbahadoramiri.kalayar.databinding.TransactionAddProductSheetBinding
import com.amirbahadoramiri.kalayar.domain.models.Product
import com.amirbahadoramiri.kalayar.domain.models.Transaction
import com.amirbahadoramiri.kalayar.domain.models.TransactionType
import com.amirbahadoramiri.kalayar.presentation.base.BaseFragment
import com.amirbahadoramiri.kalayar.tools.number_utils.NumberUtils
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class AddTransactionFragment : BaseFragment(), TransactionProductAdapterListener {

    private var _binding: TransactionAddProductFragmentBinding? = null
    private val binding get() = _binding!!

    private lateinit var addTransactionViewModel: AddTransactionViewModel

    private val transactionProductAdapter = TransactionProductAdapter(this)
    private val transactionSearchProductAdapter = TransactionSearchProductAdapter()

    private var allProducts: List<Product> = emptyList()
    private val selectedProductIds = mutableSetOf<Long>()
    private var searchJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = TransactionAddProductFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setup()
    }

    override fun onDestroyView() {
        searchJob?.cancel()
        super.onDestroyView()
        _binding = null
    }

    private fun setup() {
        calculateLastPrice()

        addTransactionViewModel = ViewModelProvider(this)[AddTransactionViewModel::class]

        addTransactionViewModel.transactionAddLiveData.observe(viewLifecycleOwner) {
            it?.let { transaction ->
                findNavController().previousBackStackEntry?.savedStateHandle
                    ?.set("new_transaction", transaction)
                popBackStack()
            }
        }

        addTransactionViewModel.allProductsLiveData.observe(viewLifecycleOwner) { products ->
            allProducts = products
            refreshAvailableProducts()
        }

        customOnBackPressed()

        binding.productRecyclerview.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = transactionProductAdapter
            setHasFixedSize(true)
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    when {
                        dy > 0 && binding.addProduct.isVisible -> {
                            binding.addProduct.hide()
                            binding.confirmButton.hide()
                        }

                        dy < 0 && !binding.addProduct.isVisible -> {
                            binding.addProduct.show()
                            binding.confirmButton.show()
                        }
                    }
                }
            })
        }

        binding.transactionType.addOnButtonCheckedListener { group, checkedId, isChecked ->
            if (isChecked) onCheck(checkedId, true)
        }

        binding.addProduct.setOnClickListener {
            showSearchProductSheet()
        }

        binding.confirmButton.setOnClickListener {
            val transactionTitle = binding.transactionTitle.text.toString()
            val transactionDescription = binding.transactionDescription.text.toString()

            if (transactionProductAdapter.getList().isEmpty()) {
                toast(getString(R.string.no_products_added))
            } else if (transactionTitle.isEmpty()) {
                toast(getString(R.string.transaction_title_cannot_be_empty))
            } else {
                val transaction = Transaction(
                    if (binding.transactionType.checkedButtonId == R.id.increase) {
                        TransactionType.INCREASE
                    } else {
                        TransactionType.DECREASE
                    },
                    transactionTitle,
                    System.currentTimeMillis(),
                    transactionDescription
                )
                addTransactionViewModel.addTransaction(
                    transaction,
                    transactionProductAdapter.getList()
                )
            }
        }

        binding.backBtn.setOnClickListener {
            popBackStack()
        }
    }

    /**
     * Products that can still be added: the right stock state for the selected
     * transaction type, minus the ones already in the invoice.
     */
    private fun availableProducts(): List<Product> {
        val isIncrease = binding.transactionType.checkedButtonId == R.id.increase
        return allProducts.filter { product ->
            val hasStock = isIncrease || product.product_count > 0
            val notSelected = product.product_id == null ||
                !selectedProductIds.contains(product.product_id)
            hasStock && notSelected
        }
    }

    private fun refreshAvailableProducts() {
        transactionSearchProductAdapter.submitList(availableProducts())
    }

    private fun showSearchProductSheet() {
        val searchProductBottomSheet = BottomSheetDialog(requireContext())
        val searchProductBinding =
            TransactionAddProductSearchSheetBinding.inflate(layoutInflater)
        searchProductBottomSheet.setContentView(searchProductBinding.root)

        searchProductBinding.productRecyclerview.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = transactionSearchProductAdapter
            setHasFixedSize(true)
        }

        transactionSearchProductAdapter.setOnItemClickListener(
            object : TransactionSearchProductAdapter.OnItemClickListener {
                override fun onClick(product: Product) {
                    searchProductBottomSheet.dismiss()
                    showProductChangeSheet(product)
                }
            }
        )

        refreshAvailableProducts()

        searchProductBinding.productSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                searchJob?.cancel()
                searchJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(200.milliseconds)
                    val text = s?.toString().orEmpty()
                    val available = availableProducts()
                    transactionSearchProductAdapter.submitList(
                        if (text.isBlank()) {
                            available
                        } else {
                            available.filter {
                                it.product_name.contains(text, ignoreCase = true)
                            }
                        }
                    )
                }
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
        })

        searchProductBottomSheet.show()
    }

    private fun customOnBackPressed() {
        val backPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                popBackStack()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, backPressedCallback)
    }

    private fun calculateLastPrice() {
        val lastPrice = transactionProductAdapter.getList()
            .sumOf { it.product_price * it.change_amount }
        binding.transactionLastPrice.text =
            getString(R.string.transaction_last_price) + " ${NumberUtils.numberFormat(lastPrice)}"
    }

    override fun onCheck(checkedId: Int, isChecked: Boolean) {
        selectedProductIds.clear()
        transactionProductAdapter.clearList()
        calculateLastPrice()
        refreshAvailableProducts()
    }

    override fun onClickListener(product: Product, position: Int) {
        showProductChangeSheet(product, true, position)
    }

    private fun showProductChangeSheet(
        product: Product,
        isEdit: Boolean = false,
        position: Int = -1
    ) {
        val addProductBottomSheet = BottomSheetDialog(requireContext())
        val addProductSheetBinding = TransactionAddProductSheetBinding.inflate(layoutInflater)
        addProductBottomSheet.setContentView(addProductSheetBinding.root)

        // Never mutate the object that comes from the database list.
        val workingProduct = product.copy()
        if (isEdit) {
            workingProduct.change_amount = product.change_amount
            workingProduct.final_value = product.final_value
        }
        addProductSheetBinding.product = workingProduct

        if (isEdit) {
            addProductSheetBinding.transactionProductChangeCount.setText(product.change_amount.toString())
        }

        addProductSheetBinding.transactionProductChangeCount.addTextChangedListener(
            object : TextWatcher {
                override fun afterTextChanged(editable: Editable?) {
                    val text = addProductSheetBinding.transactionProductChangeCount.text
                        .toString().replace(",", "")
                    if (text.isNotEmpty()) {
                        val value = text.toLong()
                        if (value < 1) {
                            addProductSheetBinding.transactionProductChangeCount
                                .setText(getString(R.string.one))
                        } else if (binding.transactionType.checkedButtonId == R.id.decrease) {
                            if (value > product.product_count) {
                                addProductSheetBinding.transactionProductChangeCount
                                    .setText(product.product_count.toString())
                            }
                        }
                    }
                }

                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            })

        addProductSheetBinding.productPlus.setOnClickListener {
            val value = addProductSheetBinding.transactionProductChangeCount.text
                .toString().replace(",", "").toLongOrNull() ?: 0
            val isIncrease = binding.transactionType.checkedButtonId == R.id.increase
            if (isIncrease || value < product.product_count) {
                addProductSheetBinding.transactionProductChangeCount.setText((value + 1).toString())
            }
        }

        addProductSheetBinding.productMinus.setOnClickListener {
            val value = addProductSheetBinding.transactionProductChangeCount.text
                .toString().replace(",", "").toLongOrNull() ?: 0
            if (value > 1) {
                addProductSheetBinding.transactionProductChangeCount.setText((value - 1).toString())
            } else {
                addProductSheetBinding.transactionProductChangeCount.setText(getString(R.string.one))
            }
        }

        addProductSheetBinding.confirmButton.setOnClickListener {
            val changeAmount = addProductSheetBinding.transactionProductChangeCount.text
                .toString().replace(",", "").toLongOrNull() ?: 1L
            val finalValue = if (binding.transactionType.checkedButtonId == R.id.increase) {
                product.product_count + changeAmount
            } else {
                product.product_count - changeAmount
            }
            workingProduct.change_amount = changeAmount
            workingProduct.final_value = finalValue

            if (isEdit) {
                transactionProductAdapter.updateItem(position, workingProduct)
                calculateLastPrice()
            } else {
                transactionProductAdapter.addItem(workingProduct)
                product.product_id?.let { selectedProductIds.add(it) }
                calculateLastPrice()
                refreshAvailableProducts()
            }

            addProductBottomSheet.dismiss()
        }

        addProductBottomSheet.show()
    }

    override fun onLongClickListener(product: Product, position: Int) {}

    override fun onRemoveClickListener(product: Product, position: Int) {
        product.product_id?.let { selectedProductIds.remove(it) }
        transactionProductAdapter.removeItem(position)
        calculateLastPrice()
        refreshAvailableProducts()
    }

}
