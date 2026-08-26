package com.example.clean.data.repository

import com.example.clean.data.api.GithubApi
import com.example.clean.data.db.SearchHistoryDao
import com.example.clean.data.db.SearchHistoryEntity
import com.example.clean.data.mapper.toDomain
import com.example.clean.data.network.safeApiCall
import com.example.clean.domain.base.Result
import com.example.clean.domain.model.GithubUser
import com.example.clean.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class UserRepositoryImpl(
    private val githubApi: GithubApi,
    private val searchHistoryDao: SearchHistoryDao
) : UserRepository {

    override fun searchUsers(query: String): Flow<Result<List<GithubUser>>> = flow {
        emit(Result.Loading)
        val result = safeApiCall(
            apiCall = { githubApi.searchUsers(query) },
            transform = { response -> response.items.toDomain() }
        )
        if (result is Result.Success) {
            saveQuery(query) // Save search term to history on success
        }
        emit(result)
    }

    override fun getRecentQueries(): Flow<List<String>> {
        return searchHistoryDao.getRecentQueries()
    }

    override suspend fun saveQuery(query: String) {
        if (query.isNotBlank()) {
            searchHistoryDao.insertQuery(
                SearchHistoryEntity(
                    query = query,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }
}
