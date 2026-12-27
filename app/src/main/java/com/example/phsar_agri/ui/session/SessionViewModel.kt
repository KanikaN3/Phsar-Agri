package com.example.phsar_agri.ui.session
// Manages the current user's session and role.


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.model.User
import com.example.phsar_agri.data.model.UserRole
import com.example.phsar_agri.data.repository.AuthRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Who is using the app right now. */
data class SessionState(
    val isLoading: Boolean = true,
    val uid: String? = null,      // null = guest
    val user: User? = null        // profile from Firestore
) {
    val isLoggedIn: Boolean get() = uid != null
    val isFarmer: Boolean get() = user?.activeRole == UserRole.FARMER
}

@OptIn(ExperimentalCoroutinesApi::class)
class SessionViewModel(
    private val repo: AuthRepository = AuthRepository()
) : ViewModel() {

    /**
     * 1. Watch login/logout.
     * 2. When someone is logged in, also watch their Firestore profile.
     * flatMapLatest = "when the user changes, stop watching the old one and watch the new one".
     */
    val state: StateFlow<SessionState> = repo.observeAuthUserId()
        .flatMapLatest { uid ->
            if (uid == null) {
                flowOf(SessionState(isLoading = false))
            } else {
                repo.observeUser(uid).map { user ->
                    SessionState(isLoading = false, uid = uid, user = user)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionState())

    fun logout() = repo.logout()
}