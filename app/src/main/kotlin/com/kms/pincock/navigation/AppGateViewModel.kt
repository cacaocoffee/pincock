package com.kms.pincock.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kms.pincock.core.data.repository.AuthRepository
import com.kms.pincock.core.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * App-level auth gate. Exposes the current user so the Splash destination can route
 * to Login (logged-out) or Home (logged-in) once the splash delay elapses.
 */
@HiltViewModel
class AppGateViewModel @Inject constructor(
    authRepository: AuthRepository,
) : ViewModel() {
    val currentUser: StateFlow<User?> =
        authRepository.currentUser
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
