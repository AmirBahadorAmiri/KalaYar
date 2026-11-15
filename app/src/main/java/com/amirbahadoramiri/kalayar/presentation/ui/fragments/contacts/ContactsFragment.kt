package com.amirbahadoramiri.kalayar.presentation.ui.fragments.contacts

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.amirbahadoramiri.kalayar.R
import com.amirbahadoramiri.kalayar.databinding.AddContactBottomSheetBinding
import com.amirbahadoramiri.kalayar.databinding.ContactsFragmentBinding
import com.amirbahadoramiri.kalayar.domain.models.Contact
import com.amirbahadoramiri.kalayar.presentation.base.BaseFragment
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class ContactsFragment : BaseFragment(), ContactEventListener {

    private var _binding: ContactsFragmentBinding? = null
    private val binding get() = _binding!!

    private lateinit var contactViewModel: ContactViewModel
    private val contactAdapter = ContactAdapter(this)

    private var allContacts: List<Contact> = emptyList()
    private var searchQuery: String = ""
    private var searchJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ContactsFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setup()
    }

    override fun onResume() {
        super.onResume()
        contactViewModel.refresh()
    }

    override fun onDestroyView() {
        searchJob?.cancel()
        super.onDestroyView()
        _binding = null
    }

    private fun setup() {
        contactViewModel = ViewModelProvider(this)[ContactViewModel::class]

        contactViewModel.allContactsLiveData.observe(viewLifecycleOwner) { contacts ->
            allContacts = contacts
            applyFilter()
        }

        binding.contactRecyclerview.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = contactAdapter
            setHasFixedSize(true)
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    when {
                        dy > 0 && binding.addContact.isVisible -> binding.addContact.hide()
                        dy < 0 && !binding.addContact.isVisible -> binding.addContact.show()
                    }
                }
            })
        }

        binding.addContact.setOnClickListener {
            onContactClick(null, 0)
        }

        binding.contactSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                searchJob?.cancel()
                searchJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(250.milliseconds)
                    searchQuery = s?.toString().orEmpty()
                    applyFilter()
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun applyFilter() {
        val query = searchQuery
        val filtered = if (query.isBlank()) {
            allContacts
        } else {
            allContacts.filter {
                it.contact_name.contains(query, ignoreCase = true) ||
                    it.contact_number.contains(query)
            }
        }
        contactAdapter.submitList(filtered)
    }

    override fun onContactClick(contact: Contact?, position: Int) {
        val bottomSheetDialog = BottomSheetDialog(requireContext())
        val addContactBottomSheetBinding = AddContactBottomSheetBinding.inflate(layoutInflater)
        bottomSheetDialog.setContentView(addContactBottomSheetBinding.root)

        if (contact != null) addContactBottomSheetBinding.contact = contact

        addContactBottomSheetBinding.confirmButton.setOnClickListener {

            val contact_name = addContactBottomSheetBinding.contactName.text.toString()
            val contact_number = addContactBottomSheetBinding.contactNumber.text.toString()

            addContactBottomSheetBinding.contactNameLayout.isErrorEnabled = false
            addContactBottomSheetBinding.contactNumberLayout.isErrorEnabled = false

            if (contact_name.isEmpty()) {
                addContactBottomSheetBinding.contactNameLayout.error =
                    getString(R.string.is_necessary)
                toast(getString(R.string.fill_necessary_field))
            } else if (contact_number.isEmpty()) {
                addContactBottomSheetBinding.contactNumberLayout.error =
                    getString(R.string.is_necessary)
                toast(getString(R.string.fill_necessary_field))
            } else if (allContacts.any {
                    it.contact_number == contact_number && it.contact_id != contact?.contact_id
                }) {
                addContactBottomSheetBinding.contactNumberLayout.error =
                    getString(R.string.duplicate_number_error)
                toast(getString(R.string.duplicate_number_error))
            } else {
                if (contact == null) {
                    onContactAdd(Contact(contact_name, contact_number), 0)
                } else {
                    onContactEdit(
                        contact.copy(
                            contact_name = contact_name,
                            contact_number = contact_number
                        ),
                        position
                    )
                }
                bottomSheetDialog.dismiss()
            }
        }

        bottomSheetDialog.show()
    }

    override fun onContactCall(contact: Contact, position: Int) {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = "tel:${contact.contact_number}".toUri()
        }
        startActivity(intent)
    }

    override fun onContactSms(contact: Contact, position: Int) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = "smsto:${contact.contact_number}".toUri()
        }
        startActivity(intent)
    }

    override fun onContactDelete(contact: Contact, position: Int) {
        contactViewModel.deleteContact(contact)
    }

    override fun onContactEdit(contact: Contact, position: Int) {
        contactViewModel.updateContact(contact)
    }

    override fun onContactAdd(contact: Contact, position: Int) {
        contactViewModel.addContact(contact)
        binding.contactRecyclerview.post { binding.contactRecyclerview.scrollToPosition(0) }
    }

}
