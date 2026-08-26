package com.example.clean.data.network

import com.example.clean.domain.base.Result
import retrofit2.Response
import java.io.IOException

suspend fun <T, R> safeApiCall(
    apiCall: suspend () -> Response<T>,
    transform: (T) -> R
): Result<R> {
    return try {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                Result.Success(transform(body))
            } else {
                Result.Error(NullPointerException("Response body is null"))
            }
        } else {
            Result.Error(HttpException(response.code(), response.message()))
        }
    } catch (e: IOException) {
        Result.Error(NetworkException("Network connection failed. Please check your internet.", e))
    } catch (e: Exception) {
        Result.Error(e)
    }
}

class HttpException(val code: Int, message: String) : Exception("HTTP $code: $message")
class NetworkException(message: String, cause: Throwable) : Exception(message, cause)
