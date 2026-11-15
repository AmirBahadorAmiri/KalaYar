package com.amirbahadoramiri.kalayar.presentation.ui.fragments.home

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.amirbahadoramiri.kalayar.R
import com.amirbahadoramiri.kalayar.databinding.HomeFragmentBinding
import com.amirbahadoramiri.kalayar.presentation.base.BaseFragment
import com.amirbahadoramiri.kalayar.presentation.ui.fragments.main.MainFragmentDirections

class HomeFragment : BaseFragment() {

    private var _binding: HomeFragmentBinding? = null
    private val binding get() = _binding!!

    private lateinit var homeViewModel: HomeViewModel
    private val priceAdapter = PriceAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = HomeFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setup()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setup() {
        homeViewModel = ViewModelProvider(this)[HomeViewModel::class.java]
        setupAdapter()
        setupPrices()
        
        homeViewModel.fetchPrices()
    }

    private fun setupPrices() {
        binding.pricesRecyclerview.apply {
            layoutManager = GridLayoutManager(requireContext(), 2, GridLayoutManager.HORIZONTAL, true)
            adapter = priceAdapter
        }

        homeViewModel.pricesLiveData.observe(viewLifecycleOwner) { prices ->
            priceAdapter.submitList(prices)
        }

        binding.tasnimLogoCard.setOnClickListener {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.tasnimnews.ir/fa/currency"))
            startActivity(browserIntent)
        }

        homeViewModel.errorLiveData.observe(viewLifecycleOwner) { error ->
            // Optionally show error
        }
    }

    /**
     * The activity graph controller. Home lives inside the nested tab NavHost,
     * so walking up from this fragment's views would return the tab controller
     * instead of the one that owns the product/transaction/report destinations.
     */
    private fun mainNavController() =
        (requireActivity().supportFragmentManager
            .findFragmentById(R.id.activityMainFragmentContainer) as? NavHostFragment)
            ?.navController

    private fun setupAdapter() {
        val dataList = mutableListOf<PageModel>()
        dataList.add(PageModel(getString(R.string.products), R.drawable.kalayar_products) {
            mainNavController()?.let { navController ->
                if (navController.currentDestination?.id == R.id.mainFragment) {
                    val action = MainFragmentDirections.actionMainFragmentToProductFragment()
                    navController.navigate(action)
                }
            }
        })
        dataList.add(PageModel(getString(R.string.transactions), R.drawable.kalayar_history) {
            mainNavController()?.let { navController ->
                if (navController.currentDestination?.id == R.id.mainFragment) {
                    val action = MainFragmentDirections.actionMainFragmentToTransactionsFragment()
                    navController.navigate(action)
                }
            }
        })
        dataList.add(PageModel(getString(R.string.money), R.drawable.kalayar_report) {
            mainNavController()?.let { navController ->
                if (navController.currentDestination?.id == R.id.mainFragment) {
                    val action = MainFragmentDirections.actionMainFragmentToReportFragment()
                    navController.navigate(action)
                }
            }
        })
        dataList.add(
            PageModel(getString(R.string.import_export_database), R.drawable.kalayar_sql) {
                mainNavController()?.let { navController ->
                    if (navController.currentDestination?.id == R.id.mainFragment) {
                        val action = MainFragmentDirections.actionMainFragmentToDatabaseFragment()
                        navController.navigate(action)
                    }
                }
            })

        val adapter1 = HomeFragmentPageRecyclerViewAdapter(dataList)
        binding.recyclerview1.apply {
            layoutManager = GridLayoutManager(requireContext(), 3, GridLayoutManager.VERTICAL, false)
            adapter = adapter1
            setHasFixedSize(true)
        }
    }

}