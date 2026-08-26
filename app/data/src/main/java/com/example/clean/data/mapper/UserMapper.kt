package com.example.clean.data.mapper

import com.example.clean.data.model.UserDto
import com.example.clean.domain.model.GithubUser

fun UserDto.toDomain(): GithubUser {
    return GithubUser(
        id = id,
        login = login,
        avatarUrl = avatarUrl,
        htmlUrl = htmlUrl
    )
}

fun List<UserDto>.toDomain(): List<GithubUser> {
    return map { it.toDomain() }
}
