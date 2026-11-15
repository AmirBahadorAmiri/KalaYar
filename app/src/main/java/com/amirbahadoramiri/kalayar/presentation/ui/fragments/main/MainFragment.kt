package com.amirbahadoramiri.kalayar.presentation.ui.fragments.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import com.amirbahadoramiri.kalayar.R
import com.amirbahadoramiri.kalayar.databinding.MainFragmentBinding
import com.amirbahadoramiri.kalayar.presentation.base.BaseFragment
import com.github.amirbahadoramiri.telegramdialog.TelegramConfirmDialog
import com.github.amirbahadoramiri.telegramdialog.direction.DialogDirection
import com.github.amirbahadoramiri.telegramdialog.listeners.OnConfirmListener
import com.ismaeldivita.chipnavigation.ChipNavigationBar

class MainFragment: BaseFragment() {

    private var _binding: MainFragmentBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = MainFragmentBinding.inflate(inflater, container, false)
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
        setupBottomNavigation()
        customOnBackPressed()
    }

    private fun nestedNavController() =
        (childFragmentManager.findFragmentById(R.id.fragmentMainFragmentContainer) as? NavHostFragment)
            ?.navController

    private fun setupBottomNavigation() {
        // The bottom tabs live in their own nested NavHost. Looking the
        // controller up from the container view would resolve to the activity
        // (outer) graph instead, so the hosting NavHostFragment is used.
        val navController = nestedNavController()
        if (navController != null) {
            // Keep the selected chip in sync with the restored back stack.
            val selectedChip = when (navController.currentDestination?.id) {
                R.id.contactsFragment -> R.id.contacts
                R.id.profileFragment -> R.id.profile
                else -> R.id.home
            }
            binding.chipNavigationBar.setItemSelected(selectedChip)
        }

        binding.chipNavigationBar.setOnItemSelectedListener(object :
            ChipNavigationBar.OnItemSelectedListener {
            override fun onItemSelected(id: Int) {
                val navController = nestedNavController() ?: return
                val destination = when (id) {
                    R.id.home -> R.id.homeFragment
                    R.id.contacts -> R.id.contactsFragment
                    R.id.profile -> R.id.profileFragment
                    else -> return
                }
                if (navController.currentDestination?.id == destination) return

                // launchSingleTop + saveState/restoreState keeps one instance per
                // tab and preserves scroll position, instead of growing the back
                // stack (and RAM usage) on every chip tap.
                navController.navigate(
                    destination,
                    null,
                    navOptions {
                        launchSingleTop = true
                        restoreState = true
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                    }
                )
            }
        })
    }

    private fun customOnBackPressed() {
        val backPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val exitDialog = TelegramConfirmDialog(requireContext(), DialogDirection.RTL)
                    .setTitle(getString(R.string.exit_app))
                    .setMessage(getString(R.string.exit_app_message))
                    .setCancelable(true)
                    .setCardBackgroundColor(requireContext().getColor(R.color.kalayar_page_background_color))
                    .setPositiveButtonText(getString(R.string.yes))
                    .setPositiveButtonTextColor(requireContext().getColor(R.color.kalayar_dialog_red_color))
                    .setPositiveButtonRippleColor(requireContext().getColor(R.color.kalayar_dialog_red_color_tint))
                    .setPositiveButtonBackgroundColor(requireContext().getColor(R.color.kalayar_page_background_color))
                    .setNegativeButtonText(getString(R.string.cancel))
                    .setNegativeButtonTextColor(requireContext().getColor(R.color.kalayar_dialog_blue_color))
                    .setNegativeButtonRippleColor(requireContext().getColor(R.color.kalayar_dialog_blue_color_tint))
                    .setNegativeButtonBackgroundColor(requireContext().getColor(R.color.kalayar_page_background_color))

                exitDialog.setOnClickListener(object : OnConfirmListener {
                    override fun onNegativeButtonClicked() {
                        exitDialog.dismiss()
                    }

                    override fun onPositiveButtonClicked() {
                        requireActivity().finish()
                    }
                })
                exitDialog.show()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, backPressedCallback)
    }

}