package com.example.clean.presentation.viewmodel

import com.example.clean.domain.base.Result
import com.example.clean.domain.model.GithubUser
import com.example.clean.domain.repository.UserRepository
import com.example.clean.domain.usecase.SearchUsersUseCase
import com.example.clean.presentation.base.UiState
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UserSearchViewModelTest {

    private val searchUsersUseCase: SearchUsersUseCase = mockk()
    private val userRepository: UserRepository = mockk(relaxed = true)
    private lateinit var viewModel: UserSearchViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = UserSearchViewModel(searchUsersUseCase, userRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when searchUsers succeeds, should emit Success UiState`() = runTest {
        // Given
        val query = "kotlin"
        val expectedUsers = listOf(
            GithubUser(1, "kotlin", "avatar_url", "html_url")
        )
        every { searchUsersUseCase(query) } returns flowOf(
            Result.Loading,
            Result.Success(expectedUsers)
        )

        // When
        viewModel.searchUsers(query)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertTrue(viewModel.uiState.value is UiState.Success)
        assertEquals(expectedUsers, (viewModel.uiState.value as UiState.Success).data)
    }

    @Test
    fun `when searchUsers fails, should emit Error UiState`() = runTest {
        // Given
        val query = "error"
        val errorMessage = "Network Error"
        every { searchUsersUseCase(query) } returns flowOf(
            Result.Loading,
            Result.Error(RuntimeException(errorMessage))
        )

        // When
        viewModel.searchUsers(query)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertTrue(viewModel.uiState.value is UiState.Error)
        assertEquals(errorMessage, (viewModel.uiState.value as UiState.Error).message)
    }
}
