package com.amirbahadoramiri.kalayar.presentation.ui.fragments.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.amirbahadoramiri.kalayar.data.repository.RoomStoreDataSource
import com.amirbahadoramiri.kalayar.data.repository.RoomUserDataSource
import com.amirbahadoramiri.kalayar.domain.models.Store
import com.amirbahadoramiri.kalayar.domain.models.User
import com.amirbahadoramiri.kalayar.domain.repository.store.StoreRepository
import com.amirbahadoramiri.kalayar.domain.repository.user.UserRepository
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val storeRepository = StoreRepository(RoomStoreDataSource(application))
    private val userRepository = UserRepository(RoomUserDataSource(application))

    val storeLiveData = MutableLiveData<Store?>()
    val userLiveData = MutableLiveData<User>()

    init {
        loadStore()
    }

    fun loadStore() {
        viewModelScope.launch { storeLiveData.value = storeRepository.getStore() }
    }

    fun updateStore(store: Store) {
        viewModelScope.launch {
            storeRepository.updateStore(store)
            storeLiveData.value = storeRepository.getStore()
        }
    }

    fun checkPassword() {
        viewModelScope.launch {
            userLiveData.value = userRepository.getUser()
        }
    }

    fun updateUser(user: User) {
        viewModelScope.launch {
            userRepository.updateUser(user)
            userLiveData.value = user
        }
    }

}
