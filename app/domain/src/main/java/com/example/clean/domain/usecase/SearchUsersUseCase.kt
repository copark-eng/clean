package com.example.clean.domain.usecase

import com.example.clean.domain.base.Result
import com.example.clean.domain.model.GithubUser
import com.example.clean.domain.repository.UserRepository
import com.example.clean.domain.usecase.base.FlowUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class SearchUsersUseCase(
    private val userRepository: UserRepository,
    dispatcher: CoroutineDispatcher
) : FlowUseCase<String, List<GithubUser>>(dispatcher) {

    override fun execute(parameters: String): Flow<Result<List<GithubUser>>> {
        if (parameters.isBlank()) {
            return flow { emit(Result.Success(emptyList())) }
        }
        return userRepository.searchUsers(parameters)
    }
}
