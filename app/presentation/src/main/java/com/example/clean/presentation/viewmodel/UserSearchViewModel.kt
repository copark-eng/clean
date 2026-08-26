package com.example.clean.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clean.domain.base.Result
import com.example.clean.domain.model.GithubUser
import com.example.clean.domain.repository.UserRepository
import com.example.clean.domain.usecase.SearchUsersUseCase
import com.example.clean.presentation.base.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserSearchViewModel @Inject constructor(
    private val searchUsersUseCase: SearchUsersUseCase,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<GithubUser>>>(UiState.Success(emptyList()))
    val uiState: StateFlow<UiState<List<GithubUser>>> = _uiState.asStateFlow()

    val recentQueries = userRepository.getRecentQueries()

    fun searchUsers(query: String) {
        viewModelScope.launch {
            searchUsersUseCase(query).collect { result ->
                when (result) {
                    is Result.Loading -> {
                        _uiState.value = UiState.Loading
                    }
                    is Result.Success -> {
                        _uiState.value = UiState.Success(result.data)
                    }
                    is Result.Error -> {
                        _uiState.value = UiState.Error(result.exception.message ?: "Unknown error occurred")
                    }
                }
            }
        }
    }
}
