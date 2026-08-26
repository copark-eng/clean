package com.example.clean.domain.usecase.base

import com.example.clean.domain.base.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn

abstract class FlowUseCase<in P, R>(private val coroutineDispatcher: CoroutineDispatcher) {
    operator fun invoke(parameters: P): Flow<Result<R>> = execute(parameters)
        .flowOn(coroutineDispatcher)
        .catch { e -> emit(Result.Error(e)) }

    protected abstract fun execute(parameters: P): Flow<Result<R>>
}
