package com.example.clean.domain.repository

import com.example.clean.domain.base.Result
import com.example.clean.domain.model.GithubUser
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun searchUsers(query: String): Flow<Result<List<GithubUser>>>
    fun getRecentQueries(): Flow<List<String>>
    suspend fun saveQuery(query: String)
}
