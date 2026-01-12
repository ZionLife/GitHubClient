package com.example.githubclient.util

import java.io.IOException
import retrofit2.HttpException

object ErrorMapper {
    fun toMessage(e: Throwable): String {
        return when (e) {
            is HttpException -> {
                val code = e.code()
                if (code in 400..499) {
                    "Request failed (client error)"
                } else {
                    "Server error"
                }
            }
            is IOException -> "Network error, please try again"
            else -> e.localizedMessage?.ifBlank { null } ?: "Unexpected error"
        }
    }
}
