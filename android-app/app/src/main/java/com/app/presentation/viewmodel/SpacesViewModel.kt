package com.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.data.local.dao.UserDao
import com.app.data.local.entity.SharedSpaceEntity
import com.app.data.local.entity.UserEntity
import com.app.domain.repository.SpaceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SpacesUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isCreating: Boolean = false,
    val isJoining: Boolean = false,
    val isSavingAction: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

@HiltViewModel
class SpacesViewModel @Inject constructor(
    private val spaceRepository: SpaceRepository,
    userDao: UserDao
) : ViewModel() {

    val currentUser: StateFlow<UserEntity?> = userDao.getLoggedInUser()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val spaces: StateFlow<List<SharedSpaceEntity>> = spaceRepository.observeSpaces()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _uiState = MutableStateFlow(SpacesUiState())
    val uiState = _uiState.asStateFlow()

    init {
        refreshSpaces()
    }

    fun clearFeedback() {
        _uiState.update { it.copy(error = null, message = null) }
    }

    fun refreshSpaces() {
        if (_uiState.value.isRefreshing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isRefreshing = true, error = null) }
            val result = try {
                spaceRepository.refreshSpaces()
            } catch (t: Throwable) {
                Result.failure(t)
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = if (result.isFailure) result.exceptionOrNull()?.message else null
                )
            }
        }
    }

    fun createSpace(name: String, type: String, onCreated: ((String) -> Unit)? = null) {
        if (_uiState.value.isCreating || name.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCreating = true, isLoading = true, error = null) }
            val result = try {
                spaceRepository.createSpace(name.trim(), type)
            } catch (t: Throwable) {
                Result.failure(t)
            }
            if (result.isSuccess) {
                _uiState.update { it.copy(isCreating = false, isLoading = false, message = "Space created") }
                result.getOrNull()?.id?.let { onCreated?.invoke(it) }
            } else {
                _uiState.update {
                    it.copy(
                        isCreating = false,
                        isLoading = false,
                        error = result.exceptionOrNull()?.message ?: "Failed to create space"
                    )
                }
            }
        }
    }

    fun joinSpace(inviteCode: String, onJoined: () -> Unit) {
        if (_uiState.value.isJoining || inviteCode.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isJoining = true, isLoading = true, error = null) }
            val result = try {
                spaceRepository.joinSpace(inviteCode.trim())
            } catch (t: Throwable) {
                Result.failure(t)
            }
            if (result.isSuccess) {
                _uiState.update { it.copy(isJoining = false, isLoading = false, message = "Joined space") }
                onJoined()
            } else {
                _uiState.update {
                    it.copy(
                        isJoining = false,
                        isLoading = false,
                        error = result.exceptionOrNull()?.message ?: "Failed to join space"
                    )
                }
            }
        }
    }

    fun getSpaceById(id: String): StateFlow<SharedSpaceEntity?> {
        return spaceRepository.observeSpaceById(id).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
    }

    fun addGoal(spaceId: String, title: String, amount: Double, category: String) {
        if (_uiState.value.isSavingAction) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingAction = true, error = null) }
            val res = try { spaceRepository.addGoal(spaceId, title, amount, category) } catch (t: Throwable) { Result.failure(t) }
            _uiState.update {
                it.copy(
                    isSavingAction = false,
                    error = res.exceptionOrNull()?.message,
                    message = if (res.isSuccess) "Goal added" else null
                )
            }
        }
    }

    fun contributeToGoal(spaceId: String, goalTitle: String, amount: Double) {
        if (_uiState.value.isSavingAction) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingAction = true, error = null) }
            val res = try { spaceRepository.contributeToGoal(spaceId, goalTitle, amount) } catch (t: Throwable) { Result.failure(t) }
            _uiState.update {
                it.copy(
                    isSavingAction = false,
                    error = res.exceptionOrNull()?.message,
                    message = if (res.isSuccess) "Contribution saved" else null
                )
            }
        }
    }

    fun deleteGoal(spaceId: String, goalTitle: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingAction = true, error = null) }
            val res = try { spaceRepository.deleteGoal(spaceId, goalTitle) } catch (t: Throwable) { Result.failure(t) }
            _uiState.update {
                it.copy(
                    isSavingAction = false,
                    error = res.exceptionOrNull()?.message,
                    message = if (res.isSuccess) "Goal removed" else null
                )
            }
        }
    }

    fun addExpense(
        spaceId: String,
        description: String,
        amount: Double,
        paidById: String,
        paidByName: String,
        splitWithMemberIds: List<String>,
        category: String = "General"
    ) {
        if (_uiState.value.isSavingAction) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingAction = true, error = null) }
            val res = try {
                spaceRepository.addExpense(spaceId, description, amount, paidById, paidByName, splitWithMemberIds, category)
            } catch (t: Throwable) { Result.failure(t) }
            _uiState.update {
                it.copy(
                    isSavingAction = false,
                    error = res.exceptionOrNull()?.message,
                    message = if (res.isSuccess) "Expense split saved" else null
                )
            }
        }
    }

    fun settleUp(
        spaceId: String,
        fromMemberId: String,
        fromMemberName: String,
        toMemberId: String,
        toMemberName: String,
        amount: Double
    ) {
        if (_uiState.value.isSavingAction) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingAction = true, error = null) }
            val res = try {
                spaceRepository.settleUp(spaceId, fromMemberId, fromMemberName, toMemberId, toMemberName, amount)
            } catch (t: Throwable) { Result.failure(t) }
            _uiState.update {
                it.copy(
                    isSavingAction = false,
                    error = res.exceptionOrNull()?.message,
                    message = if (res.isSuccess) "Settlement recorded" else null
                )
            }
        }
    }

    fun deleteExpense(spaceId: String, expenseId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingAction = true, error = null) }
            val res = try { spaceRepository.deleteExpense(spaceId, expenseId) } catch (t: Throwable) { Result.failure(t) }
            _uiState.update {
                it.copy(
                    isSavingAction = false,
                    error = res.exceptionOrNull()?.message,
                    message = if (res.isSuccess) "Entry deleted" else null
                )
            }
        }
    }

    fun deleteSpace(spaceId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingAction = true, error = null) }
            val res = try { spaceRepository.deleteSpace(spaceId) } catch (t: Throwable) { Result.failure(t) }
            _uiState.update { it.copy(isSavingAction = false, error = res.exceptionOrNull()?.message) }
            if (res.isSuccess) onDeleted()
        }
    }
}
