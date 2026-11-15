package com.amirbahadoramiri.kalayar.presentation.ui.fragments.contacts

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.amirbahadoramiri.kalayar.data.repository.RoomContactDataSource
import com.amirbahadoramiri.kalayar.domain.models.Contact
import com.amirbahadoramiri.kalayar.domain.repository.contact.ContactRepository
import kotlinx.coroutines.launch

class ContactViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ContactRepository(RoomContactDataSource(application))

    val allContactsLiveData = MutableLiveData<List<Contact>>()

    fun refresh() {
        viewModelScope.launch { allContactsLiveData.value = repository.getContacts() }
    }

    fun addContact(contact: Contact) {
        viewModelScope.launch {
            repository.addContact(contact)
            allContactsLiveData.value = repository.getContacts()
        }
    }

    fun deleteContact(contact: Contact) {
        viewModelScope.launch {
            repository.deleteContact(contact)
            allContactsLiveData.value = repository.getContacts()
        }
    }

    fun updateContact(contact: Contact) {
        viewModelScope.launch {
            repository.updateContact(contact)
            allContactsLiveData.value = repository.getContacts()
        }
    }

}
