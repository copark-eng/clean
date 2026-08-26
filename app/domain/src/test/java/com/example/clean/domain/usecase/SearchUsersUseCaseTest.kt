package com.example.clean.domain.usecase

import com.example.clean.domain.base.Result
import com.example.clean.domain.model.GithubUser
import com.example.clean.domain.repository.UserRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchUsersUseCaseTest {

    private val userRepository: UserRepository = mockk()
    private lateinit var searchUsersUseCase: SearchUsersUseCase

    @Before
    fun setUp() {
        searchUsersUseCase = SearchUsersUseCase(userRepository, Dispatchers.Unconfined)
    }

    @Test
    fun `when query is blank, should return success with empty list without calling repository`() = runTest {
        // When
        val result = searchUsersUseCase("").first()

        // Then
        assertTrue(result is Result.Success)
        assertEquals(emptyList<GithubUser>(), (result as Result.Success).data)
        verify(exactly = 0) { userRepository.searchUsers(any()) }
    }

    @Test
    fun `when query is valid, should return repository result`() = runTest {
        // Given
        val query = "kotlin"
        val expectedUsers = listOf(
            GithubUser(1, "kotlin", "avatar_url", "html_url")
        )
        every { userRepository.searchUsers(query) } returns flowOf(Result.Success(expectedUsers))

        // When
        val result = searchUsersUseCase(query).first()

        // Then
        assertTrue(result is Result.Success)
        assertEquals(expectedUsers, (result as Result.Success).data)
        verify(exactly = 1) { userRepository.searchUsers(query) }
    }
}
