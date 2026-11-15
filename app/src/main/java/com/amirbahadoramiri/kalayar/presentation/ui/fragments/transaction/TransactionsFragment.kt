package com.amirbahadoramiri.kalayar.presentation.ui.fragments.transaction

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
import com.amirbahadoramiri.kalayar.databinding.TransactionFragmentBinding
import com.amirbahadoramiri.kalayar.databinding.TransactionShowSheetBinding
import com.amirbahadoramiri.kalayar.domain.models.Store
import com.amirbahadoramiri.kalayar.domain.models.Transaction
import com.amirbahadoramiri.kalayar.domain.models.TransactionItem
import com.amirbahadoramiri.kalayar.presentation.base.BaseFragment
import com.amirbahadoramiri.kalayar.tools.PDFUtils
import com.amirbahadoramiri.kalayar.tools.number_utils.NumberUtils
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class TransactionsFragment : BaseFragment(), TransactionEventListener {

    private var _binding: TransactionFragmentBinding? = null
    private val binding get() = _binding!!

    private lateinit var transactionViewModel: TransactionViewModel
    private val transactionsAdapter = TransactionsAdapter(this)

    private var allTransactions: List<Transaction> = emptyList()
    private var searchQuery: String = ""
    private var searchJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = TransactionFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setup()
    }

    override fun onResume() {
        super.onResume()
        transactionViewModel.refresh()
    }

    override fun onDestroyView() {
        searchJob?.cancel()
        super.onDestroyView()
        _binding = null
    }

    private fun setup() {
        transactionViewModel = ViewModelProvider(this)[TransactionViewModel::class]

        transactionViewModel.allTransactionsLiveData.observe(viewLifecycleOwner) { transactions ->
            allTransactions = transactions
            applyFilter()
        }

        customOnBackPressed()

        binding.backBtn.setOnClickListener {
            popBackStack()
        }

        binding.transactionRecyclerview.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = transactionsAdapter
            setHasFixedSize(true)
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    when {
                        dy > 0 && binding.addTransaction.isVisible -> binding.addTransaction.hide()
                        dy < 0 && !binding.addTransaction.isVisible -> binding.addTransaction.show()
                    }
                }
            })
        }

        findNavController().currentBackStackEntry?.savedStateHandle
            ?.getLiveData<Transaction>("new_transaction")
            ?.observe(viewLifecycleOwner) { transaction ->
                transaction?.let {
                    onAddTransaction(it, 0)
                    findNavController().currentBackStackEntry?.savedStateHandle
                        ?.remove<Transaction>("new_transaction")
                }
            }

        binding.transactionSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                searchJob?.cancel()
                searchJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(250.milliseconds)
                    searchQuery = s?.toString().orEmpty()
                    applyFilter()
                }
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
        })

        binding.addTransaction.setOnClickListener {
            if (findNavController().currentDestination?.id == R.id.transactionsFragment) {
                val action =
                    TransactionsFragmentDirections.actionTransactionsFragmentToAddTransactionFragment()
                findNavController().navigate(action)
            }
        }
    }

    private fun applyFilter() {
        val query = searchQuery
        val filtered = if (query.isBlank()) {
            allTransactions
        } else {
            allTransactions.filter {
                it.transaction_title.contains(query, ignoreCase = true) ||
                    it.transaction_description.contains(query, ignoreCase = true)
            }
        }
        transactionsAdapter.submitList(filtered)
    }

    private fun customOnBackPressed() {
        val backPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                popBackStack()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, backPressedCallback)
    }

    override fun onShowTransaction(transaction: Transaction, position: Int) {
        val transactionId = transaction.transaction_id ?: return

        val bottomSheetDialog = BottomSheetDialog(requireContext())
        val showBinding = TransactionShowSheetBinding.inflate(layoutInflater)
        bottomSheetDialog.setContentView(showBinding.root)
        showBinding.transaction = transaction

        val itemAdapter = TransactionItemAdapter()
        showBinding.itemsRecyclerview.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = itemAdapter
        }

        var currentItems: List<TransactionItem> = emptyList()
        var currentStore: Store? = null
        var currentTotalPrice = 0L

        viewLifecycleOwner.lifecycleScope.launch {
            val itemsDeferred = async { transactionViewModel.getTransactionItems(transactionId) }
            val storeDeferred = async { transactionViewModel.getStoreOnce() }

            val items = itemsDeferred.await()
            currentStore = storeDeferred.await()
            currentItems = items
            currentTotalPrice = items.sumOf { it.product_price * it.change_amount }

            itemAdapter.submitList(items)
            showBinding.store = currentStore
            showBinding.totalPriceValue.text =
                "${NumberUtils.numberFormat(currentTotalPrice)} ${getString(R.string.toman)}"
        }

        showBinding.printBtn.setOnClickListener {
            PDFUtils.generateAndShareTransactionPDF(
                requireContext(),
                transaction,
                currentItems,
                currentTotalPrice,
                currentStore
            )
        }

        bottomSheetDialog.show()
    }

    override fun onRemoveTransaction(transaction: Transaction, position: Int) {
        transactionViewModel.removeTransaction(transaction)
    }

    override fun onPrintTransaction(transaction: Transaction, position: Int) {
        val transactionId = transaction.transaction_id ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val itemsDeferred = async { transactionViewModel.getTransactionItems(transactionId) }
            val storeDeferred = async { transactionViewModel.getStoreOnce() }

            val items = itemsDeferred.await()
            val store = storeDeferred.await()
            val totalPrice = items.sumOf { it.product_price * it.change_amount }

            PDFUtils.generateAndShareTransactionPDF(
                requireContext(),
                transaction,
                items,
                totalPrice,
                store
            )
        }
    }

    override fun onUpdateTransaction(transaction: Transaction, position: Int) {}

    override fun onAddTransaction(transaction: Transaction, position: Int) {
        // The list already refreshes itself from Room; only scroll to the new row.
        binding.transactionRecyclerview.post {
            binding.transactionRecyclerview.scrollToPosition(0)
        }
    }

}
